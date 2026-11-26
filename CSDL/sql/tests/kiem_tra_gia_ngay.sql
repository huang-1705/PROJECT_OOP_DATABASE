USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT OFF;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @Ma BIGINT = 900000001;
    IF EXISTS (SELECT 1 FROM dbo.VEHICLE WHERE VehicleID = @Ma)
       OR EXISTS (SELECT 1 FROM dbo.PRICE_SCHEDULE WHERE ScheduleID = @Ma)
       OR EXISTS (SELECT 1 FROM dbo.PRICE_TIER WHERE TierID IN (@Ma, @Ma + 1))
        THROW 50010, N'Mã kiểm tra đã tồn tại.', 1;

    INSERT dbo.VEHICLE VALUES (@Ma, N'TEST-GIA-NGAY', N'Xe thử', N'Mẫu', 2026, N'Trắng', 'XANG', 'SAN_SANG', NULL);
    INSERT dbo.CAR VALUES (@Ma, 5);
    INSERT dbo.PRICE_SCHEDULE
        (ScheduleID, VehicleID, EffectiveFrom, ScheduleStatus, MaxLongRentalDiscountPercent, EarlyReturnRefundPercent)
    VALUES (@Ma, @Ma, '2026-11-15', 'DANG_SOAN', 20, 80);
    INSERT dbo.PRICE_TIER VALUES (@Ma, @Ma, 1, 2, 900000), (@Ma + 1, @Ma, 3, NULL, 800000);

    BEGIN TRY
        UPDATE dbo.PRICE_SCHEDULE SET MaxLongRentalDiscountPercent = 100 WHERE ScheduleID = @Ma;
        THROW 50011, N'Không chặn giảm dài ngày 100%.', 1;
    END TRY
    BEGIN CATCH
        IF ERROR_NUMBER() <> 547 THROW;
    END CATCH;

    BEGIN TRY
        UPDATE dbo.PRICE_SCHEDULE SET EarlyReturnRefundPercent = -1 WHERE ScheduleID = @Ma;
        THROW 50012, N'Không chặn tỷ lệ trả sớm âm.', 1;
    END TRY
    BEGIN CATCH
        IF ERROR_NUMBER() <> 547 THROW;
    END CATCH;

    UPDATE dbo.PRICE_SCHEDULE SET MaxLongRentalDiscountPercent = 0, EarlyReturnRefundPercent = 100 WHERE ScheduleID = @Ma;

    BEGIN TRY
        UPDATE dbo.PRICE_TIER SET MaxDays = 0 WHERE TierID = @Ma;
        THROW 50013, N'Không chặn khoảng ngày sai.', 1;
    END TRY
    BEGIN CATCH
        IF ERROR_NUMBER() <> 547 THROW;
    END CATCH;

    BEGIN TRY
        UPDATE dbo.PRICE_TIER SET DailyRate = 0 WHERE TierID = @Ma;
        THROW 50014, N'Không chặn đơn giá bằng 0.', 1;
    END TRY
    BEGIN CATCH
        IF ERROR_NUMBER() <> 547 THROW;
    END CATCH;

    BEGIN TRY
        DELETE dbo.PRICE_SCHEDULE WHERE ScheduleID = @Ma;
        THROW 50015, N'Không chặn xóa biểu giá đang có mức giá.', 1;
    END TRY
    BEGIN CATCH
        IF ERROR_NUMBER() <> 547 THROW;
    END CATCH;

    ROLLBACK TRANSACTION;
    PRINT N'Kiểm tra giá ngày thành công; dữ liệu thử đã rollback.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
