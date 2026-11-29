# Cấu trúc dự án quản lý thuê xe

Nhóm N24DCCN019 sử dụng một kho mã cho hai môn. Giảng viên xem báo cáo và video tại thư mục môn tương ứng; tài liệu nghiệp vụ và phân công dùng chung ở docs.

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
│       └── demo/                     # Video hoàn chỉnh và mục lục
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
│       └── demo/                     # Video, script SQL và hướng dẫn chạy
├── docs/                             # Phân công, nghiệp vụ, cài đặt, Git, kiểm thử
└── README.md                         # Giữ rỗng theo lựa chọn của nhóm
```

## Mở và chạy

NetBeans mở thư mục OOP_QUAN_LY_THUE_XE/code. Lệnh Maven chạy tại thư mục này:

```powershell
.\mvnw.cmd javafx:run
```

Các lệnh Git chạy ở gốc kho mã. Cấu hình riêng được chuyển vào OOP_QUAN_LY_THUE_XE/code/config; không đưa mật khẩu lên Git. Sau khi pull, mỗi máy phải tự chuyển file cấu hình bị ignore tới vị trí mới. Không cần tạo lại database chỉ vì đổi thư mục.

## Tài liệu chính

- [Báo cáo OOP](../OOP_QUAN_LY_THUE_XE/docs/Bao_cao_do_an.docx)
- [Phân công và tỷ lệ đóng góp](phan-cong.md)
- [Nghiệp vụ](quy-tac-nghiep-vu.md)
- [Thiết kế dữ liệu](../CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/mo-ta-thiet-ke-du-lieu.md)
- [Báo cáo Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/BAO_CAO_Chuong22.docx)
- [Slide Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/SLIDE_Chuong22.pptx)
- [Video và script Chương 22](../CSDL_QUAN_LY_THUE_XE/P2_Chuong22_Database_Recovery_Techniques/demo/MOC_THOI_GIAN.md)
- [Video OOP và mốc thời gian](../OOP_QUAN_LY_THUE_XE/docs/demo/MOC_THOI_GIAN.md)
- [Hướng dẫn cài đặt](huong-dan-cai-dat.md)
- [Kiểm thử](kiem-thu-nghiep-vu.md)

Mô hình chia theo trách nhiệm. Các nhóm ui, service và repository cùng chạy trong ứng dụng JavaFX, kết nối SQL Server qua JDBC; chưa có máy chủ REST trung gian. Một bảng trong ERD không bắt buộc tương ứng một lớp Java. Công thức được tách ở service để kiểm thử mà không mở giao diện.
