package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import java.time.*;
import java.util.*;

public final class NguoiLaiService {
    public record NguoiLai(
            long maChiTiet,
            String hoTen,
            String cccd,
            String soGiayPhep,
            String hangGiayPhep,
            LocalDate hanGiayPhep,
            boolean daDoiChieuHang) {
        public NguoiLai {
            hoTen = KiemTra.chuoi(hoTen, "Họ tên người lái", 100);
            cccd = KiemTra.chuoi(cccd, "Giấy tờ nhận dạng", 20);
            soGiayPhep = KiemTra.chuoi(soGiayPhep, "Số giấy phép", 30);
            hangGiayPhep = KiemTra.chuoi(hangGiayPhep, "Hạng giấy phép", 20);
            cccd = cccd.toUpperCase(Locale.ROOT);
            soGiayPhep = soGiayPhep.toUpperCase(Locale.ROOT);
            hangGiayPhep = hangGiayPhep.toUpperCase(Locale.ROOT);
            Objects.requireNonNull(hanGiayPhep, "Thiếu hạn giấy phép");
            if (!daDoiChieuHang) {
                throw new IllegalArgumentException(
                        "Nhân viên cần đối chiếu hạng giấy phép phù hợp xe");
            }
        }
    }

    public void xacMinh(PhienDangNhap p, NguoiLai n) {
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var intervals =
                            danhSach(
                                    c,
                                    """
SELECT b.BookingID,b.PlannedStart,b.PlannedEnd FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON d.BookingID=b.BookingID
WHERE d.DetailID=? AND d.DetailStatus='CHUA_GIAO' AND b.RentalMode='SELF_DRIVE'
    AND b.BookingStatus IN ('CHO_DUYET','DA_XAC_NHAN','DANG_THUE')
""",
                                    r ->
                                            new Object[] {
                                                r.getLong(1),
                                                r.getObject(2, LocalDateTime.class),
                                                r.getObject(3, LocalDateTime.class)
                                            },
                                    n.maChiTiet());
                    if (intervals.isEmpty()) {
                        throw new IllegalStateException(
                                "Chỉ ghi người lái cho xe tự lái chưa giao trong đơn đang xử lý");
                    }
                    var b = intervals.getFirst();
                    var tu = (LocalDateTime) b[1];
                    var den = (LocalDateTime) b[2];
                    if (n.hanGiayPhep().isBefore(den.toLocalDate())) {
                        throw new IllegalArgumentException(
                                "Giấy phép phải còn hiệu lực đến ngày kết thúc dự kiến");
                    }
                    var trung =
                            danhSach(
                                    c,
                                    """
SELECT r.RecipientID FROM dbo.SELF_DRIVE_RECIPIENT r JOIN dbo.BOOKING_DETAIL d ON r.DetailID=d.DetailID
JOIN dbo.BOOKING b ON d.BookingID=b.BookingID
WHERE r.DetailID<>? AND (r.IdentityNumber=? OR r.LicenseNumber=?)
  AND d.DetailStatus<>'HUY_CHUA_GIAO' AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND ((COALESCE(d.SelfDriveStartedAt,b.PlannedStart)<? AND b.PlannedEnd>?) OR (d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME()))
""",
                                    r -> r.getLong(1),
                                    n.maChiTiet(),
                                    n.cccd(),
                                    n.soGiayPhep(),
                                    den,
                                    tu);
                    if (!trung.isEmpty()) {
                        throw new IllegalStateException(
                                "Người lái đang nhận xe khác có lịch trùng");
                    }
                    int changed =
                            sua(
                                    c,
                                    """
UPDATE dbo.SELF_DRIVE_RECIPIENT SET VerifiedByEmployeeID=?,FullName=?,IdentityNumber=?,LicenseNumber=?,LicenseClass=?,LicenseExpiryDate=?,VerifiedAt=SYSDATETIME()
WHERE DetailID=?
""",
                                    p.maHoSo(),
                                    n.hoTen(),
                                    n.cccd(),
                                    n.soGiayPhep(),
                                    n.hangGiayPhep(),
                                    n.hanGiayPhep(),
                                    n.maChiTiet());
                    if (changed == 0) {
                        sua(
                                c,
                                """
INSERT dbo.SELF_DRIVE_RECIPIENT(VerifiedByEmployeeID,FullName,IdentityNumber,LicenseNumber,LicenseClass,LicenseExpiryDate,DetailID)
VALUES(?,?,?,?,?,?,?)
""",
                                p.maHoSo(),
                                n.hoTen(),
                                n.cccd(),
                                n.soGiayPhep(),
                                n.hangGiayPhep(),
                                n.hanGiayPhep(),
                                n.maChiTiet());
                    }
                    sua(c, "UPDATE dbo.BOOKING SET Note=Note WHERE BookingID=?", b[0]);
                    return null;
                });
    }

    public List<NguoiLai> nguoiLai(PhienDangNhap p, long booking) {
        return doc(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    return danhSach(
                            c,
                            """
SELECT r.* FROM dbo.SELF_DRIVE_RECIPIENT r JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID WHERE d.BookingID=?
""",
                            r ->
                                    new NguoiLai(
                                            r.getLong("DetailID"),
                                            r.getString("FullName"),
                                            r.getString("IdentityNumber"),
                                            r.getString("LicenseNumber"),
                                            r.getString("LicenseClass"),
                                            r.getObject("LicenseExpiryDate", LocalDate.class),
                                            true),
                            booking);
                });
    }

    public static void kiemTraTruocXacNhan(
            java.sql.Connection c, long booking, LocalDateTime tu, LocalDateTime den)
            throws java.sql.SQLException {
        var rows =
                danhSach(
                        c,
                        """
SELECT r.IdentityNumber,r.LicenseNumber,r.LicenseExpiryDate,r.DetailID FROM dbo.SELF_DRIVE_RECIPIENT r
JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID WHERE d.BookingID=? AND d.DetailStatus<>'HUY_CHUA_GIAO'
""",
                        r ->
                                new Object[] {
                                    r.getString(1),
                                    r.getString(2),
                                    r.getObject(3, LocalDate.class),
                                    r.getLong(4)
                                },
                        booking);
        var identities = new HashSet<String>();
        var licenses = new HashSet<String>();
        for (var n : rows) {
            if (!identities.add((String) n[0]) || !licenses.add((String) n[1])) {
                throw new IllegalStateException("Một người không nhận lái hai xe cùng đơn");
            }
            if (((LocalDate) n[2]).isBefore(den.toLocalDate())) {
                throw new IllegalStateException("Giấy phép người lái đã hết hạn");
            }
            if (!danhSach(
                            c,
                            """
SELECT r.RecipientID FROM dbo.SELF_DRIVE_RECIPIENT r JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID
JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE b.BookingID<>? AND (r.IdentityNumber=? OR r.LicenseNumber=?) AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND ((COALESCE(d.SelfDriveStartedAt,b.PlannedStart)<? AND b.PlannedEnd>?) OR (d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME()))
""",
                            r -> r.getLong(1),
                            booking,
                            n[0],
                            n[1],
                            den,
                            tu)
                    .isEmpty()) {
                throw new IllegalStateException("Người lái tự lái trùng lịch xe khác");
            }
        }
    }
}
