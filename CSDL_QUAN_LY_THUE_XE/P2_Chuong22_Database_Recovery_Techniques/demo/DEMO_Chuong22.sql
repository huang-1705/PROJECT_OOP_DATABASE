/*
    DEMO CHUONG 22 - DATABASE RECOVERY TECHNIQUES
    Chay truc tiep trong SQL Server Management Studio (SSMS).

    QUAY VIDEO: Boi den TRON khoi cua tung CANH roi nhan F5.
    CANH 02 va 03 phai chay trong CUNG tab / cung ket noi SSMS.
    Mo Results (Ctrl+R); chuyen sang Messages de xem BACKUP/RESTORE.

    CSDL nguon:    Demo_Chuong22
    CSDL phuc hoi: Demo_Chuong22_PhucHoi
    Chi dung du lieu mau trong hai CSDL nay.
    Khong co DROP DATABASE, khong dung RESTORE WITH REPLACE.

    Lan dau: chay CANH 00 -> 08 theo thu tu.
    Muon quay lai tu dau: dung Ctrl+H thay TOAN BO Demo_Chuong22
    thanh Demo_Chuong22_Lan2. Khong chay lai CANH 00 tren CSDL da co.

    Pham vi: rollback giao dich (22.1.5), full backup / restore (22.7).
    Day KHONG phai chuong trinh tu cai dat ARIES hay demo crash recovery.
    Restore full backup tra du lieu ve MOC SAO LUU, khong tu lay lai
    giao dich phat sinh sau moc do. Demo nay chua dung backup log/STOPAT.
*/

-- ================================================================
-- CANH 00: TAO CSDL DEMO VA DU LIEU BAN DAU (CHI CHAY LAN DAU)
-- Chon ca hai batch cua CANH 00, gom ca GO.
-- ================================================================
USE master;
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF @@TRANCOUNT <> 0
    THROW 51000, N'Hãy kết thúc giao dịch đang mở trước khi tạo demo.', 1;

IF DB_ID(N'Demo_Chuong22') IS NOT NULL
    THROW 51001, N'CSDL demo đã tồn tại. Không tạo đè; đổi toàn bộ tên sang Demo_Chuong22_Lan2 nếu muốn làm lại.', 1;

IF DB_ID(N'Demo_Chuong22_PhucHoi') IS NOT NULL
    THROW 51002, N'CSDL phục hồi đã tồn tại. Hãy dùng một cặp tên demo mới.', 1;

CREATE DATABASE [Demo_Chuong22];
-- SIMPLE phu hop voi demo chi dung full backup; khong can quan ly log backup.
ALTER DATABASE [Demo_Chuong22] SET RECOVERY SIMPLE;
GO

USE [Demo_Chuong22];
SET NOCOUNT ON;

IF OBJECT_ID(N'dbo.TaiKhoan', N'U') IS NOT NULL
    THROW 51003, N'Bảng demo đã tồn tại. Không nạp lại dữ liệu lên bảng hiện có.', 1;

CREATE TABLE dbo.TaiKhoan
(
    MaTK  CHAR(5)       NOT NULL PRIMARY KEY,
    ChuTK NVARCHAR(60)  NOT NULL,
    SoDu  DECIMAL(18,2) NOT NULL CHECK (SoDu >= 0)
);

INSERT INTO dbo.TaiKhoan (MaTK, ChuTK, SoDu)
VALUES ('TK001', N'Nguyễn Văn An', 1000000),
       ('TK002', N'Trần Thị Bình', 2000000),
       ('TK003', N'Lê Minh Chi',    500000);

SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
GO

-- ================================================================
-- CANH 01: KIEM TRA TRANG THAI BAN DAU
-- Mong doi: TK001=1.000.000; TK002=2.000.000; TK003=500.000.
-- Tong so du=3.500.000; SoGiaoDichDangMo=0.
-- ================================================================
USE [Demo_Chuong22];
SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
SELECT COUNT(*) AS SoTaiKhoan, SUM(SoDu) AS TongSoDu FROM dbo.TaiKhoan;
SELECT @@TRANCOUNT AS SoGiaoDichDangMo;
GO

-- ================================================================
-- CANH 02: CHUYEN 300.000 TU TK001 SANG TK002, CHUA COMMIT
-- CHAY TOAN KHOI NAY; dung de xem ket qua truoc khi chay CANH 03.
-- Mong doi trong CUNG ket noi: 700.000; 2.300.000; 500.000.
-- ================================================================
USE [Demo_Chuong22];
SET XACT_ABORT ON;
IF @@TRANCOUNT <> 0
    THROW 51004, N'Đang có giao dịch mở. Không chạy lại cảnh 02.', 1;

BEGIN TRANSACTION ChuyenTienDemo;

UPDATE dbo.TaiKhoan SET SoDu = SoDu - 300000 WHERE MaTK = 'TK001';
UPDATE dbo.TaiKhoan SET SoDu = SoDu + 300000 WHERE MaTK = 'TK002';

SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
SELECT @@TRANCOUNT AS SoGiaoDichDangMo; -- = 1
GO

-- ================================================================
-- CANH 03: ROLLBACK - HUY GIAO DICH CHUYEN TIEN
-- Phai dung CUNG tab SSMS da chay CANH 02.
-- Mong doi: 1.000.000; 2.000.000; 500.000; giao dich dang mo=0.
-- ================================================================
USE [Demo_Chuong22];
IF @@TRANCOUNT = 0
    THROW 51005, N'Chưa có giao dịch để rollback. Chạy cảnh 02 trong chính tab này trước.', 1;

ROLLBACK TRANSACTION ChuyenTienDemo;

SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
SELECT @@TRANCOUNT AS SoGiaoDichDangMo; -- = 0
GO

-- ================================================================
-- CANH 04: COMMIT MOT THAY DOI HOP LE TRUOC KHI BACKUP
-- Nap them 500.000 vao TK001. Chi chay mot lan trong moi luot demo.
-- Mong doi: TK001=1.500.000; TK002=2.000.000; TK003=500.000.
-- ================================================================
USE [Demo_Chuong22];
IF @@TRANCOUNT <> 0
    THROW 51006, N'Hãy hoàn tất rollback cảnh 03 trước.', 1;
IF NOT EXISTS (SELECT 1 FROM dbo.TaiKhoan WHERE MaTK = 'TK001' AND SoDu = 1000000)
    THROW 51007, N'TK001 chưa ở mốc ban đầu hoặc cảnh 04 đã chạy. Không nạp thêm lần nữa.', 1;

BEGIN TRANSACTION NapTienDemo;
UPDATE dbo.TaiKhoan SET SoDu = SoDu + 500000 WHERE MaTK = 'TK001';
COMMIT TRANSACTION NapTienDemo;

SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
SELECT SUM(SoDu) AS TongSoDuSauCommit FROM dbo.TaiKhoan; -- 4.000.000
GO

-- ================================================================
-- CANH 05: FULL BACKUP VA KIEM TRA FILE BACKUP
-- Dung thu muc backup mac dinh cua SQL SERVER, khong phai thu muc query.
-- Khi quay: xem cot FileBackup, sau do chuyen sang Messages.
-- ================================================================
USE master;
IF @@TRANCOUNT <> 0
    THROW 51008, N'Không backup khi đang mở giao dịch demo.', 1;
IF (SELECT COUNT(*) FROM [Demo_Chuong22].dbo.TaiKhoan) <> 3
   OR (SELECT SUM(SoDu) FROM [Demo_Chuong22].dbo.TaiKhoan) <> 4000000
    THROW 51009, N'Dữ liệu chưa đúng mốc 3 tài khoản / tổng 4.000.000. Không ghi đè backup bằng dữ liệu sai.', 1;

DECLARE @ThuMucBackup NVARCHAR(4000) =
    CONVERT(NVARCHAR(4000), SERVERPROPERTY('InstanceDefaultBackupPath'));
IF @ThuMucBackup IS NULL
    THROW 51010, N'Chưa đọc được thư mục backup mặc định của SQL Server.', 1;
IF RIGHT(@ThuMucBackup, 1) <> N'\' SET @ThuMucBackup += N'\';
DECLARE @FileBackup NVARCHAR(4000) = @ThuMucBackup + N'Demo_Chuong22_BanGoc.bak';

SELECT @FileBackup AS FileBackup;
BACKUP DATABASE [Demo_Chuong22]
TO DISK = @FileBackup
WITH COPY_ONLY, INIT, CHECKSUM, STATS = 10;

-- VERIFYONLY kiem tra kha nang doc/checksum; chua phai restore thuc te.
RESTORE VERIFYONLY FROM DISK = @FileBackup WITH CHECKSUM;
GO

-- ================================================================
-- CANH 06: MO PHONG XOA NHAM DA COMMIT
-- Chi chay SAU KHI CANH 05 backup va verify thanh cong.
-- Mong doi: 0 dong; @@TRANCOUNT=0. Day la loi thao tac, khong phai crash.
-- ================================================================
USE [Demo_Chuong22];
IF @@TRANCOUNT <> 0
    THROW 51011, N'Đang có giao dịch mở; không thực hiện xóa nhầm mô phỏng.', 1;

BEGIN TRANSACTION XoaNhamDemo;
DELETE FROM dbo.TaiKhoan;
COMMIT TRANSACTION XoaNhamDemo;

SELECT MaTK, ChuTK, SoDu FROM dbo.TaiKhoan ORDER BY MaTK;
SELECT COUNT(*) AS SoTaiKhoanConLai FROM dbo.TaiKhoan; -- 0
SELECT @@TRANCOUNT AS SoGiaoDichDangMo;                 -- 0
-- Khong goi ROLLBACK o day: giao dich XoaNhamDemo da COMMIT.
GO

-- ================================================================
-- CANH 07: RESTORE SANG CSDL MOI DE DOI CHIEU
-- Giu nguyen CSDL nguon dang mat du lieu; khong dung WITH REPLACE.
-- MOVE tao file vat ly RIENG cho CSDL moi tren cung may chu.
-- ================================================================
USE master;
IF @@TRANCOUNT <> 0
    THROW 51012, N'Hãy kết thúc giao dịch trước khi restore.', 1;
IF DB_ID(N'Demo_Chuong22_PhucHoi') IS NOT NULL
    THROW 51013, N'CSDL phục hồi đã tồn tại. Không restore đè; dùng một cặp tên demo mới cho lần quay khác.', 1;

DECLARE @ThuMucBackup NVARCHAR(4000) =
    CONVERT(NVARCHAR(4000), SERVERPROPERTY('InstanceDefaultBackupPath'));
DECLARE @ThuMucData NVARCHAR(4000) =
    CONVERT(NVARCHAR(4000), SERVERPROPERTY('InstanceDefaultDataPath'));
DECLARE @ThuMucLog NVARCHAR(4000) =
    CONVERT(NVARCHAR(4000), SERVERPROPERTY('InstanceDefaultLogPath'));
IF @ThuMucBackup IS NULL OR @ThuMucData IS NULL OR @ThuMucLog IS NULL
    THROW 51014, N'Chưa đọc được thư mục mặc định. Cần kiểm tra cấu hình SQL Server.', 1;

IF RIGHT(@ThuMucBackup, 1) <> N'\' SET @ThuMucBackup += N'\';
IF RIGHT(@ThuMucData,   1) <> N'\' SET @ThuMucData   += N'\';
IF RIGHT(@ThuMucLog,    1) <> N'\' SET @ThuMucLog    += N'\';

DECLARE @FileBackup NVARCHAR(4000) = @ThuMucBackup + N'Demo_Chuong22_BanGoc.bak';
DECLARE @FileData NVARCHAR(4000) = @ThuMucData + N'Demo_Chuong22_PhucHoi.mdf';
DECLARE @FileLog NVARCHAR(4000) = @ThuMucLog + N'Demo_Chuong22_PhucHoi_log.ldf';

-- Xem logical names: Demo_Chuong22 va Demo_Chuong22_log.
RESTORE FILELISTONLY FROM DISK = @FileBackup;

RESTORE DATABASE [Demo_Chuong22_PhucHoi]
FROM DISK = @FileBackup
WITH MOVE N'Demo_Chuong22'     TO @FileData,
     MOVE N'Demo_Chuong22_log' TO @FileLog,
     RECOVERY, CHECKSUM, STATS = 10;
GO

-- ================================================================
-- CANH 08: CHUNG MINH KET QUA PHUC HOI
-- Nguon: 0 tai khoan. Ban phuc hoi: 3 tai khoan, tong 4.000.000.
-- TK001 van 1.500.000: thay doi COMMIT TRUOC backup da duoc luu lai.
-- ================================================================
USE master;
SELECT N'Bản bị xóa nhầm' AS BanDuLieu,
       COUNT(*) AS SoTaiKhoan, COALESCE(SUM(SoDu), 0) AS TongSoDu
FROM [Demo_Chuong22].dbo.TaiKhoan
UNION ALL
SELECT N'Bản phục hồi từ backup', COUNT(*), COALESCE(SUM(SoDu), 0)
FROM [Demo_Chuong22_PhucHoi].dbo.TaiKhoan;

SELECT MaTK, ChuTK, SoDu
FROM [Demo_Chuong22_PhucHoi].dbo.TaiKhoan ORDER BY MaTK;

IF (SELECT COUNT(*) FROM [Demo_Chuong22_PhucHoi].dbo.TaiKhoan) <> 3
   OR EXISTS
   (
       SELECT MaTK, ChuTK, SoDu FROM [Demo_Chuong22_PhucHoi].dbo.TaiKhoan
       EXCEPT
       SELECT * FROM (VALUES
           ('TK001', N'Nguyễn Văn An', CONVERT(DECIMAL(18,2), 1500000)),
           ('TK002', N'Trần Thị Bình', CONVERT(DECIMAL(18,2), 2000000)),
           ('TK003', N'Lê Minh Chi',   CONVERT(DECIMAL(18,2),  500000))
       ) AS Dung(MaTK, ChuTK, SoDu)
   )
    THROW 51015, N'Kết quả phục hồi chưa đúng dữ liệu tại mốc backup.', 1;

SELECT N'PHỤC HỒI THÀNH CÔNG - ĐÚNG DỮ LIỆU TẠI MỐC BACKUP' AS KetLuan;
GO
