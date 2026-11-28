USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    IF EXISTS (SELECT 1 FROM dbo.PRICE_SCHEDULE WITH (TABLOCKX, HOLDLOCK))
       OR EXISTS (SELECT 1 FROM dbo.PRICE_TIER WITH (TABLOCKX, HOLDLOCK))
        THROW 50001, N'Bảng giá đã có dữ liệu; cần chuyển đổi giá được duyệt, không đổi đơn vị tự động.', 1;

    IF COL_LENGTH('dbo.PRICE_TIER', 'MinHours') IS NULL
        THROW 50002, N'Migration chỉ chạy một lần trên schema giá theo giờ cũ.', 1;

    ALTER TABLE dbo.PRICE_TIER DROP CONSTRAINT
        UQ_PRICE_TIER_Start, CK_PRICE_TIER_Hours, CK_PRICE_TIER_Rate;

    EXEC sys.sp_rename N'dbo.PRICE_TIER.MinHours', N'MinDays', 'COLUMN';
    EXEC sys.sp_rename N'dbo.PRICE_TIER.MaxHours', N'MaxDays', 'COLUMN';
    EXEC sys.sp_rename N'dbo.PRICE_TIER.HourlyRate', N'DailyRate', 'COLUMN';
    EXEC(N'ALTER TABLE dbo.PRICE_TIER ADD
        CONSTRAINT UQ_PRICE_TIER_Start UNIQUE (ScheduleID, MinDays),
        CONSTRAINT CK_PRICE_TIER_Days CHECK (MinDays >= 1 AND (MaxDays IS NULL OR MaxDays >= MinDays)),
        CONSTRAINT CK_PRICE_TIER_Rate CHECK (DailyRate > 0)');

    ALTER TABLE dbo.PRICE_SCHEDULE ADD
        MaxLongRentalDiscountPercent DECIMAL(5,2) NOT NULL,
        EarlyReturnRefundPercent DECIMAL(5,2) NOT NULL,
        CONSTRAINT CK_PRICE_SCHEDULE_LongDiscount CHECK (MaxLongRentalDiscountPercent >= 0 AND MaxLongRentalDiscountPercent < 100),
        CONSTRAINT CK_PRICE_SCHEDULE_EarlyReturn CHECK (EarlyReturnRefundPercent BETWEEN 0 AND 100);

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
