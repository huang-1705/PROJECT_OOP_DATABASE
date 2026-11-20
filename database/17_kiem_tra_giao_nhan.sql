USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;

SELECT OBJECT_NAME(parent_object_id) AS Bang,name AS RangBuoc,is_disabled,is_not_trusted
FROM sys.check_constraints WHERE parent_object_id IN
    (OBJECT_ID('dbo.HANDOVER_RECORD'),OBJECT_ID('dbo.SURCHARGE'),OBJECT_ID('dbo.PAYMENT'),
    OBJECT_ID('dbo.BOOKING'),OBJECT_ID('dbo.BOOKING_DETAIL'))
UNION ALL
SELECT OBJECT_NAME(parent_object_id),name,is_disabled,is_not_trusted
FROM sys.foreign_keys WHERE parent_object_id IN
    (OBJECT_ID('dbo.HANDOVER_RECORD'),OBJECT_ID('dbo.SURCHARGE'),OBJECT_ID('dbo.PAYMENT'));

WITH TienXe AS (
    SELECT BookingID,
        SUM(CASE WHEN DetailStatus='HUY_CHUA_GIAO' THEN 0 ELSE VehicleAmountSnapshot+DriverAmountSnapshot END) AS KeHoach,
        SUM(COALESCE(EarlyReturnReductionAmount,0)) AS GiamTraSom,
        SUM(COALESCE(DriverModeReductionAmount,0)) AS GiamChuyen
    FROM dbo.BOOKING_DETAIL GROUP BY BookingID
), Phi AS (
    SELECT d.BookingID,SUM(s.Amount) AS PhuPhi FROM dbo.SURCHARGE s
    JOIN dbo.BOOKING_DETAIL d ON d.DetailID=s.DetailID GROUP BY d.BookingID
), Tien AS (
    SELECT BookingID,COUNT(*) AS SoGiaoDich,
        SUM(CASE WHEN Direction='THU' THEN Amount ELSE 0 END) AS Thu,
        SUM(CASE WHEN Direction='HOAN' THEN Amount ELSE 0 END) AS Hoan
    FROM dbo.PAYMENT GROUP BY BookingID
)
SELECT b.BookingID,b.BookingStatus,b.SettledAt,x.KeHoach,x.GiamTraSom,x.GiamChuyen,
    COALESCE(p.PhuPhi,0) AS PhuPhi,COALESCE(t.SoGiaoDich,0) AS SoGiaoDich,
    COALESCE(t.Thu,0) AS Thu,COALESCE(t.Hoan,0) AS Hoan,
    COALESCE(t.Thu,0)-COALESCE(t.Hoan,0) AS ThucThuRong,
    CASE WHEN b.SettledAt IS NOT NULL THEN x.KeHoach-x.GiamTraSom-x.GiamChuyen+COALESCE(p.PhuPhi,0) END AS PhaiTraDaChot,
    CASE WHEN b.SettledAt IS NOT NULL THEN x.KeHoach-x.GiamTraSom-x.GiamChuyen+COALESCE(p.PhuPhi,0)
        -COALESCE(t.Thu,0)+COALESCE(t.Hoan,0) END AS ConPhaiThuDaChot
FROM dbo.BOOKING b LEFT JOIN TienXe x ON x.BookingID=b.BookingID
LEFT JOIN Phi p ON p.BookingID=b.BookingID LEFT JOIN Tien t ON t.BookingID=b.BookingID
ORDER BY b.BookingID DESC;

SELECT n.DetailID,g.ActualTime AS Giao,n.ActualTime AS Nhan,g.Odometer AS KmGiao,n.Odometer AS KmNhan
FROM dbo.HANDOVER_RECORD n LEFT JOIN dbo.HANDOVER_RECORD g ON g.DetailID=n.DetailID AND g.RecordType='GIAO'
WHERE n.RecordType='NHAN' AND (g.RecordID IS NULL OR n.ActualTime<g.ActualTime OR n.Odometer<g.Odometer);

SELECT DetailID,RecordType,COUNT(*) AS SoLan FROM dbo.HANDOVER_RECORD
GROUP BY DetailID,RecordType HAVING COUNT(*)>1;

SELECT d.DetailID,v.LicensePlate,b.BookingID,b.PlannedEnd
FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
JOIN dbo.VEHICLE v ON v.VehicleID=d.VehicleID
WHERE d.DetailStatus='DANG_THUE' AND b.PlannedEnd<SYSDATETIME();

SELECT p.PaymentID,p.BookingID,p.AdjustmentOfPaymentID
FROM dbo.PAYMENT p LEFT JOIN dbo.PAYMENT g ON g.PaymentID=p.AdjustmentOfPaymentID
WHERE p.Purpose='DIEU_CHINH' AND (g.PaymentID IS NULL OR p.BookingID<>g.BookingID OR g.PaymentID>=p.PaymentID);
