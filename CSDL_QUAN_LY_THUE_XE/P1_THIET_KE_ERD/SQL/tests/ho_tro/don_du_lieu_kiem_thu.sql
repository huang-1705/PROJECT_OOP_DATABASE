-- Chỉ phục vụ bộ kiểm thử cô lập; không dùng như bước cài đặt hoặc vận hành.
USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;

-- Truyền danh sách ID đã kiểm tra bằng SQLCMD; dùng 0 nếu không xóa loại đó.
IF EXISTS (
    SELECT 1 FROM (VALUES ('$(BookingIDs)'),('$(VehicleIDs)'),('$(CustomerIDs)'),
        ('$(DriverIDs)'),('$(LocationIDs)')) p(csv)
    CROSS APPLY STRING_SPLIT(p.csv,',') s
    WHERE TRY_CONVERT(BIGINT,s.value) IS NULL OR TRY_CONVERT(BIGINT,s.value)<0
)
    THROW 51000, N'Danh sách ID chỉ được chứa số không âm, ngăn cách bằng dấu phẩy.', 1;

DECLARE @Don TABLE(ID BIGINT PRIMARY KEY);
DECLARE @Xe TABLE(ID BIGINT PRIMARY KEY);
DECLARE @Khach TABLE(ID BIGINT PRIMARY KEY);
DECLARE @TaiXe TABLE(ID BIGINT PRIMARY KEY);
DECLARE @DiaDiem TABLE(ID BIGINT PRIMARY KEY);
INSERT @Don SELECT DISTINCT CONVERT(BIGINT,value) FROM STRING_SPLIT('$(BookingIDs)',',') WHERE CONVERT(BIGINT,value)>0;
INSERT @Xe SELECT DISTINCT CONVERT(BIGINT,value) FROM STRING_SPLIT('$(VehicleIDs)',',') WHERE CONVERT(BIGINT,value)>0;
INSERT @Khach SELECT DISTINCT CONVERT(BIGINT,value) FROM STRING_SPLIT('$(CustomerIDs)',',') WHERE CONVERT(BIGINT,value)>0;
INSERT @TaiXe SELECT DISTINCT CONVERT(BIGINT,value) FROM STRING_SPLIT('$(DriverIDs)',',') WHERE CONVERT(BIGINT,value)>0;
INSERT @DiaDiem SELECT DISTINCT CONVERT(BIGINT,value) FROM STRING_SPLIT('$(LocationIDs)',',') WHERE CONVERT(BIGINT,value)>0;

BEGIN TRANSACTION;
DECLARE @lock INT;
EXEC @lock=sys.sp_getapplock @Resource='thuexe-write',@LockMode='Exclusive',
    @LockOwner='Transaction',@LockTimeout=10000;
IF @lock<0
    THROW 51000, N'Ứng dụng đang cập nhật dữ liệu. Thử lại sau.', 1;

IF EXISTS (SELECT 1 FROM dbo.BOOKING WHERE BookingID IN (SELECT ID FROM @Don)
    AND (BookingStatus NOT IN ('CHO_DUYET','DA_HUY','TU_CHOI') OR ConfirmedAt IS NOT NULL))
    THROW 51000, N'Không xóa đơn đã xác nhận hoặc đã sử dụng xe.', 1;
IF EXISTS (SELECT 1 FROM dbo.PAYMENT WHERE BookingID IN (SELECT ID FROM @Don))
    OR EXISTS (SELECT 1 FROM dbo.HANDOVER_RECORD r JOIN dbo.BOOKING_DETAIL d ON d.DetailID=r.DetailID
        WHERE d.BookingID IN (SELECT ID FROM @Don))
    OR EXISTS (SELECT 1 FROM dbo.SURCHARGE s JOIN dbo.BOOKING_DETAIL d ON d.DetailID=s.DetailID
        WHERE d.BookingID IN (SELECT ID FROM @Don))
    THROW 51000, N'Không xóa đơn có biên bản, phụ phí hoặc giao dịch tiền.', 1;
IF EXISTS (SELECT 1 FROM dbo.ACCOUNT WHERE CustomerID IN (SELECT ID FROM @Khach)
    OR EmployeeID IN (SELECT ID FROM @TaiXe))
    OR EXISTS (SELECT 1 FROM dbo.OFFICE_EMPLOYEE WHERE EmployeeID IN (SELECT ID FROM @TaiXe))
    THROW 51000, N'Không xóa hồ sơ có tài khoản hoặc nhân viên văn phòng.', 1;
IF EXISTS (SELECT 1 FROM dbo.BOOKING_DETAIL WHERE BookingID NOT IN (SELECT ID FROM @Don)
    AND (VehicleID IN (SELECT ID FROM @Xe) OR DriverID IN (SELECT ID FROM @TaiXe)))
    OR EXISTS (SELECT 1 FROM dbo.BOOKING WHERE BookingID NOT IN (SELECT ID FROM @Don)
        AND (CustomerID IN (SELECT ID FROM @Khach) OR PickupLocationID IN (SELECT ID FROM @DiaDiem)
            OR ReturnLocationID IN (SELECT ID FROM @DiaDiem)))
    OR EXISTS (SELECT 1 FROM dbo.HANDOVER_RECORD WHERE LocationID IN (SELECT ID FROM @DiaDiem))
    THROW 51000, N'Dữ liệu còn được đơn khác hoặc biên bản tham chiếu. Không xóa.', 1;

DELETE FROM dbo.SELF_DRIVE_RECIPIENT WHERE DetailID IN
    (SELECT DetailID FROM dbo.BOOKING_DETAIL WHERE BookingID IN (SELECT ID FROM @Don));
DELETE FROM dbo.BOOKING_DETAIL WHERE BookingID IN (SELECT ID FROM @Don);
DELETE FROM dbo.BOOKING WHERE BookingID IN (SELECT ID FROM @Don);

DELETE FROM dbo.PRICE_TIER WHERE ScheduleID IN
    (SELECT ScheduleID FROM dbo.PRICE_SCHEDULE WHERE VehicleID IN (SELECT ID FROM @Xe));
DELETE FROM dbo.PRICE_SCHEDULE WHERE VehicleID IN (SELECT ID FROM @Xe);
DELETE FROM dbo.CAR WHERE VehicleID IN (SELECT ID FROM @Xe);
DELETE FROM dbo.MOTORBIKE WHERE VehicleID IN (SELECT ID FROM @Xe);
DELETE FROM dbo.VEHICLE WHERE VehicleID IN (SELECT ID FROM @Xe);
DELETE FROM dbo.DRIVER WHERE EmployeeID IN (SELECT ID FROM @TaiXe);
DELETE FROM dbo.EMPLOYEE WHERE EmployeeID IN (SELECT ID FROM @TaiXe);
DELETE FROM dbo.CUSTOMER WHERE CustomerID IN (SELECT ID FROM @Khach);
DELETE FROM dbo.LOCATION WHERE LocationID IN (SELECT ID FROM @DiaDiem);
COMMIT;
GO
