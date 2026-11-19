USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
ALTER TABLE dbo.VEHICLE ADD Version ROWVERSION;
ALTER TABLE dbo.PRICE_SCHEDULE ADD Version ROWVERSION,
    DriverSurchargePercent DECIMAL(5,2) NOT NULL CONSTRAINT DF_PRICE_Driver DEFAULT 20,
    CONSTRAINT CK_PRICE_Driver CHECK (DriverSurchargePercent BETWEEN 0 AND 100);
DECLARE @next BIGINT=(SELECT COALESCE(MAX(VehicleID),0)+1 FROM dbo.VEHICLE);
DECLARE @sql NVARCHAR(MAX)=N'CREATE SEQUENCE dbo.VehicleIDSequence AS BIGINT START WITH '+CONVERT(VARCHAR(20),@next)+N' INCREMENT BY 1';
EXEC sys.sp_executesql @sql;
SET @next=(SELECT COALESCE(MAX(ScheduleID),0)+1 FROM dbo.PRICE_SCHEDULE);
SET @sql=N'CREATE SEQUENCE dbo.ScheduleIDSequence AS BIGINT START WITH '+CONVERT(VARCHAR(20),@next)+N' INCREMENT BY 1';
EXEC sys.sp_executesql @sql;
SET @next=(SELECT COALESCE(MAX(TierID),0)+1 FROM dbo.PRICE_TIER);
SET @sql=N'CREATE SEQUENCE dbo.TierIDSequence AS BIGINT START WITH '+CONVERT(VARCHAR(20),@next)+N' INCREMENT BY 1';
EXEC sys.sp_executesql @sql;
COMMIT;
GO
CREATE TRIGGER dbo.TR_CAR_Disjoint ON dbo.CAR AFTER INSERT, UPDATE AS
BEGIN
    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.MOTORBIKE m ON i.VehicleID=m.VehicleID)
        THROW 51001, 'Vehicle cannot have two subtypes.', 1;
END;
GO
CREATE TRIGGER dbo.TR_MOTORBIKE_Disjoint ON dbo.MOTORBIKE AFTER INSERT, UPDATE AS
BEGIN
    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.CAR c ON i.VehicleID=c.VehicleID)
        THROW 51001, 'Vehicle cannot have two subtypes.', 1;
    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.VEHICLE v ON i.VehicleID=v.VehicleID
        WHERE v.EnergyType='DIEN' AND i.EngineCapacity IS NOT NULL)
        THROW 51002, 'Electric motorcycle cannot have engine capacity.', 1;
END;
GO
CREATE TRIGGER dbo.TR_VEHICLE_Energy ON dbo.VEHICLE AFTER UPDATE AS
BEGIN
    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.MOTORBIKE m ON i.VehicleID=m.VehicleID
        WHERE i.EnergyType='DIEN' AND m.EngineCapacity IS NOT NULL)
        THROW 51002, 'Electric motorcycle cannot have engine capacity.', 1;
END;
GO
