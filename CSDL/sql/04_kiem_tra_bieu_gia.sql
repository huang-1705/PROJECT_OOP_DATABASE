USE QUAN_LY_THUE_XE;
GO

SELECT OBJECT_NAME(parent_object_id) AS TenBang, name AS TenRangBuoc, type_desc
FROM sys.objects
WHERE parent_object_id IN (OBJECT_ID('dbo.PRICE_SCHEDULE'), OBJECT_ID('dbo.PRICE_TIER'))
ORDER BY TenBang, type_desc;

SELECT a.VehicleID, a.ScheduleID AS BieuGia1, b.ScheduleID AS BieuGia2
FROM dbo.PRICE_SCHEDULE a
JOIN dbo.PRICE_SCHEDULE b ON a.VehicleID = b.VehicleID AND a.ScheduleID < b.ScheduleID
WHERE a.ScheduleStatus = 'DA_CONG_BO' AND b.ScheduleStatus = 'DA_CONG_BO'
  AND (b.EffectiveTo IS NULL OR a.EffectiveFrom < b.EffectiveTo)
  AND (a.EffectiveTo IS NULL OR b.EffectiveFrom < a.EffectiveTo);

SELECT a.ScheduleID, a.TierID AS MucGia1, b.TierID AS MucGia2
FROM dbo.PRICE_TIER a
JOIN dbo.PRICE_TIER b ON a.ScheduleID = b.ScheduleID AND a.TierID < b.TierID
WHERE (b.MaxDays IS NULL OR a.MinDays <= b.MaxDays)
  AND (a.MaxDays IS NULL OR b.MinDays <= a.MaxDays);

WITH CacMuc AS (
    SELECT t.*, ROW_NUMBER() OVER (PARTITION BY ScheduleID ORDER BY MinDays) AS ThuTu,
           LAG(MaxDays) OVER (PARTITION BY ScheduleID ORDER BY MinDays) AS NgayCuoiTruoc,
           LEAD(TierID) OVER (PARTITION BY ScheduleID ORDER BY MinDays) AS MucTiepTheo
    FROM dbo.PRICE_TIER t
)
SELECT s.ScheduleID, m.TierID
FROM dbo.PRICE_SCHEDULE s
LEFT JOIN CacMuc m ON m.ScheduleID = s.ScheduleID
WHERE s.ScheduleStatus = 'DA_CONG_BO'
  AND (m.TierID IS NULL
    OR (m.ThuTu = 1 AND m.MinDays <> 1)
    OR (m.ThuTu > 1 AND (m.NgayCuoiTruoc IS NULL OR CAST(m.NgayCuoiTruoc AS BIGINT) + 1 <> m.MinDays))
    OR (m.MucTiepTheo IS NULL AND m.MaxDays IS NOT NULL));

WITH CacMuc AS (
    SELECT *, LAG(DailyRate) OVER (PARTITION BY ScheduleID ORDER BY MinDays) AS GiaTruoc,
           LAG(MaxDays) OVER (PARTITION BY ScheduleID ORDER BY MinDays) AS NgayCuoiTruoc
    FROM dbo.PRICE_TIER
)
SELECT ScheduleID, TierID, DailyRate, GiaTruoc
FROM CacMuc
WHERE DailyRate > GiaTruoc
   OR DailyRate * CAST(MinDays AS DECIMAL(10,0))
      < GiaTruoc * CAST(NgayCuoiTruoc AS DECIMAL(10,0));

SELECT s.ScheduleID, t.TierID, t.DailyRate
FROM dbo.PRICE_SCHEDULE s
JOIN dbo.PRICE_TIER t ON t.ScheduleID = s.ScheduleID
JOIN dbo.PRICE_TIER g ON g.ScheduleID = s.ScheduleID AND g.MinDays = 1
WHERE t.DailyRate * 100 < g.DailyRate * (100 - s.MaxLongRentalDiscountPercent);
