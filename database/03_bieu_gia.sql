USE QUAN_LY_THUE_XE;
GO

-- Chạy sau 01_xe.sql, một lần trên database chưa có hai bảng này.
CREATE TABLE dbo.PRICE_SCHEDULE (
    ScheduleID BIGINT NOT NULL,
    VehicleID BIGINT NOT NULL,
    EffectiveFrom DATETIME2 NOT NULL,
    EffectiveTo DATETIME2 NULL,
    ScheduleStatus VARCHAR(20) NOT NULL,
    CONSTRAINT PK_PRICE_SCHEDULE PRIMARY KEY (ScheduleID),
    CONSTRAINT FK_PRICE_SCHEDULE_VEHICLE FOREIGN KEY (VehicleID)
        REFERENCES dbo.VEHICLE(VehicleID),
    CONSTRAINT CK_PRICE_SCHEDULE_ID CHECK (ScheduleID > 0),
    CONSTRAINT CK_PRICE_SCHEDULE_Time CHECK (EffectiveTo > EffectiveFrom),
    CONSTRAINT CK_PRICE_SCHEDULE_Status CHECK (ScheduleStatus IN ('DANG_SOAN', 'DA_CONG_BO'))
);

CREATE TABLE dbo.PRICE_TIER (
    TierID BIGINT NOT NULL,
    ScheduleID BIGINT NOT NULL,
    MinHours INT NOT NULL,
    MaxHours INT NULL,
    HourlyRate DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_PRICE_TIER PRIMARY KEY (TierID),
    CONSTRAINT FK_PRICE_TIER_SCHEDULE FOREIGN KEY (ScheduleID)
        REFERENCES dbo.PRICE_SCHEDULE(ScheduleID),
    CONSTRAINT UQ_PRICE_TIER_Start UNIQUE (ScheduleID, MinHours),
    CONSTRAINT CK_PRICE_TIER_ID CHECK (TierID > 0),
    CONSTRAINT CK_PRICE_TIER_Hours CHECK (MinHours >= 1 AND (MaxHours IS NULL OR MaxHours >= MinHours)),
    CONSTRAINT CK_PRICE_TIER_Rate CHECK (HourlyRate > 0)
);

-- Giờ địa phương Asia/Ho_Chi_Minh; hiệu lực theo [EffectiveFrom, EffectiveTo).
-- PK/FK/CHECK được tạo trước dữ liệu. Chưa thêm dữ liệu mẫu.
-- Các quy tắc liên quan nhiều dòng (bao phủ mức giờ, giá qua mốc,
-- chồng hiệu lực, khóa sửa sau công bố) chưa được database cưỡng chế.
