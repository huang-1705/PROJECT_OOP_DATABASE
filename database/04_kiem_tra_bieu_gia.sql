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
WHERE (b.MaxHours IS NULL OR a.MinHours <= b.MaxHours)
  AND (a.MaxHours IS NULL OR b.MinHours <= a.MaxHours);

WITH CacMuc AS (
    SELECT t.*, ROW_NUMBER() OVER (PARTITION BY ScheduleID ORDER BY MinHours) AS ThuTu,
           LAG(MaxHours) OVER (PARTITION BY ScheduleID ORDER BY MinHours) AS GioCuoiTruoc,
           LEAD(TierID) OVER (PARTITION BY ScheduleID ORDER BY MinHours) AS MucTiepTheo
    FROM dbo.PRICE_TIER t
)
SELECT s.ScheduleID, m.TierID
FROM dbo.PRICE_SCHEDULE s
LEFT JOIN CacMuc m ON m.ScheduleID = s.ScheduleID
WHERE s.ScheduleStatus = 'DA_CONG_BO'
  AND (m.TierID IS NULL
    OR (m.ThuTu = 1 AND m.MinHours <> 1)
    OR (m.ThuTu > 1 AND (m.GioCuoiTruoc IS NULL OR CAST(m.GioCuoiTruoc AS BIGINT) + 1 <> m.MinHours))
    OR (m.MucTiepTheo IS NULL AND m.MaxHours IS NOT NULL));

WITH CacMuc AS (
    SELECT *, LAG(HourlyRate) OVER (PARTITION BY ScheduleID ORDER BY MinHours) AS GiaTruoc,
           LAG(MaxHours) OVER (PARTITION BY ScheduleID ORDER BY MinHours) AS GioCuoiTruoc
    FROM dbo.PRICE_TIER
)
SELECT ScheduleID, TierID, HourlyRate, GiaTruoc
FROM CacMuc
WHERE HourlyRate > GiaTruoc
   OR HourlyRate * CAST(MinHours AS DECIMAL(10,0))
      < GiaTruoc * CAST(GioCuoiTruoc AS DECIMAL(10,0));
