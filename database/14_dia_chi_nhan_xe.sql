USE QUAN_LY_THUE_XE;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;
ALTER TABLE dbo.BOOKING ALTER COLUMN PickupLocationID BIGINT NULL;
ALTER TABLE dbo.BOOKING ALTER COLUMN ReturnLocationID BIGINT NULL;
ALTER TABLE dbo.BOOKING ADD
    PickupMethod VARCHAR(20) NOT NULL CONSTRAINT DF_BOOKING_PickupMethod DEFAULT 'CUA_HANG',
    PickupAddressSnapshot NVARCHAR(500) NULL,
    PickupContactName NVARCHAR(100) NULL,
    PickupContactPhone NVARCHAR(20) NULL,
    PickupNote NVARCHAR(500) NULL,
    PickupVerifiedAt DATETIME2 NULL,
    PickupVerifiedByEmployeeID BIGINT NULL,
    CONSTRAINT FK_BOOKING_PickupVerifier FOREIGN KEY (PickupVerifiedByEmployeeID) REFERENCES dbo.OFFICE_EMPLOYEE(EmployeeID);
GO
UPDATE b SET PickupAddressSnapshot=l.DetailedAddress,PickupContactName=k.FullName,PickupContactPhone=k.Phone
FROM dbo.BOOKING b JOIN dbo.LOCATION l ON l.LocationID=b.PickupLocationID
JOIN dbo.CUSTOMER k ON k.CustomerID=b.CustomerID;
GO
ALTER TABLE dbo.BOOKING ADD
    CONSTRAINT CK_BOOKING_PickupMethod CHECK (
        (PickupMethod='CUA_HANG' AND PickupLocationID IS NOT NULL)
        OR (PickupMethod='GIAO_TAN_NOI' AND PickupLocationID IS NULL)),
    CONSTRAINT CK_BOOKING_PickupContact CHECK (
        PickupAddressSnapshot IS NOT NULL AND LEN(TRIM(PickupAddressSnapshot))>0
        AND PickupContactName IS NOT NULL AND LEN(TRIM(PickupContactName))>0
        AND PickupContactPhone IS NOT NULL AND LEN(TRIM(PickupContactPhone))>0),
    CONSTRAINT CK_BOOKING_PickupVerifier CHECK (
        (PickupVerifiedAt IS NULL AND PickupVerifiedByEmployeeID IS NULL)
        OR (PickupVerifiedAt IS NOT NULL AND PickupVerifiedByEmployeeID IS NOT NULL));
COMMIT;
GO
