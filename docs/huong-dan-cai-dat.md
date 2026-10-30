# Hướng dẫn cài đặt và kết nối công cụ

## 1 Mục tiêu và phiên bản dùng chung

Đọc theo thứ tự để clone dự án, build bằng Java 21 và kiểm tra JDBC vào QUAN_LY_THUE_XE. Hoàng quản lý máy chủ; Huy, Duy, Dũng chỉ cần công cụ phía máy khách. Windows dùng NetBeans hoặc VS Code; Mac dùng VS Code hoặc IDE hỗ trợ Java 21. Không cần cài SQL Server engine trên mọi máy.

| Công cụ | Nhóm dùng | Trạng thái trên máy Hoàng ngày 27 tháng 10 năm 2026 |
|---|---|---|
| JDK | Temurin JDK 21, ưu tiên bản cập nhật cùng nhánh | java -version: 21.0.12.1 |
| Maven | 3.9.11 qua Wrapper | Được cấu hình trong dự án, không cần Maven toàn máy |
| JDBC | 13.4.0.jre11 | Maven tải theo pom.xml; jre11 dùng cho Java 11 trở lên |
| JavaFX | 21.0.13 | Maven tải theo nền tảng; chưa có giao diện để chạy |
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
Nếu Java extension yêu cầu JDK mới hơn để chạy language server, có thể cấu hình runtime riêng cho extension nhưng project vẫn build bằng JDK 21; không tự đổi maven.compiler.release. NetBeans: File → Open Project, chọn thư mục có pom.xml; Tools → Java Platforms và project properties chọn JDK 21 khi cần.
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

Hai lệnh export chỉ áp dụng terminal hiện tại; nếu muốn giữ, thêm đúng vào cấu hình shell cá nhân sau khi kiểm tra. Không chép đường dẫn JDK của Windows. Nếu Git chưa có, làm theo hướng dẫn tại https://git-scm.com/downloads/mac hoặc công cụ dòng lệnh Apple được hệ thống đề nghị. Cài VS Code và Extension Pack for Java. Open Folder đúng thư mục clone, chọn project runtime JDK 21. Máy Mac chỉ cần JDBC và công cụ SQL client để truy cập server chung, không cần SSMS hay SQL Server engine cục bộ.

## 4 Clone hoặc cập nhật dự án

Chấp nhận lời mời repository private trước. Người chưa có dự án:

```sh
git clone https://github.com/huang-1705/PROJECT_OOP_DATABASE.git
cd PROJECT_OOP_DATABASE
```

Người đã có dự án: kiểm tra git status, lưu công việc đang dở trước khi chuyển main; sau đó git switch main và git pull --ff-only origin main. Không clone đè vào thư mục đang làm. Hoàng giữ bản ở E:\Hoctap\Doan\quan-ly-thue-xe. Không tạo lại project bằng wizard của IDE.
Windows chạy .\mvnw.cmd -version. Mac chạy chmod +x mvnw rồi ./mvnw -version. Kỳ vọng Maven 3.9.11, Java 21. Lần đầu cần Internet tải Maven và dependency, các lần sau dùng cache. Máy nào cũng dùng Wrapper dù IDE có Maven riêng. Không tải JavaFX SDK hoặc JDBC jar rồi trỏ đường dẫn riêng vào project.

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

Windows: `.\mvnw.cmd clean verify`. Mac: `./mvnw clean verify`.

Dự án hiện chưa có mã Java, lớp chạy hoặc script SQL. Build thành công chỉ xác nhận cấu hình Maven, không chứng minh ứng dụng hoặc kết nối database đã hoạt động. Phần JDBC sẽ viết sau; chưa chạy DatabaseCheck hay exec:java.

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
| Missing database config | Copy mẫu; chạy từ root hoặc chỉ định db.config |
| Missing or placeholder configuration | Chưa thay YOUR_SQL_LOGIN/PASSWORD, hoặc file trống |
| No suitable driver | Chạy qua Maven để có dependency; không chạy file Java đơn lẻ thiếu classpath |
| Lỗi certificate | Kiểm tra đúng host và cấu hình chứng chỉ; trustServerCertificate chỉ cho môi trường thử đã xác nhận |

## 10 Chuyển sang phát triển chức năng

Đọc quy-tac-nghiep-vu.md và phan-cong.md, chốt ERD/sơ đồ lớp với nhóm trước khi tạo bảng. Tạo branch theo workflow, làm nhiệm vụ được giao và mở PR. JavaFX dependency đã có nhưng chưa có MainApp/FXML; chưa có chức năng ứng dụng hay lệnh javafx:run. JDBC hoạt động không có nghĩa OOP và database đã thiết kế đúng.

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
