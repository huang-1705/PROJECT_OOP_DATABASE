USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;

SELECT 'VEHICLE' Bang,COUNT(*) SoDong FROM dbo.VEHICLE
UNION ALL SELECT 'PRICE_SCHEDULE',COUNT(*) FROM dbo.PRICE_SCHEDULE
UNION ALL SELECT 'CUSTOMER',COUNT(*) FROM dbo.CUSTOMER
UNION ALL SELECT 'EMPLOYEE',COUNT(*) FROM dbo.EMPLOYEE
UNION ALL SELECT 'ACCOUNT',COUNT(*) FROM dbo.ACCOUNT
UNION ALL SELECT 'BOOKING',COUNT(*) FROM dbo.BOOKING;

SELECT a.AccountID,a.Username,a.CustomerID,a.EmployeeID,a.AccountStatus FROM dbo.ACCOUNT a;
SELECT BookingID,PickupMethod,PickupAddressSnapshot,PickupContactName,PickupContactPhone,PickupVerifiedAt,PickupVerifiedByEmployeeID
FROM dbo.BOOKING;
SELECT CustomerID,FullName,Phone,CustomerStatus FROM dbo.CUSTOMER;
SELECT e.EmployeeID,e.FullName,e.EmployeeStatus,d.LicenseNumber,d.LicenseExpiryDate
FROM dbo.EMPLOYEE e JOIN dbo.DRIVER d ON e.EmployeeID=d.EmployeeID;

SELECT v.VehicleID,'Sai loai con' Loi FROM dbo.VEHICLE v
LEFT JOIN dbo.CAR c ON c.VehicleID=v.VehicleID LEFT JOIN dbo.MOTORBIKE m ON m.VehicleID=v.VehicleID
WHERE (CASE WHEN c.VehicleID IS NULL THEN 0 ELSE 1 END + CASE WHEN m.VehicleID IS NULL THEN 0 ELSE 1 END)<>1;
SELECT e.EmployeeID,'Sai loai con' Loi FROM dbo.EMPLOYEE e
LEFT JOIN dbo.DRIVER d ON d.EmployeeID=e.EmployeeID LEFT JOIN dbo.OFFICE_EMPLOYEE o ON o.EmployeeID=e.EmployeeID
WHERE (CASE WHEN d.EmployeeID IS NULL THEN 0 ELSE 1 END + CASE WHEN o.EmployeeID IS NULL THEN 0 ELSE 1 END)<>1;

SELECT b.BookingID,b.CustomerID,b.BookingStatus,b.PlannedStart,b.PlannedEnd,b.RequiredDeposit,b.TermsAcceptedAt,
    SUM(d.VehicleAmountSnapshot+d.DriverAmountSnapshot) TienThue
FROM dbo.BOOKING b LEFT JOIN dbo.BOOKING_DETAIL d ON d.BookingID=b.BookingID
GROUP BY b.BookingID,b.CustomerID,b.BookingStatus,b.PlannedStart,b.PlannedEnd,b.RequiredDeposit,b.TermsAcceptedAt;

SELECT d.DetailID,'Muc gia khong thuoc xe' Loi FROM dbo.BOOKING_DETAIL d
JOIN dbo.PRICE_TIER t ON t.TierID=d.TierID JOIN dbo.PRICE_SCHEDULE s ON s.ScheduleID=t.ScheduleID
WHERE s.VehicleID<>d.VehicleID;
SELECT a.BookingID Don1,b.BookingID Don2,da.VehicleID FROM dbo.BOOKING a
JOIN dbo.BOOKING_DETAIL da ON da.BookingID=a.BookingID
JOIN dbo.BOOKING_DETAIL db ON da.VehicleID=db.VehicleID AND da.BookingID<db.BookingID
JOIN dbo.BOOKING b ON b.BookingID=db.BookingID
WHERE a.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
  AND da.DetailStatus<>'HUY_CHUA_GIAO' AND db.DetailStatus<>'HUY_CHUA_GIAO'
  AND a.PlannedStart<b.PlannedEnd AND a.PlannedEnd>b.PlannedStart;

SELECT OBJECT_NAME(parent_object_id) Bang,name Khoa,is_disabled,is_not_trusted FROM sys.foreign_keys;
DBCC CHECKCONSTRAINTS WITH ALL_CONSTRAINTS;
