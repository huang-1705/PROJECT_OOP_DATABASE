# Quy trình sử dụng Git cho nhóm bốn người

## Khái niệm cơ bản

Repository chung: https://github.com/huang-1705/PROJECT_OOP_DATABASE. Kho đã tạo và có lịch sử; không chạy lại git init hoặc tạo repository khác. Lead là Hoàng. main là nhánh tích hợp; feature/... là nhánh công việc. Clone tải lần đầu; pull cập nhật nhánh đang đứng; commit lưu trên máy; push đưa commit lên GitHub; Pull Request (PR) đề nghị review và merge.
Các lệnh Git giống nhau trên Windows/Mac. Lệnh Maven Windows dùng .\mvnw.cmd, Mac dùng ./mvnw. Các lệnh Git dưới đây chạy tại gốc kho mã chứa OOP_QUAN_LY_THUE_XE/code/, CSDL_QUAN_LY_THUE_XE/ và docs/. Chuyển vào OOP_QUAN_LY_THUE_XE/code/ trước khi chạy Maven; pom.xml và Maven Wrapper nằm trong OOP_QUAN_LY_THUE_XE/code/. Trước khi chuyển nhánh, chạy git status và xử lý công việc chưa commit; không dùng reset --hard để làm sạch.

## A Thành viên vào nhóm lần đầu

1. Chấp nhận lời mời repository private bằng đúng tài khoản GitHub.
2. Mở terminal ở thư mục cha muốn lưu dự án và chạy:

```sh
git clone https://github.com/huang-1705/PROJECT_OOP_DATABASE.git
cd PROJECT_OOP_DATABASE
git config user.name "Ho va ten thanh vien"
git config user.email "email-da-xac-minh-hoac-noreply"
git status
```

Thay tên/email mẫu bằng thông tin của thành viên thực hiện commit. Nếu Git yêu cầu đăng nhập qua trình duyệt, sử dụng tài khoản GitHub tương ứng; không lưu mật khẩu trong mã nguồn. Nếu đã có bản clone, sử dụng lại thư mục hiện có; chỉ clone thêm khi cần một bản độc lập.
Đọc [hướng dẫn cài đặt](huong-dan-cai-dat.md). Tạo OOP_QUAN_LY_THUE_XE/code/config/database.app.properties riêng từ bản mẫu, điền SQL Login riêng; file bị Git bỏ qua. Mở project có sẵn tại OOP_QUAN_LY_THUE_XE/code/, không dùng New Project để tạo một bản khác.

## B Bắt đầu một nhiệm vụ

Thống nhất Issue/nhiệm vụ, đầu ra, người review và file dùng chung trước. Ví dụ Duy làm kiểm tra lịch:

```sh
git status
git switch main
git pull --ff-only origin main
git switch -c feature/duy-kiem-tra-lich
```

Nếu pull báo lỗi, dừng đọc lỗi; không force push. Một nhiệm vụ một nhánh; không tạo nhánh cố định cho mỗi người suốt học kỳ. Chỉ lấy main mới nhất trước khi tạo nhánh mới, không tạo nhánh mới từ nhánh cũ còn dở.

## C Trong khi làm

Viết một phần nhỏ, chạy kiểm tra, đọc lại diff rồi commit. Ví dụ:

```sh
git status
git diff
git add OOP_QUAN_LY_THUE_XE/code/src/main/java/vn/nhom/thuexe/service/
git diff --cached
git commit -m "feat: kiem tra lich xe khi dat thue"
git push -u origin feature/duy-kiem-tra-lich
```

Đường dẫn git add là ví dụ, chỉ chọn file thuộc nhiệm vụ; thêm các file liên quan khi cần. Không add mật khẩu, target hoặc file người khác đang sửa. Có thể có nhiều commit nhỏ trong một nhánh. Sau push đầu, lần sau dùng git push. Các thành viên khác chỉ có thể lấy thay đổi từ GitHub sau khi commit được push.

## D Nhận thay đổi mới của main vào nhánh đang làm

Commit phần đang dở theo cách rõ ràng trước. Thực hiện trên nhánh feature đang phát triển:

```sh
git fetch origin
git merge origin/main
```

Nếu conflict, Git đánh dấu file. Mở từng file, hiểu hai thay đổi, trao đổi người phụ trách rồi sửa thành kết quả đúng; xóa các dấu <<<<<<<, =======, >>>>>>>. Chạy lại build/kiểm tra rồi:

```sh
git add DUONG_DAN_FILE_DA_SUA
git commit
git push
```

Thay đường dẫn mẫu bằng đường dẫn file thực tế. Nếu chưa thể xử lý và merge đang có conflict, git merge --abort quay về trước lần merge đó; không xóa dữ liệu hoặc chọn toàn bộ ours/theirs khi chưa đối chiếu nội dung. Quy trình của nhóm sử dụng merge; không yêu cầu rebase hoặc force push.

## E Mở Pull Request

Trên GitHub chọn Compare & pull request hoặc Pull requests → New pull request. Base: main; Compare: nhánh feature cần tích hợp. Ghi chức năng, cách kiểm tra, file SQL có cần chạy và người review; mô tả rõ phạm vi và kết quả kiểm thử trong nội dung PR.
Tác giả phải tự kiểm tra trước; PR không có nghĩa đã merge. Người review góp ý thì tác giả sửa, commit và push trên cùng nhánh; PR tự cập nhật. Không tạo PR mới cho mỗi lần sửa.

## F Lead review trước khi merge

Hoàng đọc diff, đối chiếu quy tắc nghiệp vụ và phạm vi. Nhờ thành viên khác review khi PR là code của Hoàng. Muốn chạy đúng phiên bản nhánh từ xa, khi working tree sạch:

```sh
git fetch origin
git switch --detach origin/feature/duy-kiem-tra-lich
```

Detached là chế độ kiểm tra commit, không viết tính năng mới ở đây. Chuyển vào OOP_QUAN_LY_THUE_XE/code/ để chạy .\mvnw.cmd clean verify (Mac: ./mvnw clean verify), các test và luồng thực tế liên quan; sau đó quay lại gốc Git khi cần thao tác với toàn kho mã. Build thành công không chứng minh giao diện/database/nghiệp vụ đã đúng. Không tự chạy script phá schema chung để thử PR; dùng môi trường thử hoặc thống nhất người chạy.
Đạt yêu cầu thì chọn Merge pull request trên GitHub, xác nhận merge. Không merge trước rồi mới test. Quy tắc lead review là thỏa thuận nhóm; muốn cưỡng chế cần branch protection/ruleset được gói GitHub hỗ trợ.

## G Sau khi PR được merge

Mỗi người cập nhật main trên máy khi working tree sạch:

```sh
git switch main
git pull --ff-only origin main
```

Đọc thông báo migration. Người được phân công chạy SQL, không cả nhóm tự chạy lặp trên một database chung. Nhiệm vụ kế tiếp tạo nhánh mới từ main vừa cập nhật. Có thể xóa nhánh đã merge trên GitHub; nhánh cục bộ chỉ xóa khi chắc không còn công việc cần giữ. Không xóa nhánh vì tên cũ mà chưa kiểm tra commit.

## Tình huống dễ nhầm

| Hiện tượng | Cách hiểu và xử lý |
|---|---|
| Pull nhưng chưa có thay đổi của thành viên khác | Kiểm tra thay đổi đã được push/merge hay chưa, nhánh hiện tại và PR tương ứng |
| Nhánh feature pull không nhận main | Pull cập nhật nhánh đang đứng; dùng fetch rồi merge origin/main |
| Sửa SQL trên server nhưng Git không đổi | Database và file SQL độc lập; phải viết script lưu lại |
| Đổi nhánh mà dữ liệu vẫn vậy | Nhánh không tách database; không tự reset database chung |
| OOP_QUAN_LY_THUE_XE/code/config/database.app.properties không hiện trong Git | Đúng thiết kế, đây là bí mật cục bộ |
| Lỗi remote origin already exists | Kiểm tra git remote -v; không thêm lại remote khi chưa kiểm tra cấu hình |
| Push bị từ chối | Đọc lỗi về quyền/nhánh/lịch sử; không dùng --force để vượt qua |

## Thông tin cần có khi nhận một nhiệm vụ

Ghi người phụ trách, nhánh, đầu ra, quy tắc NV liên quan và người review. Đọc docs/phan-cong.md và docs/quy-tac-nghiep-vu.md trước khi sửa. Thống nhất đầu vào/đầu ra với các thành viên dùng chung model hoặc service. PR cần nêu cách chạy, kết quả kiểm tra thật và các giới hạn còn lại; không đổi schema chung hoặc chạy script ảnh hưởng dữ liệu khi chưa phối hợp người quản lý database.
