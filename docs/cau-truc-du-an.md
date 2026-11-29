# Cấu trúc dự án quản lý thuê xe

Nhóm N24DCCN019 sử dụng một kho mã cho hai môn. Giảng viên xem báo cáo và video tại thư mục môn tương ứng; hướng dẫn cài đặt và cấu trúc dự án nằm trong docs.

```text
quan-ly-thue-xe/
├── OOP_QUAN_LY_THUE_XE/
│   ├── code/                         # Mở project Maven tại đây
│   │   ├── pom.xml, mvnw, mvnw.cmd, .mvn/
│   │   ├── config/                   # Mẫu cấu hình; bí mật chỉ lưu cục bộ
│   │   └── src/
│   │       ├── main/java/vn/nhom/thuexe/
│   │       │   ├── MainApp.java
│   │       │   ├── model/            # Đối tượng, record và enum
│   │       │   ├── service/          # Nghiệp vụ, kiểm tra, xác thực, tính tiền
│   │       │   ├── repository/       # JDBC, truy vấn và ánh xạ dữ liệu
│   │       │   ├── ui/               # JavaFX, biểu mẫu và điều hướng
│   │       │   ├── config/           # Đọc cấu hình kết nối
│   │       │   └── tools/            # Khởi tạo nhân viên nội bộ
│   │       ├── main/resources/       # CSS và QR
│   │       └── test/java/            # Kiểm thử đơn vị, JDBC và giao diện
│   └── docs/
│       ├── Bao_cao_do_an.docx
│       ├── N24DCCN019.pdf
│       ├── so-do-lop-uml.svg
│       └── demo/                     # README xem video theo chức năng
├── CSDL_QUAN_LY_THUE_XE/
│   ├── P1_THIET_KE_ERD/
│   │   ├── erd.png, quan-ly-thue-xe-ERD.drawio.svg
│   │   ├── mo-ta-thiet-ke-du-lieu.md, noi-dung-erd.md
│   │   └── SQL/
│   │       ├── *.sql                 # Khởi tạo bảng, quyền và dữ liệu nền
│   │       ├── migrations/           # Nâng cấp schema theo thứ tự
│   │       ├── kiem_tra/             # Query kiểm tra xe, giá và toàn vẹn
│   │       └── tests/                # Bộ chạy và dữ liệu kiểm thử riêng
│   │           └── ho_tro/           # Dọn dữ liệu thử; không phải bước cài đặt
│   └── P2_Chuong22_Database_Recovery_Techniques/
│       ├── BAO_CAO_Chuong22.docx
│       ├── N24DCCN019.pdf
│       ├── SLIDE_Chuong22.pptx
│       └── demo/                     # README xem video, bản MP4 và script SQL
├── docs/                             # Hướng dẫn cài đặt và cấu trúc dự án
└── README.md                         # Đường dẫn báo cáo, mã nguồn và demo
```

## Mở và chạy

NetBeans mở thư mục OOP_QUAN_LY_THUE_XE/code. Lệnh Maven chạy tại thư mục này:

```powershell
.\mvnw.cmd javafx:run
```

Các lệnh Git chạy ở gốc kho mã. Cấu hình riêng được chuyển vào OOP_QUAN_LY_THUE_XE/code/config; không đưa mật khẩu lên Git. Sau khi pull, mỗi máy phải tự chuyển file cấu hình bị ignore tới vị trí mới. Không cần tạo lại database chỉ vì đổi thư mục.

## Tài liệu chính

- [Hướng dẫn cài đặt và chạy](huong-dan-cai-dat.md)

- [Báo cáo OOP](../OOP_QUAN_LY_THUE_XE/docs/Bao_cao_do_an.docx)
- [Thiết kế dữ liệu](../CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/mo-ta-thiet-ke-du-lieu.md)
- [Báo cáo Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/BAO_CAO_Chuong22.docx)
- [Slide Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/SLIDE_Chuong22.pptx)
- [Video và script Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/demo/README.md)
- [Video OOP theo chức năng](../OOP_QUAN_LY_THUE_XE/docs/demo/README.md)

Mô hình chia theo trách nhiệm. Các nhóm ui, service và repository cùng chạy trong ứng dụng JavaFX, kết nối SQL Server qua JDBC; chưa có máy chủ REST trung gian. Một bảng trong ERD không bắt buộc tương ứng một lớp Java. Công thức được tách ở service để kiểm thử mà không mở giao diện.


## Hồ sơ nghiệm thu bổ sung

- `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/BAO_CAO_P1_THIET_KE_ERD.docx` và `N24DCCN019.pdf`: báo cáo ERD, lược đồ quan hệ và chuẩn hóa. Bản Markdown cùng tên phục vụ đọc trực tiếp trên GitHub.
- `quan-ly-thue-xe-ERD.drawio`: nguồn chỉnh sửa, trang ERD_V2 mở trước; trang Luu_tru_gia_theo_gio chỉ lưu trữ. SVG và PNG giữ cùng nguồn nhúng.
- `OOP_QUAN_LY_THUE_XE/docs/KET_QUA_KIEM_THU.md`: kết quả kiểm thử hiện hành.
- Mỗi thư mục slide có thêm PDF để đọc khi máy không có PowerPoint hoặc thiếu font gốc.
