# Kết quả kiểm thử ngày 29/11/2026

Môi trường nghiệm thu: Windows, JDK 21, Maven Wrapper, SQL Server qua JDBC. Bản sửa được kiểm tra tại checkout riêng dựa trên main `1b75dea`.

## Kết quả

**69 ca đạt; 0 thất bại, 0 lỗi, 0 bỏ qua.**

| Lớp kiểm thử | Số ca đạt |
| --- | ---: |
| GiaoDienTest | 1 |
| GiaoNhanJdbcTest | 15 |
| JdbcNghiepVuTest | 25 |
| MatKhauTest | 1 |
| QuyTacTest | 6 |
| PhienDangNhapBaoMatTest | 5 |
| TinhTienThueTest | 7 |
| CanhBaoGiayPhepTest | 5 |
| HoSoViewTimKiemTest | 4 |

## Cách chạy lại

Từ gốc repository, chạy bằng PowerShell trên Windows có SQL Server và quyền tạo database kiểm thử:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/tests/chay_kiem_tra.ps1 -GiaoDien
```

Script dùng Windows Authentication (`sqlcmd -S localhost -E`); tài khoản chạy cần quyền tạo/xóa database và login kiểm thử trên SQL Server cục bộ. Bộ chạy tạo database/login kiểm thử riêng và dọn trong `finally`; không trỏ cấu hình kiểm thử ghi vào database dùng chung. Kết quả XML được Maven tạo tại `OOP_QUAN_LY_THUE_XE/code/target/surefire-reports`.

## Các trường hợp được bổ sung trong bản sửa

- Khách gửi yêu cầu thiếu phương thức cọc: trả lỗi nghiệp vụ, không phát sinh NullPointerException.
- Khách chọn chuyển khoản, đồng ý điều khoản và gửi đơn: lưu CHO_DUYET, lưu lựa chọn cọc; không tự tạo giao dịch thu tiền.
- Nhân viên lập hộ: vẫn dùng quy trình đề xuất/chấp thuận điều khoản theo quyền.
- Java từ chối phụ thu tài xế khác 20%; SQL từ chối tỷ lệ biểu giá khác 20. Snapshot chỉ nhận 0 hoặc 20 cho tự lái/có tài xế.
- Kiểm thử giao diện thực hiện bước chọn phương thức cọc và đồng ý điều khoản trước khi chờ đơn được tạo.
- Bộ SQL kiểm tra migration 07, 08 và 09 chạy lặp an toàn; kiểm tra ràng buộc và dữ liệu khởi tạo không tạo sẵn đơn thuê.

## Giới hạn và triển khai

Đã chạy giao diện trên Windows; chưa xác nhận macOS, tải lớn, GPS hoặc thanh toán ngân hàng tự động. QR chỉ hướng dẫn chuyển khoản; nhân viên vẫn đối soát. Ảnh xe giữ ô chưa có ảnh theo lựa chọn của nhóm.

Migration `SQL/migrations/09_phu_thu_tai_xe_20.sql` chưa áp dụng lên database nhóm trong lần kiểm thử này. Quản trị viên cần chạy sau khi tích hợp. Nếu có tỷ lệ lịch sử khác chính sách, migration dừng để đối soát, không tự sửa giá đã chốt.
