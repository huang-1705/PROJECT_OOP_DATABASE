package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.repository.DonThueRepository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class ThongKeService {
    public record DongTien(
            LocalDate ngay, BigDecimal thu, BigDecimal hoan, long giaoDich, long soDon) {
        public BigDecimal rong() {
            return thu.subtract(hoan);
        }
    }

    public record CongNo(
            long don, String khach, String trangThai, boolean daChot, BigDecimal conThu) {}

    public record QuaHan(long don, String khach, String bienSo, LocalDateTime henTra) {}

    public record BaoCao(
            List<DongTien> dongTien,
            List<CongNo> congNo,
            List<QuaHan> quaHan,
            long soDonCoGiaoDich,
            long soDonBatDau,
            long soXeBatDau) {
        public BaoCao {
            dongTien = List.copyOf(dongTien);
            congNo = List.copyOf(congNo);
            quaHan = List.copyOf(quaHan);
        }
    }

    public BaoCao xem(PhienDangNhap p, LocalDate tu, LocalDate den) {
        return xem(p, tu, den, null);
    }

    public BaoCao xem(PhienDangNhap p, LocalDate tu, LocalDate den, String trangThai) {
        if (tu == null || den == null || den.isBefore(tu)) {
            throw new IllegalArgumentException("Chọn khoảng ngày báo cáo hợp lệ");
        }
        if (trangThai != null
                && !Set.of(
                                "CHO_DUYET",
                                "DA_XAC_NHAN",
                                "DANG_THUE",
                                "DA_TRA_XE",
                                "HOAN_TAT",
                                "DA_HUY",
                                "TU_CHOI")
                        .contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái báo cáo không hợp lệ");
        }
        return docNhatQuan(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var money =
                            danhSach(
                                    c,
                                    """
SELECT CONVERT(DATE,PaymentTime) AS Ngay,
    SUM(CASE WHEN Direction='THU' THEN Amount ELSE 0 END) AS Thu,
    SUM(CASE WHEN Direction='HOAN' THEN Amount ELSE 0 END) AS Hoan,
    COUNT_BIG(*) AS GiaoDich,COUNT(DISTINCT p.BookingID) AS SoDon
FROM dbo.PAYMENT p JOIN dbo.BOOKING b ON b.BookingID=p.BookingID
WHERE PaymentTime>=? AND PaymentTime<? AND (? IS NULL OR b.BookingStatus=?)
GROUP BY CONVERT(DATE,PaymentTime) ORDER BY Ngay
""",
                                    r ->
                                            new DongTien(
                                                    r.getObject("Ngay", LocalDate.class),
                                                    r.getBigDecimal("Thu"),
                                                    r.getBigDecimal("Hoan"),
                                                    r.getLong("GiaoDich"),
                                                    r.getLong("SoDon")),
                                    tu.atStartOfDay(),
                                    den.plusDays(1).atStartOfDay(),
                                    trangThai,
                                    trangThai);
                    var overdue =
                            danhSach(
                                    c,
                                    """
SELECT b.BookingID,k.FullName,v.LicensePlate,b.PlannedEnd
FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
JOIN dbo.CUSTOMER k ON k.CustomerID=b.CustomerID JOIN dbo.VEHICLE v ON v.VehicleID=d.VehicleID
WHERE d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME()
  AND (? IS NULL OR b.BookingStatus=?) ORDER BY b.PlannedEnd
""",
                                    r ->
                                            new QuaHan(
                                                    r.getLong(1),
                                                    r.getString(2),
                                                    r.getString(3),
                                                    r.getObject(4, LocalDateTime.class)),
                                    trangThai,
                                    trangThai);
                    var debt = new ArrayList<CongNo>();
                    for (var b : new DonThueRepository().doc(c, null, null)) {
                        if (trangThai != null && !b.trangThai().equals(trangThai)) {
                            continue;
                        }
                        if (Set.of("CHO_DUYET", "TU_CHOI").contains(b.trangThai())) {
                            continue;
                        }
                        var k = QuyetToanService.tongHop(c, p, b.ma());
                        if (k.conPhaiThu().signum() != 0) {
                            debt.add(
                                    new CongNo(
                                            b.ma(),
                                            b.tenKhach(),
                                            b.trangThai(),
                                            k.chotLuc() != null,
                                            k.conPhaiThu()));
                        }
                    }
                    long paidBookings =
                            danhSach(
                                            c,
                                            "SELECT COUNT(DISTINCT p.BookingID) FROM dbo.PAYMENT p"
                                                + " JOIN dbo.BOOKING b ON b.BookingID=p.BookingID"
                                                + " WHERE PaymentTime>=? AND PaymentTime<? AND (?"
                                                + " IS NULL OR b.BookingStatus=?)",
                                            r -> r.getLong(1),
                                            tu.atStartOfDay(),
                                            den.plusDays(1).atStartOfDay(),
                                            trangThai,
                                            trangThai)
                                    .getFirst();
                    var rentals =
                            danhSach(
                                            c,
                                            """
SELECT COUNT(DISTINCT b.BookingID),COUNT_BIG(d.DetailID)
FROM dbo.BOOKING b JOIN dbo.BOOKING_DETAIL d ON d.BookingID=b.BookingID
WHERE b.PlannedStart>=? AND b.PlannedStart<? AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND (? IS NULL OR b.BookingStatus=?)
""",
                                            r -> new long[] {r.getLong(1), r.getLong(2)},
                                            tu.atStartOfDay(),
                                            den.plusDays(1).atStartOfDay(),
                                            trangThai,
                                            trangThai)
                                    .getFirst();
                    return new BaoCao(money, debt, overdue, paidBookings, rentals[0], rentals[1]);
                });
    }
}
