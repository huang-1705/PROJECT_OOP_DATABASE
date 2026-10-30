# Quản lý cho thuê xe

![ERD](../diagrams/erd.png)

Hệ thống cho thuê ô tô và xe máy, tự lái hoặc có tài xế. Khách hàng gửi yêu cầu; nhân viên kiểm tra, xác nhận, giao/trả xe và ghi nhận tiền. Một booking có thể thuê nhiều xe. Chưa có chức năng admin.

## Thực thể

ERD có **17 thực thể**, **23 quan hệ hình thoi** và **2 chuyên biệt hóa toàn phần, loại trừ**. Hai nhóm chuyên biệt hóa không tính vào 23 quan hệ hình thoi.

| Thực thể | Khóa chính | Thuộc tính chính ngoài khóa |
|---|---|---|
| CUSTOMER | CustomerID | FullName, DateOfBirth, Phone, Email, Address, CCCD, CreatedAt, CustomerStatus |
| EMPLOYEE | EmployeeID | FullName, DateOfBirth, Phone, Email, Address, HireDate, EmployeeStatus |
| DRIVER | EmployeeID kế thừa | LicenseNumber, LicenseClass, LicenseExpiryDate, ExperienceYears, CurrentHourlyFee |
| OFFICE_EMPLOYEE | EmployeeID kế thừa | OfficeCode, Position |
| ACCOUNT | AccountID | Username, PasswordHash, Role, AccountStatus, CreatedAt |
| VEHICLE | VehicleID | LicensePlate, Brand, Model, ManufactureYear, Color, EnergyType, VehicleStatus, MotorPower, BatteryCapacity, DrivingRange |
| CAR | VehicleID kế thừa | SeatCapacity, LuggageCapacity |
| MOTORBIKE | VehicleID kế thừa | MotorbikeType, EngineCapacity |
| LOCATION | LocationID | LocationName, DetailedAddress, ContactPhone, LocationStatus |
| PRICE_SCHEDULE | ScheduleID | EffectiveFrom, EffectiveTo, ScheduleStatus |
| PRICE_TIER | TierID | MinHours, MaxHours, HourlyRate |
| BOOKING | BookingID | CreatedAt, SubmittedAt, PlannedStart, PlannedEnd, RentalMode, BookingStatus, ConfirmedAt, RequiredDeposit, Note, RejectCancelReason |
| BOOKING_DETAIL | DetailID | PlannedBilledHours, HourlyRateSnapshot, VehicleAmountSnapshot, DriverHourlyFeeSnapshot, DriverAmountSnapshot, LateHourlyFeeSnapshot, DetailStatus, Note |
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
| 6 | BAO_GOM | BOOKING – BOOKING_DETAIL |
| 7 | DUOC_THUE_TRONG | VEHICLE – BOOKING_DETAIL |
| 8 | DUOC_PHAN_CONG | DRIVER – BOOKING_DETAIL |
| 9 | NGUOI_LAI_TU_LAI | BOOKING_DETAIL – SELF_DRIVE_RECIPIENT |
| 10 | KIEM_TRA_GIAY_PHEP | OFFICE_EMPLOYEE – SELF_DRIVE_RECIPIENT |
| 11 | CO_BIEU_GIA | VEHICLE – PRICE_SCHEDULE |
| 12 | CO_MUC_GIA | PRICE_SCHEDULE – PRICE_TIER |
| 13 | MUC_DA_CHON | PRICE_TIER – BOOKING_DETAIL |
| 14 | DIEM_NHAN_DU_KIEN | LOCATION – BOOKING |
| 15 | DIEM_TRA_DU_KIEN | LOCATION – BOOKING |
| 16 | CO_BIEN_BAN | BOOKING_DETAIL – HANDOVER_RECORD |
| 17 | DIA_DIEM_THUC_TE | LOCATION – HANDOVER_RECORD |
| 18 | LAP_BIEN_BAN | OFFICE_EMPLOYEE – HANDOVER_RECORD |
| 19 | CO_PHU_PHI | BOOKING_DETAIL – SURCHARGE |
| 20 | GHI_PHU_PHI | OFFICE_EMPLOYEE – SURCHARGE |
| 21 | CO_GIAO_DICH | BOOKING – PAYMENT |
| 22 | GHI_GIAO_DICH | OFFICE_EMPLOYEE – PAYMENT |
| 23 | DIEU_CHINH | PAYMENT – PAYMENT |

Min–max đọc trên ảnh: (0,1) là có thể thiếu và tối đa một; (1,1) bắt buộc đúng một; (0,N) có thể chưa có hoặc có nhiều. FK được thêm khi chuyển quan hệ sang bảng.

## Quy tắc chính

- ACCOUNT thuộc đúng một CUSTOMER hoặc OFFICE_EMPLOYEE, vai trò khớp hồ sơ; mỗi hồ sơ tối đa một tài khoản. DRIVER không mặc định có tài khoản. SQL Login khác tài khoản ứng dụng.
- Khách bắt buộc họ tên, điện thoại. CCCD có thể thiếu khi lập nhưng phải đủ trước xác nhận; không trùng khi cung cấp. Điện thoại không mặc định duy nhất.
- Một booking dùng chung thời gian, hình thức thuê và địa điểm dự kiến; mỗi chi tiết là một xe, không lặp xe trong booking. Người nhận tự lái có nhân viên và thời điểm kiểm tra trước giao.
- Lịch dùng khoảng [bắt đầu,kết thúc), đệm 0. Nháp/chờ duyệt chưa giữ lịch; xác nhận toàn bộ trong transaction, không xác nhận dở nếu có xe/tài xế bận. Xe chưa trả quá hạn không được giao lượt sau.
- Biểu giá thuộc từng xe, các phiên bản công bố không chồng hiệu lực. Mức giờ bao phủ từ 1 đến vô hạn, không khuyết/chồng; giá dương, đơn giá không tăng và tổng tiền không giảm qua mốc.
- Làm tròn giờ lên; mức đạt được áp cho toàn bộ giờ. Ví dụ 1–3 giờ giá 100.000, 4–7 giờ giá 90.000: 3h01 tính 4 × 90.000 = 360.000. Lưu giá chốt tại chi tiết, đổi giá niêm yết không sửa đơn cũ.
- Biên bản/phụ phí theo từng chi tiết xe; thu/hoàn theo booking. Không cộng tiền trực tiếp trên phép join làm nhân dòng. Cọc chỉ trừ một lần; chưa trả đủ xe hoặc tiền chưa cân bằng thì chưa hoàn tất.
- Tiền dùng DECIMAL/BigDecimal, VND; thời gian Asia/Ho_Chi_Minh; văn bản tiếng Việt dùng NVARCHAR. Dữ liệu đã có lịch sử không xóa vật lý.
