# Kiểm thử nghiệp vụ

Phạm vi nghiệm thu là các chức năng H01–H04, Y01–Y04, D01–D06 và U01–U06 trong phân công, theo quy tắc nghiệp vụ hiện tại. Java 21, JavaFX và SQL Server là môi trường chạy. Ảnh xe do nhóm bổ sung sau; danh mục vẫn hiện thông tin, giá và trạng thái khi chưa có ảnh.

## Chạy kiểm tra

Từ thư mục gốc dự án trong PowerShell:

```powershell
.\database\tests\chay_kiem_tra.ps1 -GiaoDien
```

Cần SQL Server localhost đang chạy và Windows Authentication có quyền tạo database/login kiểm thử. Không truyền mật khẩu ứng dụng thật vào test. Bộ chạy tạo QUAN_LY_THUE_XE_VERIFY_HOANG và login riêng, dựng khóa/ràng buộc trước dữ liệu, chạy Java bằng tài khoản giới hạn quyền, rồi dọn database/login/config trong finally. Nếu database kiểm thử đã tồn tại, bộ chạy dừng để tránh ghi đè.

Kết quả JUnit nằm trong target/surefire-reports. Kiểm tra số lỗi, số thất bại và số bỏ qua; chỉ build thành công nhưng các test JDBC/UI bị bỏ qua thì chưa đủ nghiệm thu. Ảnh chụp giao diện nằm trong target, không đưa dữ liệu kiểm thử vào database đang sử dụng.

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
| Duy | Khách xem tài xế đơn mình và thử xem đơn người khác | Xem được tên/điện thoại/kế hoạch đúng đơn; từ chối truy cập chéo | JdbcNghiepVuTest, GiaoDienTest |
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
| Chung | Lỗi sau khi chèn biên bản hoặc hai yêu cầu gửi lặp đồng thời | Rollback đầy đủ; một thao tác chỉ một bản ghi | GiaoNhanJdbcTest |
| Chung | Khách tự ghi tiền, xem báo cáo toàn cửa hàng; SQL login thử DDL/sửa sổ tiền | Bị từ chối theo quyền | JdbcNghiepVuTest, GiaoNhanJdbcTest |
| Giao diện | Nhân viên tạo/sửa xe/giá, tìm đơn, lập hộ; khách đặt/xem/hủy/chấp thuận/sửa hồ sơ | Màn hình gọi service/SQL, thông báo đúng và không hiện thao tác sai quyền | GiaoDienTest |

## Trình diễn bằng tay

1. Mở MainApp, đăng ký một khách mới, cập nhật CCCD; chọn nhiều xe và gửi yêu cầu. Đối chiếu SQL: một CUSTOMER, một BOOKING, nhiều BOOKING_DETAIL. Gửi chưa giữ lịch.
2. Đăng nhập nhân viên: tìm đơn bằng mã/tên/biển số, lập cọc/phí muộn; nếu giao tận nơi, tra địa chỉ và duyệt khả năng phục vụ. Quay lại khách để đồng ý điều khoản, rồi nhân viên xác nhận. Với có tài xế, phân công mỗi xe một tài xế đủ điều kiện và kế hoạch phục vụ.
3. Nhân viên đối soát tiền thực, ghi cọc, xác minh người tự lái nếu cần rồi giao từng xe. Thử giao cùng xe lần hai để thấy bị chặn. Chưa nhận đủ xe thì đơn chưa kết thúc.
4. Nhận từng xe theo giờ/km thực; xem tạm tính và phụ phí. Thử hoàn trước chốt để thấy bị chặn; chốt sau khi mọi xe đã trả/hủy, thu hoặc hoàn đúng số còn thiếu/dư. Khách xem lại biên bản và tiền của mình.
5. Mở báo cáo theo ngày giao dịch, đối chiếu từng khoản thu/hoàn và số xe. Mở database/20_kiem_tra_nghiem_thu.sql trong SSMS; các nhóm lỗi phải rỗng.

Các thao tác trình diễn ghi dữ liệu thật vào database đang cấu hình. Chỉ ghi đã thu/hoàn khi thực sự đối soát tiền; khi diễn tập phải dùng database kiểm thử, không ghi giả vào sổ đang sử dụng. Không đổi thời gian/trạng thái bằng SQL để tạo bằng chứng hoàn tất trên database chung.

## Giới hạn đã chốt

Giỏ chưa gửi nằm trên giao diện, đóng ứng dụng sẽ mất giỏ. Sửa yêu cầu đã gửi dùng hủy/tạo lại; hủy đơn đã xác nhận do nhân viên xử lý theo liên hệ khách. Chưa có admin, GPS, cổng thanh toán, lương, tiền thế chấp riêng, sửa biên bản chính thức hoặc đổi tài xế nhiều ca. Ảnh xe bổ sung sau theo lựa chọn của Hoàng. JDBC trực tiếp phù hợp môi trường đồ án nội bộ; chưa nghiệm thu phát hành cho người dùng công cộng hoặc trên Mac.

## Kết quả ngày 21/11/2026

Lượt chạy đầy đủ trên Windows/Java 21/SQL Server: 43 test, không lỗi, không thất bại, không bỏ qua. Sau đó bổ sung một ca công thức tại mức giảm 100% và ranh giới đúng/sau 24 giờ; chạy riêng TinhTienThueTest đạt cả 7 test. Tổng hiện có 44 test: giao diện 1, giao nhận JDBC 14, hồ sơ/đặt thuê JDBC 16, mật khẩu 1, quy tắc 5, tính tiền 7. Một test giao diện bao gồm nhiều thao tác xuyên suốt của cả hai vai trò.

Log đầy đủ: target/nghiem-thu-lan-2.log. Báo cáo JUnit: target/surefire-reports. Ảnh các màn hình mới: target/nghiem-thu-loc-don.png và target/nghiem-thu-tai-xe-phu-trach.png; đã kiểm tra trực quan. Các file trong target là kết quả cục bộ, không đưa lên Git.

SQL 20 đã chạy chỉ đọc trên QUAN_LY_THUE_XE; các nhóm phát hiện sai ràng buộc, loại con, điều khoản, phân công, biên bản, lịch chồng và quyết toán đều rỗng. Kết quả này chỉ phản ánh dữ liệu hiện có. Database, login và config kiểm thử đã được xác nhận không còn sau lượt chạy. Dữ liệu vận hành không được nạp thêm đơn/thanh toán trong đợt nghiệm thu này.
