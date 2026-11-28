# Chạy demo Chương 22 trên SQL Server

- [Script thực hành](DEMO_Chuong22.sql)
- [Video tám cảnh](DEMO_Chuong22_1_5x.mp4), dài 1 phút 59 giây, 1080p60, không tiếng
- [Mốc thời gian trong video](MOC_THOI_GIAN.md)
- [Kết quả kiểm thử đã lưu](KET_QUA_KIEM_TRA.json)

## Chuẩn bị và chạy

Mở SSMS và kết nối SQL Server bằng tài khoản có quyền tạo CSDL, BACKUP và RESTORE. Script dùng CSDL thực hành riêng, không chạy trên QUAN_LY_THUE_XE.

Chạy toàn bộ từng khối CẢNH theo thứ tự bên dưới, gồm các khai báo biến trong khối. Cảnh 00 chỉ chạy một lần cho mỗi bộ tên CSDL; cảnh 02 và 03 phải chạy trong cùng tab và cùng kết nối. Không đóng tab khi giao dịch đang mở.

| Cảnh | Thao tác | Kết quả cần đối chiếu |
|---|---|---|
| 00 | Tạo CSDL và dữ liệu thực hành | Chuẩn bị trước khi trình bày |
| 01 | Xem dữ liệu ban đầu | 3 tài khoản: 1.000.000 / 2.000.000 / 500.000; tổng 3.500.000 |
| 02 | Chuyển 300.000 đồng, chưa COMMIT | 700.000 / 2.300.000 / 500.000; giao dịch còn mở |
| 03 | ROLLBACK trong chính kết nối đó | Số dư trở lại ban đầu; giao dịch kết thúc |
| 04 | Nạp 500.000 đồng rồi COMMIT | 1.500.000 / 2.000.000 / 500.000; tổng 4.000.000 |
| 05 | Full backup và RESTORE VERIFYONLY | Backup thành công; chưa chạy cảnh xóa nếu bước này lỗi |
| 06 | Xóa dữ liệu rồi COMMIT | Bản nguồn còn 0 dòng |
| 07 | RESTORE WITH MOVE sang CSDL mới | Phục hồi thành công, không ghi đè bản nguồn |
| 08 | Đối chiếu hai CSDL | Bản nguồn 0 dòng; bản phục hồi 3 dòng, tổng 4.000.000 |

## Khi chạy lại hoặc gặp lỗi

Nếu CSDL đã tồn tại, tạo bản query mới rồi thay toàn bộ tiền tố Demo_Chuong22 bằng tên khác, chẳng hạn Demo_Chuong22_Lan2. Không xóa hoặc ghi đè CSDL cũ để chạy lại. Nếu cảnh 04 đã thực hiện và số dư đúng mốc thì tiếp tục cảnh 05, không nạp tiền lần nữa.

Backup được ghi tại máy chủ SQL Server. Khi lỗi đường dẫn hoặc quyền ghi, kiểm tra FileBackup và Messages cùng quyền của tài khoản dịch vụ; không chuyển sang cảnh xóa dữ liệu khi chưa có backup thành công. RESTORE VERIFYONLY không thay thế việc RESTORE thật và đối chiếu kết quả.

## Phạm vi minh họa

ROLLBACK hủy giao dịch chưa hoàn tất. Lệnh xóa ở cảnh 06 đã COMMIT nên không còn giao dịch đó để ROLLBACK. RESTORE phục hồi dữ liệu tại mốc full backup sang CSDL mới; bản nguồn vẫn rỗng.

Demo dùng recovery model SIMPLE và full backup. Demo không mô phỏng sập máy chủ, không cài đặt ARIES và chưa minh họa phục hồi theo thời điểm bằng chuỗi log backup. Kết quả trong JSON là lần kiểm thử đã lưu ngày 27/11/2026, không phải kết quả tự chạy lại trên máy người xem.
