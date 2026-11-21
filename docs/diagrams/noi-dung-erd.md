# Quản lý cho thuê xe

![ERD](erd.png)

Ảnh trên được xuất từ trang ERD_V2 trong file quan-ly-thue-xe-ERD.drawio.svg, đã đồng bộ cách nhận xe tại cửa hàng/giao tận nơi, duyệt địa chỉ và chấp thuận điều khoản. Trang Page-1 giữ bản cũ để đối chiếu. Địa điểm trả không bắt buộc biết từ lúc đặt; giờ trả dự kiến vẫn được lưu. Quan hệ BAO_GOM đã đổi phía BOOKING thành (1,N) vì chỉ lưu đơn sau khi gửi.

Hệ thống cho thuê ô tô và xe máy, tự lái hoặc có tài xế. Khách hàng gửi yêu cầu; nhân viên kiểm tra, xác nhận, giao/trả xe và ghi nhận tiền. Hướng tới khách du lịch thuê qua đêm/nhiều ngày; một ngày thuê là 24 giờ. Một booking có thể thuê nhiều xe. Chưa có chức năng admin.

## Thực thể

ERD có **17 thực thể**, **25 quan hệ hình thoi** và **2 chuyên biệt hóa toàn phần, loại trừ**. Hai nhóm chuyên biệt hóa không tính vào 25 quan hệ hình thoi.

| Thực thể | Khóa chính | Thuộc tính chính ngoài khóa |
|---|---|---|
| CUSTOMER | CustomerID | FullName, DateOfBirth, Phone, Email, Address, CCCD, CreatedAt, CustomerStatus |
| EMPLOYEE | EmployeeID | FullName, DateOfBirth, Phone, Email, Address, HireDate, EmployeeStatus |
| DRIVER | EmployeeID kế thừa | LicenseNumber, LicenseClass, LicenseExpiryDate, ExperienceYears |
| OFFICE_EMPLOYEE | EmployeeID kế thừa | Position |
| ACCOUNT | AccountID | Username, PasswordHash, AccountStatus, CreatedAt |
| VEHICLE | VehicleID | LicensePlate, Brand, Model, ManufactureYear, Color, EnergyType, VehicleStatus, MotorPower |
| CAR | VehicleID kế thừa | SeatCapacity |
| MOTORBIKE | VehicleID kế thừa | MotorbikeType, EngineCapacity |
| LOCATION | LocationID | LocationName, DetailedAddress, ContactPhone, LocationStatus |
| PRICE_SCHEDULE | ScheduleID | EffectiveFrom, EffectiveTo, ScheduleStatus, MaxLongRentalDiscountPercent, EarlyReturnRefundPercent, DriverSurchargePercent |
| PRICE_TIER | TierID | MinDays, MaxDays, DailyRate |
| BOOKING | BookingID | CreatedAt, SubmittedAt, PlannedStart, PlannedEnd, RentalMode, BookingStatus, ConfirmedAt, RequiredDeposit, DepositPaymentMethod, PickupMethod, PickupAddressSnapshot, PickupContactName, PickupContactPhone, PickupNote, PickupVerifiedAt, TermsSetAt, TermsAcceptedAt, TermsAcceptanceNote, Note, RejectCancelReason |
| BOOKING_DETAIL | DetailID | PlannedBilledDays, DailyRateSnapshot, VehicleAmountSnapshot, DriverSurchargePercentSnapshot, DriverAmountSnapshot, DriverQualificationVerifiedAt, DriverServicePlan, LateHourlyFeeSnapshot, EarlyReturnRefundPercentSnapshot, UnusedWholeDays, EarlyReturnReductionAmount, SelfDriveStartedAt, ModeChangeApprovedAt, ModeChangeReason, ModeChangeOdometer, ModeChangeVehicleCondition, DriverModeReductionAmount, DetailStatus, Note |
| SELF_DRIVE_RECIPIENT | RecipientID | FullName, IdentityNumber, LicenseNumber, LicenseClass, LicenseExpiryDate, VerifiedAt |
| HANDOVER_RECORD | RecordID | RecordType, ActualTime, AddressSnapshot, RepresentativeName, Odometer, VehicleCondition, Note |
| SURCHARGE | SurchargeID | SurchargeType, Amount, Reason, RecordedAt |
| PAYMENT | PaymentID | PaymentTime, Amount, Direction, Purpose, PaymentMethod, ReferenceCode, OperationKey, CashTendered |

EMPLOYEE chia thành DRIVER hoặc OFFICE_EMPLOYEE. VEHICLE chia thành CAR hoặc MOTORBIKE. Mỗi đối tượng phải thuộc đúng một loại con. Xe điện vẫn là CAR/MOTORBIKE; năng lượng không phải loại con ngang hàng.

## Quan hệ

| STT | Quan hệ | Các thực thể tham gia |
|---|---|---|
| 1 | DAT_THUE | CUSTOMER – BOOKING |
| 2 | CO_TK_KHACH | CUSTOMER – ACCOUNT |
| 3 | CO_TK_NHAN_VIEN | OFFICE_EMPLOYEE – ACCOUNT |
| 4 | TAO_HO | OFFICE_EMPLOYEE – BOOKING |
| 5 | XAC_NHAN | OFFICE_EMPLOYEE – BOOKING |
| 6 | BAO_GOM | BOOKING (1,N) – BOOKING_DETAIL (1,1); chỉ lưu đơn sau gửi |
| 7 | DUOC_THUE_TRONG | VEHICLE – BOOKING_DETAIL |
| 8 | DUOC_PHAN_CONG | DRIVER – BOOKING_DETAIL |
| 9 | NGUOI_LAI_TU_LAI | BOOKING_DETAIL – SELF_DRIVE_RECIPIENT |
| 10 | KIEM_TRA_GIAY_PHEP | OFFICE_EMPLOYEE – SELF_DRIVE_RECIPIENT |
| 11 | CO_BIEU_GIA | VEHICLE – PRICE_SCHEDULE |
| 12 | CO_MUC_GIA | PRICE_SCHEDULE – PRICE_TIER |
| 13 | MUC_DA_CHON | PRICE_TIER – BOOKING_DETAIL |
| 14 | NHAN_TAI_CUA_HANG | LOCATION – BOOKING; booking có 0..1 LOCATION, bắt buộc một khi CUA_HANG |
| 15 | DUYET_DIA_CHI_NHAN | OFFICE_EMPLOYEE – BOOKING; booking có 0..1 người duyệt, bắt buộc khi GIAO_TAN_NOI đã xác nhận |
| 16 | CO_BIEN_BAN | BOOKING_DETAIL – HANDOVER_RECORD |
| 17 | DIA_DIEM_THUC_TE | LOCATION – HANDOVER_RECORD; biên bản có 0..1 LOCATION, địa chỉ thực tế luôn được lưu |
| 18 | LAP_BIEN_BAN | OFFICE_EMPLOYEE – HANDOVER_RECORD |
| 19 | CO_PHU_PHI | BOOKING_DETAIL – SURCHARGE |
| 20 | GHI_PHU_PHI | OFFICE_EMPLOYEE – SURCHARGE |
| 21 | CO_GIAO_DICH | BOOKING – PAYMENT |
| 22 | GHI_GIAO_DICH | OFFICE_EMPLOYEE – PAYMENT |
| 23 | DIEU_CHINH | PAYMENT – PAYMENT |
| 24 | DUYET_CHUYEN_TU_LAI | OFFICE_EMPLOYEE – BOOKING_DETAIL |
| 25 | CHAP_THUAN_DIEU_KHOAN | ACCOUNT – BOOKING; một tài khoản ghi nhận cho 0..N booking, mỗi booking có 0..1 tài khoản ghi nhận đồng ý điều khoản hiện tại |

Min–max đọc trên ảnh: (0,1) là có thể thiếu và tối đa một; (1,1) bắt buộc đúng một; (0,N) có thể chưa có hoặc có nhiều. FK được thêm khi chuyển quan hệ sang bảng.

## Quy tắc chính

- ACCOUNT thuộc đúng một CUSTOMER hoặc OFFICE_EMPLOYEE theo điều kiện XOR; vai trò suy ra từ loại hồ sơ sở hữu, không lưu Role riêng; mỗi hồ sơ tối đa một tài khoản. DRIVER không mặc định có tài khoản. SQL Login khác tài khoản ứng dụng.
- Khách bắt buộc họ tên, điện thoại. CCCD có thể thiếu khi lập nhưng phải đủ trước nhận cọc hoặc xác nhận; không trùng khi cung cấp. Điện thoại không mặc định duy nhất.
- Một booking dùng chung thời gian, hình thức thuê và thông tin nhận xe; mỗi chi tiết là một xe, không lặp xe. Nhận tại cửa hàng dùng LOCATION; giao tận nơi nhập địa chỉ và cần nhân viên tra cứu/xác nhận. Khi trả, khách báo cửa hàng để hẹn nhân viên lấy xe, không bắt nhập nơi trả khi đặt. Người nhận tự lái vẫn cần kiểm tra giấy phép trước giao.
- Lịch dùng khoảng [bắt đầu,kết thúc), đệm 0. Giỏ tạm chưa gửi không lưu BOOKING; đơn chờ duyệt chưa giữ lịch; xác nhận toàn bộ trong transaction, không xác nhận dở nếu có xe/tài xế bận. Xe chưa trả quá hạn không được giao lượt sau.
- Biểu giá thuộc từng xe, các phiên bản công bố không chồng hiệu lực. Mức ngày bao phủ từ 1 đến vô hạn, không khuyết/chồng; đơn giá ngày dương, không tăng và tổng tiền không giảm qua mốc. Giới hạn ưu đãi dài ngày so với mức chứa 1 ngày được cấu hình tại biểu giá.
- Số ngày tính tiền = ceil(thời lượng dự kiến / 24 giờ), tối thiểu 1; 25 giờ tính 2 ngày, nhưng lịch vẫn giữ đúng giờ đặt. Mức đạt được áp cho toàn bộ số ngày. Lưu ngày tính tiền, giá ngày và tỷ lệ giảm trả sớm tại chi tiết; đổi cấu hình không sửa đơn cũ.
- Trả sớm chỉ xét các khối 24 giờ nguyên còn lại tới giờ kết thúc dự kiến thật, nhiều nhất D − 1 ngày. Giữ đơn giá dài ngày đã chốt, nhân số ngày được xét với đơn giá ngày và tỷ lệ đã chụp. Kết quả giảm ghi tại chi tiết khi quyết toán; không tự coi khoản giảm là PAYMENT hoàn. Ví dụ 72 giờ trả sau 30 giờ còn 1 ngày nguyên chưa dùng; 25 giờ trả sau 2 giờ không được giảm.
- Có tài xế cộng 20% tiền xe sau mức giá ngày, tự lái cộng 0. Lưu tỷ lệ và tiền phụ thu tại chi tiết; tài xế hưởng lương cố định, không tính phí giờ phục vụ. Trả sớm giảm cả tiền xe và phụ thu tài xế tương ứng theo nguyên ngày chưa dùng; không giảm các phụ phí khác. Vẫn kiểm tra lịch và điều kiện tài xế.
- Biên bản/phụ phí theo từng chi tiết xe; thu/hoàn theo booking. Không cộng tiền trực tiếp trên phép join làm nhân dòng. Cọc chỉ trừ một lần; chưa trả đủ xe hoặc tiền chưa cân bằng thì chưa hoàn tất.
- Tiền dùng DECIMAL/BigDecimal, VND; thời gian Asia/Ho_Chi_Minh; văn bản tiếng Việt dùng NVARCHAR. Dữ liệu đã có lịch sử không xóa vật lý.

## Đối chiếu thuộc tính khi cập nhật bản vẽ

| Thuộc tính cũ của giá xe | Thiết kế theo ngày |
|---|---|
| PRICE_TIER.MinHours / MaxHours / HourlyRate | MinDays / MaxDays / DailyRate |
| BOOKING_DETAIL.PlannedBilledHours / HourlyRateSnapshot | PlannedBilledDays / DailyRateSnapshot |
| Chính sách chưa có | PRICE_SCHEDULE.MaxLongRentalDiscountPercent và EarlyReturnRefundPercent, DriverSurchargePercent |
| Điều kiện trả sớm chưa có | BOOKING_DETAIL.EarlyReturnRefundPercentSnapshot |
| Kết quả giảm chưa có | BOOKING_DETAIL.UnusedWholeDays và EarlyReturnReductionAmount, có thể chưa ghi trước quyết toán |
| Phí giờ tài xế | Bỏ DRIVER.CurrentHourlyFee, BOOKING_DETAIL.DriverPlannedServiceHoursSnapshot và DriverHourlyFeeSnapshot; thêm PRICE_SCHEDULE.DriverSurchargePercent và BOOKING_DETAIL.DriverSurchargePercentSnapshot; giữ DriverAmountSnapshot |

Giữ LateHourlyFeeSnapshot cho phí trả muộn; không giữ đơn giá giờ tài xế. Bản vẽ cần sửa các thuộc tính theo bảng trên; Markdown không tự cập nhật ảnh hoặc file draw.io. Phụ thu 20% không cần tạo thực thể mới.

## Ngoại lệ chuyển sang tự lái

RentalMode là hình thức ban đầu, không ghi đè. Mỗi chi tiết ban đầu có tài xế được nhân viên duyệt chuyển sang tự lái một lần, không chuyển ngược. SELF_DRIVE_RECIPIENT có thể xuất hiện sau chuyển; giữ DRIVER cũ làm lịch sử, hai người phục vụ ở hai khoảng thời gian khác nhau. Quan hệ DUYET_CHUYEN_TU_LAI: OFFICE_EMPLOYEE (0,N), BOOKING_DETAIL (0,1); khi có SelfDriveStartedAt bắt buộc có một người duyệt và người tự lái đã xác minh.

Bản ERD_V2 và ảnh PNG đã có các thuộc tính chuyển hình thức ở BOOKING_DETAIL theo bảng thực thể và quan hệ số 24. Vẫn 17 thực thể, không thêm bảng chặng trong bản đầu. Không dùng biên bản GIAO/NHAN lần thứ ba để ghi việc chuyển. Chi tiết công thức giảm phụ thu và chống trùng giảm trả sớm xem NV12A/NV14.

Cọc là khoản trả trước: mức ban đầu không vượt tiền thuê khi thỏa thuận. Sau hủy chi tiết, mức cần đủ trước giao là min(cọc ban đầu, tiền thuê các xe không hủy); đây là giá trị suy ra, không thêm thực thể/thuộc tính vào hình. Các cột kỹ thuật truy vết và chống lặp trong SQL 16 được đối chiếu tại cuối [mô tả thiết kế](mo-ta-thiet-ke-du-lieu.md).


## Lựa chọn và đối soát cọc

DepositPaymentMethod thuộc BOOKING, khác PAYMENT.PaymentMethod của từng lần tiền thực tế. Chọn chuyển khoản/hiện QR không chứng minh đã trả tiền. Phải có CCCD trước chấp thuận điều khoản có cọc, hiển thị QR còn thiếu cọc hoặc ghi thu. CHO_DUYET đã chấp thuận được thu cọc nhưng chưa giữ lịch; có tiền rồi khóa điều khoản và CCCD. Nếu hủy hoặc từ chối trước giao thì chốt nghĩa vụ 0, hoàn tiền thực còn giữ và giữ trạng thái DA_HUY/TU_CHOI. Migration 07 bổ sung lựa chọn; migration 08 cho phép chốt đơn TU_CHOI để hoàn cọc. Không thêm thực thể hoặc quan hệ, vẫn 17 thực thể và 25 quan hệ; DepositPaymentMethod đã được thêm vào Mermaid nhúng, đối tượng draw.io, SVG và ảnh PNG của ERD_V2.
