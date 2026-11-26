package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.repository.*;

import java.time.*;
import java.util.*;

public final class BieuGiaService {
    public List<BieuGiaRepository.BanGia> tatCa(PhienDangNhap p, long xe) {
        return docNhatQuan(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    return new BieuGiaRepository().tatCa(c, xe);
                });
    }

    public long luuNhap(PhienDangNhap p, BieuGia gia, byte[] version, boolean moi) {
        if (gia.getTrangThai() != vn.nhom.thuexe.model.enums.TrangThaiBieuGia.DANG_SOAN) {
            throw new IllegalStateException("Chỉ sửa biểu giá đang soạn");
        }
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    long id = moi ? maMoi(c, "ScheduleIDSequence") : gia.getMaBieuGia();
                    if (moi) {
                        sua(
                                c,
                                """
INSERT dbo.PRICE_SCHEDULE(ScheduleID,VehicleID,EffectiveFrom,EffectiveTo,ScheduleStatus,MaxLongRentalDiscountPercent,EarlyReturnRefundPercent,DriverSurchargePercent)
VALUES(?,?,?,?,'DANG_SOAN',?,?,?)
""",
                                id,
                                gia.getXe().getMaXe(),
                                gia.getHieuLucTu(),
                                gia.getHieuLucDen(),
                                gia.getGioiHanUuDai(),
                                gia.getTyLeGiamTraSom(),
                                gia.getPhuThuTaiXe());
                    } else {
                        dungMotDong(
                                sua(
                                        c,
                                        """
UPDATE dbo.PRICE_SCHEDULE SET EffectiveFrom=?,EffectiveTo=?,MaxLongRentalDiscountPercent=?,EarlyReturnRefundPercent=?,DriverSurchargePercent=?
WHERE ScheduleID=? AND VehicleID=? AND ScheduleStatus='DANG_SOAN' AND Version=?
""",
                                        gia.getHieuLucTu(),
                                        gia.getHieuLucDen(),
                                        gia.getGioiHanUuDai(),
                                        gia.getTyLeGiamTraSom(),
                                        gia.getPhuThuTaiXe(),
                                        id,
                                        gia.getXe().getMaXe(),
                                        version));
                        sua(c, "DELETE dbo.PRICE_TIER WHERE ScheduleID=?", id);
                    }
                    for (var m : gia.getCacMucGia()) {
                        KiemTra.tien(m.donGiaNgay(), "Đơn giá ngày");
                        sua(
                                c,
                                "INSERT dbo.PRICE_TIER(TierID,ScheduleID,MinDays,MaxDays,DailyRate)"
                                        + " VALUES(?,?,?,?,?)",
                                maMoi(c, "TierIDSequence"),
                                id,
                                m.ngayToiThieu(),
                                m.ngayToiDa(),
                                m.donGiaNgay());
                    }
                    return id;
                });
    }

    public void congBo(PhienDangNhap p, long xe, long id, byte[] version, Long thayBieuGia) {
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var list = new BieuGiaRepository().tatCa(c, xe);
                    var ban =
                            list.stream()
                                    .filter(b -> b.gia().getMaBieuGia() == id)
                                    .findFirst()
                                    .orElseThrow();
                    if (!Arrays.equals(version, ban.phienBan())) {
                        throw new IllegalStateException("Biểu giá đã thay đổi. Nạp lại dữ liệu.");
                    }
                    var gia = ban.gia();
                    gia.congBo();
                    if (gia.getHieuLucTu().isBefore(LocalDateTime.now().minusMinutes(1))) {
                        throw new IllegalArgumentException(
                                "Không công bố hồi tố. Chọn hiệu lực từ hiện tại hoặc tương lai.");
                    }
                    if (thayBieuGia != null) {
                        var cu =
                                list.stream()
                                        .filter(b -> b.gia().getMaBieuGia() == thayBieuGia)
                                        .map(BieuGiaRepository.BanGia::gia)
                                        .findFirst()
                                        .orElseThrow();
                        if (cu.getTrangThai()
                                        != vn.nhom.thuexe.model.enums.TrangThaiBieuGia.DA_CONG_BO
                                || cu.getHieuLucDen() != null
                                || !cu.getHieuLucTu().isBefore(gia.getHieuLucTu())) {
                            throw new IllegalArgumentException(
                                    "Chỉ kết thúc phiên bản công bố đang mở trước phiên bản mới");
                        }
                        sua(
                                c,
                                "UPDATE dbo.PRICE_SCHEDULE SET EffectiveTo=? WHERE ScheduleID=?",
                                gia.getHieuLucTu(),
                                thayBieuGia);
                    }
                    var overlaps =
                            danhSach(
                                    c,
                                    """
SELECT ScheduleID FROM dbo.PRICE_SCHEDULE WHERE VehicleID=? AND ScheduleStatus='DA_CONG_BO'
  AND (EffectiveTo IS NULL OR EffectiveTo>?) AND (? IS NULL OR EffectiveFrom<?)
""",
                                    r -> r.getLong(1),
                                    xe,
                                    gia.getHieuLucTu(),
                                    gia.getHieuLucDen(),
                                    gia.getHieuLucDen());
                    if (!overlaps.isEmpty()) {
                        throw new IllegalStateException("Hiệu lực chồng với biểu giá " + overlaps);
                    }
                    dungMotDong(
                            sua(
                                    c,
                                    "UPDATE dbo.PRICE_SCHEDULE SET ScheduleStatus='DA_CONG_BO'"
                                            + " WHERE ScheduleID=? AND Version=?",
                                    id,
                                    version));
                    return null;
                });
    }
}
