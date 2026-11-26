package vn.nhom.thuexe.repository;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public final class GiaoNhanRepository {
    public List<BienBanGiaoNhan> bienBan(Connection c, long don) throws SQLException {
        return danhSach(
                c,
                """
SELECT r.* FROM dbo.HANDOVER_RECORD r JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID
WHERE d.BookingID=? ORDER BY r.ActualTime,r.RecordID
""",
                r ->
                        new BienBanGiaoNhan(
                                r.getLong("RecordID"),
                                r.getLong("DetailID"),
                                r.getString("RecordType"),
                                r.getObject("LocationID", Long.class),
                                r.getString("AddressSnapshot"),
                                r.getString("RepresentativeName"),
                                r.getObject("ActualTime", LocalDateTime.class),
                                r.getObject("RecordedAt", LocalDateTime.class),
                                r.getLong("RecordedByEmployeeID"),
                                r.getBigDecimal("Odometer"),
                                r.getString("VehicleCondition"),
                                r.getBoolean("NeedsMaintenance"),
                                r.getString("Note"),
                                UUID.fromString(r.getString("OperationKey"))),
                don);
    }

    public List<PhuPhi> phuPhi(Connection c, long don) throws SQLException {
        return danhSach(
                c,
                """
                SELECT s.* FROM dbo.SURCHARGE s JOIN dbo.BOOKING_DETAIL d ON d.DetailID=s.DetailID
                WHERE d.BookingID=? ORDER BY s.SurchargeID
                """,
                r ->
                        new PhuPhi(
                                r.getLong("SurchargeID"),
                                r.getLong("DetailID"),
                                r.getLong("RecordedByEmployeeID"),
                                r.getString("SurchargeType"),
                                r.getBigDecimal("Amount"),
                                r.getString("Reason"),
                                r.getObject("RecordedAt", LocalDateTime.class),
                                r.getObject("CustomerAcceptedAt", LocalDateTime.class),
                                r.getString("CustomerAcceptanceNote"),
                                UUID.fromString(r.getString("OperationKey"))),
                don);
    }

    public List<ThanhToan> thanhToan(Connection c, long don) throws SQLException {
        return danhSach(
                c,
                "SELECT * FROM dbo.PAYMENT WHERE BookingID=? ORDER BY PaymentID",
                r ->
                        new ThanhToan(
                                r.getLong("PaymentID"),
                                r.getLong("BookingID"),
                                r.getLong("RecordedByEmployeeID"),
                                r.getObject("PaymentTime", LocalDateTime.class),
                                r.getString("Direction"),
                                r.getString("Purpose"),
                                r.getString("PaymentMethod"),
                                r.getBigDecimal("Amount"),
                                r.getBigDecimal("CashTendered"),
                                r.getBigDecimal("ChangeAmount"),
                                r.getString("ReferenceCode"),
                                r.getString("Note"),
                                r.getObject("AdjustmentOfPaymentID", Long.class),
                                UUID.fromString(r.getString("OperationKey"))),
                don);
    }
}
