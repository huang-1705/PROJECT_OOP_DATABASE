package vn.nhom.thuexe.repository;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.DonThue;
import vn.nhom.thuexe.model.ThongTinNhanXe;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public final class DonThueRepository {
    public List<DonThue> doc(Connection c, Long customer, Long booking) throws SQLException {
        var list =
                danhSach(
                        c,
                        """
SELECT b.*,k.FullName
FROM dbo.BOOKING b JOIN dbo.CUSTOMER k ON b.CustomerID=k.CustomerID
WHERE (? IS NULL OR b.CustomerID=?) AND (? IS NULL OR b.BookingID=?) ORDER BY b.BookingID DESC
""",
                        r ->
                                new DonThue(
                                        r.getLong("BookingID"),
                                        r.getLong("CustomerID"),
                                        r.getString("FullName"),
                                        r.getObject("PlannedStart", LocalDateTime.class),
                                        r.getObject("PlannedEnd", LocalDateTime.class),
                                        r.getString("RentalMode"),
                                        r.getString("BookingStatus"),
                                        r.getBigDecimal("RequiredDeposit"),
                                        r.getString("PickupAddressSnapshot"),
                                        new ThongTinNhanXe(
                                                ThongTinNhanXe.CachNhan.valueOf(
                                                        r.getString("PickupMethod")),
                                                r.getObject("PickupLocationID", Long.class),
                                                r.getString("PickupAddressSnapshot"),
                                                r.getString("PickupContactName"),
                                                r.getString("PickupContactPhone"),
                                                r.getString("PickupNote")),
                                        r.getObject("PickupVerifiedAt", LocalDateTime.class),
                                        r.getObject("TermsSetAt", LocalDateTime.class),
                                        r.getObject("TermsAcceptedAt", LocalDateTime.class),
                                        r.getString("DepositPaymentMethod"),
                                        r.getString("Note"),
                                        r.getString("RejectCancelReason"),
                                        r.getBytes("Version"),
                                        List.of()),
                        customer,
                        customer,
                        booking,
                        booking);
        var result = new ArrayList<DonThue>();
        for (var b : list) {
            var details =
                    danhSach(
                            c,
                            """
SELECT d.*,v.LicensePlate,v.Brand,v.Model FROM dbo.BOOKING_DETAIL d JOIN dbo.VEHICLE v ON v.VehicleID=d.VehicleID
WHERE BookingID=? ORDER BY DetailID
""",
                            r ->
                                    new DonThue.ChiTiet(
                                            r.getLong("DetailID"),
                                            r.getLong("VehicleID"),
                                            r.getString("LicensePlate"),
                                            r.getString("Brand") + " " + r.getString("Model"),
                                            r.getInt("PlannedBilledDays"),
                                            r.getBigDecimal("DailyRateSnapshot"),
                                            r.getBigDecimal("VehicleAmountSnapshot"),
                                            r.getBigDecimal("DriverSurchargePercentSnapshot"),
                                            r.getBigDecimal("DriverAmountSnapshot"),
                                            r.getBigDecimal("EarlyReturnRefundPercentSnapshot"),
                                            r.getBigDecimal("LateHourlyFeeSnapshot"),
                                            r.getObject("DriverID", Long.class),
                                            r.getString("DetailStatus")),
                            b.ma());
            result.add(
                    new DonThue(
                            b.ma(),
                            b.maKhach(),
                            b.tenKhach(),
                            b.batDau(),
                            b.ketThuc(),
                            b.hinhThuc(),
                            b.trangThai(),
                            b.coc(),
                            b.noiNhan(),
                            b.nhanXe(),
                            b.xacNhanDiaChi(),
                            b.lapDieuKhoan(),
                            b.dongYDieuKhoan(),
                            b.phuongThucCoc(),
                            b.ghiChu(),
                            b.lyDo(),
                            b.phienBan(),
                            details));
        }
        return List.copyOf(result);
    }

    public boolean trungXe(Connection c, long xe, LocalDateTime tu, LocalDateTime den, long boQua)
            throws SQLException {
        return !danhSach(
                        c,
                        """
SELECT d.DetailID FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON d.BookingID=b.BookingID
WHERE d.VehicleID=? AND b.BookingID<>? AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND ((b.PlannedStart<? AND b.PlannedEnd>?) OR (d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME()))
""",
                        r -> r.getLong(1),
                        xe,
                        boQua,
                        den,
                        tu)
                .isEmpty();
    }

    public boolean trungTaiXe(
            Connection c, long driver, LocalDateTime tu, LocalDateTime den, long boQua)
            throws SQLException {
        return !danhSach(
                        c,
                        """
SELECT d.DetailID FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON d.BookingID=b.BookingID
WHERE d.DriverID=? AND b.BookingID<>? AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND ((b.PlannedStart<? AND COALESCE(d.SelfDriveStartedAt,b.PlannedEnd)>?)
    OR (d.DetailStatus='DANG_THUE' AND d.SelfDriveStartedAt IS NULL AND b.PlannedEnd<SYSDATETIME()))
""",
                        r -> r.getLong(1),
                        driver,
                        boQua,
                        den,
                        tu)
                .isEmpty();
    }
}
