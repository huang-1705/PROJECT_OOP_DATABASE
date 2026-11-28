# Kiểm thử nghiệp vụ

Phạm vi nghiệm thu là các chức năng H01–H04, Y01–Y04, D01–D06 và U01–U06 trong phân công, theo quy tắc nghiệp vụ hiện tại. Java 21, JavaFX và SQL Server là môi trường chạy. Ảnh xe do nhóm bổ sung sau; danh mục vẫn hiện thông tin, giá và trạng thái khi chưa có ảnh.

## Chạy kiểm tra

Từ gốc kho mã (nơi chứa OOP_QUAN_LY_THUE_XE/code/, CSDL_QUAN_LY_THUE_XE/ và docs/) trong PowerShell:

```powershell
.\CSDL_QUAN_LY_THUE_XE\P1_THIET_KE_ERD\SQL\tests\chay_kiem_tra.ps1 -GiaoDien
```

Cần SQL Server localhost đang chạy và Windows Authentication có quyền tạo database/login kiểm thử. Không truyền mật khẩu ứng dụng thật vào test. Bộ chạy tạo QUAN_LY_THUE_XE_VERIFY_HOANG và login riêng, dựng khóa/ràng buộc trước dữ liệu, chạy Java bằng tài khoản giới hạn quyền, rồi dọn database/login/config trong finally. Nếu database kiểm thử đã tồn tại, bộ chạy dừng để tránh ghi đè.

Kết quả JUnit nằm trong OOP_QUAN_LY_THUE_XE/code/target/surefire-reports. Kiểm tra số lỗi, số thất bại và số bỏ qua; chỉ build thành công nhưng các test JDBC/UI bị bỏ qua thì chưa đủ nghiệm thu. Ảnh chụp giao diện nằm trong OOP_QUAN_LY_THUE_XE/code/target, không đưa dữ liệu kiểm thử vào database đang sử dụng.

## Đối chiếu đủ 20 mục chức năng của bốn phần

| Mã | Chức năng trong bản triển khai | Màn hình/service chính |
|---|---|---|
| H01 | Danh mục, chi tiết, lọc loại/chỗ/thời gian, giá và khả dụng | DanhMucView, DatThueService |
| H02 | Thêm/sửa/tìm xe, tình trạng vận hành, phiên bản chống ghi đè | QuanLyXeView, XeService |
| H03 | Soạn/công bố/thay phiên bản, mức giá ngày và chính sách | QuanLyXeView, BieuGiaService, BieuGia |
| H04 | Khởi chạy, điều hướng khách/nhân viên và lỗi kết nối | MainApp, Ui, KetNoiDatabase |
| Y01 | Đăng ký/đăng nhập/đăng xuất và hồ sơ cá nhân | MainApp, HoSoCaNhanView, DangNhapService |
| Y02 | Tìm/thêm/sửa khách và lập hồ sơ tại quầy không cần account | HoSoView, ChonKhachForm, HoSoService |
| Y03 | Tìm/thêm/sửa tài xế, giấy phép, tình trạng và xem lịch | HoSoView, HoSoService, DatThueService |
| Y04 | Phiên, kiểm tra tài khoản đang hoạt động, quyền và chủ sở hữu | PhienDangNhap, DangNhapService |
| D01 | Chọn/bỏ nhiều xe, chung khoảng thuê/hình thức và tổng giá | DanhMucView |
| D02 | Gửi yêu cầu, xem đơn/chi tiết riêng của khách | DonCuaToiView, DatThueService |
| D03 | Lập hộ, kiểm tra địa chỉ/hồ sơ/điều khoản và phân công | DonThueView, NhanXeForm, NguoiLaiService |
| D04 | Hủy chờ duyệt; nhân viên xử lý hủy xe chưa giao; thay yêu cầu bằng hủy/tạo lại | DonCuaToiView, DonThueView, GiaoNhanService |
| D05 | Lịch xe/tài xế/người tự lái, giáp ranh và thực tế quá hạn | DonThueRepository, NguoiLaiService, GiaoNhanService |
| D06 | Chọn mức theo số ngày, phụ thu, ảnh chụp giá và chính sách | DatThueService, ThoiGianThue, BieuGia |
| U01 | Kiểm tra cọc/người lái rồi giao từng xe | XuLyDonView, GiaoNhanService |
| U02 | Nhận từng xe, giờ/km/tình trạng, muộn và bảo trì | XuLyDonView, GiaoNhanService |
| U03 | Tạm tính và chốt giảm trả sớm/chuyển tự lái, phụ phí, số dư | QuyetToanService, TinhTienThue |
| U04 | Ghi tiền thật, tiền mặt/chuyển khoản, điều chỉnh có gốc, chống lặp | ThanhToanService |
| U05 | Khách xem biên bản, khoản tiền và quyết toán của đơn thuê do khách hàng đứng tên | XuLyDonView ở quyền chỉ đọc |
| U06 | Lọc ngày/trạng thái, thu/hoàn/thu ròng, công nợ, xe quá hạn | BaoCaoView, ThongKeService |

## Tình huống và kết quả phải đạt

Mỗi test JDBC thực hiện nhiều bước bằng service thật và đọc lại SQL, không chỉ kiểm tra form mở được. Các ca dưới đây dùng dữ liệu được tạo riêng cho từng lần chạy.

| Phần | Tình huống | Kết quả cần đạt | Bộ kiểm tra |
|---|---|---|---|
| Hoàng | Thêm xe trùng biển số; sửa bằng phiên bản cũ; lỗi ở dữ liệu xe con | Từ chối; không lưu dở hoặc ghi đè dữ liệu người khác | JdbcNghiepVuTest |
| Hoàng | Xe điện có xi-lanh; năm/thông số không hợp lệ | Từ chối ở model và ràng buộc SQL tương ứng | QuyTacTest, kiểm tra SQL |
| Hoàng | Mức giá khuyết/chồng, tăng đơn giá, giảm tổng qua mốc hoặc vượt ưu đãi | Không công bố biểu giá | QuyTacTest |
| Hoàng | Hai phiên công bố biểu giá trùng hiệu lực | Một phiên thành công; đơn đã gửi giữ ảnh chụp giá cũ | JdbcNghiepVuTest |
| Hoàng | Sửa xe đang giữ lịch hoặc quá hạn chưa trả | Bị chặn; dòng đã hủy không tiếp tục khóa xe | JdbcNghiepVuTest, GiaoNhanJdbcTest |
| Huy | Khách A sửa hồ sơ B, tự đổi trạng thái hoặc gọi chức năng nhân viên | Bị từ chối tại service | JdbcNghiepVuTest |
| Huy | Đổi/xóa CCCD sau xác nhận, sau trả xe nhưng chưa chốt hoặc chưa hoàn đủ | Bị chặn cả khách và nhân viên; vẫn sửa liên hệ; mở khóa khi xử lý xong | JdbcNghiepVuTest, GiaoNhanJdbcTest |
| Huy | Sai mật khẩu, salt khác nhau, tài khoản bị khóa hoặc đã đăng xuất | Không xác thực; phiên cũ không thao tác tiếp | MatKhauTest, JdbcNghiepVuTest |
| Huy | Khách đăng ký, nhân viên lập hồ sơ không có account, tìm khách cũ | Không nâng quyền; tái sử dụng đúng hồ sơ; không tạo account cho khách tại quầy | JdbcNghiepVuTest, GiaoDienTest |
| Huy | Tài xế nghỉ việc/hết hạn hoặc đang có lịch | Không phân công không hợp lệ; không sửa hồ sơ phá lịch đã chốt | JdbcNghiepVuTest |
| Duy | 24 giờ, 24 giờ cộng một phần giây, 25 giờ | Lần lượt 1, 2, 2 ngày; lịch giữ theo giờ thật | QuyTacTest |
| Duy | Gửi hai yêu cầu cùng xe | Chờ duyệt chưa giữ lịch; chỉ kiểm tra giữ lịch khi xác nhận | JdbcNghiepVuTest |
| Duy | Hai phiên xác nhận cùng xe hoặc hai xe khác nhau cùng tài xế | Tối đa một đơn được xác nhận | JdbcNghiepVuTest |
| Duy | Một xe bận trong đơn nhiều xe, các xe trước đã bắt đầu phân công | Rollback toàn bộ phân công/xác nhận; đơn vẫn chờ duyệt | JdbcNghiepVuTest |
| Duy | Hai khoảng giáp ranh; lượt trước quá hạn thực tế | Giáp ranh được đặt; chưa trả xe thì không giao lượt sau | JdbcNghiepVuTest, GiaoNhanJdbcTest |
| Duy | Giao tận nơi chưa duyệt địa chỉ; thay điều khoản sau khi khách đồng ý | Chưa xác nhận; thay điều khoản phải yêu cầu đồng ý lại | JdbcNghiepVuTest |
| Duy | Cọc lớn hơn tiền thuê | Không lưu điều khoản sai, không làm mất chấp thuận trước đó | JdbcNghiepVuTest |
| Duy | Khách xem tài xế của đơn thuê do họ đứng tên và thử truy cập đơn của khách khác | Xem được tên/điện thoại/kế hoạch đúng đơn; từ chối truy cập chéo | JdbcNghiepVuTest, GiaoDienTest |
| Duy/Dũng | Chọn tại cửa hàng/chuyển khoản; đổi điều khoản trước thu tiền | Lưu lựa chọn, không tự tạo PAYMENT; điều khoản mới xóa lựa chọn/chấp thuận cũ | JdbcNghiepVuTest, GiaoDienTest |
| Duy/Dũng | Thu cọc khi chờ duyệt; hai đơn cùng cọc cho một xe | Chỉ thu sau chấp thuận, chưa giữ lịch; chỉ một đơn được xác nhận lịch trùng | JdbcNghiepVuTest |
| Huy/Duy | Thiếu CCCD trước chấp thuận/QR/thu cọc; bổ sung rồi thử lại | Từ chối khi thiếu; chưa nhận tiền vẫn bổ sung được để tiếp tục, nhận tiền rồi khóa | JdbcNghiepVuTest |
| Huy/Duy | Đã thu cọc rồi sửa điều khoản/phương thức/CCCD | Chặn sửa, giữ hồ sơ và giao dịch; muốn đổi yêu cầu thì hủy/hoàn/lập lại | JdbcNghiepVuTest |
| Dũng | Hủy hoặc từ chối đơn đã thu cọc; hoàn thiếu/thừa | Nghĩa vụ 0; chỉ hoàn sau chốt, không vượt tiền giữ, giữ trạng thái hủy/từ chối và công nợ hoàn | JdbcNghiepVuTest |
| Giao diện | QR trước/sau thu một phần và đủ cọc | Hiện mã đơn và cọc còn thiếu; đủ cọc thì không yêu cầu chuyển thêm | GiaoDienTest |
| Dũng | Thiếu cọc; đủ cọc; gửi lặp biên bản/giao dịch | Thiếu thì chặn giao; đủ thì giao; lặp không ghi hai lần | GiaoNhanJdbcTest |
| Dũng | Giao sớm, giao trước xác nhận hoặc ghi giờ tương lai | Từ chối; giao trễ cần thỏa thuận và ghi chú | GiaoNhanJdbcTest |
| Dũng | Nhận một trong nhiều xe; km/giờ lùi; xe cần bảo trì | Chỉ đổi đúng xe; chặn dữ liệu lùi; xe hỏng không tự sẵn sàng | GiaoNhanJdbcTest |
| Dũng | Hủy xe chưa giao làm cọc ban đầu lớn hơn tiền thuê còn lại | Cọc cần đủ giảm theo xe còn thuê, giữ cọc ban đầu và giao được xe còn lại | GiaoNhanJdbcTest |
| Dũng | Đã thu cọc rồi hủy một xe | Không tự hoàn khi chưa xử lý đủ các xe; giữ tiền để quyết toán | GiaoNhanJdbcTest |
| Dũng | Đặt 72 giờ, trả sau 30 giờ, giá 800.000/ngày, phụ thu 20%, giảm 80% | Giảm 768.000; nghĩa vụ thuê còn 2.112.000 trước phụ phí | TinhTienThueTest |
| Dũng | Đặt 25 giờ, trả sau 2 giờ; tỷ lệ 0%/100%; trả ngay | Chỉ giảm nguyên khối 24 giờ, giữ tối thiểu một ngày, không âm tiền | TinhTienThueTest |
| Dũng | Chuyển một lần có tài xế sang tự lái rồi trả sớm | Giải phóng tài xế đúng mốc, không giảm trùng phụ thu, không đổi xe khác | TinhTienThueTest, GiaoNhanJdbcTest |
| Dũng | Trả muộn một phần giây hoặc một phút | Làm tròn lên một giờ phí; chỉ phát sinh một khoản muộn | TinhTienThueTest, GiaoNhanJdbcTest |
| Dũng | Còn xe chưa xử lý; còn nợ hoặc cần hoàn | Không hoàn tất sớm; hoàn chỉ sau chốt và không vượt tiền còn giữ | GiaoNhanJdbcTest |
| Dũng | Tiền mặt khách đưa lớn hơn số thu; điều chỉnh chênh lệch | Tổng chỉ tính số thu; giữ giao dịch gốc và tham chiếu đúng đơn | GiaoNhanJdbcTest |
| Dũng | Một đơn ba xe và hai giao dịch thu | Đếm 1 đơn/3 xe; tổng thu không nhân theo số xe | GiaoNhanJdbcTest |
| Chung | Tổng nhiều xe vượt giới hạn lưu tiền | Từ chối trước khi lưu BOOKING/BOOKING_DETAIL, không để đơn dở | JdbcNghiepVuTest |
| Giao diện | Cửa sổ đóng trước khi tải xong; thiếu cấu hình rồi khôi phục | Không cập nhật cửa sổ cũ; báo lỗi và nạp lại được | GiaoDienTest |
| Chung | Lỗi sau khi chèn biên bản hoặc hai yêu cầu gửi lặp đồng thời | Rollback đầy đủ; một thao tác chỉ một bản ghi | GiaoNhanJdbcTest |
| Chung | Khách tự ghi tiền, xem báo cáo toàn cửa hàng; SQL login thử DDL/sửa sổ tiền | Bị từ chối theo quyền | JdbcNghiepVuTest, GiaoNhanJdbcTest |
| Giao diện | Nhân viên tạo/sửa xe/giá, tìm đơn, lập hộ; khách đặt/xem/hủy/chấp thuận/sửa hồ sơ | Màn hình gọi service/SQL, thông báo đúng và không hiện thao tác sai quyền | GiaoDienTest |

## Trình diễn bằng tay

1. Mở MainApp, đăng ký một khách mới, cập nhật CCCD; chọn nhiều xe và gửi yêu cầu. Đối chiếu SQL: một CUSTOMER, một BOOKING, nhiều BOOKING_DETAIL. Gửi chưa giữ lịch.
2. Đăng nhập nhân viên: tìm đơn bằng mã/tên/biển số, lập cọc/phí muộn; nếu giao tận nơi, tra địa chỉ và duyệt khả năng phục vụ. Quay lại khách để đồng ý điều khoản, rồi nhân viên xác nhận. Với có tài xế, phân công mỗi xe một tài xế đủ điều kiện và kế hoạch phục vụ.
3. Nhân viên đối soát tiền thực, ghi cọc, xác minh người tự lái nếu cần rồi giao từng xe. Thử giao cùng xe lần hai để thấy bị chặn. Chưa nhận đủ xe thì đơn chưa kết thúc.
4. Nhận từng xe theo giờ/km thực; xem tạm tính và phụ phí. Thử hoàn trước chốt để thấy bị chặn; chốt sau khi mọi xe đã trả/hủy, thu hoặc hoàn đúng số còn thiếu/dư. Khách hàng xem lại biên bản và lịch sử thu/hoàn thuộc đơn thuê tương ứng.
5. Mở báo cáo theo ngày giao dịch, đối chiếu từng khoản thu/hoàn và số xe. Mở CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/SQL/kiem_tra/20_kiem_tra_nghiem_thu.sql trong SSMS; các nhóm lỗi phải rỗng.

Các thao tác trình diễn ghi dữ liệu thật vào database đang cấu hình. Chỉ ghi đã thu/hoàn khi thực sự đối soát tiền; khi diễn tập phải dùng database kiểm thử, không ghi giả vào sổ đang sử dụng. Không đổi thời gian/trạng thái bằng SQL để tạo bằng chứng hoàn tất trên database chung.

## Các điểm đã đối chiếu và chốt lại

| Điểm lệch hoặc rủi ro | Phương án đã được chấp thuận |
|---|---|
| Thiết kế có NHAP nhưng ứng dụng chỉ lưu sau gửi | Giỏ là dữ liệu tạm trên giao diện; bỏ NHAP khỏi trạng thái BOOKING; mỗi đơn được lưu có ít nhất một chi tiết |
| CCCD được sửa khi đang xử lý đơn | Chặn đổi/xóa CCCD khi còn đơn xác nhận hoặc đã nhận cọc chưa xử lý xong xe hoặc tiền; vẫn cho sửa liên hệ |
| Cọc cao hơn tiền thuê làm không thể giao xe | Cọc trả trước không vượt tiền thuê; mức cần đủ giảm theo các xe không hủy, giữ thỏa thuận ban đầu |
| Thay thông số xe sau khi đã xác nhận lịch | Khóa hồ sơ xe khi còn giữ lịch hoặc thực tế chưa trả; loại trừ dòng đã hủy |
| Phân công yêu cầu Windows và Mac | Bản nộp được nghiệm thu trên Windows/Java 21 |

## Giới hạn đã chốt

Giỏ chưa gửi nằm trên giao diện, đóng ứng dụng sẽ mất giỏ. Sửa yêu cầu đã gửi dùng hủy/tạo lại; hủy đơn đã xác nhận do nhân viên xử lý theo liên hệ khách. Chưa có admin, GPS, cổng thanh toán, lương, tiền thế chấp riêng, sửa biên bản chính thức hoặc đổi tài xế nhiều ca. Ảnh xe được bổ sung sau theo phạm vi đã thống nhất. JDBC trực tiếp phù hợp môi trường đồ án nội bộ; chưa nghiệm thu phát hành cho người dùng công cộng trên Internet. Phạm vi bản nộp được chốt trên Windows; chưa xác nhận chạy trên Mac.

## Kết quả ngày 21/11/2026 sau tích hợp thanh toán

Đã tích hợp origin/main tại 08ae1b5 (PR #15 của Duy) vào nhánh hoang cùng các sửa lỗi và quy tắc cọc chờ duyệt. Lượt 47 test trước đó chỉ kiểm tra nhánh cũ, chưa gồm PR này; kết quả dưới đây thay thế kết luận cũ cho phần tích hợp.

Windows/Java 21/SQL Server: 52 test, không lỗi, không thất bại, không bỏ qua. Gồm giao diện 1, giao nhận JDBC 15, hồ sơ/đặt thuê JDBC 23, mật khẩu 1, quy tắc 5, tính tiền 7. Test giao diện gồm chọn hai phương thức, QR và số cọc còn thiếu sau đối soát, cùng các thao tác xuyên suốt trước đây. Maven package thành công sau lượt test (bước đóng gói không chạy lại test).

Log: OOP_QUAN_LY_THUE_XE/code/target/nghiem-thu-tich-hop-thanh-toan.log; JUnit: OOP_QUAN_LY_THUE_XE/code/target/surefire-reports; ảnh QR: OOP_QUAN_LY_THUE_XE/code/target/thanh-toan-coc-qr.png. Ảnh đã kiểm tra trực quan. Các kết quả trong thư mục target của dự án Maven chỉ lưu cục bộ.

Migration 07 và 08 đã kiểm tra chạy lặp trên database riêng, sau đó áp dụng trên server chung. SQL 20 chạy chỉ đọc trên QUAN_LY_THUE_XE, các nhóm lỗi đều rỗng. Database/login/config kiểm thử đã dọn và kiểm tra không còn. Không tạo đơn hoặc ghi thu/hoàn thử vào database chung. Chưa kiểm tra lại trực tiếp ứng dụng trên máy thành viên khác qua Tailscale; kết quả server không thay thế xác nhận ở máy đó.

ERD_V2 giữ BOOKING (1,N) ở BAO_GOM và thêm DepositPaymentMethod trong nguồn Mermaid, đối tượng draw.io, SVG/PNG. PNG giữ độ phân giải 5611 × 6803; vùng thay đổi đã kiểm tra trực quan. Không tăng số thực thể/quan hệ.

Quy tắc áp dụng: CCCD bắt buộc trước khi nhận cọc. Service kiểm tra trước chấp thuận điều khoản có cọc, đọc hướng dẫn chuyển khoản khi còn thiếu cọc và ghi thu; nếu chưa nhận tiền thì vẫn bổ sung/sửa được CCCD, đã nhận tiền thì khóa tới khi xử lý xong. Tránh trường hợp nhận cọc rồi bị khóa bổ sung CCCD để xác nhận.


## Kiểm tra sau khi tách cấu trúc OOP và CSDL

Maven chạy tại OOP_QUAN_LY_THUE_XE/code/; script kiểm thử được gọi từ gốc Git bằng `.\CSDL_QUAN_LY_THUE_XE\P1_THIET_KE_ERD\SQL\tests\chay_kiem_tra.ps1`. Mã Java, SQL và ERD được giữ nguyên nội dung khi chuyển thư mục. MainApp đã khởi động và đọc danh mục qua cấu hình cục bộ ở OOP_QUAN_LY_THUE_XE/code/config/; không ghi dữ liệu thử vào database chung.

Lượt kiểm tra sau di chuyển: 27 test quy tắc/tìm kiếm/phiên và 15 test giao nhận JDBC qua. Nhóm JdbcNghiepVuTest có 5 ca qua, 1 thất bại và 17 lỗi do luồng gửi đơn cũ truyền phương thức cọc null vào Set.of(...).contains(...). Đoạn code này đã có trước khi đổi cấu trúc; cần cập nhật luồng gọi và kiểm thử theo cơ chế gửi đơn hiện tại trước khi nghiệm thu lại toàn bộ. Một test giao diện toàn luồng không được bật trong lượt chạy này; không dùng kết quả chuyển thư mục để khẳng định toàn bộ nghiệp vụ đều đạt.


## Kiểm tra sau đóng gói báo cáo ngày 28 tháng 11 năm 2026

- Maven chạy tại OOP_QUAN_LY_THUE_XE/code bằng Java 21: test/package thành công.
- Sáu lớp kiểm thử đơn vị và hàm hỗ trợ: 27 ca đạt, 0 thất bại, 0 lỗi, 0 bỏ qua.
- MainApp khởi động và đọc danh mục bằng cấu hình mặc định ở vị trí mới; kiểm tra chỉ đọc trên database đang dùng.
- 62 tệp Java giữ nguyên nội dung trong lần sắp xếp này; bỏ dependency javafx-fxml không sử dụng.
- File cấu hình riêng giữ nguyên và tiếp tục bị Git bỏ qua. Bộ chạy JDBC đã cập nhật đường dẫn và được kiểm tra cú pháp PowerShell.
- Không chạy lại toàn bộ JDBC/UI hoặc áp dụng migration trong lần đóng gói. Lỗi luồng gửi với phương thức cọc null được ghi ở phần kết quả trước vẫn cần xử lý riêng; video trình bày không thay thế việc nghiệm thu đó.
- Video OOP và Chương 22 được sao chép từ các bản hoàn chỉnh 1,5× đã có; checksum xác nhận không đổi nội dung.
