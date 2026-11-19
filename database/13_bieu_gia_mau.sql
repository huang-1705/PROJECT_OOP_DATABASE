USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF EXISTS(SELECT 1 FROM dbo.PRICE_SCHEDULE) THROW 51020,'Price schedules already exist. Do not rerun this seed.',1;
IF (SELECT COUNT(*) FROM dbo.VEHICLE WHERE LicensePlate IN ('DEMO-CAR01','DEMO-MOTO01','DEMO-EV01'))<>3
    THROW 51021,'Run the vehicle sample seed first. No real vehicle prices are changed.',1;
DECLARE @now DATETIME2=SYSDATETIME();
INSERT dbo.PRICE_SCHEDULE(ScheduleID,VehicleID,EffectiveFrom,EffectiveTo,ScheduleStatus,MaxLongRentalDiscountPercent,EarlyReturnRefundPercent,DriverSurchargePercent)
SELECT NEXT VALUE FOR dbo.ScheduleIDSequence,VehicleID,@now,NULL,'DA_CONG_BO',20,80,20
FROM dbo.VEHICLE WHERE LicensePlate IN ('DEMO-CAR01','DEMO-MOTO01','DEMO-EV01');
INSERT dbo.PRICE_TIER(TierID,ScheduleID,MinDays,MaxDays,DailyRate)
SELECT NEXT VALUE FOR dbo.TierIDSequence,s.ScheduleID,1,3,
    CASE v.LicensePlate WHEN 'DEMO-CAR01' THEN 500000 WHEN 'DEMO-MOTO01' THEN 100000 ELSE 150000 END
FROM dbo.PRICE_SCHEDULE s JOIN dbo.VEHICLE v ON s.VehicleID=v.VehicleID;
INSERT dbo.PRICE_TIER(TierID,ScheduleID,MinDays,MaxDays,DailyRate)
SELECT NEXT VALUE FOR dbo.TierIDSequence,s.ScheduleID,4,NULL,
    CASE v.LicensePlate WHEN 'DEMO-CAR01' THEN 450000 WHEN 'DEMO-MOTO01' THEN 90000 ELSE 135000 END
FROM dbo.PRICE_SCHEDULE s JOIN dbo.VEHICLE v ON s.VehicleID=v.VehicleID;
COMMIT;
