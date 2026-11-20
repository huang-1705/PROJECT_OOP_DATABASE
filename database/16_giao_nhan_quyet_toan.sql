USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
SET QUOTED_IDENTIFIER ON;
BEGIN TRANSACTION;

CREATE TABLE dbo.HANDOVER_RECORD (
    RecordID BIGINT IDENTITY PRIMARY KEY,
    DetailID BIGINT NOT NULL REFERENCES dbo.BOOKING_DETAIL(DetailID),
    RecordType VARCHAR(4) NOT NULL,
    LocationID BIGINT NULL REFERENCES dbo.LOCATION(LocationID),
    AddressSnapshot NVARCHAR(255) NOT NULL,
    RepresentativeName NVARCHAR(100) NOT NULL,
    ActualTime DATETIME2 NOT NULL,
    RecordedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    RecordedByEmployeeID BIGINT NOT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    Odometer DECIMAL(12,1) NOT NULL,
    VehicleCondition NVARCHAR(255) NOT NULL,
    NeedsMaintenance BIT NOT NULL DEFAULT 0,
    Note NVARCHAR(1000) NULL,
    OperationKey UNIQUEIDENTIFIER NOT NULL UNIQUE,
    CONSTRAINT UQ_RECORD_DetailType UNIQUE (DetailID,RecordType),
    CONSTRAINT CK_RECORD_Type CHECK (RecordType IN ('GIAO','NHAN')),
    CONSTRAINT CK_RECORD_Text CHECK (LEN(TRIM(AddressSnapshot))>0
        AND LEN(TRIM(RepresentativeName))>0 AND LEN(TRIM(VehicleCondition))>0),
    CONSTRAINT CK_RECORD_Km CHECK (Odometer>=0),
    CONSTRAINT CK_RECORD_Time CHECK (ActualTime<=RecordedAt),
    CONSTRAINT CK_RECORD_Maintenance CHECK (RecordType='NHAN' OR NeedsMaintenance=0)
);

CREATE TABLE dbo.SURCHARGE (
    SurchargeID BIGINT IDENTITY PRIMARY KEY,
    DetailID BIGINT NOT NULL REFERENCES dbo.BOOKING_DETAIL(DetailID),
    RecordedByEmployeeID BIGINT NOT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    SurchargeType VARCHAR(20) NOT NULL,
    Amount DECIMAL(18,2) NOT NULL,
    Reason NVARCHAR(1000) NOT NULL,
    RecordedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CustomerAcceptedAt DATETIME2 NULL,
    CustomerAcceptanceNote NVARCHAR(1000) NULL,
    OperationKey UNIQUEIDENTIFIER NOT NULL UNIQUE,
    CONSTRAINT CK_SURCHARGE_Type CHECK (SurchargeType IN ('MUON','HU_HONG','NHIEN_LIEU','KHAC')),
    CONSTRAINT CK_SURCHARGE_Money CHECK (Amount>=0),
    CONSTRAINT CK_SURCHARGE_Reason CHECK (LEN(TRIM(Reason))>0),
    CONSTRAINT CK_SURCHARGE_Accept CHECK ((SurchargeType='MUON' AND CustomerAcceptedAt IS NULL
        AND CustomerAcceptanceNote IS NULL) OR (SurchargeType<>'MUON' AND CustomerAcceptedAt IS NOT NULL
        AND CustomerAcceptanceNote IS NOT NULL AND LEN(TRIM(CustomerAcceptanceNote))>0))
);
CREATE UNIQUE INDEX UX_SURCHARGE_Late ON dbo.SURCHARGE(DetailID) WHERE SurchargeType='MUON';

CREATE TABLE dbo.PAYMENT (
    PaymentID BIGINT IDENTITY PRIMARY KEY,
    BookingID BIGINT NOT NULL REFERENCES dbo.BOOKING(BookingID),
    RecordedByEmployeeID BIGINT NOT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    PaymentTime DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    Direction VARCHAR(4) NOT NULL,
    Purpose VARCHAR(20) NOT NULL,
    PaymentMethod VARCHAR(20) NOT NULL,
    Amount DECIMAL(18,2) NOT NULL,
    CashTendered DECIMAL(18,2) NULL,
    ChangeAmount AS (CASE WHEN CashTendered IS NOT NULL THEN CashTendered-Amount END) PERSISTED,
    ReferenceCode NVARCHAR(100) NULL,
    Note NVARCHAR(1000) NULL,
    AdjustmentOfPaymentID BIGINT NULL,
    OperationKey UNIQUEIDENTIFIER NOT NULL UNIQUE,
    CONSTRAINT UQ_PAYMENT_Booking UNIQUE (PaymentID,BookingID),
    CONSTRAINT FK_PAYMENT_Adjustment FOREIGN KEY (AdjustmentOfPaymentID,BookingID)
        REFERENCES dbo.PAYMENT(PaymentID,BookingID),
    CONSTRAINT CK_PAYMENT_Direction CHECK (Direction IN ('THU','HOAN')),
    CONSTRAINT CK_PAYMENT_Method CHECK (PaymentMethod IN ('CASH','BANK_TRANSFER')),
    CONSTRAINT CK_PAYMENT_Purpose CHECK ((Purpose IN ('COC','THANH_TOAN') AND Direction='THU')
        OR (Purpose='HOAN_DU' AND Direction='HOAN') OR Purpose='DIEU_CHINH'),
    CONSTRAINT CK_PAYMENT_Money CHECK (Amount>0),
    CONSTRAINT CK_PAYMENT_Cash CHECK (CashTendered IS NULL OR
        (PaymentMethod='CASH' AND Direction='THU' AND CashTendered>=Amount)),
    CONSTRAINT CK_PAYMENT_Adjustment CHECK ((Purpose='DIEU_CHINH' AND AdjustmentOfPaymentID IS NOT NULL
        AND AdjustmentOfPaymentID<PaymentID AND Note IS NOT NULL AND LEN(TRIM(Note))>0)
        OR (Purpose<>'DIEU_CHINH' AND AdjustmentOfPaymentID IS NULL))
);
CREATE INDEX IX_PAYMENT_Booking ON dbo.PAYMENT(BookingID,PaymentTime);
CREATE INDEX IX_PAYMENT_Time ON dbo.PAYMENT(PaymentTime);

ALTER TABLE dbo.BOOKING ADD
    SettledAt DATETIME2 NULL,
    SettledByEmployeeID BIGINT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID);
GO
ALTER TABLE dbo.BOOKING ADD CONSTRAINT CK_BOOKING_Settlement CHECK
    ((SettledAt IS NULL AND SettledByEmployeeID IS NULL) OR
    (SettledAt IS NOT NULL AND SettledByEmployeeID IS NOT NULL
        AND BookingStatus IN ('DA_TRA_XE','HOAN_TAT','DA_HUY')));

ALTER TABLE dbo.BOOKING_DETAIL ADD
    UnusedWholeDays INT NULL,
    EarlyReturnReductionAmount DECIMAL(18,2) NULL,
    DriverModeReductionAmount DECIMAL(18,2) NULL,
    SelfDriveStartedAt DATETIME2 NULL,
    ModeChangeApprovedAt DATETIME2 NULL,
    ModeChangeApprovedByEmployeeID BIGINT NULL REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID),
    ModeChangeReason NVARCHAR(1000) NULL,
    ModeChangeOdometer DECIMAL(12,1) NULL,
    ModeChangeVehicleCondition NVARCHAR(255) NULL,
    ModeChangeOperationKey UNIQUEIDENTIFIER NULL;
GO
ALTER TABLE dbo.BOOKING_DETAIL ADD CONSTRAINT CK_DETAIL_Settlement CHECK
    ((UnusedWholeDays IS NULL AND EarlyReturnReductionAmount IS NULL AND DriverModeReductionAmount IS NULL)
    OR (UnusedWholeDays IS NOT NULL AND UnusedWholeDays BETWEEN 0 AND PlannedBilledDays-1
        AND EarlyReturnReductionAmount IS NOT NULL AND EarlyReturnReductionAmount>=0
        AND DriverModeReductionAmount IS NOT NULL AND DriverModeReductionAmount>=0
        AND EarlyReturnReductionAmount+DriverModeReductionAmount<=VehicleAmountSnapshot+DriverAmountSnapshot));
ALTER TABLE dbo.BOOKING_DETAIL ADD CONSTRAINT CK_DETAIL_ModeChange CHECK
    ((SelfDriveStartedAt IS NULL AND ModeChangeApprovedAt IS NULL AND ModeChangeApprovedByEmployeeID IS NULL
        AND ModeChangeReason IS NULL AND ModeChangeOdometer IS NULL AND ModeChangeVehicleCondition IS NULL
        AND ModeChangeOperationKey IS NULL)
    OR (SelfDriveStartedAt IS NOT NULL AND ModeChangeApprovedAt IS NOT NULL
        AND ModeChangeApprovedAt<=SelfDriveStartedAt AND ModeChangeApprovedByEmployeeID IS NOT NULL
        AND ModeChangeReason IS NOT NULL AND LEN(TRIM(ModeChangeReason))>0
        AND ModeChangeOdometer IS NOT NULL AND ModeChangeOdometer>=0
        AND ModeChangeVehicleCondition IS NOT NULL AND LEN(TRIM(ModeChangeVehicleCondition))>0
        AND ModeChangeOperationKey IS NOT NULL));
CREATE UNIQUE INDEX UX_DETAIL_ModeOperation ON dbo.BOOKING_DETAIL(ModeChangeOperationKey)
    WHERE ModeChangeOperationKey IS NOT NULL;

IF DATABASE_PRINCIPAL_ID('thuexe_app') IS NOT NULL
BEGIN
    GRANT SELECT,INSERT ON dbo.HANDOVER_RECORD TO thuexe_app;
    GRANT SELECT,INSERT ON dbo.SURCHARGE TO thuexe_app;
    GRANT SELECT,INSERT ON dbo.PAYMENT TO thuexe_app;
END;
COMMIT;
GO
