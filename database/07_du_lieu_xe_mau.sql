USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF EXISTS (SELECT 1 FROM dbo.VEHICLE WITH (TABLOCKX, HOLDLOCK))
BEGIN
    ROLLBACK TRANSACTION;
    THROW 50020, N'Chỉ chạy dữ liệu mẫu khi bảng xe rỗng.', 1;
END;

INSERT dbo.VEHICLE
    (VehicleID, LicensePlate, Brand, Model, ManufactureYear, Color, EnergyType, VehicleStatus, MotorPower)
VALUES
    (1, N'DEMO-CAR01', N'Toyota', N'Vios', 2022, N'Trắng', 'XANG', 'SAN_SANG', 79),
    (2, N'DEMO-MOTO01', N'Honda', N'Wave', 2021, N'Đỏ', 'XANG', 'BAO_TRI', NULL),
    (3, N'DEMO-EV01', N'VinFast', N'Evo', 2024, N'Xanh', 'DIEN', 'SAN_SANG', 3);

INSERT dbo.CAR (VehicleID, SeatCapacity) VALUES (1, 5);
INSERT dbo.MOTORBIKE (VehicleID, MotorbikeType, EngineCapacity)
VALUES (2, N'Xe số', 110), (3, N'Xe tay ga', NULL);

COMMIT TRANSACTION;
