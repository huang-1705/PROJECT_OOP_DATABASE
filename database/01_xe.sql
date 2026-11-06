USE QUAN_LY_THUE_XE;
GO

CREATE TABLE dbo.VEHICLE (
    VehicleID BIGINT NOT NULL,
    LicensePlate NVARCHAR(20) NOT NULL,
    Brand NVARCHAR(100) NOT NULL,
    Model NVARCHAR(100) NOT NULL,
    ManufactureYear INT NOT NULL,
    Color NVARCHAR(50) NOT NULL,
    EnergyType VARCHAR(10) NOT NULL,
    VehicleStatus VARCHAR(20) NOT NULL,
    MotorPower FLOAT NULL,
    CONSTRAINT PK_VEHICLE PRIMARY KEY (VehicleID),
    CONSTRAINT UQ_VEHICLE_LicensePlate UNIQUE (LicensePlate),
    CONSTRAINT CK_VEHICLE_ID CHECK (VehicleID > 0),
    CONSTRAINT CK_VEHICLE_Year CHECK (ManufactureYear BETWEEN 1900 AND YEAR(GETDATE()) + 1),
    CONSTRAINT CK_VEHICLE_Energy CHECK (EnergyType IN ('XANG', 'DIEN')),
    CONSTRAINT CK_VEHICLE_Status CHECK (VehicleStatus IN ('SAN_SANG', 'BAO_TRI', 'NGUNG_PHUC_VU')),
    CONSTRAINT CK_VEHICLE_Power CHECK (MotorPower > 0),
    CONSTRAINT CK_VEHICLE_Text CHECK (
        LEN(LTRIM(RTRIM(LicensePlate))) > 0 AND LEN(LTRIM(RTRIM(Brand))) > 0
        AND LEN(LTRIM(RTRIM(Model))) > 0 AND LEN(LTRIM(RTRIM(Color))) > 0)
);

CREATE TABLE dbo.CAR (
    VehicleID BIGINT NOT NULL,
    SeatCapacity INT NOT NULL,
    CONSTRAINT PK_CAR PRIMARY KEY (VehicleID),
    CONSTRAINT FK_CAR_VEHICLE FOREIGN KEY (VehicleID) REFERENCES dbo.VEHICLE(VehicleID),
    CONSTRAINT CK_CAR_Seats CHECK (SeatCapacity > 0)
);

CREATE TABLE dbo.MOTORBIKE (
    VehicleID BIGINT NOT NULL,
    MotorbikeType NVARCHAR(50) NOT NULL,
    EngineCapacity FLOAT NULL,
    CONSTRAINT PK_MOTORBIKE PRIMARY KEY (VehicleID),
    CONSTRAINT FK_MOTORBIKE_VEHICLE FOREIGN KEY (VehicleID) REFERENCES dbo.VEHICLE(VehicleID),
    CONSTRAINT CK_MOTORBIKE_Type CHECK (LEN(LTRIM(RTRIM(MotorbikeType))) > 0),
    CONSTRAINT CK_MOTORBIKE_Engine CHECK (EngineCapacity > 0)
);

-- Bước này chưa thêm dữ liệu. Khi thêm xe phải ghi bảng cha và bảng con
-- trong cùng transaction. Ràng buộc đúng một loại con và xe điện không có
-- dung tích xi-lanh sẽ được bổ sung ở bước quản lý thao tác ghi xe.
