USE QUAN_LY_THUE_XE;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- Thông tin do nhóm tự đặt để vận hành đồ án, không phải hồ sơ cá nhân được xác minh.
IF EXISTS (SELECT 1 FROM dbo.VEHICLE) OR EXISTS (SELECT 1 FROM dbo.PRICE_SCHEDULE)
    THROW 51000, N'Chỉ khởi tạo xe và giá khi danh mục xe, biểu giá còn trống.', 1;
IF EXISTS (SELECT 1 FROM dbo.CUSTOMER WHERE CCCD IN
    ('079200345671','079098456712','079199234568','079201567843'))
    OR EXISTS (SELECT 1 FROM dbo.LOCATION WHERE LocationName=N'Thuê xe An Phát - Thủ Đức')
    OR EXISTS (SELECT 1 FROM dbo.DRIVER WHERE LicenseNumber IN ('790183645921','790206583714'))
    THROW 51000, N'Dữ liệu khởi tạo đã tồn tại. Không nạp lặp hoặc ghi đè hồ sơ.', 1;

DECLARE @Xe TABLE (
    ID BIGINT PRIMARY KEY, BienSo NVARCHAR(20), Hang NVARCHAR(100), DongXe NVARCHAR(100),
    Nam INT, Mau NVARCHAR(30), NangLuong VARCHAR(10), SoCho INT NULL,
    KieuXe NVARCHAR(30) NULL, DungTich DECIMAL(10,2) NULL, Gia DECIMAL(18,2), GiaDaiNgay DECIMAL(18,2)
);
INSERT @Xe VALUES
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'51K-824.36',N'Toyota',N'Vios',2022,N'Trắng','XANG',5,NULL,NULL,550000,500000),
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'51L-316.82',N'Mitsubishi',N'Xpander',2023,N'Bạc','XANG',7,NULL,NULL,750000,700000),
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'51H-682.45',N'Mazda',N'3',2021,N'Đỏ','XANG',5,NULL,NULL,650000,600000),
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'59X3-672.84',N'Honda',N'Wave Alpha',2023,N'Xanh','XANG',NULL,N'Xe số',109.1,120000,110000),
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'59S2-418.76',N'Yamaha',N'Janus',2022,N'Đen','XANG',NULL,N'Xe tay ga',125,160000,145000),
    (NEXT VALUE FOR dbo.VehicleIDSequence,N'59MĐ2-308.57',N'VinFast',N'Evo',2024,N'Xanh lá','DIEN',NULL,N'Xe tay ga',NULL,150000,135000);

INSERT dbo.VEHICLE(VehicleID,LicensePlate,Brand,Model,ManufactureYear,Color,EnergyType,VehicleStatus,MotorPower)
SELECT ID,BienSo,Hang,DongXe,Nam,Mau,NangLuong,'SAN_SANG',NULL FROM @Xe;
INSERT dbo.CAR(VehicleID,SeatCapacity) SELECT ID,SoCho FROM @Xe WHERE SoCho IS NOT NULL;
INSERT dbo.MOTORBIKE(VehicleID,MotorbikeType,EngineCapacity)
SELECT ID,KieuXe,DungTich FROM @Xe WHERE SoCho IS NULL;

DECLARE @Gia TABLE(ID BIGINT PRIMARY KEY, Xe BIGINT, Gia DECIMAL(18,2), GiaDaiNgay DECIMAL(18,2));
INSERT @Gia SELECT NEXT VALUE FOR dbo.ScheduleIDSequence,ID,Gia,GiaDaiNgay FROM @Xe;
INSERT dbo.PRICE_SCHEDULE(ScheduleID,VehicleID,EffectiveFrom,EffectiveTo,ScheduleStatus,
    MaxLongRentalDiscountPercent,EarlyReturnRefundPercent,DriverSurchargePercent)
SELECT ID,Xe,DATEADD(DAY,-1,CONVERT(DATETIME2,CONVERT(DATE,GETDATE()))),NULL,'DA_CONG_BO',20,80,20 FROM @Gia;
INSERT dbo.PRICE_TIER(TierID,ScheduleID,MinDays,MaxDays,DailyRate)
SELECT NEXT VALUE FOR dbo.TierIDSequence,ID,1,3,Gia FROM @Gia;
INSERT dbo.PRICE_TIER(TierID,ScheduleID,MinDays,MaxDays,DailyRate)
SELECT NEXT VALUE FOR dbo.TierIDSequence,ID,4,NULL,GiaDaiNgay FROM @Gia;

INSERT dbo.CUSTOMER(FullName,DateOfBirth,Phone,Email,Address,CCCD) VALUES
    (N'Nguyễn Minh Anh','20000518',N'0938126475',N'minhanh@example.com',N'38 Đường số 4, khu vực Linh Tây, TP. Hồ Chí Minh','079200345671'),
    (N'Trần Quốc Bảo','19980912',N'0904276381',N'quocbao@example.com',N'76 Hoàng Diệu 2, TP. Hồ Chí Minh','079098456712'),
    (N'Lê Thu Hà','19990324',N'0972638415',N'thuha@example.com',N'24 Đường số 8, khu vực Trường Thọ, TP. Hồ Chí Minh','079199234568'),
    (N'Đặng Gia Huy','20011107',N'0916342875',N'giahuy@example.com',N'92 Kha Vạn Cân, TP. Hồ Chí Minh','079201567843');
INSERT dbo.LOCATION(LocationName,DetailedAddress,ContactPhone,LocationStatus)
VALUES(N'Thuê xe An Phát - Thủ Đức',N'125 Võ Văn Ngân, khu vực Thủ Đức, TP. Hồ Chí Minh',N'02837268145','HOAT_DONG');

INSERT dbo.EMPLOYEE(FullName,DateOfBirth,Phone,Email,Address,HireDate,EmployeeStatus)
VALUES(N'Nguyễn Thành Đạt','19900316',N'0908372641',N'thanhdat@example.com',N'42 Đường số 6, khu vực Linh Trung, TP. Hồ Chí Minh','20210301','DANG_LAM');
DECLARE @TaiXe1 BIGINT=SCOPE_IDENTITY();
INSERT dbo.DRIVER(EmployeeID,LicenseNumber,LicenseClass,LicenseExpiryDate,ExperienceYears)
VALUES(@TaiXe1,N'790183645921',N'B','20320316',10);
INSERT dbo.EMPLOYEE(FullName,DateOfBirth,Phone,Email,Address,HireDate,EmployeeStatus)
VALUES(N'Trần Hoàng Nam','19940725',N'0934658217',N'hoangnam@example.com',N'61 Tô Ngọc Vân, TP. Hồ Chí Minh','20220912','DANG_LAM');
DECLARE @TaiXe2 BIGINT=SCOPE_IDENTITY();
INSERT dbo.DRIVER(EmployeeID,LicenseNumber,LicenseClass,LicenseExpiryDate,ExperienceYears)
VALUES(@TaiXe2,N'790206583714',N'B','20340725',7);
COMMIT;
GO

SELECT v.VehicleID,v.LicensePlate,v.Brand,v.Model,s.ScheduleID,t.MinDays,t.MaxDays,t.DailyRate
FROM dbo.VEHICLE v JOIN dbo.PRICE_SCHEDULE s ON s.VehicleID=v.VehicleID
JOIN dbo.PRICE_TIER t ON t.ScheduleID=s.ScheduleID ORDER BY v.VehicleID,t.MinDays;
