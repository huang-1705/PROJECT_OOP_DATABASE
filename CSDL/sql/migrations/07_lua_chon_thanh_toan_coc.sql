USE QUAN_LY_THUE_XE;
GO

SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF COL_LENGTH('dbo.BOOKING', 'DepositPaymentMethod') IS NULL
BEGIN
    ALTER TABLE dbo.BOOKING
        ADD DepositPaymentMethod VARCHAR(20) NULL;
END;

IF NOT EXISTS (
    SELECT 1
    FROM sys.check_constraints
    WHERE name = 'CK_BOOKING_DepositPaymentMethod'
      AND parent_object_id = OBJECT_ID('dbo.BOOKING')
)
BEGIN
    EXEC sys.sp_executesql N'
        ALTER TABLE dbo.BOOKING
            ADD CONSTRAINT CK_BOOKING_DepositPaymentMethod
            CHECK (
                DepositPaymentMethod IS NULL
                OR DepositPaymentMethod IN (''CUA_HANG'', ''BANK_TRANSFER'')
            );';
END;

COMMIT TRANSACTION;
GO
