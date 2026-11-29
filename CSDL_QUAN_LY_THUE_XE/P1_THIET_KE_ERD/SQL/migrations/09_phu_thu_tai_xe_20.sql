USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF EXISTS (SELECT 1 FROM dbo.PRICE_SCHEDULE WHERE DriverSurchargePercent<>20)
    OR EXISTS (SELECT 1 FROM dbo.BOOKING_DETAIL WHERE DriverSurchargePercentSnapshot NOT IN (0,20))
    THROW 51000,N'Có tỷ lệ tài xế cũ khác chính sách 20%. Cần đối soát, không tự sửa giá lịch sử.',1;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_PRICE_DriverFixed20')
    ALTER TABLE dbo.PRICE_SCHEDULE WITH CHECK ADD CONSTRAINT CK_PRICE_DriverFixed20
        CHECK (DriverSurchargePercent=20);
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_DETAIL_DriverFixed20')
    ALTER TABLE dbo.BOOKING_DETAIL WITH CHECK ADD CONSTRAINT CK_DETAIL_DriverFixed20
        CHECK (DriverSurchargePercentSnapshot IN (0,20));
COMMIT;
