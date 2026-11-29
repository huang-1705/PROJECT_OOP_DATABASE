# Hướng dẫn cài đặt và kết nối công cụ

Kho mã gồm OOP_QUAN_LY_THUE_XE (code và tài liệu OOP), CSDL_QUAN_LY_THUE_XE (P1 thiết kế/SQL và P2 Chương 22), docs (tài liệu chung). Mở Maven trong OOP_QUAN_LY_THUE_XE/code; dùng hướng dẫn Markdown hiện hành.

Các đường dẫn bắt đầu bằng OOP_QUAN_LY_THUE_XE/code/ hoặc CSDL_QUAN_LY_THUE_XE/ được tính từ gốc Git. Lệnh Maven và ứng dụng chạy với thư mục làm việc OOP_QUAN_LY_THUE_XE/code/.

## 1 Mục tiêu và phiên bản dùng chung

Đọc theo thứ tự để clone dự án, build bằng Java 21 và kiểm tra JDBC vào QUAN_LY_THUE_XE. Hoàng quản lý máy chủ; Huy, Duy, Dũng chỉ cần công cụ phía máy khách. Windows dùng NetBeans hoặc VS Code; Mac dùng VS Code hoặc IDE hỗ trợ Java 21. Không cần cài SQL Server engine trên mọi máy.

| Công cụ | Nhóm dùng | Trạng thái trên máy Hoàng ngày 27 tháng 10 năm 2026 |
|---|---|---|
| JDK | Temurin JDK 21, ưu tiên bản cập nhật cùng nhánh | java -version: 21.0.12.1 |
| Maven | 3.9.11 qua Wrapper | Được cấu hình trong dự án, không cần Maven toàn máy |
| JDBC | 13.4.0.jre11 | Maven tải theo pom.xml; jre11 dùng cho Java 11 trở lên |
| JavaFX | 21.0.13 | Maven tải theo nền tảng; giao diện dựng bằng Java, CSS dùng chung |
| Git | Git 2.x | 2.52.0.windows.1 |
| SQL Server | Máy Hoàng, instance mặc định | 17.0.1145.4 Enterprise Developer 64 bit |
| SSMS | Tùy chọn trên Windows | 22.9.0 |
| Tailscale | Bản ổn định cho đúng hệ điều hành | 1.104.2 |
| VS Code | Tùy chọn IDE hoặc công cụ SQL | File Code.exe: 1.141.2 |
| NetBeans | IDE Hoàng đang sử dụng | Chưa xác minh được version cài đặt; không lấy làm chuẩn build |

Version JDK chính phải là 21, dependency đúng pom.xml và Maven đúng Wrapper. Không bắt buộc cùng version IDE hay bản vá Git/Tailscale. Bảng là ảnh chụp môi trường, không khẳng định đây là các phiên bản mới nhất. Nếu bản vá JDK của lead chưa có trên trang tải, dùng bản JDK 21 chính thức hiện có rồi đối chiếu build; không tải từ nguồn không rõ chỉ để trùng số.

## 2 Cài Java Git và IDE trên Windows

Tải Temurin tại https://adoptium.net/temurin/releases/?version=21, chọn Windows, JDK, x64 nếu máy Intel/AMD 64 bit; Windows ARM chọn đúng kiến trúc. Dùng bộ cài chính thức, bật Add to PATH và JAVA_HOME nếu trình cài cung cấp. JAVA_HOME phải trỏ thư mục JDK, không phải thư mục bin.
Tải Git tại https://git-scm.com/downloads/win. Cài IDE hiện có hoặc VS Code tại https://code.visualstudio.com/. Nếu dùng VS Code, cài Extension Pack for Java của Microsoft; Maven for Java thường đi kèm gói, kiểm tra trong Extensions.
Nếu Java extension yêu cầu JDK mới hơn để chạy language server, có thể cấu hình runtime riêng cho extension nhưng project vẫn build bằng JDK 21; không tự đổi maven.compiler.release. NetBeans: File → Open Project, chọn thư mục OOP_QUAN_LY_THUE_XE/code/ có pom.xml; Tools → Java Platforms và project properties chọn JDK 21 khi cần.
Mở terminal mới sau khi cài:

```powershell
java -version
javac -version
git --version
```

Kỳ vọng Java và javac đều là 21.x, Git in phiên bản. Nếu không nhận lệnh, kiểm tra PATH/JAVA_HOME và mở lại IDE; không sửa pom để bù JDK sai.

## 3 Cài trên macOS

Apple menu → About This Mac: Chip Apple M1/M2/... chọn aarch64/ARM64; Processor Intel chọn x64. Tải Temurin JDK 21 cho macOS, cài bằng pkg đúng kiến trúc. Mở Terminal:

```sh
/usr/libexec/java_home -V
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
git --version
```

Hai lệnh export chỉ áp dụng terminal hiện tại; nếu muốn giữ, thêm đúng vào cấu hình shell cá nhân sau khi kiểm tra. Không chép đường dẫn JDK của Windows. Nếu Git chưa có, làm theo hướng dẫn tại https://git-scm.com/downloads/mac hoặc công cụ dòng lệnh Apple được hệ thống đề nghị. Cài VS Code và Extension Pack for Java. Open Folder tại thư mục OOP_QUAN_LY_THUE_XE/code/ trong bản clone, chọn project runtime JDK 21. Máy Mac chỉ cần JDBC và công cụ SQL client để truy cập server chung, không cần SSMS hay SQL Server engine cục bộ.

## 4 Clone hoặc cập nhật dự án

Chấp nhận lời mời repository private trước. Người chưa có dự án:

```sh
git clone https://github.com/huang-1705/PROJECT_OOP_DATABASE.git
cd PROJECT_OOP_DATABASE
```

Người đã có dự án: kiểm tra git status, lưu công việc đang dở trước khi chuyển main; sau đó git switch main và git pull --ff-only origin main. Không clone đè vào thư mục đang làm. Hoàng giữ bản ở E:\Hoctap\Doan\quan-ly-thue-xe. Không tạo lại project bằng wizard của IDE.
Sau clone/cập nhật, chuyển vào dự án Maven bằng `cd OOP_QUAN_LY_THUE_XE/code`. Windows chạy .\mvnw.cmd -version. Mac chạy chmod +x mvnw rồi ./mvnw -version. Kỳ vọng Maven 3.9.11, Java 21. Lần đầu cần Internet tải Maven và dependency, các lần sau dùng cache. Máy nào cũng dùng Wrapper dù IDE có Maven riêng. Không tải JavaFX SDK hoặc JDBC jar rồi trỏ đường dẫn riêng vào project.

Với máy đã clone cấu trúc cũ: sau khi pull, đóng project cũ và mở OOP_QUAN_LY_THUE_XE/code/. Chuyển các file cấu hình cục bộ đang có trong config/ sang OOP_QUAN_LY_THUE_XE/code/config/; không ghi đè nếu đã cấu hình ở vị trí mới. Git chỉ chuyển file cấu hình mẫu, không tự di chuyển file mật khẩu bị ignore. Không cần tạo lại database trên server chung.

## 5 Tham gia Tailscale

Tải https://tailscale.com/download/windows hoặc https://tailscale.com/download/mac. Mỗi người đăng nhập tài khoản riêng. Hoàng mời user vào mạng và duyệt khi cần, hoặc chia sẻ trực tiếp máy hung bằng Share. Chấp nhận link trên web chưa đủ: ứng dụng trên máy cũng phải đăng nhập/kết nối đúng mạng, hoặc nhận máy chia sẻ trong mạng hiện dùng.
Địa chỉ máy chủ theo cấu hình hiện tại: 100.117.170.89. Nếu không thấy máy chủ hoặc ping báo no matching peer, sửa membership/share/network trước khi sửa SQL.
Windows kiểm tra:

```powershell
& "C:\Program Files\Tailscale\tailscale.exe" status
& "C:\Program Files\Tailscale\tailscale.exe" ping 100.117.170.89
Test-NetConnection 100.117.170.89 -Port 1433
```

Mac kiểm tra cổng:

```sh
nc -vz -w 5 100.117.170.89 1433
```

TCP True hoặc succeeded xác nhận đến được cổng, chưa xác nhận login hay quyền database. Connected trong Tailscale cũng chưa đủ để kết luận SQL đã truy cập được. Máy chủ phải bật, không ngủ và có mạng.

## 6 Phần chỉ máy chủ Hoàng cấu hình

SQL Server instance MSSQLSERVER, mixed mode đã bật; TCP/IP Enabled, Listen All Yes, IPAll TCP Dynamic Ports trống và TCP Port 1433 theo buổi thiết lập. Khi đổi cấu hình phải restart đúng dịch vụ và xác minh lại. Không suy ra từ kết nối localhost rằng máy khác đã tới được.
Mỗi người có SQL Login và User Mapping vào QUAN_LY_THUE_XE. Để đọc/ghi bảng, giữ public + db_datareader + db_datawriter; không tích denydatareader/denydatawriter. Chỉ cấp quyền DDL/EXEC bổ sung khi cần và đã duyệt. Không dùng sa cho cả nhóm.
Firewall cho TCP 1433 tới địa chỉ Tailscale máy chủ từ đúng IP Tailscale từng thành viên. Rule cho Duy không tự cho phép Huy/Dũng; thêm hoặc cập nhật danh sách nguồn theo người được cấp. Không mở cổng modem và không tắt toàn bộ Firewall. Tailscale access policy cũng phải cho phép lưu lượng đó.
Máy khách không cần tự bật TCP/IP SQL Server cục bộ hoặc tạo lại database. Nếu muốn server hoạt động khi Hoàng tắt máy thì cần chuyển sang máy chủ khác, Tailscale không giữ database hoạt động thay máy.

## 7 Kiểm tra bằng SSMS hoặc VS Code

Windows dùng SSMS hoặc VS Code; Mac dùng VS Code + extension SQL Server (mssql) của Microsoft. Tạo connection: Server 100.117.170.89,1433; Authentication SQL Login/SQL Server Authentication; username/password riêng; Database QUAN_LY_THUE_XE. Encrypt bật/Mandatory. Trust Server Certificate bật cho máy chủ thử nghiệm tự ký sau khi xác nhận đúng máy; tùy chọn này bỏ xác minh chứng chỉ, không phải tắt mã hóa.
Kết nối rồi chạy:

```sql
SELECT SERVERPROPERTY('ServerName') AS MayChu,
       DB_NAME() AS DatabaseHienTai,
       ORIGINAL_LOGIN() AS TaiKhoan;
```

Phải đúng database và tài khoản. Không thử tạo bảng trong master. Nếu database mới chưa có bảng thì danh sách Tables rỗng là bình thường. Quyền đọc/ghi chưa cho tạo/sửa bảng. Refresh Tables và kiểm tra User Mapping nếu quyền không đúng; không tích mọi role để thử.

## 8 Kiểm tra bộ khung Maven

Chạy trong thư mục `OOP_QUAN_LY_THUE_XE/code/`: Windows dùng `.\mvnw.cmd clean verify`; Mac dùng `./mvnw clean verify`. NetBeans mở `OOP_QUAN_LY_THUE_XE/code/`, không mở gốc Git như một dự án Maven.

Chạy `MainApp.java` bằng Run File hoặc Run Project trong NetBeans (Java 21). Terminal có thể dùng `.\mvnw.cmd javafx:run`. Điểm chạy ứng dụng là `vn.nhom.thuexe.MainApp`.

Nhân viên có ba tab: Quản lý xe / giá, Quản lý đơn thuê, Khách hàng / tài xế. Muốn lập tại quầy, mở Quản lý đơn thuê → Lập đơn hộ khách → chọn xe/thời gian → tìm khách theo tên/SĐT/CCCD hoặc Thêm khách mới → chọn thông tin nhận xe. Khách tại quầy chỉ cần hồ sơ CUSTOMER, không cần ACCOUNT. Khách đăng nhập có Danh sách xe, Đơn thuê của tôi, Hồ sơ của tôi; không có nút lập hộ hoặc chức năng quản lý.

MainApp đọc `config/database.app.properties` tương đối từ thư mục làm việc `OOP_QUAN_LY_THUE_XE/code/` (đường dẫn từ gốc Git là `OOP_QUAN_LY_THUE_XE/code/config/database.app.properties`), sao chép từ `OOP_QUAN_LY_THUE_XE/code/config/database.app.example.properties` rồi điền SQL Login được cấp role `thuexe_app`. Không đưa file có mật khẩu lên Git. Có thể chỉ định đường dẫn khác bằng `-Dapp.db.config=...` khi chạy Java.

Sau khi đã có cấu trúc 08–10, chạy `14_dia_chi_nhan_xe.sql` một lần để dùng form nhận tại cửa hàng/giao tận nơi. Migration giữ thông tin đơn cũ và cho phép bỏ nơi trả dự kiến; đơn mới chụp địa chỉ/người nhận/điện thoại vào BOOKING. Sau cập nhật cần đóng cửa sổ ứng dụng cũ và chạy lại MainApp. Giao tận nơi không cần thêm địa chỉ khách vào LOCATION; nhân viên dùng “Duyệt địa chỉ giao xe” trước “Xác nhận đơn”.

Database đã có năm bảng xe/giá: chạy một lần các file `08_ho_so_tai_khoan.sql`, `09_quan_ly_xe_gia.sql`, `10_dat_thue.sql`, rồi quản trị viên cấp SQL Login và chạy `12_quyen_ung_dung.sql` với biến SQLCMD `AppLogin`. Database mới: chạy `01_xe.sql`, `03_bieu_gia.sql`, các file 08–10 và 12. Sau `10_dat_thue.sql`, chạy `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/migrations/07_lua_chon_thanh_toan_coc.sql` nếu database tạo trước PR thanh toán của Duy. Tiếp theo chạy `14_dia_chi_nhan_xe.sql`, `16_giao_nhan_quyet_toan.sql`, rồi `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/migrations/08_quyet_toan_don_tu_choi.sql`. Hai migration 07/08 có thể chạy lại, không nạp lại dữ liệu mẫu. Cập nhật Git không tự cập nhật cấu trúc SQL: quản trị viên chỉ chạy migration trên server chung một lần; các máy Tailscale dùng cùng database chỉ cập nhật code và khởi động lại ứng dụng. Thiếu DepositPaymentMethod có thể làm danh sách đơn báo lỗi dù đăng nhập được.

Không chạy migration 06 trên cấu trúc giá ngày mới. Các truy vấn kiểm tra nằm trong `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/kiem_tra/`.

Nhân viên đầu tiên: trên máy chủ đã có quyền Windows SQL Server, Run File `tools/TaoNhanVienNoiBo.java`, tự nhập mật khẩu, họ tên và điện thoại. Công cụ tạo EMPLOYEE → OFFICE_EMPLOYEE → ACCOUNT trong một transaction; không lưu mật khẩu rõ và không dùng form đăng ký khách để cấp quyền nhân viên. Đăng nhập MainApp, thêm địa chỉ cửa hàng trong tab Đơn thuê nếu muốn nhận tại quầy; giao tận nơi dùng địa chỉ khách nhập và không yêu cầu tạo LOCATION mới.

Sau khi tạo đủ bảng, chạy `19_du_lieu_khoi_tao.sql` một lần để thêm 6 xe, 12 mức giá, 4 hồ sơ khách, 2 tài xế và một cửa hàng tại khu vực Thủ Đức. Đây là dữ liệu do nhóm tự đặt để vận hành đồ án, không phải hồ sơ thực tế đã xác minh. Script không tạo tài khoản khách hoặc đơn thuê, không ghi đè dữ liệu hiện có và từ chối nếu danh mục xe đã có dữ liệu. Các tài khoản đang có được giữ nguyên.

Sau migration 14, chạy `16_giao_nhan_quyet_toan.sql` đúng một lần. File này tạo HANDOVER_RECORD, SURCHARGE, PAYMENT và các trường chốt/chuyển tự lái; cấp SELECT/INSERT ba bảng mới cho role `thuexe_app`, không cấp sửa/xóa sổ. Database mới cũng cần 16; file 12 có thể cấp role sau 16. Dùng `17_kiem_tra_giao_nhan.sql` để kiểm tra ràng buộc, biên bản và đối soát tiền; đây là query chỉ đọc, không tạo đơn hay giao dịch.

Chọn đơn → Giao nhận / thu hoàn: ghi tiền cọc thực nhận, chọn từng xe để giao/nhận; bổ sung phụ phí đã được khách đồng ý trước Chốt quyết toán, rồi thu thêm hoặc hoàn đúng số dư. Có tài xế được chuyển sang tự lái một lần tại thời điểm bàn giao hiện tại. Khách hàng mở Biên bản / thanh toán để xem đơn thuê thuộc hồ sơ cá nhân. Báo cáo thu / hoàn lọc dòng tiền theo ngày giao dịch và trạng thái hiện tại của đơn; xe quá hạn/công nợ là số liệu hiện tại. Thu/hoàn là nhân viên ghi nhận sau đối soát, chưa tích hợp cổng thanh toán.

View khách: đăng ký/đăng nhập trên MainApp, chọn xe và khoảng thuê trong Danh sách xe, gửi yêu cầu rồi ứng dụng mở đơn vừa tạo trong Đơn thuê của tôi. Tại đây khách xem tiến độ, lọc trạng thái, đọc/đồng ý điều khoản khi cửa hàng đã đề xuất hoặc hủy yêu cầu còn chờ duyệt; Biên bản / thanh toán chỉ để xem. Hồ sơ của tôi cho cập nhật thông tin cá nhân, không có chức năng quản lý khách/tài xế hoặc tự đổi trạng thái tài khoản. Phần view này dùng các bảng hiện có, không cần migration SQL mới.

`.\mvnw.cmd test` chạy kiểm tra quy tắc Java, không tự sửa database. Từ gốc kho mã, chạy kiểm thử JDBC trên Windows bằng `.\CSDL_QUAN_LY_THUE_XE\P1_THIET_KE_ERD\SQL\tests\chay_kiem_tra.ps1`; thêm `-GiaoDien` để kiểm tra thao tác JavaFX và xuất ảnh vào target. Script cần sqlcmd/quyền Windows tạo database thử, chỉ dùng tên `QUAN_LY_THUE_XE_VERIFY_HOANG`, từ chối nếu tên đã tồn tại và tự dọn sau kiểm thử. Nó không chạy seed lặp vào database đồ án. Build thành công và kiểm thử database là hai kết quả riêng.

## 9 Lỗi thường gặp

| Dấu hiệu | Kiểm tra và xử lý |
|---|---|
| java không nhận hoặc release 21 không hỗ trợ | Kiểm tra JDK thực tế trong terminal, IDE và mvnw -version |
| Maven không tải được | Kiểm tra Internet/proxy và truy cập Maven Central; không thêm jar ngẫu nhiên |
| no matching peer | Chưa thấy máy chủ trong Tailscale; sửa network/share |
| TCP False, timeout/Error 258 | Kiểm tra IP, service, port, Tailscale policy và Firewall; chưa đổi password |
| Error 18456 | Server đã từ chối login; kiểm tra mixed mode, login enabled, mật khẩu và Reason/State trong server log |
| Cannot open database | Kiểm tra tên database, ONLINE, User Mapping và quyền |
| Không thấy bảng | Database có thể rỗng, nhầm database hoặc filter/metadata/quyền; kiểm tra truy vấn ở mục 7 |
| Không tìm thấy file cấu hình | Copy OOP_QUAN_LY_THUE_XE/code/config/database.app.example.properties thành OOP_QUAN_LY_THUE_XE/code/config/database.app.properties; chạy từ OOP_QUAN_LY_THUE_XE/code/ hoặc chỉ định app.db.config |
| Thiếu db.url hoặc db.user/db.password | Điền các giá trị trong cấu hình; không để YOUR_SQL_LOGIN/PASSWORD |
| No suitable driver | Chạy qua Maven để có dependency; không chạy file Java đơn lẻ thiếu classpath |
| Lỗi certificate | Kiểm tra đúng host và cấu hình chứng chỉ; trustServerCertificate chỉ cho môi trường thử đã xác nhận |

## 10 Chuyển sang phát triển chức năng

MainApp đã nối danh mục, xe/biểu giá, hồ sơ/đăng nhập, đặt/duyệt, giao/nhận, chuyển tự lái một lần, thu/hoàn, quyết toán và báo cáo vào SQL Server. Không đổi trạng thái SQL bằng tay để giả lập hoàn tất. Sai sót ở biên bản chính thức cần đối soát lịch sử, chưa có màn hình sửa/hủy biên bản; giao dịch điều chỉnh tiền tham chiếu bản gốc và chỉ ghi phần tiền thực chênh lệch. Chưa kiểm thử chạy trên máy Mac. Nhóm dùng chung phiên và nguồn JDBC, không dùng kho RAM cũ làm lịch thật.

## Nguồn chính thức

- Temurin JDK: https://adoptium.net/temurin/releases/?version=21
- Git: https://git-scm.com/downloads
- VS Code Java: https://code.visualstudio.com/docs/java/java-tutorial
- Maven Wrapper: https://maven.apache.org/tools/wrapper/
- JavaFX Maven: https://openjfx.io/openjfx-docs/maven
- JDBC: https://github.com/microsoft/mssql-jdbc
- Mã hóa JDBC: https://learn.microsoft.com/en-us/sql/connect/jdbc/connecting-with-ssl-encryption
- SQL trong VS Code: https://learn.microsoft.com/en-us/sql/tools/visual-studio-code-extensions/mssql/mssql-extension-visual-studio-code
- Tailscale: https://tailscale.com/download

Script dọn dữ liệu cũ đã chuyển vào SQL/tests/ho_tro/don_du_lieu_kiem_thu.sql và chỉ phục vụ kiểm thử có kiểm soát; không nằm trong quy trình cài đặt hoặc dữ liệu sử dụng thật.

## Nghiệm thu cả bốn phần

Từ gốc kho mã, chạy `.\CSDL_QUAN_LY_THUE_XE\P1_THIET_KE_ERD\SQL\tests\chay_kiem_tra.ps1 -GiaoDien` trên máy Windows có Java 21 và SQL Server cục bộ. Bộ chạy tạo database kiểm thử riêng và tự dọn sau khi xong; không nạp dữ liệu thử vào QUAN_LY_THUE_XE.

Mở `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/kiem_tra/20_kiem_tra_nghiem_thu.sql` trong SSMS để kiểm tra chỉ đọc database đang dùng. Mọi nhóm kết quả phải rỗng; nếu có dòng, đối chiếu trước khi tiếp tục thao tác, không sửa trạng thái SQL bằng tay. Script này kiểm tra dữ liệu hiện có, không thay thế việc chạy các ca nghiệp vụ trên database thử.


## Cập nhật phụ thu tài xế cố định 20%

Sau các migration 07/08, quản trị viên chạy `CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/migrations/09_phu_thu_tai_xe_20.sql` trên database dùng chung. Script có thể chạy lại; không đổi tiền lịch sử. Nếu phát hiện biểu giá khác 20% hoặc snapshot khác 0/20%, script dừng: cần đối soát hồ sơ cũ trước, không tự cập nhật hàng loạt. Cập nhật code không tự chạy migration trên server. Các máy khách chỉ cập nhật code sau khi quản trị viên hoàn tất cập nhật SQL.
