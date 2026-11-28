USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
SET QUOTED_IDENTIFIER ON;
BEGIN TRANSACTION;

IF COL_LENGTH('dbo.BOOKING', 'SettledAt') IS NULL
    THROW 51010, 'Apply 16_giao_nhan_quyet_toan.sql before this migration.', 1;

IF EXISTS (SELECT 1 FROM sys.check_constraints
    WHERE parent_object_id=OBJECT_ID('dbo.BOOKING') AND name='CK_BOOKING_Settlement')
    ALTER TABLE dbo.BOOKING DROP CONSTRAINT CK_BOOKING_Settlement;

ALTER TABLE dbo.BOOKING WITH CHECK ADD CONSTRAINT CK_BOOKING_Settlement CHECK
    ((SettledAt IS NULL AND SettledByEmployeeID IS NULL) OR
    (SettledAt IS NOT NULL AND SettledByEmployeeID IS NOT NULL
        AND BookingStatus IN ('DA_TRA_XE','HOAN_TAT','DA_HUY','TU_CHOI')));

COMMIT;
GO
