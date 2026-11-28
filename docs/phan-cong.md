# Phân công chi tiết Hoàng Huy Duy Dũng

## 1 Cơ sở phân công và cách sử dụng

Cập nhật ngày 10 tháng 11 năm 2026 theo phạm vi hai view khách hàng/nhân viên, một hợp đồng nhiều xe, giá ngày 24 giờ theo mức và giảm tiền trả sớm theo nguyên ngày chưa dùng. Đọc ../CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/mo-ta-thiet-ke-du-lieu.md và quy-tac-nghiep-vu.md trước khi tạo lớp/bảng. Admin để sau. Đây là phân công đề xuất; chưa có deadline hay đánh giá năng lực từng người.
Mỗi người làm trọn chức năng: giao diện JavaFX/CSS liên quan, Model, Service, Repository, SQL/migration thuộc phạm vi được phân công và ca kiểm tra. Hai view không giao toàn bộ khách hàng cho một người và toàn bộ nhân viên cho người khác; mỗi chủ chức năng làm màn hình của cả hai vai trò khi cần. Bảng dưới giữ phạm vi trách nhiệm; tên file dự kiến được đối chiếu với bản triển khai ở tài liệu kiểm thử nghiệp vụ.

| Người | Trách nhiệm chính | Nhánh ví dụ |
|---|---|---|
| Hoàng | Xe, dữ liệu bảng giá, điều hướng hai view và tích hợp | feature/hoang-danh-muc-xe |
| Huy | Hồ sơ khách/tài xế, tài khoản ứng dụng và ngữ cảnh đăng nhập | feature/huy-ho-so-dang-nhap |
| Duy | Yêu cầu thuê nhiều xe, hợp đồng/chi tiết, báo giá và lịch dùng chung | feature/duy-dat-nhieu-xe |
| Dũng | Giao/trả từng xe, cọc/thu/hoàn/quyết toán và báo cáo | feature/dung-giao-tra-quyet-toan |

Không giữ một nhánh duy nhất suốt học kỳ; tách nhánh/PR theo phần nhỏ dưới đây. Hoàng phụ trách review tích hợp; mỗi thành viên chịu trách nhiệm hoàn thành phần việc được phân công và cần thành viên khác review khi là tác giả PR. Phạm vi của Duy/Dũng được đánh giá theo nghiệp vụ, ca kiểm tra và khả năng thực hiện, không theo số dòng mã nguồn.

## 2 Hoàng xe biểu giá và tích hợp

### Màn hình và thao tác

| Mã | View | Cần làm |
|---|---|---|
| H01 | Khách | Danh mục xe, chi tiết xe, lọc loại/chỗ/giờ dự kiến, hiển thị giá và trạng thái theo kết quả service |
| H02 | Nhân viên | Thêm/sửa/tìm xe, biển số/loại/số chỗ, sẵn sàng/bảo trì/ngừng phục vụ |
| H03 | Nhân viên | Quản lý dữ liệu mức giá ngày theo từng xe, hiệu lực/phiên bản, kiểm tra mức khuyết/chồng, giá dương và giới hạn ưu đãi; cấu hình tỷ lệ giảm trả sớm |
| H04 | Chung | MainApp, điều hướng hai view theo phiên của Huy, layout và CSS dùng chung, màn hình lỗi kết nối dễ hiểu |

### Dữ liệu và code phụ trách

Model dự kiến Xe, BangGia, MucGia; XeController/Service/Repository; BangGiaController/Service/Repository; màn hình danh mục/chi tiết/quản lý xe/biểu giá. Hoàng sở hữu dữ liệu biểu giá, Duy sở hữu công thức chọn mức và BaoGiaService. H03 gọi kiểm tra/báo giá từ nguồn chung, không tạo công thức riêng.
Hoàng điều phối pom.xml, JDBC, quy ước package, baseline/migration và tích hợp ERD do cả nhóm viết. Không gán toàn bộ database, mọi màn hình chung và mọi test cho lead. Tình trạng xe không thay thế LichThueService của Duy.

### Đầu ra và nghiệm thu

Xe trùng biển số/giá không hợp lệ bị từ chối; xe có hợp đồng không xóa vật lý; khách xem được danh mục nhưng không mở chức năng sửa; sửa biểu giá không sửa giá đơn đã chốt. Có dữ liệu ít nhất ba xe, một xe bảo trì và biểu giá nhiều mức minh họa. Chạy thử điều hướng khách/nhân viên bằng ngữ cảnh của Huy. Huy review phần Hoàng.

### Chia PR đề xuất

H-PR1 dữ liệu xe và màn hình nhân viên; H-PR2 dữ liệu bảng giá + giao kèo với Duy; H-PR3 danh mục khách và điều hướng tích hợp. Mỗi PR có cách chạy, kết quả, SQL và ảnh khi có giao diện.

## 3 Huy hồ sơ và định danh ứng dụng

### Màn hình và thao tác

| Mã | View | Cần làm |
|---|---|---|
| Y01 | Khách | Đăng ký/đăng nhập/đăng xuất theo phương án nhóm duyệt, xem và sửa phần hồ sơ cá nhân được phép cập nhật |
| Y02 | Nhân viên | Đăng nhập, danh sách/thêm/sửa/tìm khách hàng, kiểm tra thông tin cần thiết trước xác nhận |
| Y03 | Nhân viên | Danh sách/thêm/sửa/tìm tài xế, giấy phép, trạng thái làm việc; tra lịch qua service Duy |
| Y04 | Chung | Ngữ cảnh phiên gồm mã tài khoản, vai trò và mã khách/nhân viên; kiểm tra quyền/chủ sở hữu dùng lại |

### Dữ liệu và code phụ trách

Model dự kiến KhachHang, NhanVien, TaiXe, TaiKhoan, VaiTro; các controller/service/repository hồ sơ và DangNhapService/PhienDangNhap theo thiết kế duyệt. Tài xế không mặc định là tài khoản phần mềm. Tài khoản nhân viên khởi tạo nội bộ, khách đăng ký không chọn quyền nhân viên. Không mở rộng thành quản trị tài khoản/admin, OTP hay khôi phục mật khẩu đầy đủ khi chưa giao.
Huy công bố cách lấy người đang đăng nhập để Duy/Dũng lọc đơn và giao dịch. Không dùng SQL Login thay mã khách. Tạo dữ liệu giả, không đưa giấy tờ/mật khẩu thật vào Git. Chính sách mật khẩu và thư viện băm phải được duyệt trước triển khai, không tự viết cơ chế mã hóa mật khẩu sơ sài.

### Đầu ra và nghiệm thu

Khách A không sửa hồ sơ B, không tự thành nhân viên; đăng xuất không giữ ngữ cảnh cũ; tài xế ngừng làm không được phân công; hồ sơ có tham chiếu không xóa vật lý. Huy phối hợp Duy/Dũng triển khai SELF_DRIVE_RECIPIENT theo từng chi tiết xe: hồ sơ giấy phép và nhân viên/thời điểm kiểm tra trước giao theo NV05. Có tài khoản/hồ sơ giả đủ cho các luồng kiểm tra cả hai view.
Y01/Y04 thực hiện tài khoản liên kết CUSTOMER hoặc OFFICE_EMPLOYEE theo mô tả dữ liệu và NV02. Cơ chế/thư viện băm mật khẩu cụ thể phải được thống nhất trước triển khai; không coi đổi view là kiểm tra quyền. Hoàng review, Duy kiểm tra việc dùng ngữ cảnh trong đơn hàng.

### Chia PR đề xuất

Y-PR1 khách/tài xế và dữ liệu nền; Y-PR2 tài khoản/ngữ cảnh đăng nhập tối thiểu; Y-PR3 hồ sơ khách tự phục vụ và kiểm tra quyền chéo. Không để mọi người chờ Y-PR3 mới làm UI; có thể dùng ngữ cảnh giả phục vụ test nội bộ, không gọi đó là xác thực thật.

## 4 Duy yêu cầu thuê nhiều xe hợp đồng báo giá và lịch

### Màn hình và thao tác bắt buộc

| Mã | View | Đầu vào và thao tác | Đầu ra |
|---|---|---|---|
| D01 | Khách | Nhận xe/thời gian từ danh mục của Hoàng, thêm/bỏ nhiều xe trong giỏ, chọn hình thức thuê | Danh sách chi tiết không lặp xe, báo giá từng xe và tổng |
| D02 | Khách | Gửi yêu cầu và xem danh sách/chi tiết đơn do khách hàng đứng tên | CHO_DUYET, trạng thái từng xe, giá đã gửi; chưa coi là giữ lịch |
| D03 | Nhân viên | Tiếp nhận yêu cầu, lập hộ khách, kiểm tra hồ sơ/xe và phân công tài xế từng xe | Xác nhận toàn bộ hoặc từ chối có lý do |
| D04 | Cả hai theo quyền | Khách gửi sửa/hủy trước giao, nhân viên xử lý theo trạng thái | Lịch được cập nhật đúng, báo giá lại cần khách chấp thuận nếu đổi |
| D05 | Service chung | Xét khoảng thời gian, đệm và lịch từng xe/tài xế | Kết quả trống/xung đột và lý do cho các màn hình dùng lại |
| D06 | Service chung | Đọc biểu giá do Hoàng quản lý, chọn mức theo số ngày 24 giờ | BaoGia từng chi tiết, tổng và thông tin ảnh chụp giá khi chốt |

### Model dữ liệu và các quy tắc phải thực hiện

HopDong và ChiTietHopDong là hai đối tượng khác nhau; cùng khách thuê ba xe không tạo ba bản tổng hợp đồng trừ khi nhóm đổi yêu cầu. Chi tiết giữ xe, giá/điều kiện đã chốt, tài xế khi có và tham chiếu trạng thái giao nhận. Duy phối hợp Dũng để không tạo hai bộ trạng thái mâu thuẫn.
Thời gian/hình thức và thông tin nhận xe chung cho booking theo NV04; tài xế theo từng chi tiết. Nhận tại cửa hàng dùng LOCATION, giao tận nơi dùng địa chỉ/liên hệ nhập trực tiếp và cần nhân viên duyệt. Không bắt chọn nơi trả khi đặt; khi trả khách báo cửa hàng để hẹn nhân viên tới lấy. Không chọn một tài xế cho hai xe cùng giờ. Khi xác nhận, kiểm tra tất cả tài nguyên trong một transaction; bất kỳ xe nào bận phải rollback toàn bộ lần xác nhận. Khóa có thứ tự ổn định, xử lý deadlock/lỗi bằng rollback và phản hồi, kiểm tra đồng thời hai phiên.
BaoGiaService áp dụng đơn giá mức đạt được cho toàn bộ số ngày tính tiền của từng xe, không tính lũy tiến. Áp dụng làm tròn lên từng chu kỳ 24 giờ và từ chối biểu giá giảm tổng qua mốc theo NV10; phối hợp Hoàng để nhập các mốc/giá thật. Lưu ảnh chụp giá/biểu giá, không lấy lại giá niêm yết hiện tại để sửa hợp đồng cũ. Giá xe được giữ từ thời điểm gửi; đổi giá niêm yết không đổi đơn chờ. Thay nội dung yêu cầu xử lý hủy/tạo mới theo NV12.
Lịch giữ theo từng xe và tài xế của chi tiết; không dùng DaThue duy nhất hoặc giữ lịch bằng một mã tài xế trên đầu hợp đồng. Khách chỉ truy cập đơn thuộc hồ sơ đang đăng nhập; nhân viên dùng cùng service kiểm tra quyền, không chỉ lọc giao diện.

### File dự kiến và giới hạn sở hữu

Luồng JDBC hiện dùng model/DonThue.java và DonThue.ChiTiet; service/DatThueService.java, ThoiGianThue.java; repository/DonThueRepository.java. Giao diện dựng bằng Java trong ui/, không dùng FXML. Quyền truy cập, lịch và báo giá được kiểm tra tại service, không tạo kho dữ liệu riêng trong RAM.
Duy sở hữu giữ lịch, giá kế hoạch và quy tắc chuyển trạng thái tổng trước giao. Dũng sở hữu ghi nhận giao/trả và quyết toán nhưng gọi giao kèo chuyển trạng thái dùng chung. Duy không tự tạo giao dịch tiền trùng phần Dũng; hủy có tiền gửi nghĩa vụ hoàn qua dữ liệu/giao kèo đã thống nhất, không đánh dấu đã hoàn.

### Bàn giao cho người khác

- Cho Hoàng: đầu vào thời gian/danh sách xe, kết quả khả dụng và báo giá để danh mục dùng lại.
- Cho Huy: danh sách điều kiện hồ sơ và tài xế; yêu cầu ngữ cảnh người dùng để kiểm tra quyền.
- Cho Dũng: mã hợp đồng và từng chi tiết, xe/tài xế, thời gian chính xác, số ngày tính tiền, đơn giá ngày/phiên bản mức giá đã chốt, tiền từng dòng, cọc yêu cầu và trạng thái. Không chỉ bàn giao tổng tiền hoặc danh sách tên xe.

### Điều kiện nghiệm thu

Một đơn có ít nhất hai xe; giỏ không lặp xe; một xe bận làm xác nhận toàn đơn thất bại; một tài xế không nhận hai xe cùng giờ; hai phiên xác nhận trùng chỉ một thành công. Chờ duyệt không giữ lịch; giáp ranh/đệm 0/quá hạn theo NV07. Kiểm tra trước/đúng/sau mốc giá, 24 giờ và 24 giờ 1 phút tương ứng 1 và 2 ngày; giá hai xe khác nhau; thay giá niêm yết không đổi đơn đã chốt. Khách A không xem/sửa đơn B. Hủy giải phóng đúng tài nguyên và giữ nghĩa vụ hoàn.
Có dữ liệu đầu vào, kết quả kỳ vọng, cách chạy hai phiên và bằng chứng thực tế; không coi một form INSERT hợp đồng là hoàn tất phần Duy.

### Chia PR đề xuất

D-PR1 giao kèo HopDong/ChiTiet, schema và BaoGiaService; D-PR2 LichThueService và test đồng thời; D-PR3 giỏ/yêu cầu/đơn khách; D-PR4 duyệt/lập hộ/hủy nhân viên và tích hợp. Dũng review nghiệp vụ, Hoàng review tích hợp. Những PR thay bảng chỉ thi hành trên database chung theo người được phân công.

## 5 Dũng giao trả từng xe quyết toán và báo cáo

### Màn hình và thao tác bắt buộc

| Mã | View | Đầu vào và thao tác | Đầu ra |
|---|---|---|---|
| U01 | Nhân viên | Chọn hợp đồng, chọn chi tiết chưa giao, kiểm tra cọc/người nhận/xe | Biên bản giao từng xe, giờ/km/tình trạng và trạng thái chi tiết |
| U02 | Nhân viên | Chọn xe đã giao, ghi thời gian/km/tình trạng trả | Biên bản nhận từng xe, phí muộn/phụ phí và xe cần bảo trì |
| U03 | Nhân viên | Xem mọi chi tiết/giá chốt/giao dịch của hợp đồng | Tạm tính theo xe, quyết toán tổng, số còn thu hoặc hoàn |
| U04 | Nhân viên | Ghi nhận cọc/thu thêm/hoàn thực tế với phương thức và lý do | Giao dịch có định danh, đối soát và công nợ |
| U05 | Khách | Xem biên bản/chi tiết tiền/lịch sử thanh toán của đơn do khách hàng đứng tên | Thông tin minh bạch; không tự ghi nhận tiền đã thu |
| U06 | Nhân viên | Lọc ngày/trạng thái, xem xe quá hạn và công nợ | Báo cáo thu/hoàn/thu ròng và số hợp đồng/số xe đúng cấp dữ liệu |

### Dữ liệu và logic phải thực hiện

BienBanGiaoNhan và PhuPhi phải xác định ChiTietHopDong, không chỉ đầu hợp đồng. Một xe trả xong không có nghĩa tất cả xe đã trả; cập nhật đúng xe và tổng hợp trạng thái chung. Hợp đồng đang thuê có thể hiển thị trả một phần; HOAN_TAT khi mọi xe xử lý xong và tiền cân bằng.
QuyetToanService đọc giá đã chốt từ Duy, cộng từng xe và tiền tài xế/phí, không dùng biểu giá hiện tại hoặc tự chọn lại mức ngày. Phí muộn từng xe theo quy tắc đã duyệt; không tính cùng khoảng muộn hai lần. Trừ khoản giảm trả sớm theo NV14 đúng một lần trước đối chiếu thu/hoàn. Cọc yêu cầu và phí muộn lấy giá trị thỏa thuận đã lưu; không hardcode số minh họa. Không có giảm giá thủ công; hủy dòng chưa giao và hoàn tiền theo NV12/NV15/NV16.
Giao dịch thu/hoàn ở cấp hợp đồng, cọc chỉ trừ một lần. Khi một hợp đồng hai xe có hai giao dịch, không SUM trực tiếp phép join bốn dòng. Không tự hoàn cọc cuối khi còn xe chưa trả. Mỗi thao tác quan trọng có transaction và chống ghi lặp; lỗi ở bước sau phải rollback, không để biên bản thành công mà trạng thái/tiền sai.
Chỉ nhân viên được ghi biên bản/phụ phí/giao dịch, khách hàng chỉ được xem đơn thuê thuộc hồ sơ tương ứng. Không suy ra đã thanh toán từ việc khách bấm nút hoặc mở màn hình. Thống kê ghi rõ dòng tiền theo ngày giao dịch, chưa tự gắn tên doanh thu nếu chưa định nghĩa ghi nhận.

### File dự kiến và giới hạn sở hữu

Model BienBanGiaoNhan, PhuPhi, ThanhToan, KetQuaQuyetToan; service GiaoNhanService, QuyetToanService, ThanhToanService, ThongKeService; repository và các view dựng bằng Java tương ứng. Màn hình khách có thể là tab trong chi tiết đơn của Duy; phải thống nhất dữ liệu component, không tự viết lại toàn bộ chi tiết hợp đồng.
Dũng sở hữu cách tính số cần thu/hoàn và giao dịch tiền. Duy cung cấp giá chốt và quyền chuyển trạng thái chung; Hoàng cung cấp trạng thái vận hành xe; Huy cung cấp danh tính nhân viên/khách. Không đổi các file chung tùy tiện để hoàn thành màn hình riêng.

### Bàn giao và nghiệm thu

Hai xe trong một đơn: giao/nhận từng xe độc lập, chưa trả hết thì không hoàn tất; km không giảm, không nhận trước giao, không giao/nhận hai lần. Xe hỏng không tự sẵn sàng. Thử trả sớm/đúng/muộn và ghi phụ phí đúng chi tiết. Trả sớm chỉ tính nguyên ngày chưa dùng, giữ đơn giá đã chốt và không tự hoàn khi thực tế khách còn nợ. Kiểm tra 72 giờ trả sau 30 giờ và 25 giờ trả sau 2 giờ theo NV14. Thử cọc thiếu/đủ/dư, hoàn tiền không vượt, không trừ cọc hai lần, bấm lặp không ghi hai giao dịch. Lỗi ở bước sau rollback đúng.
Báo cáo đối soát bằng tay với dữ liệu ít nhất một hợp đồng ba xe và hai giao dịch; tổng tiền không nhân lên theo join. Khách hàng chỉ được xem giao dịch thuộc đơn thuê do họ đứng tên. Bàn giao công thức, dữ liệu kiểm tra, ảnh giao diện, truy vấn báo cáo và giới hạn chưa làm. Phạm vi nghiệm thu phần Dũng bao gồm đầy đủ giao nhận, quyết toán, thu/hoàn và báo cáo theo các mục U01–U06.

### Chia PR đề xuất

U-PR1 mô hình giao nhận/phụ phí/giao dịch và công thức quyết toán bằng dữ liệu giả; U-PR2 giao/trả từng xe và tổng hợp trạng thái; U-PR3 cọc/thu/hoàn/công nợ và màn hình khách; U-PR4 báo cáo và kiểm tra đối soát. Duy review nghiệp vụ, Hoàng tích hợp. Không cần đợi toàn bộ giao diện Duy xong mới viết công thức bằng model giả.

## 6 Các giao kèo phải viết trước khi code song song

Tên sau là ý nghĩa API cần thống nhất, chưa phải chữ ký Java bắt buộc. Ghi kiểu dữ liệu, lỗi, người gọi, quyền và ai giữ Connection trong PR thiết kế.

| Giao kèo | Chủ trì | Người dùng | Nội dung tối thiểu |
|---|---|---|---|
| Người đang đăng nhập | Huy | Hoàng, Duy, Dũng | accountId, role, customerId/employeeId; kiểm tra quyền và chủ sở hữu |
| Dữ liệu xe/biểu giá | Hoàng | Duy, Dũng | xeId, trạng thái, phiên bản và mức giá ngày, không chứa mật khẩu |
| BaoGia yêu cầu nhiều xe | Duy | Hoàng, Dũng | từng chi tiết, ngày tính tiền, mức/đơn giá ngày, tỷ lệ giảm trả sớm đã chốt, tổng |
| Khả dụng xe/tài xế | Duy | Hoàng, Huy | khoảng thời gian, đệm và danh sách xung đột; kiểm tra lại trong transaction xác nhận |
| Xác nhận nhiều chi tiết | Duy | Dũng | ID đầu/chi tiết, trạng thái, ảnh chụp giá, kế hoạch, tài xế và cọc yêu cầu |
| Giao/trả và tổng trạng thái | Dũng phối hợp Duy | View nhân viên/khách | không cập nhật mọi xe khi chỉ một xe trả; một nơi định nghĩa trạng thái |
| Tiền thực thu/hoàn/công nợ | Dũng | Duy và view khách | dữ liệu giao dịch ở cấp hợp đồng, nghĩa vụ hoàn khi hủy |
| ERD và script chung | Hoàng điều phối | Cả nhóm | bảng/khóa/ràng buộc, thứ tự migration, ai chạy, dữ liệu bị ảnh hưởng |

## 7 Thứ tự triển khai và mốc bàn giao

M0: cả nhóm đọc mô tả dữ liệu và quy tắc hiện tại; đối chiếu ghi chú EER còn lệch, ánh xạ lược đồ quan hệ, thống nhất sơ đồ lớp và giao kèo. Xác định giá/mốc/cọc/phí dùng cho dữ liệu kiểm thử; không biến số minh họa thành giá bắt buộc.
M1: Hoàng làm dữ liệu xe/bảng giá; Huy làm hồ sơ/ngữ cảnh; Duy làm model chi tiết/báo giá/lịch; Dũng làm model giao dịch/quyết toán với dữ liệu giả. Tất cả thành viên xác nhận kết nối JDBC trên máy phát triển tương ứng; giả lập ngữ cảnh trong test không phải đăng nhập thật.
M2: khách chọn hai xe → gửi yêu cầu → nhân viên xác nhận/phân công → giao từng xe → trả từng xe → quyết toán thu/hoàn. Không ghép bằng cách chép file cuối kỳ.
M3: kiểm tra đồng thời, quyền khách A/B, biểu giá tại mốc, báo cáo chống nhân dòng; nghiệm thu bản nộp trên Windows theo phạm vi đã chốt; hoàn thiện tài liệu và phần trình bày. Ngày và thời hạn của từng mốc được xác định theo lịch nộp của nhóm.

## 8 Cách chia file nhánh và review

Mỗi người tự tạo file chức năng trong package đúng, không tạo project Maven riêng. main nhận PR đã kiểm tra; không merge vào một thư mục mang tên thành viên. File dùng chung có người điều phối; người khác đề nghị thay đổi qua PR. SQL trên server chung thay đổi ngay cho mọi nhánh, nên chỉ chạy script được thống nhất; pull Git không tự migration.
PR phải ghi người phụ trách, yêu cầu/NV liên quan, trước/sau, màn hình khách/nhân viên nào, API/schema bị ảnh hưởng, dữ liệu/ca kiểm tra/kết quả thật và giới hạn còn lại. Tác giả tự chạy trước và giải thích được code. Review chéo: Huy xem Hoàng; Hoàng xem Huy; Duy/Dũng xem nhau; Hoàng kiểm tra tích hợp nhưng không thay tác giả chịu trách nhiệm.

## Phối hợp đổi nghiệp vụ ngày 10/11/2026

- **Hoàng:** chuyển thiết kế biểu giá sang MinDays/MaxDays/DailyRate, thêm giới hạn ưu đãi dài ngày và tỷ lệ giảm trả sớm theo phiên bản; chuẩn bị migration có review, không tự đổi nghĩa dữ liệu giá giờ đã có.
- **Huy:** giữ hồ sơ/định danh; phối hợp dữ liệu tài xế và lịch phục vụ/nghỉ. Không mặc định tài xế làm D × 24 giờ khi xe thuê D ngày.
- **Duy:** tính PlannedBilledDays từ khoảng dự kiến, giữ lịch theo giờ chính xác; lưu đơn giá/tỷ lệ giảm đã chốt, bàn giao giờ nhận/trả dự kiến và dữ liệu chi tiết cho Dũng. Đối chiếu code đang theo giờ trước khi tích hợp.
- **Dũng:** tính ngày nguyên chưa dùng, khoản giảm theo từng xe, lưu kết quả/căn cứ nhận xe; quyết toán trừ khoản giảm rồi mới xác định phải thu/hoàn. Không ghi PAYMENT hoàn chỉ vì giảm nghĩa vụ và giảm cả tiền xe và phụ thu tài xế tương ứng, không giảm phụ phí khác.

Các thay đổi giá ngày, phụ thu phần trăm và chuyển tự lái đã có trong luồng JDBC; chi tiết nghiệm thu nằm trong kiem-thu-nghiep-vu.md. Không chờ cả bốn xong mới đối chiếu: thống nhất tên/đơn vị và dữ liệu chốt trước khi tiếp tục từng phần.

Chính sách phụ thu có tài xế: Hoàng quản lý DriverSurchargePercent tại phiên bản biểu giá (bản đầu 20%); Huy bỏ đơn giá giờ tài xế khỏi thiết kế hồ sơ, quản lý lương ngoài phạm vi; Duy bỏ nhập giờ/đơn giá phục vụ, chốt tỷ lệ và số tiền phụ thu ở từng chi tiết khi gửi; Dũng tính giảm trả sớm trên cả tiền xe và phụ thu tương ứng theo nguyên ngày chưa dùng. Cả nhóm vẫn kiểm tra điều kiện và lịch tài xế.

Chuyển sang tự lái một lần (NV12A): Huy kiểm tra hồ sơ người nhận tự lái; Duy quản lý đề nghị/duyệt theo từng chi tiết, người duyệt, mốc phục vụ và cập nhật lịch tài xế; Dũng ghi bàn giao chuyển với km/tình trạng, tính DriverModeReductionAmount và giảm trả sớm không trùng; Hoàng tích hợp màn hình và thuộc tính ERD. Không sửa hình thức ban đầu, không thêm nhiều chặng, không tự hủy đơn đã giao.

## Đối chiếu bản hoàn thiện

Cả bốn phần tích hợp vào MainApp, dùng chung SQL Server, phiên và service. Giao diện hiện dựng bằng Java/CSS, không yêu cầu FXML. Giỏ chưa gửi là bản soạn trên giao diện; thay yêu cầu đã gửi áp dụng hủy/tạo mới. Tiêu chí từng mã chức năng và bằng chứng kiểm tra xem [kiểm thử nghiệp vụ](kiem-thu-nghiep-vu.md). Bản nộp nghiệm thu trên Windows/Java 21; Mac là môi trường phát triển thêm nếu nhóm cần sau này.


## Phân công và tỷ lệ đóng góp phục vụ báo cáo

Nhóm nộp bài: **N24DCCN019**. Tỷ lệ dưới đây được nhóm chốt theo khối lượng nhiệm vụ và trách nhiệm tích hợp, không quy đổi từ số commit hoặc số dòng mã.

### Môn lập trình hướng đối tượng

| Họ tên | MSSV | Nội dung phụ trách | Đóng góp |
|---|---|---|---|
| Lăng Mạnh Hoàng | N24DCCN029 | Danh mục xe, biểu giá, điều hướng, JDBC và tích hợp hệ thống | 30% |
| Nguyễn Đăng Huy | N24DCCN034 | Hồ sơ khách hàng, tài xế, tài khoản, phiên và phân quyền | 20% |
| Nguyễn Hoàng Thái Duy | N24DCCN023 | Đặt nhiều xe, báo giá, xác nhận, lịch và lựa chọn thanh toán cọc | 25% |
| Phạm Văn Dũng | N24DCCN019 | Giao nhận, phụ phí, thu hoàn, quyết toán và báo cáo | 25% |

### Môn CSDL phần 1 thiết kế ERD và triển khai SQL

| Họ tên | MSSV | Nội dung phụ trách | Đóng góp |
|---|---|---|---|
| Lăng Mạnh Hoàng | N24DCCN029 | ERD/EER, xe và biểu giá; điều phối lược đồ và tích hợp SQL | 30% |
| Nguyễn Đăng Huy | N24DCCN034 | Hồ sơ khách, nhân viên, tài xế, tài khoản và ràng buộc định danh | 20% |
| Nguyễn Hoàng Thái Duy | N24DCCN023 | Đơn/chi tiết, khóa ngoại, giá chốt và truy vấn lịch thuê | 25% |
| Phạm Văn Dũng | N24DCCN019 | Biên bản, phụ phí, thanh toán; đối chiếu toàn vẹn và dữ liệu báo cáo | 25% |

### Môn CSDL phần 2 Chương 22 Database Recovery Techniques

| Họ tên | MSSV | Nội dung phụ trách | Đóng góp |
|---|---|---|---|
| Lăng Mạnh Hoàng | N24DCCN029 | Khái niệm, WAL, bộ đệm, checkpoint; tổng hợp báo cáo và tích hợp demo | 25% |
| Nguyễn Đăng Huy | N24DCCN034 | Deferred/immediate update, shadow paging; bảng so sánh và ví dụ UNDO/REDO | 25% |
| Nguyễn Hoàng Thái Duy | N24DCCN023 | ARIES, LSN/CLR và truy vết phục hồi; nội dung slide Chương 22 | 25% |
| Phạm Văn Dũng | N24DCCN019 | 2PC, backup/restore; kịch bản đối chiếu kết quả và kiểm tra demo | 25% |
