USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
CREATE TABLE dbo.LOCATION (
    LocationID BIGINT IDENTITY PRIMARY KEY,
    LocationName NVARCHAR(100) NOT NULL,
    DetailedAddress NVARCHAR(255) NOT NULL,
    ContactPhone NVARCHAR(20) NULL,
    LocationStatus VARCHAR(20) NOT NULL,
    CONSTRAINT CK_LOCATION_Text CHECK (LEN(TRIM(LocationName)) > 0 AND LEN(TRIM(DetailedAddress)) > 0),
    CONSTRAINT CK_LOCATION_Status CHECK (LocationStatus IN ('HOAT_DONG','NGUNG_PHUC_VU'))
);
CREATE TABLE dbo.BOOKING (
    BookingID BIGINT IDENTITY PRIMARY KEY,
    CustomerID BIGINT NOT NULL REFERENCES dbo.CUSTOMER(CustomerID),
    CreatedByEmployeeID BIGINT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    ConfirmedByEmployeeID BIGINT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    PickupLocationID BIGINT NOT NULL REFERENCES dbo.LOCATION(LocationID),
    ReturnLocationID BIGINT NOT NULL REFERENCES dbo.LOCATION(LocationID),
    CreatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    SubmittedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    PlannedStart DATETIME2 NOT NULL,
    PlannedEnd DATETIME2 NOT NULL,
    RentalMode VARCHAR(20) NOT NULL,
    BookingStatus VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET',
    ConfirmedAt DATETIME2 NULL,
    RequiredDeposit DECIMAL(18,2) NOT NULL DEFAULT 0,
    TermsSetAt DATETIME2 NULL,
    TermsAcceptedAt DATETIME2 NULL,
    TermsAcceptedByAccountID BIGINT NULL REFERENCES dbo.ACCOUNT(AccountID),
    TermsAcceptanceNote NVARCHAR(500) NULL,
    DepositPaymentMethod VARCHAR(20) NULL,
    Note NVARCHAR(1000) NULL,
    RejectCancelReason NVARCHAR(500) NULL,
    Version ROWVERSION,
    CONSTRAINT CK_BOOKING_Time CHECK (PlannedEnd > PlannedStart),
    CONSTRAINT CK_BOOKING_Mode CHECK (RentalMode IN ('SELF_DRIVE','WITH_DRIVER')),
    CONSTRAINT CK_BOOKING_Status CHECK (BookingStatus IN ('CHO_DUYET','DA_XAC_NHAN','TU_CHOI','DA_HUY','DANG_THUE','DA_TRA_XE','HOAN_TAT')),
    CONSTRAINT CK_BOOKING_Deposit CHECK (RequiredDeposit >= 0),
    CONSTRAINT CK_BOOKING_DepositPaymentMethod CHECK (DepositPaymentMethod IS NULL OR DepositPaymentMethod IN ('CUA_HANG','BANK_TRANSFER')),
    CONSTRAINT CK_BOOKING_Confirm CHECK ((ConfirmedAt IS NULL AND ConfirmedByEmployeeID IS NULL
        AND BookingStatus IN ('CHO_DUYET','TU_CHOI','DA_HUY')) OR
        (ConfirmedAt IS NOT NULL AND ConfirmedByEmployeeID IS NOT NULL))
);
CREATE TABLE dbo.BOOKING_DETAIL (
    DetailID BIGINT IDENTITY PRIMARY KEY,
    BookingID BIGINT NOT NULL REFERENCES dbo.BOOKING(BookingID),
    VehicleID BIGINT NOT NULL REFERENCES dbo.VEHICLE(VehicleID),
    TierID BIGINT NOT NULL REFERENCES dbo.PRICE_TIER(TierID),
    DriverID BIGINT NULL REFERENCES dbo.DRIVER(EmployeeID),
    PlannedBilledDays INT NOT NULL,
    DailyRateSnapshot DECIMAL(18,2) NOT NULL,
    VehicleAmountSnapshot DECIMAL(18,2) NOT NULL,
    DriverSurchargePercentSnapshot DECIMAL(5,2) NOT NULL,
    DriverAmountSnapshot DECIMAL(18,2) NOT NULL,
    EarlyReturnRefundPercentSnapshot DECIMAL(5,2) NOT NULL,
    LateHourlyFeeSnapshot DECIMAL(18,2) NOT NULL,
    DetailStatus VARCHAR(20) NOT NULL DEFAULT 'CHUA_GIAO',
    DriverQualificationVerifiedAt DATETIME2 NULL,
    DriverServicePlan NVARCHAR(1000) NULL,
    Note NVARCHAR(1000) NULL,
    CONSTRAINT UQ_DETAIL_Vehicle UNIQUE (BookingID,VehicleID),
    CONSTRAINT CK_DETAIL_Days CHECK (PlannedBilledDays >= 1),
    CONSTRAINT CK_DETAIL_Money CHECK (DailyRateSnapshot > 0 AND VehicleAmountSnapshot=DailyRateSnapshot*PlannedBilledDays
        AND DriverAmountSnapshot=ROUND(VehicleAmountSnapshot*DriverSurchargePercentSnapshot/100,2)
        AND LateHourlyFeeSnapshot >= 0),
    CONSTRAINT CK_DETAIL_Percent CHECK (DriverSurchargePercentSnapshot BETWEEN 0 AND 100
        AND EarlyReturnRefundPercentSnapshot BETWEEN 0 AND 100),
    CONSTRAINT CK_DETAIL_Status CHECK (DetailStatus IN ('CHUA_GIAO','DANG_THUE','DA_TRA','HUY_CHUA_GIAO'))
);
CREATE INDEX IX_DETAIL_Vehicle ON dbo.BOOKING_DETAIL(VehicleID,BookingID);
CREATE INDEX IX_DETAIL_Driver ON dbo.BOOKING_DETAIL(DriverID,BookingID);
CREATE TABLE dbo.SELF_DRIVE_RECIPIENT (
    RecipientID BIGINT IDENTITY PRIMARY KEY,
    DetailID BIGINT NOT NULL UNIQUE REFERENCES dbo.BOOKING_DETAIL(DetailID),
    VerifiedByEmployeeID BIGINT NOT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    FullName NVARCHAR(100) NOT NULL,
    IdentityNumber VARCHAR(20) NOT NULL,
    LicenseNumber NVARCHAR(30) NOT NULL,
    LicenseClass NVARCHAR(20) NOT NULL,
    LicenseExpiryDate DATE NOT NULL,
    VerifiedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT CK_RECIPIENT_Text CHECK (LEN(TRIM(FullName))>0 AND LEN(TRIM(IdentityNumber))>0
        AND LEN(TRIM(LicenseNumber))>0 AND LEN(TRIM(LicenseClass))>0)
);
COMMIT;
GO
