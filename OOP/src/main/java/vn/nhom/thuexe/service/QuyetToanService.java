package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.repository.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public final class QuyetToanService {
    public KetQuaQuyetToan xem(PhienDangNhap p, long don) {
        return docNhatQuan(c -> tongHop(c, p, don));
    }

    public KetQuaQuyetToan huongDanCoc(PhienDangNhap p, long don) {
        return docNhatQuan(
                c -> {
                    var k = tongHop(c, p, don);
                    if (!Set.of("CHO_DUYET", "DA_XAC_NHAN").contains(k.don().trangThai())
                            || !"BANK_TRANSFER".equals(k.don().phuongThucCoc())) {
                        throw new IllegalStateException(
                                "Đơn không còn ở trạng thái nhận cọc chuyển khoản");
                    }
                    if (k.cocConThieu().signum() > 0) {
                        DatThueService.kiemTraHoSoNhanCoc(c, k.don().maKhach());
                    }
                    return k;
                });
    }

    public void chot(PhienDangNhap p, long don, byte[] version) {
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = tongHop(c, p, don);
                    if (k.chotLuc() != null) {
                        return null;
                    }
                    dungPhienBan(k.don(), version);
                    if (!k.duXeDeChot()) {
                        throw new IllegalStateException(
                                "Chỉ chốt khi mọi xe đã trả hoặc hủy trước giao");
                    }
                    for (var xe : k.cacXe()) {
                        sua(
                                c,
                                """
UPDATE dbo.BOOKING_DETAIL SET UnusedWholeDays=?,EarlyReturnReductionAmount=?,DriverModeReductionAmount=?
WHERE DetailID=?
""",
                                xe.ngayChuaDung(),
                                xe.giamTraSom(),
                                xe.giamChuyen(),
                                xe.maChiTiet());
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET SettledAt=SYSDATETIME(),SettledByEmployeeID=?"
                                    + " WHERE BookingID=?",
                            p.maHoSo(),
                            don);
                    capNhatHoanTat(c, p, don);
                    return null;
                });
    }

    static DonThue layDon(Connection c, PhienDangNhap p, long id) throws SQLException {
        DangNhapService.kiemTra(c, p);
        var ds = new DonThueRepository().doc(c, null, id);
        if (ds.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy đơn thuê");
        }
        var b = ds.getFirst();
        DangNhapService.chuHoSo(c, p, b.maKhach());
        return b;
    }

    static void dungPhienBan(DonThue don, byte[] version) {
        if (!Arrays.equals(don.phienBan(), version)) {
            throw new IllegalStateException("Đơn đã thay đổi. Nạp lại trước khi thao tác.");
        }
    }

    static LocalDateTime bayGio(Connection c) throws SQLException {
        return danhSach(c, "SELECT SYSDATETIME()", r -> r.getObject(1, LocalDateTime.class))
                .getFirst();
    }

    static KetQuaQuyetToan tongHop(Connection c, PhienDangNhap p, long id) throws SQLException {
        var b = layDon(c, p, id);
        var kho = new GiaoNhanRepository();
        var records = kho.bienBan(c, id);
        var fees = kho.phuPhi(c, id);
        var payments = kho.thanhToan(c, id);
        var saved =
                danhSach(
                                c,
                                "SELECT SettledAt FROM dbo.BOOKING WHERE BookingID=?",
                                r -> Optional.ofNullable(r.getObject(1, LocalDateTime.class)),
                                id)
                        .getFirst()
                        .orElse(null);
        var dates = new HashMap<Long, LocalDateTime>();
        var fixed = new HashMap<Long, Object[]>();
        danhSach(
                c,
                "SELECT"
                    + " DetailID,SelfDriveStartedAt,UnusedWholeDays,EarlyReturnReductionAmount,DriverModeReductionAmount"
                    + " FROM dbo.BOOKING_DETAIL WHERE BookingID=?",
                r -> {
                    dates.put(r.getLong(1), r.getObject(2, LocalDateTime.class));
                    fixed.put(
                            r.getLong(1),
                            new Object[] {
                                r.getObject(3, Integer.class),
                                r.getBigDecimal(4),
                                r.getBigDecimal(5)
                            });
                    return 0;
                },
                id);
        var rows = new ArrayList<KetQuaQuyetToan.Dong>();
        for (var d : b.chiTiet()) {
            var returned =
                    records.stream()
                            .filter(r -> r.maChiTiet() == d.ma() && r.loai().equals("NHAN"))
                            .map(BienBanGiaoNhan::thucTe)
                            .findFirst()
                            .orElse(null);
            var extras =
                    fees.stream()
                            .filter(f -> f.maChiTiet() == d.ma())
                            .map(PhuPhi::soTien)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
            var line =
                    TinhTienThue.tinh(
                            d, b.batDau(), b.ketThuc(), returned, dates.get(d.ma()), extras);
            if (saved != null) {
                var stored = fixed.get(d.ma());
                if (stored[0] == null
                        || stored[1] == null
                        || stored[2] == null
                        || (int) stored[0] != line.ngayChuaDung()
                        || ((java.math.BigDecimal) stored[1]).compareTo(line.giamTraSom()) != 0
                        || ((java.math.BigDecimal) stored[2]).compareTo(line.giamChuyen()) != 0) {
                    throw new IllegalStateException(
                            "Dữ liệu đã chốt không khớp biên bản/giá. Cần đối soát lịch sử, không"
                                    + " tự tính lại thỏa thuận.");
                }
            }
            rows.add(line);
        }
        var result = new KetQuaQuyetToan(b, saved, rows, records, fees, payments);
        KiemTra.tien(result.phaiTra(), "Tổng nghĩa vụ phải trả");
        return result;
    }

    static void capNhatHoanTat(Connection c, PhienDangNhap p, long id) throws SQLException {
        var k = tongHop(c, p, id);
        if (k.chotLuc() != null
                && k.duXeDeChot()
                && k.conPhaiThu().signum() == 0
                && !Set.of("DA_HUY", "TU_CHOI").contains(k.don().trangThai())) {
            sua(c, "UPDATE dbo.BOOKING SET BookingStatus='HOAN_TAT' WHERE BookingID=?", id);
        }
    }
}
