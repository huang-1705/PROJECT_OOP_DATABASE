# Quy tắc nghiệp vụ hệ thống cho thuê xe

Cập nhật ngày 10/11/2026: phục vụ khách du lịch, giá thuê xe theo ngày 24 giờ và giảm tiền trả sớm theo nguyên ngày chưa sử dụng. Phương án này thay thế giá thuê xe theo giờ trong tài liệu cũ; code, SQL và hình ERD cần được cập nhật riêng. Tài liệu này quy định điều kiện được thực hiện nghiệp vụ, cách chuyển trạng thái và cách tính tiền để cả nhóm triển khai thống nhất. [Mô tả thiết kế dữ liệu](../CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD/mo-ta-thiet-ke-du-lieu.md) trình bày thực thể, thuộc tính, quan hệ; tài liệu này giải thích chúng vận hành như thế nào. Việc chốt thiết kế không có nghĩa các chức năng đã được lập trình hoặc kiểm thử.

Tên BOOKING chỉ hồ sơ thuê xuyên suốt từ yêu cầu đến quyết toán; BOOKING_DETAIL chỉ một xe trong hồ sơ đó. Những chỗ tài liệu cũ gọi HopDong/ChiTietHopDong tương ứng hai khái niệm này, chưa bổ sung một thực thể CONTRACT riêng. Luồng JDBC dùng DonThue và DonThue.ChiTiet cho hai khái niệm này.

## NV01 Phạm vi và hai giao diện

Hướng tới khách du lịch thuê xe qua đêm hoặc nhiều ngày. Ứng dụng desktop có hai giao diện khách hàng và nhân viên văn phòng, cùng dùng một hệ thống dữ liệu và cùng quy tắc nghiệp vụ. Tài xế là nhân viên được phân công, chưa có giao diện riêng. Chưa có admin, website, ứng dụng di động, GPS, cổng thanh toán, lương hoặc đổi xe/tài xế giữa chuyến.

| Nghiệp vụ | Khách hàng | Nhân viên văn phòng |
|---|---|---|
| Xe, lịch và giá | Xem thông tin được công bố và báo giá | Quản lý xe, địa điểm, biểu giá; kiểm tra lịch |
| Hồ sơ | Xem/sửa thông tin hồ sơ cá nhân được phép cập nhật | Quản lý hồ sơ phục vụ thuê, kiểm tra giấy tờ |
| Đặt thuê | Lập/gửi và theo dõi yêu cầu do khách hàng đứng tên | Lập hộ, tiếp nhận, xác nhận hoặc từ chối |
| Tài xế | Xem thông tin cần thiết khi đã phân công | Chọn tài xế đủ điều kiện cho từng xe |
| Hủy/thay đổi | Đề nghị xử lý yêu cầu do khách hàng đứng tên | Xử lý, ghi lý do và thỏa thuận với khách |
| Giao nhận, phụ phí | Xem hồ sơ của lần thuê do khách hàng đứng tên | Ghi giao/nhận từng xe và khoản phát sinh |
| Tiền | Xem cọc yêu cầu, giao dịch và số còn thu/hoàn | Ghi nhận tiền thực thu/hoàn và quyết toán |
| Báo cáo | Không xem báo cáo toàn cửa hàng | Xem hoạt động, quá hạn và đối soát tiền |

Khách không tự xác nhận booking, đổi giá, phân công tài xế hoặc tạo giao dịch đã thanh toán. Hai giao diện phải áp dụng cùng cách tính giá, lịch và quyết toán; không có một công thức riêng cho mỗi giao diện. Người phụ trách chức năng thực hiện các màn hình khách/nhân viên liên quan theo [phân công](phan-cong.md).

## NV02 Hồ sơ và tài khoản

1. CUSTOMER có CustomerID duy nhất; họ tên và số điện thoại bắt buộc. CCCD có thể thiếu khi mới lập nhưng phải đủ trước nhận cọc hoặc xác nhận thuê; không trùng khi được cung cấp. Khách và nhân viên không được đổi hoặc xóa CCCD khi còn đơn đã xác nhận chưa xử lý xong xe, chưa chốt quyết toán hoặc chưa cân bằng thu/hoàn. Đơn chờ duyệt đã nhận cọc cũng khóa CCCD cho tới khi hủy/từ chối, chốt và hoàn đủ; đơn chờ duyệt chưa nhận tiền chưa khóa CCCD; thông tin liên hệ vẫn được cập nhật bằng phiên bản hồ sơ hiện tại. Số điện thoại không mặc định duy nhất.
2. EMPLOYEE chia toàn phần, loại trừ thành DRIVER và OFFICE_EMPLOYEE. VEHICLE chia tương tự thành CAR và MOTORBIKE. Xăng/điện là loại năng lượng của xe. Không cho một đối tượng đồng thời thuộc hai loại con trong cùng nhóm chuyên biệt hóa.
3. ACCOUNT có tên đăng nhập duy nhất và thông tin băm mật khẩu. Mỗi tài khoản thuộc đúng một CUSTOMER hoặc một OFFICE_EMPLOYEE; không được thuộc cả hai hoặc không thuộc ai. Vai trò phải khớp hồ sơ. Mỗi hồ sơ có tối đa một tài khoản; nhân viên phải có tài khoản hoạt động để dùng ứng dụng.
4. Hồ sơ khách có thể tồn tại không có tài khoản khi nhân viên lập hộ. DRIVER chưa cần tài khoản riêng. Một người làm nhân viên vẫn có thể có hồ sơ khách khi thuê xe.
5. Khách hàng chỉ được truy cập dữ liệu thuộc hồ sơ cá nhân. Tài khoản bị khóa không được tiếp tục thực hiện nghiệp vụ; khách đăng ký không tự cấp quyền nhân viên. Tài khoản nhân viên được khởi tạo nội bộ, chưa có OTP/khôi phục mật khẩu trực tuyến.
6. Tailscale cấp kết nối mạng; SQL Login cấp quyền database; ACCOUNT xác định người sử dụng ứng dụng. Chúng không thay thế nhau. Mô hình JDBC trực tiếp hiện phục vụ đồ án nội bộ; quyền SQL rộng có thể vượt giới hạn giao diện, chưa coi đây là hệ thống phát hành cho khách thật.
7. Bản triển khai dùng PBKDF2WithHmacSHA256 của JDK, 600.000 vòng, salt ngẫu nhiên 16 byte và kết quả 32 byte. PasswordHash lưu cả định dạng, số vòng, salt và hash; không lưu mật khẩu rõ. Mật khẩu đăng ký dài 8–128 ký tự. Trạng thái tài khoản/hồ sơ được kiểm tra lại khi thao tác; đăng xuất vô hiệu phiên cũ.

## NV03 Đơn vị và dữ liệu lịch sử

Tiền thống nhất VND; ngày giờ nghiệp vụ theo Asia/Ho_Chi_Minh và lưu cả ngày lẫn giờ. Mã căn cước, giấy phép, biển số, số điện thoại là chuỗi nhận dạng, không dùng làm số để tính toán. Quy ước kiểu dữ liệu và mã nguồn nằm trong [cấu trúc dự án](cau-truc-du-an.md).

Hồ sơ khách, nhân viên, xe, địa điểm và dữ liệu nghiệp vụ đã có tham chiếu không bị xóa làm mất lịch sử; dùng trạng thái ngừng sử dụng khi cần. Thay đổi thông tin hiện hành không được làm thay đổi giá/địa chỉ đã ghi nhận cho lần thuê cũ. Dữ liệu mẫu chia sẻ không chứa giấy tờ hoặc mật khẩu thật.

## NV04 Một booking nhiều xe

Mỗi BOOKING thuộc đúng một khách đứng tên. Giỏ chưa gửi có thể chưa có xe và chỉ nằm trên giao diện; BOOKING chỉ được tạo sau khi gửi, phải có ít nhất một BOOKING_DETAIL. Mỗi chi tiết thuộc đúng một booking, tham chiếu đúng một xe và không lặp cặp booking–xe.

Tất cả xe trong cùng booking có chung thời gian dự kiến, hình thức SELF_DRIVE/WITH_DRIVER và cách/địa chỉ nhận xe. Khác một trong những điều kiện này thì tạo booking khác. Không yêu cầu địa điểm trả từ lúc đặt. Thời gian, địa điểm và tình trạng giao/nhận thực tế vẫn theo từng xe. Không lưu danh sách xe trong một ô, không dùng Xe1/Xe2/Xe3.

Nhân viên có thể lập hộ khách; lưu riêng người lập hộ và người xác nhận. Khách tự lập thì không có nhân viên lập hộ. Booking xác nhận phải có một OFFICE_EMPLOYEE xác nhận và thời điểm xác nhận.

## NV05 Xe, tài xế và người lái tự lái

Xe bảo trì/ngừng phục vụ không được xác nhận cho yêu cầu mới. Không sửa hồ sơ/thông số xe khi còn lịch đã xác nhận đang giữ hoặc xe thực tế chưa trả; dòng đã hủy không khóa hồ sơ xe. Xe trả sớm vẫn khóa đến hết lịch dự kiến theo NV07. Trạng thái sẵn sàng chỉ nói tình trạng vận hành, không bảo đảm trống mọi giờ. Biển số không trùng; thông số chỉ bắt buộc khi áp dụng, không yêu cầu xe điện có dung tích xi-lanh.

WITH_DRIVER phải có đúng một DRIVER cho mỗi chi tiết trước xác nhận. Tài xế phải đang làm, giấy phép còn hiệu lực/phù hợp và không có lịch trùng. Tiền tài xế tính riêng trên từng xe. SELF_DRIVE không phân công DRIVER và không tính tiền tài xế.

SELF_DRIVE phải có một SELF_DRIVE_RECIPIENT cho mỗi chi tiết trước bàn giao. Hồ sơ này lưu người thực tế nhận/lái, giấy tờ và nhân viên/thời điểm kiểm tra; không bắt buộc người lái có tài khoản hoặc là người đứng tên booking. Theo bản mô tả hiện tại, hồ sơ người lái được ghi nhận với đúng một nhân viên kiểm tra; chưa thiết kế hồ sơ kiểm tra dang dở. Một người không được nhận lái đồng thời hai xe trùng thời gian.

Người đại diện ký biên bản có thể khác người đứng tên và người trực tiếp lái. Không hỗ trợ thay xe, thay tài xế khác hoặc nhiều ca; cho phép một lần chuyển WITH_DRIVER sang tự lái trên từng chi tiết theo NV12A.

## NV06 Địa điểm

Khi đặt, khách chọn nhận tại cửa hàng (CUA_HANG) hoặc giao/đón tận nơi (GIAO_TAN_NOI). Nhận tại cửa hàng dùng LOCATION đang hoạt động, hệ thống hiện và lưu địa chỉ cửa hàng tại lúc gửi. Giao tận nơi cho nhập địa chỉ cụ thể, người nhận, điện thoại và chỉ dẫn nếu có; không bắt chọn điểm hẹn có sẵn và không tự động lấy GPS. Nhân viên tự tra cứu địa chỉ rồi xác nhận phục vụ được trước khi chốt đơn; lưu nhân viên và thời điểm duyệt địa chỉ.

Không yêu cầu khách biết hoặc nhập nơi trả khi đặt. Khi cần trả, khách liên hệ cửa hàng, báo địa chỉ; nhân viên tra cứu và thống nhất điểm/giờ đến lấy xe. Giờ trả dự kiến trong đơn vẫn bắt buộc để tính giá và kiểm tra lịch. Việc báo muốn trả chưa thay thế biên bản nhận xe hoặc tự kết thúc thuê; không tự phát sinh khoản phí giao/nhận chưa được khách đồng ý.

Mỗi biên bản lưu đúng địa chỉ thực tế và thời điểm giao/nhận; LOCATION chỉ tham chiếu khi giao/nhận tại cửa hàng. Địa chỉ tận nơi được ghi trực tiếp vào AddressSnapshot, không tạo LOCATION mới cho từng địa chỉ khách nhập. Thay địa chỉ danh mục không sửa địa chỉ đã lưu trong đơn/biên bản. Luồng biên bản nhận và quyết toán được tích hợp ở phần giao/trả của Dũng.

## NV07 Thời gian và lịch giữ tài nguyên

Kết thúc dự kiến phải sau bắt đầu. Khoảng giữ lịch là [bắt đầu, kết thúc), với khoảng đệm chuẩn bị bằng 0 trong phiên bản này. Hai lượt 08:00–10:00 và 10:00–12:00 không chồng lấn. Lịch giữ theo ngày giờ chính xác đã đặt, khác số ngày làm tròn để tính tiền. Ví dụ đặt 25 giờ tính hai ngày tiền nhưng không tự giữ xe đủ 48 giờ.

```text
TrungLich = BatDauMoi < KetThucCu AND KetThucMoi > BatDauCu
```

Kiểm tra riêng từng xe, từng tài xế và người lái tự lái khi có. Giỏ chưa gửi và đơn chờ duyệt/từ chối/hủy không giữ lịch. Chi tiết chưa hủy của booking xác nhận giữ lịch; xe trả sớm vẫn giữ đến hết dự kiến trong bản đầu. Hủy chi tiết trước giao giải phóng lịch của chi tiết đó.

Xe thực tế chưa trả quá hạn không được giao lượt mới dù giờ dự kiến đã hết; nhân viên phải xử lý ảnh hưởng lượt sau. Khi tài xế còn thực hiện chuyến chưa kết thúc cũng không phân công bàn giao chuyến khác trùng thực tế. Không tự dời lịch khách khác hoặc coi giờ dự kiến là bằng chứng đã nhận lại xe.

## NV08 Gửi, xác nhận và từ chối

Sau gửi, nhân viên lập điều khoản tiền cọc và phí muộn mỗi giờ/xe. Khách xem và đồng ý trước xác nhận; lập hộ tại quầy cho phép nhân viên ghi nhận sự đồng ý kèm căn cứ. Lưu thời điểm lập, thời điểm đồng ý, tài khoản ghi nhận và ghi chú. Sửa hai khoản này khi còn chờ duyệt phải xóa xác nhận đồng ý cũ và yêu cầu đồng ý lại. Cọc là khoản trả trước, không cộng thêm vào tổng tiền thuê. Lập/đồng ý điều khoản chưa giữ lịch.

Luồng chung: soạn giỏ tạm trên giao diện → chọn xe/thời gian/địa điểm/hình thức → xem báo giá → gửi CHO_DUYET → nhân viên kiểm tra → xác nhận hoặc từ chối có lý do. Nhân viên lập hộ cũng qua các điều kiện gửi và xác nhận, không bỏ kiểm tra.

Gửi yêu cầu phải có đủ thông tin khách, khoảng thời gian hợp lệ, cách/địa chỉ và liên hệ nhận xe, ít nhất một xe và giá hợp lệ cho từng xe. Nhận tại cửa hàng yêu cầu LOCATION còn phục vụ; giao tận nơi không cần LOCATION và được gửi chờ nhân viên kiểm tra địa chỉ. Gửi chưa giữ xe. Khi xác nhận phải duyệt được địa chỉ tận nơi, kiểm tra lại toàn bộ xe/tài xế/hồ sơ và điều khoản cọc/phí muộn khách đã đồng ý. Giấy tờ người lái tự lái phải đủ trước giao theo NV05.

Nếu một chi tiết xung đột thì không xác nhận dở các chi tiết khác. Hai phiên xác nhận cùng xe/tài xế trùng lịch không được cùng thành công. Không tự bỏ xe khỏi yêu cầu khách hoặc tăng giá xe đã báo để chữa xung đột.

## NV09 Trạng thái booking và chi tiết

| Trạng thái BOOKING | Ý nghĩa/điều kiện |
|---|---|
| CHO_DUYET | Đã gửi đủ yêu cầu; chưa giữ tài nguyên |
| TU_CHOI | Nhân viên từ chối, có lý do; không giữ lịch |
| DA_XAC_NHAN | Đủ điều kiện xác nhận, có người và thời điểm xác nhận |
| DANG_THUE | Đã giao ít nhất một xe, còn chi tiết chưa xử lý xong |
| DA_TRA_XE | Từng giao xe; mọi chi tiết đã trả hoặc hủy trước giao |
| HOAN_TAT | Xe xử lý xong, quyết toán chốt và tiền cân bằng |
| DA_HUY | Hủy toàn bộ trước khi giao xe nào; có thể còn phải hoàn |

Luồng trạng thái được lưu: CHO_DUYET → DA_XAC_NHAN → DANG_THUE → DA_TRA_XE → HOAN_TAT. CHO_DUYET có thể thành TU_CHOI; hồ sơ trước giao có thể DA_HUY khi được xử lý hủy. Không dùng DA_HUY để thay cho việc nhận lại xe đã giao. Khi DA_TRA_XE nhưng còn phải thu hoặc hoàn thì chưa HOAN_TAT.

Mỗi chi tiết có CHUA_GIAO → DANG_THUE → DA_TRA hoặc CHUA_GIAO → HUY_CHUA_GIAO. Nhận một xe không tự đánh dấu các xe khác đã trả. Trạng thái tổng được tổng hợp nhất quán từ chi tiết và tình trạng quyết toán, không cho sửa tùy ý thành hoàn tất.

## NV10 Biểu giá theo phiên bản và mức ngày

Mỗi PRICE_SCHEDULE thuộc đúng một xe. Phiên bản công bố không chồng khoảng hiệu lực cho cùng xe. Biểu giá nháp có thể chưa có mức; khi công bố phải bao phủ mọi số ngày nguyên từ 1 trở lên, không khuyết/chồng. Mỗi PRICE_TIER có MinDays, MaxDays (có thể không giới hạn) và DailyRate dương. Đây là giá ngày đã áp dụng ưu đãi của mức, không tiếp tục trừ một lượt discount nữa.

Mức được chọn thuộc biểu giá của chính xe trong chi tiết, có hiệu lực tại thời điểm gửi. Không chia lại giá theo các ngày lịch trong chuyến. Phiên bản đã sử dụng phải giữ lịch sử; thay giá tạo phiên bản mới.

```text
D = max(1, ceil((PlannedEnd − PlannedStart) / 24 gio))
TienXeKeHoach = D × DailyRateCuaMucChuaD
```

Một ngày là chu kỳ 24 giờ từ PlannedStart, không phải đổi ngày lúc 00:00. Khoảng đặt phải dương; 24 giờ tính 1 ngày, 24 giờ 1 phút hoặc 25 giờ tính 2 ngày. Tính đủ độ chính xác trước làm tròn. Khách chọn ngày giờ nhận/trả, hệ thống tính D và báo giá; không bắt khách bấm ghép các gói 3/5/12/24 giờ.

Ví dụ minh họa: 1–2 ngày giá 900.000/ngày, 3–6 ngày giá 800.000/ngày, từ 7 ngày giá 750.000/ngày. Thuê 3 ngày là 2.400.000, không tính lũy tiến từng đoạn. Đơn giá không tăng khi lên mức dài hơn; tổng tiền không giảm khi tăng ngày. Kiểm tra các ranh giới trước công bố.

Giới hạn ưu đãi dài ngày MaxLongRentalDiscountPercent nằm trong biểu giá, từ 0 đến dưới 100%. Lấy đơn giá mức chứa 1 ngày làm giá cơ sở; mọi mức phải thỏa DailyRate >= GiaCoSo × (1 − GioiHanUuDai / 100). Không có con số ưu đãi cố định trong tài liệu; thiếu giới hạn thì chưa công bố. Tỷ lệ này là giới hạn kiểm tra dữ liệu, không phải khoản trừ thêm vào DailyRate.

Biểu giá còn chứa EarlyReturnRefundPercent từ 0 đến 100%, áp dụng phần nguyên ngày chưa dùng theo NV14. Giá trị 0 nghĩa không giảm; không được ngầm coi thiếu giá trị là 0. Khi gửi phải có tỷ lệ để chụp cùng giá xe và thông báo khách. 80% trong ví dụ chỉ là dữ liệu giả.

## NV11 Giá đã chốt và phụ thu có tài xế

Khi gửi, lưu mức giá, PlannedBilledDays, DailyRateSnapshot, VehicleAmountSnapshot và EarlyReturnRefundPercentSnapshot cho từng chi tiết. Khi xác nhận giữ giá xe đã gửi; thay giá niêm yết không sửa đơn chờ hoặc đơn cũ. Giỏ chưa gửi được tính lại. Thay nội dung xe/thời gian/hình thức sau gửi xử lý theo NV12, không ghi đè thỏa thuận.

Tài xế hưởng lương cố định; không quản lý lương trong đồ án và không tính tiền khách theo giờ lái. WITH_DRIVER: DriverAmountSnapshot = VehicleAmountSnapshot × DriverSurchargePercentSnapshot / 100; tỷ lệ bản đầu là 20%. SELF_DRIVE: tỷ lệ và phụ thu bằng 0. PRICE_SCHEDULE lưu DriverSurchargePercent để chốt theo phiên bản; khi gửi chụp tỷ lệ và tiền phụ thu từng xe. Giá xe là giá sau mức ưu đãi dài ngày, không giảm thêm lần nữa. Thay cấu hình không sửa đơn đã gửi. Vẫn cần tài xế đủ điều kiện, không trùng lịch và kế hoạch phục vụ/nghỉ trước xác nhận; không mặc định phục vụ liên tục 24 giờ.

LateHourlyFeeSnapshot là mức phí muộn mỗi giờ đã thỏa thuận, không âm; RequiredDeposit là cọc toàn booking. Cả hai phải được ghi nhận và khách chấp thuận trước xác nhận. Giá trị tiền cụ thể do cửa hàng nhập, không lấy ví dụ trong tài liệu làm bảng giá thật.

## NV12 Thay đổi và hủy

Giỏ tạm trên giao diện được sửa trước gửi, chưa phải bản ghi BOOKING. Với yêu cầu đã gửi, thay danh sách xe, thời gian, hình thức hoặc địa chỉ nhận xe thì xử lý hủy yêu cầu cũ và tạo yêu cầu mới với khách, báo giá/kiểm tra lịch lại; không xóa lịch sử. Địa chỉ hẹn lấy lại xe được thống nhất khi khách liên hệ trả, không phải địa điểm trả đã chốt từ lúc đặt. Không tự đổi xe/tài xế giữa chuyến; ngoại lệ chuyển có tài xế sang tự lái theo NV12A không hủy đơn đã giao.

Nhân viên xử lý hủy theo yêu cầu/thỏa thuận với khách, ghi lý do. Được hủy riêng chi tiết CHUA_GIAO, kể cả khi xe khác đã giao. Dòng hủy không tính tiền thuê hoặc phí muộn, vẫn giữ giá cũ để tra cứu; không đổi mức giá các xe còn lại. Nếu chưa xe nào giao và hủy hết, booking thành DA_HUY. Nếu đã có xe giao, tiếp tục theo dõi nhận các xe đó và quyết toán.

Hủy trước giao không phạt trong phiên bản này. Hủy toàn bộ phải hoàn toàn bộ đã thu; hủy riêng xe chưa giao không tự hoàn một phần cọc ngay nếu xe khác còn sử dụng. Hủy giải phóng lịch tương ứng nhưng không xóa nghĩa vụ hoàn tiền. Đã giao thì xử lý trả sớm, không chuyển chi tiết thành hủy trước giao.

## NV13 Giao và nhận từng xe

Chỉ giao CHUA_GIAO thuộc booking đã xác nhận, xe thực tế có thể giao, đủ cọc toàn booking và đủ hồ sơ/tài xế theo hình thức thuê. Mỗi chi tiết có tối đa một GIAO và một NHAN hiệu lực; tối đa hai bản ghi không có nghĩa được lập hai GIAO.

Giao sớm hơn PlannedStart phải hủy/lập lại đơn và chốt giờ mới trước giao. Giao trễ vẫn giữ giá và giờ trả đã chốt; nhân viên xác nhận khách đã đồng ý và ghi thỏa thuận trong biên bản, không tự cộng/giảm tiền. Không giao khi đã hết khoảng thuê dự kiến. Thời điểm thực tế không ở tương lai hoặc trước xác nhận đơn; khoản cọc và xác minh người lái phải có trước lúc giao, không dùng số thu ghi sau đó để hợp thức hóa biên bản lùi ngày.

Mỗi biên bản xác định chi tiết, loại, thời gian thực tế, địa điểm/địa chỉ lịch sử, nhân viên, người đại diện, số km và tình trạng xe. Chỉ nhận xe đã giao; thời gian nhận không trước giao, km nhận không nhỏ hơn km giao. Giao/nhận lặp không tạo biên bản trùng.

Có thể thao tác nhiều xe trên một màn hình nhưng dữ liệu phải theo từng xe; kết quả phải nói đúng xe nào đã lưu. Giao/nhận một xe không đổi trạng thái những xe khác. Xe hỏng nhận lại chuyển bảo trì khi cần, không tự sẵn sàng. Biên bản chính thức được giữ lại; sai sót phải xử lý có dấu vết, không sửa mất lịch sử.

## NV14 Phụ phí và trả sớm/muộn

Mỗi SURCHARGE thuộc một chi tiết và có một nhân viên ghi, loại MUON/HU_HONG/NHIEN_LIEU/KHAC, thời điểm, số tiền không âm và lý do. Hư hỏng/phí khác phải có căn cứ và được khách chấp thuận khi quyết toán. Không cộng phụ phí của xe A cho các xe khác.

```text
GioMuon = max(0, ceil((GioNhanThucTe − GioKetThucDuKien) / 1 gio))
PhiMuon = GioMuon × LateHourlyFeeSnapshot
```

Không muộn thì bằng 0. Tạm giữ cách tính phụ phí muộn theo giờ đã có; chưa đặt ngưỡng tự chuyển khoản vượt thành thêm ngày vì nhóm chưa chốt ngưỡng. Không vừa thu phí giờ vừa cộng ngày cho cùng thời gian. Trả muộn không tính lại giá toàn chuyến hay hưởng mức ngày dài hơn. Giao trễ do cửa hàng phải có thỏa thuận và dấu vết xử lý, không dùng để tự tăng tiền hoặc mặc định số giờ giao trễ là thời gian khách được giảm.

### Trả sớm và khoản giảm tiền thuê xe

Chỉ xét chi tiết đã giao, có biên bản nhận lại hợp lệ, thời gian nhận không trước giao và nhận trước PlannedEnd. Nhân viên kiểm tra, ghi kết quả theo từng xe. Phần giờ lẻ chưa dùng không được hoàn theo tỷ lệ giờ.

```text
ThoiGianConLai = max(0, PlannedEnd − max(ActualReturn, PlannedStart))
NgayChuaDung = min(floor(ThoiGianConLai / 24 gio), PlannedBilledDays − 1)
NgayChuyenTuLai = 0 neu khong chuyen; neu co thi floor((PlannedEnd − SelfDriveStartedAt) / 24 gio), toi da PlannedBilledDays
GiamChuyenHinhThuc = NgayChuyenTuLai × DailyRateSnapshot × DriverSurchargePercentSnapshot / 100
NgayTaiXeChuaGiam = max(0, NgayChuaDung − NgayChuyenTuLai)
GiamTraSom = (NgayChuaDung × DailyRateSnapshot + NgayTaiXeChuaGiam × DailyRateSnapshot × DriverSurchargePercentSnapshot / 100) × EarlyReturnRefundPercentSnapshot / 100
TienThueSauGiam = VehicleAmountSnapshot + DriverAmountSnapshot − GiamChuyenHinhThuc − GiamTraSom
```

Mức tính tiền tối thiểu là một ngày. Phần thời gian chưa dùng đo tới giờ trả dự kiến thật, không đo tới mốc làm tròn tiền: đặt 25 giờ và trả sau 2 giờ chỉ còn 23 giờ nên không có ngày nguyên chưa dùng. Tỷ lệ và đơn giá lấy ảnh chụp lúc gửi, không lấy cấu hình mới, không chọn lại mức ngắn ngày. Khoản giảm không âm, không vượt tổng VehicleAmountSnapshot + DriverAmountSnapshot; áp dụng cả tiền xe và phụ thu tài xế tương ứng, không giảm phí muộn, hư hỏng, nhiên liệu hoặc phụ phí khác. Không có khoản giảm thứ hai cho cùng ngày chưa dùng.

Giữ đơn giá dài ngày đã chốt khi trả sớm là lựa chọn nhóm chấp nhận để đơn giản hóa; khách có thể hưởng giá dài ngày dù thực dùng ít hơn. Giới hạn ưu đãi và mức tính tiền tối thiểu giúp giới hạn tác động, không loại bỏ hoàn toàn khả năng này. Nếu thay chính sách tính lại đơn giá phải sửa mô tả, báo giá và quyết toán cùng lúc.

Ví dụ có tài xế: đặt 72 giờ, 3 ngày × 800.000 = 2.400.000 tiền xe; phụ thu 20% là 480.000, tổng thuê 2.880.000. Trả sau 30 giờ còn 42 giờ, có 1 nguyên ngày chưa dùng. Với tỷ lệ giảm trả sớm 80%, giảm 1 × 800.000 × 1,2 × 0,8 = 768.000; còn 2.112.000 trước phụ phí. Nếu đã thu 1.000.000 thì còn thu 1.112.000; nếu đã thu đủ 2.880.000 và không có khoản khác thì hoàn 768.000. Tỷ lệ 80% là ví dụ, nghĩa là công ty giữ 20% giá trị phần ngày chưa dùng, không phải giảm 20%. Phụ thu có tài xế 20% là tỷ lệ khác.

Lưu kết quả NgayChuaDung và GiamTraSom khi chốt quyết toán, cùng căn cứ biên bản nhận; không sửa VehicleAmountSnapshot. Nhận từng xe có thể tạm tính giảm của xe đó; thu/hoàn cuối vẫn ở cấp booking sau khi mọi xe được xử lý. Lịch giữ khi trả sớm vẫn theo NV07, chưa bổ sung tự động giải phóng phần lịch còn lại. Hủy trước giao dùng NV12, không đồng thời hưởng giảm trả sớm.

## NV15 Cọc và giao dịch thu/hoàn

RequiredDeposit không âm và không vượt tổng tiền thuê tại lúc lập điều khoản, có thể bằng 0 theo thỏa thuận. Đây là khoản trả trước tiền thuê, chưa có tiền thế chấp riêng; không chứng minh đã thu. Sau khi hủy bớt xe chưa giao, mức cọc cần đủ = min(RequiredDeposit ban đầu, tổng tiền thuê kế hoạch của các xe không hủy). Giữ RequiredDeposit ban đầu để tra cứu, không sửa lịch sử thỏa thuận. Tiền đã thu vẫn giữ để đối soát cuối, không tự hoàn một phần khi còn xe chưa xử lý. Tiền thực thu/hoàn được ghi bằng PAYMENT. Cọc áp dụng toàn booking, phải đủ trước giao xe đầu tiên và không thu lại nguyên cọc khi giao xe tiếp theo. Không hoàn cọc cuối khi còn xe chưa xử lý.

PAYMENT chỉ ghi tiền thực sự đã thu/hoàn, Amount dương, Direction THU/HOAN, Purpose COC/THANH_TOAN/HOAN_DU/DIEU_CHINH và phương thức CASH/BANK_TRANSFER. Mỗi giao dịch thuộc một booking, có nhân viên và thời điểm ghi; chuyển khoản do nhân viên xác nhận, khách không tự đánh dấu thành công. OperationKey giúp nhận diện việc gửi lặp cùng một thao tác; không ghi hai giao dịch cho một lần bấm bị gửi lại.

Khi khách đồng ý điều khoản, khách chọn CUA_HANG hoặc BANK_TRANSFER; lựa chọn lưu ở BOOKING.DepositPaymentMethod, không tự tạo PAYMENT. Hồ sơ phải có CCCD trước khi chấp thuận điều khoản có cọc, xem QR còn thiếu cọc và ghi thu cọc. Nhân viên có thể ghi thu cọc khi CHO_DUYET sau khi khách chấp thuận điều khoản; ở trạng thái này chỉ nhận THU/COC, không nhận tiền thuê còn lại. Tổng cọc thu không vượt mức còn thiếu. Đã nhận cọc vẫn chưa giữ xe/tài xế: chỉ DA_XAC_NHAN mới giữ lịch. Hai đơn đã cọc cùng xe vẫn phải kiểm tra lịch khi xác nhận; đơn không phục vụ được cần từ chối và hoàn cọc sau đối soát.

Đơn đã nhận cọc khóa sửa cọc/phí muộn, đổi lựa chọn thanh toán và CCCD trong thời gian xử lý. Muốn đổi yêu cầu thì hủy, chốt và hoàn tiền rồi lập lại; không xóa giao dịch cũ. Đơn bị hủy hoặc từ chối trước giao không phạt: hủy toàn bộ chi tiết, chốt nghĩa vụ bằng 0 rồi hoàn toàn bộ tiền thực còn giữ. Có thể hoàn từng phần; chưa hoàn đủ vẫn còn công nợ phải hoàn. Không cho hoàn khi đơn còn CHO_DUYET.

Thanh toán tại cửa hàng hiển thị giờ nhận dự kiến, không khẳng định lịch đã được xác nhận. QR sử dụng tài khoản của Duy theo thống nhất của nhóm; màn hình đọc số cọc còn thiếu từ sổ đã đối soát, dùng được khi CHO_DUYET hoặc DA_XAC_NHAN và báo đủ cọc khi không còn thiếu. Đây là QR tài khoản cố định: khách phải kiểm tra người nhận, sửa số tiền và nhập nội dung có mã đơn trong ứng dụng ngân hàng. Nếu vừa chuyển mà nhân viên chưa đối soát thì liên hệ cửa hàng, không chuyển lặp. Chưa có kết nối ngân hàng để tự xác nhận tiền.

Với khoản thu CASH có CashTendered thì CashTendered phải ít nhất bằng Amount; ChangeAmount = CashTendered − Amount. Chỉ Amount tham gia tổng tiền booking. Không cộng cả tiền khách đưa và số tiền được ghi nhận.

Giao dịch điều chỉnh tham chiếu đúng một giao dịch gốc cùng booking, không tự tham chiếu hoặc tạo vòng; giao dịch thông thường không có gốc. Điều chỉnh chỉ ghi phần chênh lệch theo chiều thu/hoàn khi đã được đối soát, không cộng lại nguyên số tiền gốc. Sai sót sổ ghi tiền không được giả thành một khoản thu/hoàn thực tế chưa xảy ra; phải đối soát và giữ dấu vết xử lý. Không xóa/sửa tùy tiện giao dịch đã ghi và không hoàn vượt số tiền thực còn giữ.

## NV16 Quyết toán và công nợ

```text
TienKeHoach = tong(TienXeSnapshot + TienTaiXeSnapshot) cua chi tiet khong huy
TongGiamTraSom = tong GiamTraSom cua chi tiet da tra du dieu kien
TongPhaiTra = TienKeHoach − tong DriverModeReductionAmount − TongGiamTraSom + tong phu phi hop le
ThucThuRong = tong PAYMENT THU − tong PAYMENT HOAN
ConPhaiThu = TongPhaiTra − ThucThuRong
```

ConPhaiThu > 0 thì còn thu; < 0 thì còn hoàn; = 0 thì tiền cân bằng. Cọc đã nằm trong PAYMENT THU, chỉ tính một lần. Không có giảm giá thủ công; chỉ có giá ngày theo mức đã chốt và khoản giảm trả sớm theo NV14. Khoản giảm nghĩa vụ không phải PAYMENT; chỉ ghi HOAN khi tiền thật đã được hoàn sau đối soát. Các tổng suy ra phải nhất quán với chi tiết và giao dịch, không có hai tổng độc lập mâu thuẫn.

Ví dụ hai xe có tiền đã chốt 800.000 và 600.000, đã thu cọc 1.000.000, không phụ phí thì còn thu 400.000. Nếu tổng phải trả 900.000 và đã thu 1.000.000 thì còn hoàn 100.000. Không trừ 1.000.000 riêng cho cả hai xe.

Quyết toán cuối chỉ khi mọi chi tiết DA_TRA hoặc HUY_CHUA_GIAO. Nếu từng giao xe, booking chỉ HOAN_TAT khi tiền cân bằng và không còn nghĩa vụ. Booking hủy trước giao giữ DA_HUY, booking bị từ chối giữ TU_CHOI, theo dõi hoàn tiền đến khi xong; không đổi thành HOAN_TAT để che nghĩa vụ hoàn. Khi mới nhận một phần xe chỉ có tạm tính.

## NV17 Báo cáo và truy vết

Khách hàng chỉ được xem hồ sơ thuê, xe, biên bản, phụ phí và các khoản tiền thuộc hồ sơ cá nhân. Nhân viên xem booking theo trạng thái, lượt xe thuê, xe quá hạn, thu/hoàn/thu ròng theo ngày giao dịch và công nợ tại thời điểm báo cáo. Công nợ bỏ qua tiền thuê dự kiến của CHO_DUYET, nhưng gồm khoản phải hoàn của DA_HUY/TU_CHOI đã nhận cọc. Dòng tiền theo ngày vẫn ghi các khoản cọc thực thu khi chờ duyệt. Số booking khác số xe được thuê. Bộ lọc thời gian phải nêu dùng ngày tạo, lịch thuê hay ngày giao dịch.

Một booking ba xe và hai giao dịch có thể tạo sáu dòng khi ghép dữ liệu; không cộng tiền trực tiếp trên kết quả bị nhân dòng. Tổng hợp theo đúng cấp trước khi ghép. Không gọi tiền cọc hoặc thu ròng là doanh thu kế toán khi chưa có quy tắc ghi nhận doanh thu.

Giữ được người lập hộ/xác nhận, người kiểm tra giấy phép, nhân viên giao nhận, ghi phụ phí và giao dịch theo các quan hệ đã mô tả. Mô hình hiện chưa có nhật ký đầy đủ mọi thay đổi hoặc quan hệ riêng ghi người hủy từng chi tiết; không tuyên bố đã truy vết mọi thao tác. Nếu nhóm yêu cầu mức này, bổ sung thiết kế trước khi code tính năng đó.

## NV18 Điều kiện triển khai để không phá quy tắc

Các quy tắc quyền/chủ sở hữu/trạng thái phải được kiểm tra tại service, không chỉ ẩn nút. Repository đọc/ánh xạ dữ liệu dùng chung; service có thể thực hiện câu SQL trong transaction nghiệp vụ do service điều phối, cùng Connection và kiểm tra quyền. View không truy cập SQL trực tiếp. Khi một thao tác cần cập nhật nhiều bản ghi liên quan, phải bảo đảm cùng thành công hoặc cùng không được ghi dở.

Xác nhận lịch phải kiểm tra và ghi trong cùng transaction với chiến lược khóa/cô lập phù hợp. PK/FK và kiểm tra trùng mã không tự ngăn mọi khoảng giờ chồng lấn; cần thử hai phiên đồng thời. Ghi giao dịch và thay trạng thái liên quan phải chống gửi lặp và rollback khi lỗi. Cách tổ chức code xem tài liệu cấu trúc; thay đổi schema qua script được review, không chạy SQL chỉ vì sửa tài liệu.

Hai màn hình dùng cùng service và dữ liệu đã chốt. Hoàng quản lý xe/biểu giá; Huy quản lý hồ sơ/tài khoản; Duy điều phối booking/lịch/báo giá; Dũng dùng giá chốt để giao trả/quyết toán/báo cáo. Chi tiết phối hợp nằm trong phan-cong.md, không mỗi người tạo một công thức giá hoặc bản model khác nhau cho cùng khái niệm.

## Tình huống đối chiếu khi triển khai

Đây là các kết quả cần đạt, chưa phải các kiểm thử đã chạy.

| Mã | Tình huống | Kết quả cần đạt |
|---|---|---|
| T01 | Khách A mở booking của B hoặc tự chọn quyền nhân viên | Bị từ chối |
| T02 | Gửi giỏ tạm chưa có xe; hoặc thiếu thông tin nhận xe bắt buộc | Không gửi thành công |
| T02B | Giao tận nơi đủ địa chỉ/liên hệ, không chọn nơi trả | Gửi chờ duyệt được; chưa xác nhận đơn nếu nhân viên chưa duyệt địa chỉ |
| T03 | Booking hai xe, một xe bận tại xác nhận | Không xác nhận dở |
| T04 | Hai phiên cùng xác nhận một xe trùng giờ | Tối đa một phiên thành công |
| T05 | Một tài xế/người lái nhận hai xe trùng thời gian | Bị từ chối |
| T06 | Chi tiết xe A chọn mức của xe B | Bị từ chối |
| T07 | Thuê 24 giờ / 24 giờ 1 phút / 25 giờ | Lần lượt 1 / 2 / 2 ngày tính tiền; lịch vẫn theo giờ đặt |
| T08 | Giá tổng giảm tại ranh giới mức | Không công bố biểu giá |
| T09 | Thay giá niêm yết sau khi khách gửi | Không đổi giá xe đã gửi |
| T10 | Lịch 08:00–10:00 rồi 10:00–12:00 | Không trùng dự kiến; vẫn kiểm tra thực tế trước giao |
| T11 | Xe lượt trước quá hạn chưa trả | Không giao xe đó cho lượt mới |
| T12 | Giao xe tự lái chưa kiểm tra người lái | Bị từ chối |
| T13 | Thu đủ cọc rồi giao xe thứ hai | Không thu lại nguyên cọc |
| T14 | Nhận một xe trong booking hai xe | Xe còn lại vẫn được theo dõi |
| T15 | Hủy một xe chưa giao sau khi xe khác đã giao | Chỉ dòng hủy hết giữ lịch/tiền thuê; xe đã giao vẫn phải trả |
| T16 | Hủy tất cả trước giao nhưng chưa hoàn cọc | DA_HUY, vẫn còn nghĩa vụ hoàn |
| T17 | Nhận xe muộn 1 phút | 1 giờ phí muộn theo mức đã chốt |
| T18 | Lặp thao tác giao xe hoặc ghi cùng giao dịch | Không tạo biên bản/giao dịch trùng |
| T19 | Thu tiền mặt Amount 400.000, khách đưa 500.000 | Ghi thu 400.000, trả lại 100.000 |
| T20 | Quyết toán ví dụ hai xe ở NV16 | Còn thu 400.000, không trừ cọc hai lần |
| T21 | Ba xe, hai giao dịch trên một booking | Báo cáo không nhân tiền theo số xe |
| T22 | Đã nhận đủ xe nhưng còn phải hoàn tiền | Chưa HOAN_TAT |
| T23 | Có tài xế, đặt 72 giờ, trả sau 30 giờ, giá 800.000/ngày, phụ thu 20%, giảm trả sớm 80% | 1 ngày nguyên chưa dùng, giảm 768.000; tiền thuê gồm phụ thu còn 2.112.000 |
| T24 | Đặt 25 giờ, trả sau 2 giờ | Còn 23 giờ; không giảm trả sớm |
| T25 | Ví dụ T23 nhưng mới cọc 1.000.000 | Còn thu 1.112.000, không tự ghi hoàn 768.000 |
| T26 | Thay tỷ lệ giảm hoặc giá hiện hành sau gửi | Dùng tỷ lệ/giá đã chụp, không đổi đơn cũ |
| T27 | Trả ngay đầu chuyến sau khi đã nhận xe | Giảm nhiều nhất D − 1 ngày, còn tối thiểu một ngày tiền xe |
| T28 | Đơn giá vi phạm giới hạn ưu đãi dài ngày | Không công bố biểu giá |
| T29 | Tỷ lệ 0% hoặc 100% | Không giảm hoặc giảm đủ phần nguyên ngày được phép; không âm tổng |
| T30 | Cùng booking hai xe nhận lại khác giờ | Tính ngày chưa dùng/giảm riêng từng xe; cộng vào quyết toán một lần |

## Các giá trị cấu hình và giới hạn cần nhớ

Tỷ lệ giảm trả sớm, giới hạn ưu đãi dài ngày, giá thật, mốc ngày thật, cọc yêu cầu và phí muộn của mỗi lần thuê là dữ liệu phải nhập/thỏa thuận, không lấy số minh họa làm giá cố định.

Một số yêu cầu không được biểu diễn đầy đủ chỉ bằng min–max: giỏ chưa gửi/đơn đã gửi, ACCOUNT chọn đúng một chủ sở hữu, mức giá đúng xe, lịch không chồng, một GIAO và một NHAN, kiểm tra trước bàn giao và tiền cân bằng trước hoàn tất. Hồ sơ người tự lái đã ghi nhận phải có đúng một nhân viên xác minh. Các quy tắc này được kiểm tra bằng ràng buộc SQL kết hợp giao dịch ở service.

## Đồng bộ thiết kế và triển khai khi đổi sang ngày

Luồng JDBC dùng MinDays/MaxDays/DailyRate trong biểu giá và PlannedBilledDays/DailyRateSnapshot trong chi tiết đơn. Giá và tỷ lệ được chụp khi gửi; kết quả giảm được lưu lúc chốt quyết toán theo `16_giao_nhan_quyet_toan.sql`. SQL Server là nguồn lịch và giá của MainApp. Dữ liệu theo giờ ở bản cũ không được hiểu lại thành giá theo ngày; khi chuyển dữ liệu cũ phải giữ đơn vị/chính sách đã thỏa thuận.

Tài xế hưởng lương cứng; thuê có tài xế phụ thu 20% tiền xe. Phụ phí trả muộn theo giờ giữ riêng theo thỏa thuận đã chốt.

Tỷ lệ giảm trả sớm cấu hình 80% chỉ là ví dụ: giảm 80% giá trị nguyên ngày chưa dùng (gồm phụ thu tài xế khi có), giữ lại 20% phần đó. Không giảm 80% toàn bộ chuyến, không bao gồm phụ phí khác.

## NV12A Chuyển sang tự lái một lần trong chuyến

Chỉ chi tiết ban đầu WITH_DRIVER, đang thuê và chưa chuyển mới được đề nghị chuyển. Khách liên hệ cửa hàng; nhân viên duyệt trước hoặc đúng thời điểm bàn giao thực tế, không cho nhập hồi tố để giảm tiền. Kiểm tra người nhận tự lái/giấy phép trước chuyển, ghi người duyệt, thời gian duyệt, lý do, thời điểm bàn giao, số km và tình trạng xe. Lưu thay đổi nguyên tử; gửi lặp không tạo lần chuyển hoặc giảm trùng. Không hỗ trợ chuyển ngược, đổi qua lại, thay xe hoặc thay bằng tài xế khác. Không cần hủy/tạo đơn mới, không sửa RentalMode ban đầu hoặc giá đã chốt.

Tự lái có hiệu lực từ SelfDriveStartedAt; tài xế cũ phục vụ trước mốc đó, người tự lái phục vụ từ mốc đó. Giữ lịch xe và lịch sử phân công; kết thúc nghĩa vụ lái của tài xế ở mốc bàn giao, không suy từ số ngày tiền được giảm. Chi phí đi lại của nhân viên do công ty chịu. Mọi chi tiết trong booking không tự chuyển theo một xe đã chuyển.

Chỉ giảm phụ thu tài xế cho các nguyên khối 24 giờ còn lại, kể cả nếu tỷ lệ giảm trả sớm bằng 0; không giảm giờ lẻ, không giảm tiền xe. Ghi DriverModeReductionAmount khi quyết toán. Các khối ngày được tính lùi từ PlannedEnd cho cả hai khoản giảm; phần phụ thu đã giảm do chuyển hình thức không được giảm lần nữa khi trả sớm. Không bù trừ vào phụ phí hư hỏng/nhiên liệu/muộn. Dùng BigDecimal/DECIMAL; làm tròn từng khoản giảm cuối tới đồng VND theo HALF_UP, không làm tròn tỷ lệ trung gian.

Ví dụ 4 ngày × 800.000, phụ thu 20%: ban đầu 3.840.000. Chuyển sau 2 ngày còn 2 nguyên ngày: giảm phụ thu 320.000, còn 3.520.000 nếu trả đúng hạn. Nếu sau đó trả sau 3 ngày, tỷ lệ trả sớm 80%: giảm thêm 640.000 tiền xe, không giảm thêm phụ thu ngày cuối đã được miễn; còn 2.880.000 trước phụ phí. Không chuyển hình thức mà trả sau 3 ngày thì giảm 768.000, còn 3.072.000. Các khoản giảm làm giảm nghĩa vụ, chỉ hoàn tiền thực khi số đã thu vượt nghĩa vụ cuối.

Kiểm tra bắt buộc: chặn chuyển lần hai/chuyển ngược/thiếu người duyệt/giấy phép hoặc giờ bàn giao sai; chặn km nhỏ hơn lúc giao; còn dưới 24 giờ không giảm chuyển; một xe chuyển không đổi xe khác; chuyển rồi trả sớm không giảm trùng; số đã thu thiếu thì còn thu, không tự ghi hoàn.

## Cách dùng bản triển khai

Giỏ chọn xe là bản soạn tạm trên giao diện, không có trạng thái NHAP trong BOOKING. Đóng ứng dụng sẽ mất giỏ chưa gửi; sau khi gửi, BOOKING bắt đầu ở CHO_DUYET. Việc sửa yêu cầu đã gửi áp dụng hủy/tạo mới theo NV12. Khách liên hệ cửa hàng để hủy đơn đã xác nhận hoặc hủy riêng xe chưa giao; nhân viên ghi nhận lý do tại màn hình giao nhận.

Khách xem tên, số điện thoại và kế hoạch phục vụ của tài xế trong đơn thuê do khách hàng đứng tên bằng nút Tài xế phụ trách. Không cung cấp danh sách toàn bộ hồ sơ tài xế cho khách. Kết quả sau chuyển tự lái nêu rõ thời điểm chuyển; người lái cũ được giữ để tra lịch sử.

Các ca nghiệm thu và cách chạy xem [kiem-thu-nghiep-vu.md](kiem-thu-nghiep-vu.md).
