USE QUAN_LY_THUE_XE;
GO

SELECT t.name AS TenBang, c.name AS TenCot, TYPE_NAME(c.user_type_id) AS KieuDuLieu,
       c.is_nullable AS ChoPhepNull
FROM sys.tables t
JOIN sys.columns c ON c.object_id = t.object_id
WHERE t.name IN ('VEHICLE', 'CAR', 'MOTORBIKE')
ORDER BY t.name, c.column_id;

SELECT OBJECT_NAME(parent_object_id) AS TenBang, name AS TenRangBuoc, type_desc
FROM sys.objects
WHERE parent_object_id IN (OBJECT_ID('dbo.VEHICLE'), OBJECT_ID('dbo.CAR'), OBJECT_ID('dbo.MOTORBIKE'))
ORDER BY TenBang, type_desc;

-- Các xe chưa có đúng một loại con: kết quả hợp lệ phải rỗng.
SELECT v.VehicleID
FROM dbo.VEHICLE v
LEFT JOIN dbo.CAR c ON c.VehicleID = v.VehicleID
LEFT JOIN dbo.MOTORBIKE m ON m.VehicleID = v.VehicleID
WHERE (CASE WHEN c.VehicleID IS NULL THEN 0 ELSE 1 END
     + CASE WHEN m.VehicleID IS NULL THEN 0 ELSE 1 END) <> 1;

SELECT v.VehicleID
FROM dbo.VEHICLE v
JOIN dbo.MOTORBIKE m ON m.VehicleID = v.VehicleID
WHERE v.EnergyType = 'DIEN' AND m.EngineCapacity IS NOT NULL;
