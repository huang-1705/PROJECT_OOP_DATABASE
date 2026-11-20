# Kiến trúc và cấu trúc dự án

## 1 Kiến trúc tổng thể

Toàn bộ thư mục này là MỘT dự án JavaFX dùng chung cho Hoàng, Huy, Duy và Dũng. Không tạo bốn project Maven hoặc bốn thư mục main theo tên người. Mỗi người tạo file thuộc chức năng của mình trong các thư mục có sẵn, trên nhánh Git của mình.

Phạm vi đã chốt: hai giao diện khách hàng/nhân viên, một hợp đồng nhiều xe, giá thuê xe theo ngày 24 giờ có mức áp cho cả lượt và giảm tiền trả sớm theo nguyên ngày chưa dùng. Chi tiết phạm vi và cách vận hành nằm trong [yêu cầu](diagrams/mo-ta-thiet-ke-du-lieu.md) và [quy tắc nghiệp vụ](quy-tac-nghiep-vu.md); trách nhiệm từng người nằm trong [phân công](phan-cong.md).

### Sơ đồ kiến trúc bên trong ứng dụng

Dự án là ứng dụng desktop JavaFX, đã nối danh mục xe, xe/biểu giá, hồ sơ/đăng nhập, đặt/duyệt, giao/nhận, thu/hoàn và quyết toán qua JDBC. Giao diện dựng bằng Java trong `ui/`, dùng CSS chung; chưa dùng FXML. MainApp là ứng dụng tích hợp; các lớp Demo chỉ phục vụ thử riêng.

`KhachHangView` ghép ba tab khách: `DanhMucView` để chọn/đặt xe, `DonCuaToiView` để theo dõi đơn và `HoSoCaNhanView` để cập nhật hồ sơ. Gửi yêu cầu thành công mở đúng đơn vừa tạo. Đơn và hồ sơ nạp lại khi chuyển tab; quyền truy cập vẫn kiểm tra ở service. Nhân viên tiếp tục dùng `DonThueView` và `HoSoView`.

```mermaid
flowchart TB
    subgraph CLIENT["Ứng dụng Java trên máy khách"]
        UI["View: JavaFX bằng Java và CSS<br/>Khách hàng / Nhân viên"]
        C["Sự kiện trong ui/<br/>Nhận thao tác, đọc form, hiện kết quả"]
        S["Service<br/>Quyền, lịch, báo giá và duyệt đơn"]
        R["Repository<br/>Đọc/ghi SQL bằng JDBC"]
        M["Model<br/>Khách hàng, xe, biểu giá,<br/>đơn và chi tiết thuê"]
        UI --> C
        C --> S
        S --> R
        C -.-> M
        S -.-> M
        R -.-> M
    end
    R -->|"JDBC qua mạng Tailscale"| DB[("SQL Server trên máy chủ<br/>QUAN_LY_THUE_XE")]
```

Mũi tên liền bên trong ứng dụng thể hiện hướng gọi chính; kết quả/lỗi trả ngược lại bên gọi. Nét đứt thể hiện sử dụng model. Model không phải một bước bắt buộc ở giữa service và repository. Trách nhiệm và vị trí từng tầng được giải thích tại mục 4; ví dụ ghép màn hình và luồng thao tác tại mục 5.

### Sơ đồ triển khai trên các máy

Về triển khai, hệ thống dùng mô hình **client–server hai tầng**: ứng dụng JavaFX ở máy khách và SQL Server ở máy chủ. Các tầng controller/service/repository đều chạy bên trong ứng dụng máy khách, chưa có backend/API server riêng. Chia nhiều tầng trong code không có nghĩa mỗi tầng cần một máy chủ.

```mermaid
flowchart LR
    W["Máy Windows<br/>JavaFX + JDBC"]
    M["Máy macOS<br/>JavaFX + JDBC"]
    T["Mạng Tailscale"]
    D[("SQL Server trên máy Hoàng<br/>Database dùng chung")]
    W --> T
    M --> T
    T --> D
```

Máy Hoàng có thể vừa chạy SQL Server vừa chạy một bản ứng dụng. Máy chủ phải bật, có mạng và dịch vụ SQL Server hoạt động; Tailscale không vận hành database thay máy chủ. Hai view là hai nhóm màn hình theo vai trò trong cùng ứng dụng, dùng chung service/repository và database.

ACCOUNT xác định người sử dụng ứng dụng, SQL Login cấp quyền database và Tailscale cung cấp đường mạng. Với JDBC trực tiếp, người có quyền SQL rộng vẫn có thể thao tác ngoài JavaFX; kiến trúc hiện dành cho đồ án/demo nội bộ. Quyền khách/nhân viên và giới hạn mô hình được quy định trong tài liệu nghiệp vụ.

### Ba tên main không phải cùng một thứ

| Tên đang nói tới | Là gì | Có phải chứa toàn bộ bài không |
|---|---|---|
| Nhánh Git main | Một phiên bản mã nguồn được cả nhóm tích hợp/review | Không phải thư mục hay file; có thể chứa cả src, docs, database... |
| Thư mục src/main/ | Nơi chứa code và tài nguyên CHÍNH của ứng dụng theo quy ước Maven | Có code ứng dụng của cả bốn người, nhưng không chứa mọi tài liệu hay test |
| File MainApp.java | Lớp khởi chạy JavaFX, dựng cửa sổ đầu tiên và điều hướng theo phiên đăng nhập | Gọi các view; không dồn SQL và nghiệp vụ vào file này |

Ví dụ Duy đứng trên nhánh feature/duy-dat-nhieu-xe vẫn viết vào src/main/java và src/main/resources. Chữ main trong đường dẫn không yêu cầu Duy chuyển sang nhánh Git main. Nhánh thay đổi PHIÊN BẢN file, không phải một thư mục tên feature bên trong dự án.

### Đọc danh sách xe bằng JDBC

Chạy `vn.nhom.thuexe.MainApp` để dùng ứng dụng tích hợp, cấu hình tại `config/database.app.properties`. `tools.DemoXeDatabase` là demo chỉ đọc cũ, dùng `config/database.properties`. Điền theo file mẫu tương ứng; cấu hình có mật khẩu không đưa lên Git. Mở project từ thư mục có `pom.xml` để đường dẫn cấu hình và tài nguyên được tìm đúng.

`XeRepository.docTatCa()` đọc VEHICLE cùng CAR/MOTORBIKE và tạo đối tượng OTo/XeMay. Xe thiếu loại con hoặc thuộc cả hai loại làm thao tác đọc báo lỗi, không bị bỏ qua âm thầm. Kết nối, statement và kết quả được đóng sau khi đọc. Giao diện nạp dữ liệu nền, có nút nạp lại, phân biệt lỗi đọc với bảng rỗng. Dữ liệu cập nhật từ SSMS xuất hiện sau khi nạp lại.

`database/07_du_lieu_xe_mau.sql` thêm ba xe mẫu khi bảng xe rỗng; không chạy lại trên bảng đã có xe. `13_bieu_gia_mau.sql` bổ sung biểu giá mẫu, `15_khach_cua_hang_tai_xe_mau.sql` bổ sung khách/cửa hàng/tài xế DEMO và có query kiểm tra. MainApp dùng dữ liệu JDBC; các kho RAM chỉ thuộc demo cũ.

## 2 Thư mục gốc của dự án nằm ở đâu

Máy Hoàng đang dùng E:\Hoctap\Doan\quan-ly-thue-xe. Sau clone, máy các bạn thường có thư mục PROJECT_OOP_DATABASE. Tên khác nhau vẫn được; thư mục gốc là nơi chứa pom.xml, README.md và mvnw. Mở chính thư mục đó bằng IDE, chạy lệnh Maven tại đó; không mở riêng thư mục java/ rồi tạo project khác.

## 3 Cây thư mục

Các README nhỏ và file giữ thư mục trống được lược khỏi cây. Cấu hình có mật khẩu và `target/` là dữ liệu cục bộ, không được commit.

```text
quan-ly-thue-xe/
├── README.md                           Để trống
├── pom.xml                             JDK, thư viện và plugin Maven
├── mvnw                                Maven Wrapper: Mac/Linux
├── mvnw.cmd                            Maven Wrapper: Windows
├── .mvn/wrapper/                       Phiên bản và checksum Maven
├── .gitignore                          Loại file cục bộ khỏi Git
├── .gitattributes                      Quy ước xuống dòng
├── .git/                               Lịch sử Git cục bộ
│
├── config/                             Cấu hình khi chạy
│   ├── database.example.properties     Mẫu cho demo chỉ đọc
│   ├── database.app.example.properties Mẫu cho MainApp
│   └── *.properties cục bộ             Tài khoản riêng; không commit
│
├── database/                           Script SQL; không phải database thật
│   ├── README.md                       Để trống
│   ├── 01_*.sql … 15_*.sql             Cấu trúc, migration, dữ liệu mẫu và query
│   └── tests/                          SQL và script kiểm thử database riêng
│
├── docs/
│   ├── cau-truc-du-an.md               Kiến trúc và thư mục
│   ├── quy-tac-nghiep-vu.md             Điều kiện xử lý nghiệp vụ
│   ├── phan-cong.md                    Trách nhiệm và bàn giao
│   ├── huong-dan-git.md                Workflow nhóm
│   ├── huong-dan-cai-dat.md            Cài đặt và kiểm tra kết nối
│   ├── huong-dan-cai-dat.docx          Bản Word hướng dẫn cài đặt
│   └── diagrams/                      Ảnh/source ERD và hai file mô tả thiết kế
│
├── src/
│   ├── main/                          Phần ứng dụng; khác nhánh Git main
│   │   ├── java/vn/nhom/thuexe/        Package gốc vn.nhom.thuexe
│   │   │   ├── MainApp.java            Khởi chạy và điều hướng theo phiên
│   │   │   ├── config/                Code mở kết nối
│   │   │   │   └── KetNoiDatabase.java
│   │   │   ├── tools/                 Công cụ kiểm tra
│   │   │   │   └── TaoNhanVienNoiBo.java, DemoXeDatabase.java...
│   │   │   ├── model/                 Đối tượng nghiệp vụ
│   │   │   │   └── enums/             Vai trò, trạng thái...
│   │   │   ├── ui/                    Dựng giao diện và nhận sự kiện bằng Java
│   │   │   ├── controller/            Chỗ dành cho controller nếu cần tách sau
│   │   │   ├── service/               Nghiệp vụ và transaction
│   │   │   ├── repository/            SQL qua JDBC
│   │   │   └── exception/             Ngoại lệ khi cần
│   │   └── resources/vn/nhom/thuexe/
│   │       ├── view/                  Chỗ dành cho FXML; hiện chưa sử dụng
│   │       ├── css/                   Màu sắc, font, định dạng
│   │       └── images/                Ảnh và icon
│   └── test/java/vn/nhom/thuexe/
│       └── *Test.java                  Kiểm thử quy tắc, JDBC và JavaFX
│
└── target/                            Maven tự sinh; không commit
```

`vn/nhom/thuexe/` là đường dẫn gồm ba thư mục, được gộp trên một dòng cho dễ đọc. Chỉ sửa mã nguồn trong `src/`, không sửa kết quả build trong `target/`. `.gitkeep` chỉ giữ thư mục trống trong Git.

## 4 Chi tiết các thư mục Java theo một ví dụ

| Folder | Trả lời câu hỏi nào | Ví dụ file | Giới hạn trách nhiệm |
|---|---|---|---|
| model/ | Trong bài có đối tượng gì, mỗi đối tượng giữ dữ liệu/hành vi gì | Xe.java, HopDong.java, ChiTietHopDong.java | Không mặc định mỗi bảng đúng một lớp hoặc mọi lớp đều phải có bảng |
| model/enums/ | Những lựa chọn nào là một tập cố định | HinhThucThue.java, TrangThaiHopDong.java | Tên/trạng thái dùng chung phải thống nhất, không mỗi người viết một bộ |
| ui/ | Người dùng nhìn thấy gì và thao tác ra sao | DanhMucView.java, QuanLyXeView.java | Dựng JavaFX, đọc form, gọi service và hiển thị kết quả |
| controller/ | Nếu tách xử lý sự kiện khỏi view thì đặt ở đâu | Hiện chưa tách controller riêng | Không tạo file rỗng chỉ để đủ tầng |
| service/ | Yêu cầu có hợp lệ không và thực hiện theo quy tắc nào | XeService.java, BieuGiaService.java, DatThueService.java | Lịch, giá, quyền, trạng thái và transaction; không phụ thuộc Button/Alert |
| repository/ | Lấy/lưu dữ liệu ở SQL Server thế nào | XeRepository.java, DonThueRepository.java | PreparedStatement, đọc dòng thành model; không tự hiện hộp thoại |
| config/ | Kết nối được chuẩn bị như thế nào | KetNoiDatabase.java | Đọc file config và mở Connection mới |
| tools/ | Công cụ nội bộ và demo chạy riêng ở đâu | TaoNhanVienNoiBo.java, DemoXeDatabase.java | Không thay MainApp |
| exception/ | Thao tác bị từ chối vì quy tắc nào | BusinessException.java nếu nhóm chọn tên này | Tạo khi cần, không tạo hàng loạt file rỗng; không nuốt lỗi rồi trả thành công |

View nhận sự kiện rồi gọi service. Service dùng repository hoặc helper `repository.Database` để truy cập SQL; một số truy vấn hiện còn nằm trong service. Khi cập nhật nhiều bảng, service điều phối cùng transaction/Connection qua `Database.ghi`; repository không tự commit riêng. Tài nguyên JDBC được đóng sau dùng.

## 5 JavaFX Java và CSS ghép thành một màn hình như thế nào

Các file hiện dùng cho chức năng danh mục và đặt thuê:

```text
MainApp.java                Khởi chạy, đăng nhập và mở các view
ui/DanhMucView.java          Bố cục danh mục, bộ lọc và giỏ xe
ui/ChonKhachForm.java        Tìm/thêm khách khi nhân viên lập hộ
ui/NhanXeForm.java           Nhận tại cửa hàng hoặc địa chỉ tận nơi
service/DatThueService.java  Quyền, giá, lịch và điều kiện lưu/duyệt đơn
repository/DonThueRepository.java  Đọc đơn/chi tiết từ SQL Server
model/DonThue.java           Dữ liệu đơn dùng để hiển thị
resources/vn/nhom/thuexe/css/demo-xe.css  Màu, font và định dạng chung
ui/XuLyDonView.java          Biên bản, phụ phí, thu/hoàn và quyết toán từng đơn
ui/BaoCaoView.java           Dòng tiền, lịch thuê, xe quá hạn và công nợ
service/GiaoNhanService.java Giao/nhận, hủy xe chưa giao, chuyển tự lái một lần
service/ThanhToanService.java Sổ thu/hoàn, chống ghi lặp và điều chỉnh có gốc
service/QuyetToanService.java Tạm tính/chốt theo giá và biên bản đã lưu
service/TinhTienThue.java    Công thức giảm trả sớm, giảm chuyển và phí muộn
```

Luồng thao tác:

```text
Người dùng bấm nút JavaFX
    → Handler trong view đọc form
    → Service kiểm tra/xử lý nghiệp vụ
    → Repository dùng JDBC khi cần truy cập dữ liệu
    → SQL Server trả kết quả
    → Kết quả/lỗi được đưa lại view để hiện lên màn hình
```

Java dựng các control và layout như BorderPane, VBox, TilePane, ScrollPane. CSS dùng thuộc tính -fx- để định dạng, không xử lý nghiệp vụ. Ảnh/CSS nạp qua classpath, không ghi cứng ổ E: của Hoàng. Nếu sau này dùng FXML thì đó là lựa chọn tách bố cục, hiện chưa cần chuyển giao diện sang FXML.

MainApp đã khởi động giao diện khách; sau đăng nhập sẽ mở các tab tương ứng khách hoặc nhân viên. Các view xử lý sự kiện của màn hình mình và gọi chung service.

### Ví dụ nghiệp vụ cần nhiều bước

Khi nhân viên xác nhận booking hai xe, controller gửi yêu cầu đến service. Service kiểm tra quyền/trạng thái, điều phối cùng Connection/transaction để repository kiểm tra lại lịch từng xe/tài xế và ghi phân công/xác nhận. Nếu một xe xung đột hoặc một bước thất bại thì rollback toàn thao tác; không xác nhận dở xe còn lại. Chiến lược khóa/cô lập cần ngăn hai phiên cùng nhận lịch trùng, không chỉ đặt các lệnh trong transaction. Giá xe đã gửi được giữ theo nghiệp vụ.

`Ui.chay` chạy JDBC bằng Task nền để không chặn JavaFX Application Thread; callback cập nhật giao diện trên luồng JavaFX. Service trả dữ liệu/lỗi, không tự mở Alert.

## 6 Vì sao đường dẫn có vn nhom thuexe lặp hai lần

Trong java/, đường dẫn vn/nhom/thuexe/service/BaoGiaService.java tương ứng package vn.nhom.thuexe.service; file Java phải khai báo đúng package. Các folder vn, nhom, thuexe ghép thành tên tổ chức mã nguồn, không chia theo người và không chứa ba ứng dụng khác nhau.
Trong resources/, tiền tố vn/nhom/thuexe chỉ là cách tổ chức tài nguyên nhóm đang dùng. Nó không biến file FXML thành package Java và không yêu cầu chép file .java sang đó. Cùng tên tiền tố giúp nhóm thống nhất vị trí tìm tài nguyên. Khi chạy, Maven đưa code đã biên dịch và tài nguyên vào classpath.
Trong test/java/, dùng tên package tương ứng để dễ tìm phần được kiểm tra. QuyTacTest kiểm tra quy tắc, JdbcNghiepVuTest kiểm tra database và GiaoDienTest thao tác JavaFX trên database thử.

## 7 Hai thư mục config khác nhau

| Đường dẫn | Loại nội dung | Đưa Git không |
|---|---|---|
| config/database.example.properties ở gốc | File mẫu tên cấu hình, không mật khẩu thật | Có |
| config/database.properties ở gốc | File riêng chứa URL/tài khoản SQL của người chạy | Không |
| config/database.app.example.properties ở gốc | Mẫu cấu hình MainApp | Có |
| config/database.app.properties ở gốc | SQL Login cục bộ dùng cho MainApp | Không |
| src/main/java/vn/nhom/thuexe/config/ | Code Java đọc cấu hình và mở kết nối | Có |

Không chuyển mật khẩu vào resources. KetNoiDatabase đọc cấu hình tính từ thư mục làm việc; MainApp dùng `app.db.config`, demo chỉ đọc dùng `db.config` nếu cần chỉ định file khác. Nếu thiếu cấu hình thì tạo từ bản mẫu, không hardcode mật khẩu vào Java.

## 8 Phối hợp giữa các thành viên

Mỗi người tạo Java/CSS theo chức năng được giao, dùng chung model/service và phiên đăng nhập. Không tạo bản sao cùng một khái niệm theo tên thành viên. File chung như pom.xml, MainApp, CSS và enum cần phối hợp trước khi sửa. Phạm vi và giao kèo chi tiết xem [phan-cong.md](phan-cong.md).

## 9 Cách tự tạo file đúng vị trí

1. Mở project Maven hiện có và tạo nhánh theo nhiệm vụ; không tạo New Project khác.
2. Xác định mình đang tạo Java, FXML, CSS hay SQL. Java đặt trong src/main/java; FXML/CSS/ảnh đặt trong resources; SQL đặt trong database; test đặt trong src/test/java.
3. Với Java, chọn package đúng trong IDE rồi New Java Class; ví dụ lớp trong service có package vn.nhom.thuexe.service. Không viết code ứng dụng bên trong src/test vì ở đó dành cho kiểm thử.
4. Với FXML, tạo dưới resources/.../view, gắn Controller bằng đúng tên package/lớp và thống nhất đường dẫn nạp. Tự tạo file khi bắt đầu triển khai, không cần lead tạo sẵn tất cả file rỗng.
5. Chạy build và các kiểm tra phù hợp, đọc git diff rồi gửi PR. git diff cần phản ánh file src/database/docs có chủ đích, không phải file sửa trong target hoặc mật khẩu cá nhân.

Ví dụ tìm nhanh: muốn đổi màu nút → css; muốn xử lý sự kiện nút → ui; muốn đổi quy tắc tính giá → service; muốn đổi câu truy vấn → repository hoặc truy vấn đang dùng trong service; muốn thêm thuộc tính → model và thiết kế dữ liệu liên quan; muốn đổi cấu trúc bảng → script database theo quy trình duyệt.

## 10 Database và mã nguồn

SQL Server trên máy Hoàng chứa QUAN_LY_THUE_XE. Thư mục database/ chỉ chứa script dựng và cập nhật. Commit/pull script không tự chạy SQL; nhánh Git cũng không tạo database riêng. Nếu hai nhánh cùng dùng database chung, sửa schema của một nhánh có thể ảnh hưởng nhánh kia.

SQL Server host qua Tailscale: 100.117.170.89, cổng 1433 theo cấu hình hiện tại; cần xác minh khi đổi máy. SSMS dùng host,port; JDBC dùng jdbc:sqlserver://host:port. Tài khoản riêng từng người, User Mapping vào đúng database, quyền đọc/ghi không đồng nghĩa quyền tạo bảng. Mac không cần cài SQL Server engine nếu dùng server chung.

## 11 Quy ước kỹ thuật khi lập trình

Đơn vị tiền, múi giờ, quyền hai giao diện, lịch thuê, giá và quyết toán được quy định tại [quy-tac-nghiep-vu.md](quy-tac-nghiep-vu.md). Phần này chỉ hướng dẫn cách biểu diễn trong code:

- Tiền dùng BigDecimal trong Java và DECIMAL trong SQL, không dùng float/double cho số tiền.
- Ngày giờ nghiệp vụ dùng kiểu Java phù hợp và DATETIME2; áp dụng thống nhất múi giờ được quy định trong nghiệp vụ.
- Văn bản tiếng Việt dùng NVARCHAR; file mã nguồn/tài liệu dùng UTF-8.
- Nạp FXML/ảnh bằng classpath, không ghép đường dẫn riêng của một máy vào code. Không ghi cứng classifier win cho JavaFX vì nhóm có Mac.
- Truy vấn có dữ liệu đầu vào dùng PreparedStatement. Mở Connection cho từng thao tác và đóng bằng try-with-resources; không dùng một Connection static cho toàn ứng dụng.
- Khi nhiều repository cùng thực hiện một nghiệp vụ, service điều phối cùng Connection/transaction; không commit riêng từng phần.
- Không đặt mật khẩu trong Java hoặc resources. Chỉ chia sẻ file cấu hình mẫu; không cấp sysadmin/db_owner để chữa lỗi kết nối.
- Hai giao diện gọi cùng service, không tạo hai thuật toán giá/lịch. Khi tích hợp thêm màn hình, dùng các view Java hiện có làm bố cục chung.

## 12 Tài liệu liên quan

Quyền của hai giao diện và quy tắc dùng chung nằm tại [quy-tac-nghiep-vu.md](quy-tac-nghiep-vu.md), mục NV01 và NV18. Phạm vi bàn giao, người phụ trách và phần phối hợp nằm tại [phan-cong.md](phan-cong.md). Thực thể và quan hệ được mô tả trong [mo-ta-thiet-ke-du-lieu.md](diagrams/mo-ta-thiet-ke-du-lieu.md).

## Lưu ý đơn vị giá khi triển khai

Giá xe trong MainApp và SQL tính theo ngày 24 giờ; xem NV10/NV14/NV16 trong [quy tắc nghiệp vụ](quy-tac-nghiep-vu.md). BOOKING_DETAIL giữ số ngày, đơn giá và tỷ lệ đã chốt. Phụ thu tài xế mặc định 20% tiền xe; phí muộn theo giờ là khoản riêng. Đổi biểu giá không áp lại cho đơn đã gửi. Khoản giảm được lưu khi chốt; PAYMENT chỉ ghi tiền thực đã thu/hoàn. `Database.docNhatQuan` đọc đối soát trong cùng transaction với khóa chia sẻ; thao tác ghi dùng khóa độc quyền.
