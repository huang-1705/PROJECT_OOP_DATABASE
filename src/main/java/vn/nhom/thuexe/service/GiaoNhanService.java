package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.repository.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.util.*;

public final class GiaoNhanService {
    public record YeuCau(
            UUID thaoTac,
            long chiTiet,
            String loai,
            LocalDateTime thucTe,
            Long diaDiem,
            String diaChi,
            String daiDien,
            BigDecimal soKm,
            String tinhTrang,
            boolean baoTri,
            String ghiChu,
            boolean daThoaThuanGiaoTre) {
        public YeuCau {
            Objects.requireNonNull(thaoTac, "Thiếu mã thao tác");
            if (thucTe != null) {
                thucTe = thucTe.withNano(thucTe.getNano() / 100 * 100);
            }
            if (!Set.of("GIAO", "NHAN").contains(loai)) {
                throw new IllegalArgumentException("Loại biên bản không hợp lệ");
            }
            diaChi = diaDiem == null ? KiemTra.chuoi(diaChi, "Địa chỉ thực tế", 255) : null;
            daiDien = KiemTra.chuoi(daiDien, "Người đại diện", 100);
            soKm = kiemTraKm(soKm);
            tinhTrang = KiemTra.chuoi(tinhTrang, "Tình trạng xe", 255);
            ghiChu = KiemTra.tuyChon(ghiChu, "Ghi chú biên bản", 1000);
            if (loai.equals("GIAO") && baoTri) {
                throw new IllegalArgumentException("Không giao xe cần bảo trì");
            }
        }
    }

    public long ghiBienBan(PhienDangNhap p, long don, byte[] version, YeuCau n) {
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = QuyetToanService.tongHop(c, p, don);
                    var b = k.don();
                    var d = chiTiet(b, n.chiTiet());
                    var old =
                            k.bienBan().stream()
                                    .filter(r -> r.thaoTac().equals(n.thaoTac()))
                                    .findFirst()
                                    .orElse(null);
                    if (old != null) {
                        if (old.maNhanVien() != p.maHoSo()
                                || old.maChiTiet() != n.chiTiet()
                                || !old.loai().equals(n.loai())
                                || n.thucTe() != null && !old.thucTe().equals(n.thucTe())
                                || !Objects.equals(old.maDiaDiem(), n.diaDiem())
                                || n.diaDiem() == null && !old.diaChi().equals(n.diaChi())
                                || !old.daiDien().equals(n.daiDien())
                                || old.soKm().compareTo(n.soKm()) != 0
                                || !old.tinhTrang().equals(n.tinhTrang())
                                || old.baoTri() != n.baoTri()
                                || !Objects.equals(old.ghiChu(), n.ghiChu())) {
                            throw new IllegalArgumentException(
                                    "Mã biên bản đã dùng với nội dung khác");
                        }
                        return old.ma();
                    }
                    QuyetToanService.dungPhienBan(b, version);
                    if (k.chotLuc() != null) {
                        throw new IllegalStateException("Đơn đã chốt quyết toán");
                    }
                    var now = QuyetToanService.bayGio(c);
                    var actual = n.thucTe() == null ? now : n.thucTe();
                    if (actual.isAfter(now)) {
                        throw new IllegalArgumentException("Không ghi nhận biên bản ở tương lai");
                    }
                    if (n.loai().equals("GIAO")) {
                        kiemTraGiao(c, p, k, d, n, actual);
                    } else {
                        var delivery =
                                k.bienBan().stream()
                                        .filter(
                                                r ->
                                                        r.maChiTiet() == d.ma()
                                                                && r.loai().equals("GIAO"))
                                        .findFirst()
                                        .orElseThrow(
                                                () ->
                                                        new IllegalStateException(
                                                                "Xe chưa có biên bản giao"));
                        if (!d.trangThai().equals("DANG_THUE")
                                || actual.isBefore(delivery.thucTe())
                                || n.soKm().compareTo(delivery.soKm()) < 0) {
                            throw new IllegalStateException(
                                    "Chỉ nhận xe đang thuê; giờ/km không được nhỏ hơn lúc giao");
                        }
                        var mode =
                                danhSach(
                                                c,
                                                "SELECT SelfDriveStartedAt,ModeChangeOdometer FROM"
                                                        + " dbo.BOOKING_DETAIL WHERE DetailID=?",
                                                r ->
                                                        new Object[] {
                                                            r.getObject(1, LocalDateTime.class),
                                                            r.getBigDecimal(2)
                                                        },
                                                d.ma())
                                        .getFirst();
                        if (mode[0] != null
                                && (actual.isBefore((LocalDateTime) mode[0])
                                        || n.soKm().compareTo((BigDecimal) mode[1]) < 0)) {
                            throw new IllegalArgumentException(
                                    "Giờ/km nhận phải từ mốc chuyển tự lái trở đi");
                        }
                    }
                    String address = n.diaChi();
                    if (n.diaDiem() != null) {
                        var stores =
                                danhSach(
                                        c,
                                        "SELECT DetailedAddress FROM dbo.LOCATION WHERE"
                                                + " LocationID=? AND LocationStatus='HOAT_DONG'",
                                        r -> r.getString(1),
                                        n.diaDiem());
                        if (stores.isEmpty()) {
                            throw new IllegalArgumentException(
                                    "Địa điểm cửa hàng không còn phục vụ");
                        }
                        address = stores.getFirst();
                    }
                    long id =
                            danhSach(
                                            c,
                                            """
INSERT dbo.HANDOVER_RECORD(DetailID,RecordType,LocationID,AddressSnapshot,RepresentativeName,
    ActualTime,RecordedByEmployeeID,Odometer,VehicleCondition,NeedsMaintenance,Note,OperationKey)
OUTPUT INSERTED.RecordID VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
""",
                                            r -> r.getLong(1),
                                            d.ma(),
                                            n.loai(),
                                            n.diaDiem(),
                                            address,
                                            n.daiDien(),
                                            actual,
                                            p.maHoSo(),
                                            n.soKm(),
                                            n.tinhTrang(),
                                            n.baoTri(),
                                            n.ghiChu(),
                                            n.thaoTac().toString())
                                    .getFirst();
                    sua(
                            c,
                            "UPDATE dbo.BOOKING_DETAIL SET DetailStatus=? WHERE DetailID=?",
                            n.loai().equals("GIAO") ? "DANG_THUE" : "DA_TRA",
                            d.ma());
                    if (n.loai().equals("NHAN")) {
                        var fee = TinhTienThue.phiMuon(actual, b.ketThuc(), d.phiMuon());
                        if (fee.signum() > 0) {
                            sua(
                                    c,
                                    """
INSERT dbo.SURCHARGE(DetailID,RecordedByEmployeeID,SurchargeType,Amount,Reason,OperationKey)
VALUES(?,?,'MUON',?,?,?)
""",
                                    d.ma(),
                                    p.maHoSo(),
                                    fee,
                                    "Trả muộn "
                                            + TinhTienThue.gioMuon(actual, b.ketThuc())
                                            + " giờ; biên bản #"
                                            + id,
                                    UUID.randomUUID().toString());
                        }
                        if (n.baoTri()) {
                            sua(
                                    c,
                                    "UPDATE dbo.VEHICLE SET VehicleStatus='BAO_TRI' WHERE"
                                            + " VehicleID=?",
                                    d.maXe());
                        }
                    }
                    capNhatTrangThai(c, p, don);
                    return id;
                });
    }

    private void kiemTraGiao(
            Connection c,
            PhienDangNhap p,
            KetQuaQuyetToan k,
            DonThue.ChiTiet d,
            YeuCau n,
            LocalDateTime actual)
            throws SQLException {
        var b = k.don();
        if (!Set.of("DA_XAC_NHAN", "DANG_THUE").contains(b.trangThai())
                || !d.trangThai().equals("CHUA_GIAO")) {
            throw new IllegalStateException("Chỉ giao xe chưa giao trong đơn đã xác nhận");
        }
        if (actual.isBefore(b.batDau()) || !actual.isBefore(b.ketThuc())) {
            throw new IllegalArgumentException(
                    "Giao sớm hoặc hết giờ dự kiến cần xử lý lại đơn trước khi giao");
        }
        var confirmed =
                danhSach(
                                c,
                                "SELECT ConfirmedAt FROM dbo.BOOKING WHERE BookingID=?",
                                r -> r.getObject(1, LocalDateTime.class),
                                b.ma())
                        .getFirst();
        if (actual.isBefore(confirmed)) {
            throw new IllegalArgumentException("Không ghi giao trước lúc xác nhận đơn");
        }
        if (actual.isAfter(b.batDau()) && (!n.daThoaThuanGiaoTre() || n.ghiChu() == null)) {
            throw new IllegalArgumentException(
                    "Giao trễ cần xác nhận và ghi thỏa thuận giữ giá/giờ trả với khách");
        }
        var cocLucGiao =
                k.giaoDich().stream()
                        .filter(t -> !t.thoiDiem().isAfter(actual))
                        .map(t -> t.chieu().equals("THU") ? t.soTien() : t.soTien().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (cocLucGiao.compareTo(b.cocCanDu()) < 0) {
            throw new IllegalStateException("Chưa thu đủ cọc toàn đơn");
        }
        var khach = new HoSoRepository().khachHang(c, b.maKhach());
        if (khach.cccd() == null || khach.trangThai() != KhachHang.TrangThai.HOAT_DONG) {
            throw new IllegalStateException("Khách phải có CCCD và hồ sơ hoạt động");
        }
        var status =
                danhSach(
                                c,
                                "SELECT VehicleStatus FROM dbo.VEHICLE WHERE VehicleID=?",
                                r -> r.getString(1),
                                d.maXe())
                        .getFirst();
        if (!status.equals("SAN_SANG")
                || new DonThueRepository().trungXe(c, d.maXe(), actual, b.ketThuc(), b.ma())) {
            throw new IllegalStateException("Xe không thể giao hoặc lượt trước chưa trả");
        }
        var last =
                danhSach(
                                c,
                                """
SELECT MAX(r.Odometer),MAX(r.ActualTime) FROM dbo.HANDOVER_RECORD r
JOIN dbo.BOOKING_DETAIL d ON r.DetailID=d.DetailID WHERE d.VehicleID=?
""",
                                r ->
                                        new Object[] {
                                            r.getBigDecimal(1), r.getObject(2, LocalDateTime.class)
                                        },
                                d.maXe())
                        .getFirst();
        if (last[0] != null && n.soKm().compareTo((BigDecimal) last[0]) < 0
                || last[1] != null && actual.isBefore((LocalDateTime) last[1])) {
            throw new IllegalArgumentException("Giờ/km giao không được lùi trước lịch sử xe");
        }
        if (b.hinhThuc().equals("SELF_DRIVE")) {
            var recipients =
                    danhSach(
                            c,
                            "SELECT VerifiedAt FROM dbo.SELF_DRIVE_RECIPIENT WHERE DetailID=?",
                            r -> r.getObject(1, LocalDateTime.class),
                            d.ma());
            if (recipients.isEmpty() || recipients.getFirst().isAfter(actual)) {
                throw new IllegalStateException("Phải xác minh người lái trước thời điểm giao");
            }
            NguoiLaiService.kiemTraTruocXacNhan(c, b.ma(), b.batDau(), b.ketThuc());
        } else {
            var driver =
                    new HoSoRepository()
                            .taiXe(c).stream()
                                    .filter(t -> Objects.equals(t.ma(), d.maTaiXe()))
                                    .findFirst()
                                    .orElseThrow();
            var checkedAt =
                    danhSach(
                                    c,
                                    "SELECT DriverQualificationVerifiedAt FROM dbo.BOOKING_DETAIL"
                                            + " WHERE DetailID=?",
                                    r -> Optional.ofNullable(r.getObject(1, LocalDateTime.class)),
                                    d.ma())
                            .getFirst()
                            .orElse(null);
            if (checkedAt == null || checkedAt.isAfter(actual)) {
                throw new IllegalStateException(
                        "Giấy phép tài xế phải được đối chiếu trước giờ giao thực tế");
            }
            if (!driver.conHieuLuc(b.ketThuc().toLocalDate())
                    || new DonThueRepository()
                            .trungTaiXe(c, driver.ma(), actual, b.ketThuc(), b.ma())) {
                throw new IllegalStateException(
                        "Tài xế không còn đủ điều kiện hoặc chưa kết thúc chuyến khác");
            }
        }
    }

    public void huyChiTiet(PhienDangNhap p, long don, byte[] version, long xe, String lyDo) {
        var reason = KiemTra.chuoi(lyDo, "Lý do hủy xe", 1000);
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = QuyetToanService.tongHop(c, p, don);
                    QuyetToanService.dungPhienBan(k.don(), version);
                    var d = chiTiet(k.don(), xe);
                    if (k.chotLuc() != null
                            || !Set.of("DA_XAC_NHAN", "DANG_THUE").contains(k.don().trangThai())
                            || !d.trangThai().equals("CHUA_GIAO")) {
                        throw new IllegalStateException(
                                "Chỉ hủy riêng xe chưa giao của đơn đã xác nhận");
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING_DETAIL SET DetailStatus='HUY_CHUA_GIAO',Note=?"
                                    + " WHERE DetailID=?",
                            reason,
                            xe);
                    capNhatTrangThai(c, p, don);
                    return null;
                });
    }

    public long themPhuPhi(
            PhienDangNhap p,
            long don,
            byte[] version,
            long xe,
            String loai,
            BigDecimal tien,
            String lyDo,
            String canCuDongY,
            UUID key) {
        if (!Set.of("HU_HONG", "NHIEN_LIEU", "KHAC").contains(loai)) {
            throw new IllegalArgumentException(
                    "Phí muộn được hệ thống tính khi nhận xe, không nhập tay");
        }
        KiemTra.tien(tien, "Phụ phí");
        var reason = KiemTra.chuoi(lyDo, "Căn cứ phụ phí", 1000);
        var accepted = KiemTra.chuoi(canCuDongY, "Căn cứ khách đồng ý phụ phí", 1000);
        Objects.requireNonNull(key, "Thiếu mã thao tác");
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = QuyetToanService.tongHop(c, p, don);
                    var old =
                            k.phuPhi().stream()
                                    .filter(f -> f.thaoTac().equals(key))
                                    .findFirst()
                                    .orElse(null);
                    if (old != null) {
                        if (old.maNhanVien() != p.maHoSo()
                                || old.maChiTiet() != xe
                                || !old.loai().equals(loai)
                                || old.soTien().compareTo(tien) != 0
                                || !old.lyDo().equals(reason)
                                || !Objects.equals(old.canCuDongY(), accepted)) {
                            throw new IllegalArgumentException(
                                    "Mã phụ phí đã dùng với nội dung khác");
                        }
                        return old.ma();
                    }
                    QuyetToanService.dungPhienBan(k.don(), version);
                    if (k.chotLuc() != null || !chiTiet(k.don(), xe).trangThai().equals("DA_TRA")) {
                        throw new IllegalStateException(
                                "Chỉ ghi phụ phí xe đã nhận lại, trước chốt quyết toán");
                    }
                    KiemTra.tien(k.phaiTra().add(tien), "Tổng tiền sau phụ phí");
                    long id =
                            danhSach(
                                            c,
                                            """
INSERT dbo.SURCHARGE(DetailID,RecordedByEmployeeID,SurchargeType,Amount,Reason,
    CustomerAcceptedAt,CustomerAcceptanceNote,OperationKey)
OUTPUT INSERTED.SurchargeID VALUES(?,?,?,?,?,SYSDATETIME(),?,?)
""",
                                            r -> r.getLong(1),
                                            xe,
                                            p.maHoSo(),
                                            loai,
                                            tien,
                                            reason,
                                            accepted,
                                            key.toString())
                                    .getFirst();
                    sua(c, "UPDATE dbo.BOOKING SET Note=Note WHERE BookingID=?", don);
                    return id;
                });
    }

    public void chuyenTuLai(
            PhienDangNhap p,
            long don,
            byte[] version,
            NguoiLaiService.NguoiLai nguoi,
            BigDecimal soKm,
            String tinhTrang,
            String lyDo,
            UUID key) {
        var km = kiemTraKm(soKm);
        var condition = KiemTra.chuoi(tinhTrang, "Tình trạng lúc chuyển", 255);
        var reason = KiemTra.chuoi(lyDo, "Lý do chuyển tự lái", 1000);
        Objects.requireNonNull(key, "Thiếu mã thao tác");
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = QuyetToanService.tongHop(c, p, don);
                    var d = chiTiet(k.don(), nguoi.maChiTiet());
                    var mode =
                            danhSach(
                                            c,
                                            """
SELECT ModeChangeOperationKey,ModeChangeApprovedByEmployeeID,ModeChangeOdometer,
    ModeChangeVehicleCondition,ModeChangeReason FROM dbo.BOOKING_DETAIL WHERE DetailID=?
""",
                                            r ->
                                                    new Object[] {
                                                        r.getString(1),
                                                        r.getObject(2, Long.class),
                                                        r.getBigDecimal(3),
                                                        r.getString(4),
                                                        r.getString(5)
                                                    },
                                            d.ma())
                                    .getFirst();
                    if (key.toString().equalsIgnoreCase(Objects.toString(mode[0], ""))) {
                        var saved =
                                danhSach(
                                        c,
                                        "SELECT * FROM dbo.SELF_DRIVE_RECIPIENT WHERE DetailID=?",
                                        r ->
                                                new NguoiLaiService.NguoiLai(
                                                        d.ma(),
                                                        r.getString("FullName"),
                                                        r.getString("IdentityNumber"),
                                                        r.getString("LicenseNumber"),
                                                        r.getString("LicenseClass"),
                                                        r.getObject(
                                                                "LicenseExpiryDate",
                                                                LocalDate.class),
                                                        true),
                                        d.ma());
                        if (!Objects.equals(mode[1], p.maHoSo())
                                || ((BigDecimal) mode[2]).compareTo(km) != 0
                                || !condition.equals(mode[3])
                                || !reason.equals(mode[4])
                                || saved.isEmpty()
                                || !saved.getFirst().equals(nguoi)) {
                            throw new IllegalArgumentException(
                                    "Mã chuyển đã dùng với nội dung khác");
                        }
                        return null;
                    }
                    QuyetToanService.dungPhienBan(k.don(), version);
                    if (mode[0] != null
                            || k.chotLuc() != null
                            || !k.don().hinhThuc().equals("WITH_DRIVER")
                            || !d.trangThai().equals("DANG_THUE")) {
                        throw new IllegalStateException(
                                "Chỉ chuyển một lần từ có tài xế sang tự lái khi xe đang thuê");
                    }
                    var now = QuyetToanService.bayGio(c);
                    var delivery =
                            k.bienBan().stream()
                                    .filter(r -> r.maChiTiet() == d.ma() && r.loai().equals("GIAO"))
                                    .findFirst()
                                    .orElseThrow();
                    if (!now.isBefore(k.don().ketThuc())
                            || now.isBefore(delivery.thucTe())
                            || km.compareTo(delivery.soKm()) < 0) {
                        throw new IllegalArgumentException(
                                "Chuyển phải trước giờ kết thúc, km không nhỏ hơn lúc giao");
                    }
                    if (nguoi.hanGiayPhep().isBefore(k.don().ketThuc().toLocalDate())) {
                        throw new IllegalArgumentException(
                                "Giấy phép người tự lái phải còn hạn đến ngày trả dự kiến");
                    }
                    if (!danhSach(
                                    c,
                                    """
SELECT r.RecipientID FROM dbo.SELF_DRIVE_RECIPIENT r JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID
JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE d.DetailID<>? AND (r.IdentityNumber=? OR r.LicenseNumber=?) AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND ((COALESCE(d.SelfDriveStartedAt,b.PlannedStart)<? AND b.PlannedEnd>?)
    OR (d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME()))
""",
                                    r -> r.getLong(1),
                                    d.ma(),
                                    nguoi.cccd(),
                                    nguoi.soGiayPhep(),
                                    k.don().ketThuc(),
                                    now)
                            .isEmpty()) {
                        throw new IllegalStateException("Người tự lái đang có xe khác trùng lịch");
                    }
                    sua(
                            c,
                            """
INSERT dbo.SELF_DRIVE_RECIPIENT(DetailID,VerifiedByEmployeeID,FullName,IdentityNumber,LicenseNumber,
    LicenseClass,LicenseExpiryDate,VerifiedAt) VALUES(?,?,?,?,?,?,?,?)
""",
                            d.ma(),
                            p.maHoSo(),
                            nguoi.hoTen(),
                            nguoi.cccd(),
                            nguoi.soGiayPhep(),
                            nguoi.hangGiayPhep(),
                            nguoi.hanGiayPhep(),
                            now);
                    sua(
                            c,
                            """
UPDATE dbo.BOOKING_DETAIL SET SelfDriveStartedAt=?,ModeChangeApprovedAt=?,ModeChangeApprovedByEmployeeID=?,
    ModeChangeReason=?,ModeChangeOdometer=?,ModeChangeVehicleCondition=?,ModeChangeOperationKey=? WHERE DetailID=?
""",
                            now,
                            now,
                            p.maHoSo(),
                            reason,
                            km,
                            condition,
                            key.toString(),
                            d.ma());
                    sua(c, "UPDATE dbo.BOOKING SET Note=Note WHERE BookingID=?", don);
                    QuyetToanService.tongHop(c, p, don);
                    return null;
                });
    }

    static BigDecimal kiemTraKm(BigDecimal value) {
        if (value == null
                || value.signum() < 0
                || value.scale() > 1
                || value.precision() - value.scale() > 11) {
            throw new IllegalArgumentException("Số km phải không âm, tối đa 11 chữ số và 1 số lẻ");
        }
        return value;
    }

    static DonThue.ChiTiet chiTiet(DonThue b, long id) {
        return b.chiTiet().stream()
                .filter(d -> d.ma() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Xe không thuộc đơn này"));
    }

    private static void capNhatTrangThai(Connection c, PhienDangNhap p, long don)
            throws SQLException {
        var k = QuyetToanService.tongHop(c, p, don);
        boolean ever = k.bienBan().stream().anyMatch(r -> r.loai().equals("GIAO"));
        String state =
                k.duXeDeChot()
                        ? (ever ? "DA_TRA_XE" : "DA_HUY")
                        : ever ? "DANG_THUE" : "DA_XAC_NHAN";
        sua(c, "UPDATE dbo.BOOKING SET BookingStatus=? WHERE BookingID=?", state, don);
    }
}
