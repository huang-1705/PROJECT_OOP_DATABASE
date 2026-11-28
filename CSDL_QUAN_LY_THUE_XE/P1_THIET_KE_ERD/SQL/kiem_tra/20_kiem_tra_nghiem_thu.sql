USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
BEGIN TRANSACTION;
DECLARE @lock INT;
EXEC @lock = sys.sp_getapplock @Resource='thuexe-write', @LockMode='Shared',
    @LockOwner='Transaction', @LockTimeout=10000;
IF @lock < 0 THROW 51000, 'Database is being updated. Retry the audit later.', 1;

-- Các kết quả dưới đây phải rỗng. Chỉ đọc dữ liệu, không sửa trạng thái hoặc tiền.
SELECT 'CONSTRAINT_DISABLED' AS Loi, OBJECT_NAME(parent_object_id) AS Bang, name AS ChiTiet
FROM sys.check_constraints WHERE is_disabled=1 OR is_not_trusted=1
UNION ALL
SELECT 'CONSTRAINT_DISABLED', OBJECT_NAME(parent_object_id), name
FROM sys.foreign_keys WHERE is_disabled=1 OR is_not_trusted=1
UNION ALL
SELECT 'TRIGGER_DISABLED', OBJECT_NAME(parent_id), name FROM sys.triggers WHERE is_disabled=1;

SELECT 'VEHICLE_SUBTYPE' AS Loi, v.VehicleID AS Ma
FROM dbo.VEHICLE v
LEFT JOIN dbo.CAR c ON c.VehicleID=v.VehicleID
LEFT JOIN dbo.MOTORBIKE m ON m.VehicleID=v.VehicleID
WHERE (c.VehicleID IS NULL AND m.VehicleID IS NULL) OR (c.VehicleID IS NOT NULL AND m.VehicleID IS NOT NULL)
UNION ALL
SELECT 'EMPLOYEE_SUBTYPE', e.EmployeeID
FROM dbo.EMPLOYEE e
LEFT JOIN dbo.DRIVER d ON d.EmployeeID=e.EmployeeID
LEFT JOIN dbo.OFFICE_EMPLOYEE o ON o.EmployeeID=e.EmployeeID
WHERE (d.EmployeeID IS NULL AND o.EmployeeID IS NULL) OR (d.EmployeeID IS NOT NULL AND o.EmployeeID IS NOT NULL)
UNION ALL
SELECT 'ACCOUNT_OWNER', AccountID FROM dbo.ACCOUNT
WHERE (CustomerID IS NULL AND EmployeeID IS NULL) OR (CustomerID IS NOT NULL AND EmployeeID IS NOT NULL);

SELECT 'BOOKING_EMPTY' AS Loi,b.BookingID AS Ma
FROM dbo.BOOKING b WHERE NOT EXISTS (SELECT 1 FROM dbo.BOOKING_DETAIL d WHERE d.BookingID=b.BookingID)
UNION ALL
SELECT 'CONFIRMED_WITHOUT_TERMS',b.BookingID FROM dbo.BOOKING b
WHERE b.ConfirmedAt IS NOT NULL AND (b.TermsSetAt IS NULL OR b.TermsAcceptedAt IS NULL
    OR b.ConfirmedByEmployeeID IS NULL OR b.TermsAcceptedAt<b.TermsSetAt OR b.ConfirmedAt<b.TermsAcceptedAt)
UNION ALL
SELECT 'DEPOSIT_ABOVE_ORIGINAL_RENT',b.BookingID FROM dbo.BOOKING b
CROSS APPLY (SELECT SUM(d.VehicleAmountSnapshot+d.DriverAmountSnapshot) AS OriginalRent
    FROM dbo.BOOKING_DETAIL d WHERE d.BookingID=b.BookingID) x
WHERE b.RequiredDeposit>x.OriginalRent
UNION ALL
SELECT 'PICKUP_NOT_VERIFIED',b.BookingID FROM dbo.BOOKING b
WHERE b.ConfirmedAt IS NOT NULL AND b.PickupMethod='GIAO_TAN_NOI'
    AND (b.PickupVerifiedAt IS NULL OR b.PickupVerifiedByEmployeeID IS NULL);

SELECT 'PAYMENT_WITHOUT_ACCEPTED_TERMS' AS Loi,p.PaymentID AS Ma
FROM dbo.PAYMENT p JOIN dbo.BOOKING b ON b.BookingID=p.BookingID
WHERE p.Direction='THU' AND p.Purpose='COC'
    AND (b.TermsAcceptedAt IS NULL OR p.PaymentTime<b.TermsAcceptedAt)
UNION ALL
SELECT 'PENDING_PAYMENT_NOT_DEPOSIT',p.PaymentID
FROM dbo.PAYMENT p JOIN dbo.BOOKING b ON b.BookingID=p.BookingID
WHERE b.BookingStatus='CHO_DUYET' AND (p.Direction<>'THU' OR p.Purpose<>'COC')
UNION ALL
SELECT 'CLOSED_REQUEST_ACTIVE_DETAIL',d.DetailID
FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE b.BookingStatus IN ('TU_CHOI','DA_HUY') AND b.ConfirmedAt IS NULL
    AND d.DetailStatus<>'HUY_CHUA_GIAO';

SELECT 'TIER_WRONG_VEHICLE' AS Loi,d.DetailID AS Ma
FROM dbo.BOOKING_DETAIL d JOIN dbo.PRICE_TIER t ON t.TierID=d.TierID
JOIN dbo.PRICE_SCHEDULE s ON s.ScheduleID=t.ScheduleID WHERE s.VehicleID<>d.VehicleID
UNION ALL
SELECT 'DRIVER_ASSIGNMENT',d.DetailID FROM dbo.BOOKING_DETAIL d
JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE (b.RentalMode='SELF_DRIVE' AND (d.DriverID IS NOT NULL OR d.DriverAmountSnapshot<>0))
    OR (b.RentalMode='WITH_DRIVER' AND b.ConfirmedAt IS NOT NULL
        AND d.DetailStatus<>'HUY_CHUA_GIAO' AND (d.DriverID IS NULL OR d.DriverQualificationVerifiedAt IS NULL))
UNION ALL
SELECT 'HANDOVER_STATE',d.DetailID FROM dbo.BOOKING_DETAIL d
LEFT JOIN dbo.HANDOVER_RECORD g ON g.DetailID=d.DetailID AND g.RecordType='GIAO'
LEFT JOIN dbo.HANDOVER_RECORD n ON n.DetailID=d.DetailID AND n.RecordType='NHAN'
WHERE (d.DetailStatus='CHUA_GIAO' AND (g.RecordID IS NOT NULL OR n.RecordID IS NOT NULL))
    OR (d.DetailStatus='HUY_CHUA_GIAO' AND (g.RecordID IS NOT NULL OR n.RecordID IS NOT NULL))
    OR (d.DetailStatus='DANG_THUE' AND (g.RecordID IS NULL OR n.RecordID IS NOT NULL))
    OR (d.DetailStatus='DA_TRA' AND (g.RecordID IS NULL OR n.RecordID IS NULL))
    OR n.ActualTime<g.ActualTime OR n.Odometer<g.Odometer;

WITH Lich AS (
    SELECT d.DetailID,d.VehicleID,d.DriverID,b.PlannedStart,b.PlannedEnd,
        COALESCE(d.SelfDriveStartedAt,b.PlannedEnd) AS DriverEnd
    FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
    WHERE d.DetailStatus<>'HUY_CHUA_GIAO'
        AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
)
SELECT 'VEHICLE_OVERLAP' AS Loi,a.DetailID AS ChiTiet1,b.DetailID AS ChiTiet2
FROM Lich a JOIN Lich b ON a.DetailID<b.DetailID AND a.VehicleID=b.VehicleID
WHERE a.PlannedStart<b.PlannedEnd AND b.PlannedStart<a.PlannedEnd
UNION ALL
SELECT 'DRIVER_OVERLAP',a.DetailID,b.DetailID
FROM Lich a JOIN Lich b ON a.DetailID<b.DetailID AND a.DriverID=b.DriverID
WHERE a.PlannedStart<b.DriverEnd AND b.PlannedStart<a.DriverEnd;

WITH Xe AS (
    SELECT BookingID,
        SUM(CASE WHEN DetailStatus='HUY_CHUA_GIAO' THEN 0
            ELSE VehicleAmountSnapshot+DriverAmountSnapshot
                -COALESCE(EarlyReturnReductionAmount,0)-COALESCE(DriverModeReductionAmount,0) END) AS Tien,
        SUM(CASE WHEN DetailStatus NOT IN ('DA_TRA','HUY_CHUA_GIAO') THEN 1 ELSE 0 END) AS ChuaXuLy,
        SUM(CASE WHEN UnusedWholeDays IS NULL OR EarlyReturnReductionAmount IS NULL
            OR DriverModeReductionAmount IS NULL THEN 1 ELSE 0 END) AS ChuaLuuGiam
    FROM dbo.BOOKING_DETAIL GROUP BY BookingID
), Phi AS (
    SELECT d.BookingID,SUM(p.Amount) AS Tien FROM dbo.SURCHARGE p
    JOIN dbo.BOOKING_DETAIL d ON d.DetailID=p.DetailID GROUP BY d.BookingID
), Thu AS (
    SELECT BookingID,SUM(CASE WHEN Direction='THU' THEN Amount ELSE -Amount END) AS Tien
    FROM dbo.PAYMENT GROUP BY BookingID
)
SELECT 'SETTLEMENT_INVALID' AS Loi,b.BookingID,x.Tien+COALESCE(p.Tien,0) AS PhaiTra,
    COALESCE(t.Tien,0) AS DaThuRong
FROM dbo.BOOKING b JOIN Xe x ON x.BookingID=b.BookingID
LEFT JOIN Phi p ON p.BookingID=b.BookingID LEFT JOIN Thu t ON t.BookingID=b.BookingID
WHERE COALESCE(t.Tien,0)<0
    OR (b.SettledAt IS NOT NULL AND (x.ChuaXuLy>0 OR x.ChuaLuuGiam>0))
    OR (b.BookingStatus='HOAN_TAT' AND (b.SettledAt IS NULL
        OR x.Tien+COALESCE(p.Tien,0)<>COALESCE(t.Tien,0)));
COMMIT;
