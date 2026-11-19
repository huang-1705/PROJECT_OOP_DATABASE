# Kiến trúc và cấu trúc dự án

## 1 Kiến trúc tổng thể

Toàn bộ thư mục này là MỘT dự án JavaFX dùng chung cho Hoàng, Huy, Duy và Dũng. Không tạo bốn project Maven hoặc bốn thư mục main theo tên người. Mỗi người tạo file thuộc chức năng của mình trong các thư mục có sẵn, trên nhánh Git của mình.

Phạm vi đã chốt: hai giao diện khách hàng/nhân viên, một hợp đồng nhiều xe, giá thuê xe theo ngày 24 giờ có mức áp cho cả lượt và giảm tiền trả sớm theo nguyên ngày chưa dùng. Chi tiết phạm vi và cách vận hành nằm trong [yêu cầu](diagrams/mo-ta-thiet-ke-du-lieu.md) và [quy tắc nghiệp vụ](quy-tac-nghiep-vu.md); trách nhiệm từng người nằm trong [phân công](phan-cong.md).

### Sơ đồ kiến trúc bên trong ứng dụng

Dự án là ứng dụng desktop JavaFX, tổ chức mã nguồn theo các tầng. Đây là kiến trúc để nhóm triển khai; hiện chỉ có bộ khung thư mục và Maven, chưa có mã Java hoặc script SQL.

```mermaid
flowchart TB
    subgraph CLIENT["Ứng dụng Java trên máy khách"]
        UI["View: JavaFX, FXML và CSS<br/>Khách hàng / Nhân viên"]
        C["Controller<br/>Nhận thao tác, đọc form, hiện kết quả"]
        S["Service<br/>Quyền, lịch, báo giá,<br/>giao nhận và quyết toán"]
        R["Repository<br/>Đọc/ghi SQL bằng JDBC"]
        M["Model<br/>Khách hàng, xe, booking,<br/>chi tiết thuê, giao dịch tiền"]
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
| File MainApp.java | Lớp khởi chạy JavaFX, dựng cửa sổ đầu tiên và điều hướng ban đầu | Không; không dồn CRUD, SQL, giá tiền vào file này. File chưa được viết |

Ví dụ Duy đứng trên nhánh feature/duy-dat-nhieu-xe vẫn viết vào src/main/java và src/main/resources. Chữ main trong đường dẫn không yêu cầu Duy chuyển sang nhánh Git main. Nhánh thay đổi PHIÊN BẢN file, không phải một thư mục tên feature bên trong dự án.

### Đọc danh sách xe bằng JDBC

Chạy `vn.nhom.thuexe.tools.DemoXeDatabase` để đọc xe thật từ SQL Server. Điền `db.url`, `db.user`, `db.password` trong `config/database.properties` theo file mẫu; cấu hình cục bộ không đưa lên Git. Mở project từ thư mục có `pom.xml` để đường dẫn cấu hình và tài nguyên được tìm đúng.

`XeRepository.docTatCa()` đọc VEHICLE cùng CAR/MOTORBIKE và tạo đối tượng OTo/XeMay. Xe thiếu loại con hoặc thuộc cả hai loại làm thao tác đọc báo lỗi, không bị bỏ qua âm thầm. Kết nối, statement và kết quả được đóng sau khi đọc. Giao diện nạp dữ liệu nền, có nút nạp lại, phân biệt lỗi đọc với bảng rỗng. Dữ liệu cập nhật từ SSMS xuất hiện sau khi nạp lại.

`database/07_du_lieu_xe_mau.sql` thêm ba xe mẫu khi bảng xe rỗng, ghi cha/con trong cùng transaction; không chạy lại trên bảng đã có xe. `database/02_kiem_tra_xe.sql` dùng để kiểm tra dữ liệu và ràng buộc. Demo JDBC chỉ xem/lọc xe; demo đặt thuê của Duy vẫn là dữ liệu RAM và giá mẫu.

## 2 Thư mục gốc của dự án nằm ở đâu

Máy Hoàng đang dùng E:\Hoctap\Doan\quan-ly-thue-xe. Sau clone, máy các bạn thường có thư mục PROJECT_OOP_DATABASE. Tên khác nhau vẫn được; thư mục gốc là nơi chứa pom.xml, README.md và mvnw. Mở chính thư mục đó bằng IDE, chạy lệnh Maven tại đó; không mở riêng thư mục java/ rồi tạo project khác.

## 3 Cây thư mục

Các README nhỏ và file giữ thư mục trống được lược khỏi cây. Hiện chưa có lớp Java; các thư mục chỉ giữ cấu trúc để triển khai. `database.properties` và `target/` là dữ liệu cục bộ, không được commit.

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
│   ├── database.example.properties     Mẫu dùng chung
│   └── database.properties             Tài khoản riêng; không commit
│
├── database/                           Script SQL; không phải database thật
│   ├── README.md                       Để trống
│   └── migrations/                     Script thay đổi cấu trúc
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
│   │   │   ├── config/                Code mở kết nối
│   │   │   │   └── DatabaseConnection.java (dự kiến)
│   │   │   ├── tools/                 Công cụ kiểm tra
│   │   │   │   └── DatabaseCheck.java (dự kiến)
│   │   │   ├── model/                 Đối tượng nghiệp vụ
│   │   │   │   └── enums/             Vai trò, trạng thái...
│   │   │   ├── controller/            Nhận thao tác giao diện
│   │   │   ├── service/               Nghiệp vụ và transaction
│   │   │   ├── repository/            SQL qua JDBC
│   │   │   └── exception/             Ngoại lệ khi cần
│   │   └── resources/vn/nhom/thuexe/
│   │       ├── view/                  FXML: bố cục màn hình
│   │       ├── css/                   Màu sắc, font, định dạng
│   │       └── images/                Ảnh và icon
│   └── test/java/vn/nhom/thuexe/
│       └── service/                   Kiểm thử nghiệp vụ
│
└── target/                            Maven tự sinh; không commit
```

`vn/nhom/thuexe/` là đường dẫn gồm ba thư mục, được gộp trên một dòng cho dễ đọc. Chỉ sửa mã nguồn trong `src/`, không sửa kết quả build trong `target/`. `.gitkeep` chỉ giữ thư mục trống trong Git.

## 4 Chi tiết các thư mục Java theo một ví dụ

| Folder | Trả lời câu hỏi nào | Ví dụ file nhóm sẽ tạo | Giới hạn trách nhiệm |
|---|---|---|---|
| model/ | Trong bài có đối tượng gì, mỗi đối tượng giữ dữ liệu/hành vi gì | Xe.java, HopDong.java, ChiTietHopDong.java | Không mặc định mỗi bảng đúng một lớp hoặc mọi lớp đều phải có bảng |
| model/enums/ | Những lựa chọn nào là một tập cố định | HinhThucThue.java, TrangThaiHopDong.java | Tên/trạng thái dùng chung phải thống nhất, không mỗi người viết một bộ |
| controller/ | Người dùng bấm nút/nhập form thì phản ứng thế nào | DatThueController.java | Đọc form, gọi service, hiển thị kết quả; không viết SQL hoặc mọi quy tắc tại đây |
| service/ | Yêu cầu này có hợp lệ không và thực hiện theo quy tắc nào | HopDongService.java, BaoGiaService.java | Lịch, giá, quyền, trạng thái và transaction; không phụ thuộc Button/Alert |
| repository/ | Lấy/lưu dữ liệu ở SQL Server thế nào | HopDongRepository.java | PreparedStatement, đọc dòng thành model; không tự quyết giá hay hiển thị hộp thoại |
| config/ | Kết nối được chuẩn bị như thế nào | DatabaseConnection.java dự kiến | Đọc file config và mở Connection mới; không giữ Connection static cho mọi thao tác |
| tools/ | Làm sao kiểm tra hạ tầng trước khi viết chức năng | DatabaseCheck.java dự kiến | Chỉ xác minh driver/kết nối; không phải MainApp hay màn hình đồ án |
| exception/ | Thao tác bị từ chối vì quy tắc nào | BusinessException.java nếu nhóm chọn tên này | Tạo khi cần, không tạo hàng loạt file rỗng; không nuốt lỗi rồi trả thành công |

Controller gọi service; service gọi repository. Service có thể thực hiện tính toán trong bộ nhớ mà không cần repository, ví dụ kiểm tra công thức giá với dữ liệu giả. Khi một nghiệp vụ cập nhật nhiều bảng, service điều phối cùng transaction/Connection; repository không tự commit riêng làm lưu nửa chừng. Caller phải đóng tài nguyên sau dùng.

## 5 Java FXML CSS và ảnh ghép thành một màn hình như thế nào

Ví dụ chức năng khách gửi yêu cầu thuê nhiều xe do Duy phụ trách; những file dưới đây CHƯA có, chỉ minh họa nơi sẽ viết:

```text
src/main/resources/vn/nhom/thuexe/view/dat-thue-view.fxml
    Bố cục màn hình: bảng xe đã chọn, giờ nhận/trả, nút Gửi yêu cầu
src/main/resources/vn/nhom/thuexe/css/app.css
    Màu nút, font, khoảng cách và trạng thái hiển thị
src/main/java/vn/nhom/thuexe/controller/DatThueController.java
    Nhận sự kiện Gửi yêu cầu, đọc form và gọi HopDongService
src/main/java/vn/nhom/thuexe/service/HopDongService.java
    Kiểm tra người đặt, danh sách xe và điều kiện trước khi lưu yêu cầu
src/main/java/vn/nhom/thuexe/repository/HopDongRepository.java
    Thực hiện SQL cần thiết theo transaction đã thống nhất
src/main/java/vn/nhom/thuexe/model/HopDong.java
src/main/java/vn/nhom/thuexe/model/ChiTietHopDong.java
    Các đối tượng biểu diễn hợp đồng và từng xe được chọn
```

Luồng thao tác:

```text
Người dùng bấm nút trên FXML
    → Controller nhận thao tác
    → Service kiểm tra/xử lý nghiệp vụ
    → Repository dùng JDBC khi cần truy cập dữ liệu
    → SQL Server trả kết quả
    → Kết quả/lỗi được đưa lại Controller để hiện lên màn hình
```

FXML không tự lưu database, CSS không xử lý nghiệp vụ và SQL Server không biết nút JavaFX nào vừa được bấm. CSS JavaFX thường dùng thuộc tính -fx-; không chép mọi CSS website rồi coi là tương thích. Ảnh/FXML/CSS phải được nạp qua đường dẫn tài nguyên phù hợp, không ghi cứng ổ E: của Hoàng.

MainApp.java sau này khởi động JavaFX và mở màn hình đầu tiên. Chưa có MainApp/FXML thì DatabaseCheck chạy được vẫn chưa có giao diện ứng dụng. MainApp không thay Controller của từng màn hình.

### Ví dụ nghiệp vụ cần nhiều bước

Khi nhân viên xác nhận booking hai xe, controller gửi yêu cầu đến service. Service kiểm tra quyền/trạng thái, điều phối cùng Connection/transaction để repository kiểm tra lại lịch từng xe/tài xế và ghi phân công/xác nhận. Nếu một xe xung đột hoặc một bước thất bại thì rollback toàn thao tác; không xác nhận dở xe còn lại. Chiến lược khóa/cô lập cần ngăn hai phiên cùng nhận lịch trùng, không chỉ đặt các lệnh trong transaction. Giá xe đã gửi được giữ theo nghiệp vụ.

Khi triển khai JavaFX, JDBC và thao tác chờ lâu cần chạy bằng tác vụ nền phù hợp để không chặn JavaFX Application Thread; chỉ cập nhật thành phần giao diện trên luồng JavaFX. Service trả dữ liệu/lỗi, không tự mở Alert. Đây là hướng triển khai, chưa phải chức năng đã viết.

## 6 Vì sao đường dẫn có vn nhom thuexe lặp hai lần

Trong java/, đường dẫn vn/nhom/thuexe/service/BaoGiaService.java tương ứng package vn.nhom.thuexe.service; file Java phải khai báo đúng package. Các folder vn, nhom, thuexe ghép thành tên tổ chức mã nguồn, không chia theo người và không chứa ba ứng dụng khác nhau.
Trong resources/, tiền tố vn/nhom/thuexe chỉ là cách tổ chức tài nguyên nhóm đang dùng. Nó không biến file FXML thành package Java và không yêu cầu chép file .java sang đó. Cùng tên tiền tố giúp nhóm thống nhất vị trí tìm tài nguyên. Khi chạy, Maven đưa code đã biên dịch và tài nguyên vào classpath.
Trong test/java/, dùng tên package tương ứng để dễ tìm phần được kiểm tra. BaoGiaServiceTest.java (sẽ viết) kiểm tra BaoGiaService.java, không phải bản sao của service và không phải màn hình khách sử dụng.

## 7 Hai thư mục config khác nhau

| Đường dẫn | Loại nội dung | Đưa Git không |
|---|---|---|
| config/database.example.properties ở gốc | File mẫu tên cấu hình, không mật khẩu thật | Có |
| config/database.properties ở gốc | File riêng chứa URL/tài khoản SQL của người chạy | Không |
| src/main/java/vn/nhom/thuexe/config/ | Code Java đọc cấu hình và mở kết nối | Có |

Không chuyển mật khẩu vào resources vì tài nguyên có thể được đóng gói chung ứng dụng. DatabaseConnection dự kiến đọc config/database.properties tính từ thư mục làm việc; chạy từ gốc chứa pom.xml hoặc chỉ định db.config theo hướng dẫn cài đặt. Nếu thiếu file thì tạo từ bản mẫu, không sửa Java để hardcode mật khẩu.

## 8 Phối hợp giữa các thành viên

Mỗi người tạo Java và FXML/CSS theo chức năng được giao, dùng chung model/service đã thống nhất. Không tạo bản sao cùng một khái niệm theo tên thành viên. File chung như pom.xml, MainApp, CSS và enum cần phối hợp người điều phối trước khi sửa. Phạm vi và giao kèo chi tiết xem [phan-cong.md](phan-cong.md).

## 9 Cách tự tạo file đúng vị trí

1. Mở project Maven hiện có và tạo nhánh theo nhiệm vụ; không tạo New Project khác.
2. Xác định mình đang tạo Java, FXML, CSS hay SQL. Java đặt trong src/main/java; FXML/CSS/ảnh đặt trong resources; SQL đặt trong database; test đặt trong src/test/java.
3. Với Java, chọn package đúng trong IDE rồi New Java Class; ví dụ lớp trong service có package vn.nhom.thuexe.service. Không viết code ứng dụng bên trong src/test vì ở đó dành cho kiểm thử.
4. Với FXML, tạo dưới resources/.../view, gắn Controller bằng đúng tên package/lớp và thống nhất đường dẫn nạp. Tự tạo file khi bắt đầu triển khai, không cần lead tạo sẵn tất cả file rỗng.
5. Chạy build và các kiểm tra phù hợp, đọc git diff rồi gửi PR. git diff cần phản ánh file src/database/docs có chủ đích, không phải file sửa trong target hoặc mật khẩu cá nhân.

Ví dụ tìm nhanh: muốn đổi màu nút → css; muốn xử lý sự kiện nút → controller; muốn đổi quy tắc tính giá → service; muốn đổi câu truy vấn → repository; muốn thêm dữ liệu của đối tượng → model và thiết kế dữ liệu liên quan; muốn đổi cấu trúc bảng → script database theo quy trình duyệt.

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
- Hai giao diện gọi cùng service, không tạo hai thuật toán giá/lịch. Có thể tổ chức FXML dưới view/khach-hang/, view/nhan-vien/, view/chung/ khi triển khai; đây là vị trí gợi ý, chưa phải màn hình đã có.

## 12 Tài liệu liên quan

Quyền của hai giao diện và quy tắc dùng chung nằm tại [quy-tac-nghiep-vu.md](quy-tac-nghiep-vu.md), mục NV01 và NV18. Phạm vi bàn giao, người phụ trách và phần phối hợp nằm tại [phan-cong.md](phan-cong.md). Thực thể và quan hệ được mô tả trong [mo-ta-thiet-ke-du-lieu.md](diagrams/mo-ta-thiet-ke-du-lieu.md).

## Lưu ý đơn vị giá khi triển khai

Từ 10/11/2026, giá xe chuyển sang ngày 24 giờ; xem NV10/NV14/NV16 trong [quy tắc nghiệp vụ](quy-tac-nghiep-vu.md). Lịch và biên bản vẫn lưu ngày giờ chính xác. Các lớp và script hiện còn trường giá giờ cần được chuyển đổi qua thay đổi riêng; sửa Markdown không tự cập nhật Java/SQL. Phụ thu có tài xế bằng 20% tiền xe, không tính theo giờ phục vụ; phụ phí muộn theo giờ vẫn riêng. Chính sách mới cần đồng bộ snapshot Java/SQL; không tự áp lại cho đơn cũ. Không đổi đồng loạt mọi tên chứa “giờ” sang “ngày”.
