
USE QUAN_LY_THUE_XE;
GO
-- Y-PR1: QUAN LY HO SO KHACH HANG VA NHAN VIEN
-- Bang 1: CUSTOMER
-- nếu sau này Java tự cấp mã, chúng ta phải thiết kế cơ chế không bị trùng khi nhiều người cùng thêm khách hàng.
-- Không nên đơn giản lấy mã lớn nhất rồi cộng 1 vì có thể xảy ra xung đột


CREATE TABLE dbo.CUSTOMER (
    CustomerID BIGINT NOT NULL,
    FullName NVARCHAR(100) NOT NULL,
    DateOfBirth DATE NULL,
    Phone NVARCHAR(20) NOT NULL,
    Email NVARCHAR(254) NULL,
    Address NVARCHAR(255) NULL,
    CCCD VARCHAR(20) NULL,
    CreatedAt DATETIME2 NOT NULL,
    CustomerStatus VARCHAR(20) NOT NULL,

    -- Khoa chinh
    CONSTRAINT PK_CUSTOMER
        PRIMARY KEY (CustomerID),

    -- Ma khach hang phai duong
    CONSTRAINT CK_CUSTOMER_ID
        CHECK (CustomerID > 0),

    -- Ho ten khong duoc rong
    CONSTRAINT CK_CUSTOMER_FullName
        CHECK (LEN(LTRIM(RTRIM(FullName))) > 0),

    -- So dien thoai khong duoc rong
    CONSTRAINT CK_CUSTOMER_Phone
        CHECK (LEN(LTRIM(RTRIM(Phone))) > 0),

    -- CCCD co the NULL, nhung khong duoc rong
    CONSTRAINT CK_CUSTOMER_CCCD
        CHECK (
            CCCD IS NULL
            OR LEN(LTRIM(RTRIM(CCCD))) > 0
        ),

    -- Trang thai ho so khong duoc rong
    CONSTRAINT CK_CUSTOMER_Status
        CHECK (
            LEN(LTRIM(RTRIM(CustomerStatus))) > 0
        )
);
GO

-- CCCD da cung cap phai duy nhat
-- Nhieu khach hang duoc phep chua co CCCD

CREATE UNIQUE INDEX UX_CUSTOMER_CCCD
ON dbo.CUSTOMER(CCCD)
WHERE CCCD IS NOT NULL;
GO



-- BANG 2: EMPLOYEE
-- Thong tin chung cua nhan vien


CREATE TABLE dbo.EMPLOYEE (
    EmployeeID BIGINT NOT NULL,
    FullName NVARCHAR(100) NOT NULL,
    DateOfBirth DATE NULL,
    Phone NVARCHAR(20) NOT NULL,
    Email NVARCHAR(254) NULL,
    Address NVARCHAR(255) NULL,
    HireDate DATE NOT NULL,
    EmployeeStatus VARCHAR(20) NOT NULL,

    -- Khoa chinh
    CONSTRAINT PK_EMPLOYEE
        PRIMARY KEY (EmployeeID),

    -- Ma nhan vien phai duong
    CONSTRAINT CK_EMPLOYEE_ID
        CHECK (EmployeeID > 0),

    -- Ho ten khong duoc rong
    CONSTRAINT CK_EMPLOYEE_FullName
        CHECK (
            LEN(LTRIM(RTRIM(FullName))) > 0
        ),

    -- So dien thoai khong duoc rong
    CONSTRAINT CK_EMPLOYEE_Phone
        CHECK (
            LEN(LTRIM(RTRIM(Phone))) > 0
        ),

    -- Trang thai khong duoc rong : dang_lam hoac nghi_viec
    CONSTRAINT CK_EMPLOYEE_Status
        CHECK (
            LEN(LTRIM(RTRIM(EmployeeStatus))) > 0
        )
);
GO


-- BANG 3: DRIVER
-- Thong tin rieng cua tai xe
-- Ke thua tu EMPLOYEE


CREATE TABLE dbo.DRIVER (
    EmployeeID BIGINT NOT NULL,
    LicenseNumber NVARCHAR(30) NOT NULL,
    LicenseClass NVARCHAR(20) NOT NULL,
    LicenseExpiryDate DATE NOT NULL,
    ExperienceYears INT NULL,
    CurrentHourlyFee DECIMAL(18,2) NOT NULL,

    -- Khoa chinh, dung chung ma voi EMPLOYEE
    CONSTRAINT PK_DRIVER
        PRIMARY KEY (EmployeeID),

    -- Khoa ngoai tham chieu EMPLOYEE
    CONSTRAINT FK_DRIVER_EMPLOYEE
        FOREIGN KEY (EmployeeID)
        REFERENCES dbo.EMPLOYEE(EmployeeID),

    -- So giay phep khong duoc rong
    CONSTRAINT CK_DRIVER_LicenseNumber
        CHECK (
            LEN(LTRIM(RTRIM(LicenseNumber))) > 0
        ),

    -- Hang giay phep khong duoc rong
    CONSTRAINT CK_DRIVER_LicenseClass
        CHECK (
            LEN(LTRIM(RTRIM(LicenseClass))) > 0
        ),

    -- So nam kinh nghiem khong am neu co
    CONSTRAINT CK_DRIVER_Experience
        CHECK (
            ExperienceYears IS NULL
            OR ExperienceYears >= 0
        ),

    -- Phi dich vu tai xe theo gio phai duong
    CONSTRAINT CK_DRIVER_HourlyFee
        CHECK (CurrentHourlyFee > 0)
);
GO



-- BANG 4: OFFICE_EMPLOYEE
-- Thong tin rieng cua nhan vien van phong
-- Ke thua tu EMPLOYEE


CREATE TABLE dbo.OFFICE_EMPLOYEE (
    EmployeeID BIGINT NOT NULL,
    Position NVARCHAR(100) NULL,

    -- Khoa chinh, dung chung ma voi EMPLOYEE
    CONSTRAINT PK_OFFICE_EMPLOYEE
        PRIMARY KEY (EmployeeID),

    -- Khoa ngoai tham chieu EMPLOYEE
    CONSTRAINT FK_OFFICE_EMPLOYEE_EMPLOYEE
        FOREIGN KEY (EmployeeID)
        REFERENCES dbo.EMPLOYEE(EmployeeID),

    -- Chuc danh co the NULL,
    -- nhung neu nhap thi khong duoc rong
    CONSTRAINT CK_OFFICE_EMPLOYEE_Position
        CHECK (
            Position IS NULL
            OR LEN(LTRIM(RTRIM(Position))) > 0
        )
);
GO


