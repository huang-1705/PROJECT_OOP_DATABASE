USE QUAN_LY_THUE_XE_VERIFY_HOANG;
GO
IF DB_NAME()<>'QUAN_LY_THUE_XE_VERIFY_HOANG'
    THROW 51000, N'Chỉ nạp hồ sơ kiểm thử vào database kiểm thử.', 1;
SET XACT_ABORT ON;
SET QUOTED_IDENTIFIER ON;
SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
BEGIN TRANSACTION;

IF EXISTS (SELECT 1 FROM dbo.CUSTOMER WHERE CCCD='000000000001' AND FullName<>N'Nguyễn Văn An (Kiểm thử)')
    THROW 51000, N'CCCD mẫu đã được hồ sơ khác sử dụng. Không ghi đè.', 1;
IF NOT EXISTS (SELECT 1 FROM dbo.CUSTOMER WHERE CCCD='000000000001')
    INSERT dbo.CUSTOMER(FullName,DateOfBirth,Phone,Email,Address,CCCD)
    VALUES(N'Nguyễn Văn An (Kiểm thử)','20000101',N'0900000000',N'khach.kiemthu@example.invalid',
        N'12 Đường số 2, TP. Hồ Chí Minh (địa chỉ mẫu)','000000000001');

IF NOT EXISTS (SELECT 1 FROM dbo.LOCATION WHERE LocationName=N'Cửa hàng kiểm thử')
    INSERT dbo.LOCATION(LocationName,DetailedAddress,ContactPhone,LocationStatus)
    VALUES(N'Cửa hàng kiểm thử',N'01 Đường số 1, TP. Hồ Chí Minh (địa chỉ mẫu)',N'0900000001','HOAT_DONG');

IF EXISTS (SELECT 1 FROM dbo.DRIVER d JOIN dbo.EMPLOYEE e ON d.EmployeeID=e.EmployeeID
    WHERE d.LicenseNumber=N'KT-GPLX-001' AND e.FullName<>N'Trần Minh Bình (Kiểm thử)')
    THROW 51000, N'Giấy phép mẫu đã được tài xế khác sử dụng. Không ghi đè.', 1;
IF NOT EXISTS (SELECT 1 FROM dbo.DRIVER WHERE LicenseNumber=N'KT-GPLX-001')
BEGIN
    INSERT dbo.EMPLOYEE(FullName,DateOfBirth,Phone,Email,Address,HireDate,EmployeeStatus)
    VALUES(N'Trần Minh Bình (Kiểm thử)','19950101',N'0900000002',N'taixe.kiemthu@example.invalid',
        N'15 Đường số 3, TP. Hồ Chí Minh (địa chỉ mẫu)',CONVERT(DATE,GETDATE()),'DANG_LAM');
    DECLARE @driver BIGINT=SCOPE_IDENTITY();
    INSERT dbo.DRIVER(EmployeeID,LicenseNumber,LicenseClass,LicenseExpiryDate,ExperienceYears)
    VALUES(@driver,N'KT-GPLX-001',N'B','20351231',5);
END;
COMMIT;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
GO

SELECT c.CustomerID,c.FullName,c.Phone,c.CCCD,c.CustomerStatus,
    (SELECT COUNT(*) FROM dbo.ACCOUNT a WHERE a.CustomerID=c.CustomerID) AS AccountCount
FROM dbo.CUSTOMER c WHERE c.CCCD='000000000001';
SELECT LocationID,LocationName,DetailedAddress,LocationStatus
FROM dbo.LOCATION WHERE LocationName=N'Cửa hàng kiểm thử';
SELECT e.EmployeeID,e.FullName,e.EmployeeStatus,d.LicenseNumber,d.LicenseClass,d.LicenseExpiryDate
FROM dbo.EMPLOYEE e JOIN dbo.DRIVER d ON e.EmployeeID=d.EmployeeID WHERE d.LicenseNumber=N'KT-GPLX-001';
