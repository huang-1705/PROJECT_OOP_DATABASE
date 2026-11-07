USE QUAN_LY_THUE_XE;
GO

SELECT OBJECT_NAME(parent_object_id) AS TenBang, name AS TenRangBuoc, type_desc
FROM sys.objects
WHERE parent_object_id IN (OBJECT_ID('dbo.PRICE_SCHEDULE'), OBJECT_ID('dbo.PRICE_TIER'))
ORDER BY TenBang, type_desc;

-- Các cặp biểu giá công bố cùng xe bị chồng thời gian: phải rỗng.
SELECT a.VehicleID, a.ScheduleID AS BieuGia1, b.ScheduleID AS BieuGia2
FROM dbo.PRICE_SCHEDULE a
JOIN dbo.PRICE_SCHEDULE b ON a.VehicleID = b.VehicleID AND a.ScheduleID < b.ScheduleID
WHERE a.ScheduleStatus = 'DA_CONG_BO' AND b.ScheduleStatus = 'DA_CONG_BO'
  AND (b.EffectiveTo IS NULL OR a.EffectiveFrom < b.EffectiveTo)
  AND (a.EffectiveTo IS NULL OR b.EffectiveFrom < a.EffectiveTo);

-- Các mức giá trong một biểu giá bị chồng giờ: phải rỗng.
SELECT a.ScheduleID, a.TierID AS MucGia1, b.TierID AS MucGia2
FROM dbo.PRICE_TIER a
JOIN dbo.PRICE_TIER b ON a.ScheduleID = b.ScheduleID AND a.TierID < b.TierID
WHERE (b.MaxHours IS NULL OR a.MinHours <= b.MaxHours)
  AND (a.MaxHours IS NULL OR b.MinHours <= a.MaxHours);
