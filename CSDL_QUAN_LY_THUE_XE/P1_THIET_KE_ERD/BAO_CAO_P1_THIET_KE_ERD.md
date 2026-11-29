# Báo cáo CSDL Phần 1 Thiết kế hệ thống quản lý cho thuê xe

Môn Cơ sở dữ liệu — Nhóm N24DCCN019

Giảng viên hướng dẫn: Nguyễn Thị Tuyết Hải

## 1 Phạm vi và phân công

Thiết kế quản lý thuê ô tô và xe máy, đặt nhiều xe trong một đơn, hồ sơ khách và nhân viên, giá thuê theo khối 24 giờ, giao nhận, phụ phí, thu hoàn và quyết toán. Đây là phần thiết kế ERD/SQL, độc lập với báo cáo Chương 22 về phục hồi dữ liệu.

| Thành viên | MSSV | Nội dung phụ trách | Đóng góp |
| --- | --- | --- | --- |
| Lăng Mạnh Hoàng | N24DCCN029 | ERD/EER, xe, biểu giá, đối chiếu và tích hợp SQL | 30% |
| Nguyễn Đăng Huy | N24DCCN034 | Khách hàng, nhân viên, tài xế, tài khoản và ràng buộc hồ sơ | 20% |
| Nguyễn Hoàng Thái Duy | N24DCCN023 | Đơn thuê, lịch, báo giá, lựa chọn thanh toán cọc và truy vấn | 25% |
| Phạm Văn Dũng | N24DCCN019 | Giao nhận, phụ phí, thu hoàn, quyết toán và báo cáo | 25% |

## 2 Nghiệp vụ và ERD

Một CUSTOMER có nhiều BOOKING; một BOOKING chứa từ một BOOKING_DETAIL trở lên. Giỏ chưa gửi không lưu vào database. Chi tiết liên kết xe và mức giá chốt; tài xế công ty chỉ được phân công khi thuê có tài xế. Nhận xe tại cửa hàng hoặc giao tận nơi; địa chỉ giao phải được nhân viên duyệt trước xác nhận. Nơi trả thực tế ghi khi nhận lại xe.

VEHICLE chuyên biệt hóa toàn phần, loại trừ thành CAR và MOTORBIKE. EMPLOYEE chuyên biệt hóa tương tự thành DRIVER và OFFICE_EMPLOYEE. Mã lớp con đồng thời là PK và FK tới lớp cha. Ứng dụng thêm lớp cha/con trong cùng transaction; trigger chặn thuộc đồng thời hai loại, query kiểm tra phát hiện bản ghi thiếu loại con nếu nhập SQL ngoài ứng dụng.

ACCOUNT liên kết đúng một CUSTOMER hoặc OFFICE_EMPLOYEE bằng hai FK nullable và CHECK XOR. Đây là quan hệ sở hữu tài khoản, không phải CUSTOMER/EMPLOYEE kế thừa ACCOUNT. Mỗi chủ sở hữu có nhiều nhất một tài khoản nhờ unique index có điều kiện. Người thực tế có thể đồng thời có hồ sơ khách và nhân viên, nhưng mỗi tài khoản chỉ có một chủ sở hữu.

Sơ đồ đầy đủ: quan-ly-thue-xe-ERD.drawio, SVG và erd.png trong cùng thư mục. Trang ERD_V2 là thiết kế hiện hành; trang Luu_tru_gia_theo_gio chỉ lưu lịch sử. Các trường kỹ thuật Version, OperationKey và chỉ mục được mô tả trong SQL, không bắt buộc đưa hết vào ERD khái niệm.

## 3 Chuyển ERD sang mô hình quan hệ

Mỗi thực thể mạnh thành một quan hệ với PK. Quan hệ 1:N được ánh xạ bằng FK ở phía N. Quan hệ đơn thuê–xe dùng BOOKING_DETAIL vì có các thuộc tính riêng và nhiều xe trong một đơn; UNIQUE(BookingID, VehicleID) ngăn trùng xe trong cùng đơn. Quan hệ 0..1 người tự lái dùng UNIQUE(DetailID). Quan hệ tự tham chiếu PAYMENT giữ cả BookingID trong FK để giao dịch điều chỉnh phải cùng đơn với giao dịch gốc.

Các quan hệ vật lý sau lấy theo tên cột SQL hiện hành; PK ghi riêng và không thay thế các FK/UNIQUE được liệt kê tiếp theo.

### CUSTOMER

CUSTOMER(CustomerID, FullName, DateOfBirth, Phone, Email, Address, CCCD, CreatedAt, CustomerStatus, Version).

PK: CustomerID. FK: không có.

### EMPLOYEE

EMPLOYEE(EmployeeID, FullName, DateOfBirth, Phone, Email, Address, HireDate, EmployeeStatus, Version).

PK: EmployeeID. FK: không có.

### DRIVER

DRIVER(EmployeeID, LicenseNumber, LicenseClass, LicenseExpiryDate, ExperienceYears).

PK: EmployeeID. FK: EmployeeID → EMPLOYEE.

### OFFICE_EMPLOYEE

OFFICE_EMPLOYEE(EmployeeID, Position).

PK: EmployeeID. FK: EmployeeID → EMPLOYEE.

### ACCOUNT

ACCOUNT(AccountID, Username, PasswordHash, AccountStatus, CreatedAt, CustomerID, EmployeeID).

PK: AccountID. FK: CustomerID → CUSTOMER; EmployeeID → OFFICE_EMPLOYEE; XOR chủ sở hữu.

### VEHICLE

VEHICLE(VehicleID, LicensePlate, Brand, Model, ManufactureYear, Color, EnergyType, VehicleStatus, MotorPower, Version).

PK: VehicleID. FK: không có.

### CAR

CAR(VehicleID, SeatCapacity).

PK: VehicleID. FK: VehicleID → VEHICLE.

### MOTORBIKE

MOTORBIKE(VehicleID, MotorbikeType, EngineCapacity).

PK: VehicleID. FK: VehicleID → VEHICLE.

### LOCATION

LOCATION(LocationID, LocationName, DetailedAddress, ContactPhone, LocationStatus).

PK: LocationID. FK: không có.

### PRICE_SCHEDULE

PRICE_SCHEDULE(ScheduleID, VehicleID, EffectiveFrom, EffectiveTo, ScheduleStatus, MaxLongRentalDiscountPercent, EarlyReturnRefundPercent, Version, DriverSurchargePercent).

PK: ScheduleID. FK: VehicleID → VEHICLE.

### PRICE_TIER

PRICE_TIER(TierID, ScheduleID, MinDays, MaxDays, DailyRate).

PK: TierID. FK: ScheduleID → PRICE_SCHEDULE.

### BOOKING

BOOKING(BookingID, CustomerID, CreatedByEmployeeID, ConfirmedByEmployeeID, PickupLocationID, ReturnLocationID, CreatedAt, SubmittedAt, PlannedStart, PlannedEnd, RentalMode, BookingStatus, ConfirmedAt, RequiredDeposit, TermsSetAt, TermsAcceptedAt, TermsAcceptedByAccountID, TermsAcceptanceNote, Note, RejectCancelReason, Version, PickupMethod, PickupAddressSnapshot, PickupContactName, PickupContactPhone, PickupNote, PickupVerifiedAt, PickupVerifiedByEmployeeID, SettledAt, SettledByEmployeeID, DepositPaymentMethod).

PK: BookingID. FK: CustomerID → CUSTOMER; CreatedBy/ConfirmedBy/PickupVerifiedBy/SettledByEmployeeID → OFFICE_EMPLOYEE; PickupLocationID/ReturnLocationID → LOCATION; TermsAcceptedByAccountID → ACCOUNT.

### BOOKING_DETAIL

BOOKING_DETAIL(DetailID, BookingID, VehicleID, TierID, DriverID, PlannedBilledDays, DailyRateSnapshot, VehicleAmountSnapshot, DriverSurchargePercentSnapshot, DriverAmountSnapshot, EarlyReturnRefundPercentSnapshot, LateHourlyFeeSnapshot, DetailStatus, DriverQualificationVerifiedAt, DriverServicePlan, Note, UnusedWholeDays, EarlyReturnReductionAmount, DriverModeReductionAmount, SelfDriveStartedAt, ModeChangeApprovedAt, ModeChangeApprovedByEmployeeID, ModeChangeReason, ModeChangeOdometer, ModeChangeVehicleCondition, ModeChangeOperationKey).

PK: DetailID. FK: BookingID → BOOKING; VehicleID → VEHICLE; TierID → PRICE_TIER; DriverID → DRIVER; ModeChangeApprovedByEmployeeID → OFFICE_EMPLOYEE.

### SELF_DRIVE_RECIPIENT

SELF_DRIVE_RECIPIENT(RecipientID, DetailID, VerifiedByEmployeeID, FullName, IdentityNumber, LicenseNumber, LicenseClass, LicenseExpiryDate, VerifiedAt).

PK: RecipientID. FK: DetailID → BOOKING_DETAIL; VerifiedByEmployeeID → OFFICE_EMPLOYEE.

### HANDOVER_RECORD

HANDOVER_RECORD(RecordID, DetailID, RecordType, LocationID, AddressSnapshot, RepresentativeName, ActualTime, RecordedAt, RecordedByEmployeeID, Odometer, VehicleCondition, NeedsMaintenance, Note, OperationKey).

PK: RecordID. FK: DetailID → BOOKING_DETAIL; LocationID → LOCATION; RecordedByEmployeeID → OFFICE_EMPLOYEE.

### SURCHARGE

SURCHARGE(SurchargeID, DetailID, RecordedByEmployeeID, SurchargeType, Amount, Reason, RecordedAt, CustomerAcceptedAt, CustomerAcceptanceNote, OperationKey).

PK: SurchargeID. FK: DetailID → BOOKING_DETAIL; RecordedByEmployeeID → OFFICE_EMPLOYEE.

### PAYMENT

PAYMENT(PaymentID, BookingID, RecordedByEmployeeID, PaymentTime, Direction, Purpose, PaymentMethod, Amount, CashTendered, ChangeAmount, ReferenceCode, Note, AdjustmentOfPaymentID, OperationKey).

PK: PaymentID. FK: BookingID → BOOKING; RecordedByEmployeeID → OFFICE_EMPLOYEE; (AdjustmentOfPaymentID, BookingID) → PAYMENT(PaymentID, BookingID).

### Khóa thay thế và tính duy nhất

VEHICLE có hai khóa ứng viên {VehicleID} và {LicensePlate}; ACCOUNT có {AccountID} và {Username}; DRIVER có {EmployeeID} và {LicenseNumber}, theo các thuộc tính bắt buộc và UNIQUE tương ứng. Không dùng Phone làm khóa: các khách có thể dùng chung số liên hệ. CCCD có unique index khi khác NULL nhưng chưa bắt buộc ở mọi hồ sơ, nên không coi CCCD là khóa ứng viên của toàn bộ CUSTOMER theo định nghĩa quan hệ cổ điển. Unique index có điều kiện cho chủ ACCOUNT cũng không biến cột nullable thành khóa ứng viên toàn bảng.

HANDOVER_RECORD có UNIQUE(DetailID, RecordType) nên mỗi chi tiết tối đa một biên bản giao và một biên bản nhận. OperationKey duy nhất giúp chống ghi lặp một thao tác; nó không thay thế PK nghiệp vụ khi trình bày quan hệ. PAYMENT có UNIQUE(PaymentID, BookingID) làm đích FK điều chỉnh cùng đơn, dù PaymentID riêng đã là PK.

## 4 Phụ thuộc hàm và chuẩn hóa

### 4.1 Cách xác định phụ thuộc hàm

Phụ thuộc X → Y là quy tắc cho mọi trạng thái dữ liệu hợp lệ, không phải kết luận rút ra chỉ vì vài dòng mẫu có giá trị khác nhau. Ví dụ VehicleID → LicensePlate, Brand, Model, ManufactureYear, Color, EnergyType, VehicleStatus, MotorPower. LicensePlate → VehicleID và các thuộc tính còn lại vì biển số bắt buộc, duy nhất. Không suy ra Brand → Model hoặc FullName → Phone.

Với dữ liệu danh mục: CustomerID → các thuộc tính hồ sơ khách; EmployeeID → các thuộc tính nhân viên; Driver.EmployeeID → thông tin GPLX, kinh nghiệm; AccountID và Username đều xác định tài khoản/chủ sở hữu; LocationID → tên, địa chỉ, liên hệ, trạng thái. ScheduleID xác định xe và chính sách biểu giá. TierID xác định ScheduleID, MinDays, MaxDays, DailyRate. Không suy ra chỉ số ngày thuê xác định giá vì giá còn phụ thuộc xe và phiên bản biểu giá.

BookingID xác định khách, khoảng thuê, điều khoản và địa chỉ snapshot của lần thuê. DetailID và cặp (BookingID, VehicleID) xác định dòng thuê. RecordID và cặp (DetailID, RecordType) xác định biên bản; PaymentID xác định giao dịch tiền; RecipientID và DetailID xác định hồ sơ người tự lái; SurchargeID xác định phụ phí.

### 4.2 Chuẩn 1NF

Mỗi cột giữ một giá trị thuộc miền đã xác định; không lưu Xe1/Xe2 hoặc danh sách biển số phân cách bằng dấu phẩy trong BOOKING. Nhiều xe được lưu thành nhiều dòng BOOKING_DETAIL; nhiều khoản tiền thành nhiều PAYMENT. Địa chỉ văn bản được xem là một giá trị của miền địa chỉ trong phạm vi bài, không tuyên bố đó là mô hình địa chỉ hành chính đầy đủ.

Ví dụ quan hệ ban đầu DON_THUE_GOP(BookingID, VehicleID, CustomerID, CustomerName, CustomerPhone, PlannedStart, PlannedEnd, LicensePlate, Brand, DailyRateSnapshot, PlannedBilledDays) có khóa ghép (BookingID, VehicleID). Một đơn ba xe tạo ba dòng, lặp khách và thời gian. Nếu sửa số điện thoại ở một dòng mà bỏ dòng khác sẽ phát sinh bất nhất.

### 4.3 Chuẩn 2NF

Trong quan hệ gộp, BookingID → CustomerID, PlannedStart, PlannedEnd là phụ thuộc vào một phần khóa ghép; VehicleID → LicensePlate, Brand cũng vậy. Tách BOOKING(BookingID, CustomerID, PlannedStart, PlannedEnd, ...), VEHICLE(VehicleID, LicensePlate, Brand, ...), và BOOKING_DETAIL(DetailID, BookingID, VehicleID, ...). Dòng thuê giữ các dữ liệu thực sự của lần thuê; UNIQUE(BookingID, VehicleID) bảo toàn khóa nghiệp vụ.

Tách không làm mất khả năng dựng thông tin đơn: nối BOOKING_DETAIL với BOOKING và VEHICLE bằng các FK bắt buộc tới PK duy nhất. Mỗi dòng chi tiết khớp đúng một dòng đơn và một xe, không tự tạo nhiều bản sao từ phía bảng cha. Các phụ thuộc của từng bảng được thực thi bằng PK/UNIQUE, CHECK và quy tắc service phù hợp.

### 4.4 Chuẩn 3NF cho phần hồ sơ và danh mục

Nếu giữ CustomerName, CustomerPhone trong BOOKING hiện hành thì BookingID → CustomerID → thông tin liên hệ là phụ thuộc bắc cầu. Tách CUSTOMER, giữ CustomerID ở BOOKING. Tương tự, không lặp hãng/dòng xe trong BOOKING_DETAIL hoặc tên người thu trong PAYMENT; tham chiếu qua FK. Thông tin riêng của tài xế và nhân viên văn phòng tách khỏi EMPLOYEE để không tạo nhiều cột chỉ dùng cho một loại.

Theo tập phụ thuộc nghiệp vụ nêu trên và sau khi loại các giá trị suy ra, phần hồ sơ/danh mục không có phụ thuộc bộ phận hoặc bắc cầu từ thuộc tính không khóa tới thuộc tính không khóa. Với các bảng có nhiều khóa ứng viên như ACCOUNT, phải kiểm tra các khóa thay thế chứ không chỉ PK. Bài không khẳng định BCNF cho mọi quan hệ hoặc mọi phụ thuộc chưa được phân tích.

### 4.5 Snapshot và phi chuẩn hóa có kiểm soát

Lược đồ triển khai không được tuyên bố toàn bộ đạt 3NF chỉ vì mỗi bảng có một PK. BOOKING_DETAIL lưu DailyRateSnapshot, PlannedBilledDays, VehicleAmountSnapshot, DriverSurchargePercentSnapshot và DriverAmountSnapshot. Trong một dòng, (DailyRateSnapshot, PlannedBilledDays) → VehicleAmountSnapshot; (VehicleAmountSnapshot, DriverSurchargePercentSnapshot) → DriverAmountSnapshot. Đây là dữ liệu tính toán được lưu có chủ đích, có thể tạo phụ thuộc ngoài khóa, cần ghi rõ ngoại lệ chuẩn hóa.

Giá/tỷ lệ snapshot phản ánh thỏa thuận lịch sử, không được JOIN giá hiện hành để thay thế khi quyết toán. Các số tiền suy ra được bảo vệ bằng CHECK và đối soát service. Tương tự, PickupAddressSnapshot và HANDOVER_RECORD.AddressSnapshot là địa chỉ của sự kiện, không phải bản sao phải luôn đồng bộ với địa chỉ LOCATION đang có. PAYMENT.ChangeAmount là cột tính toán từ CashTendered và Amount, không phải số tiền nhập độc lập.

Bản chuẩn hóa logic có thể chỉ lưu căn cứ, tính tiền xe/phụ thu trong view. Bản triển khai giữ thêm số đã chốt nhằm truy vết và kiểm tra lịch sử. Quyết định này là đánh đổi có tài liệu và kiểm thử, không phải chứng minh rằng mọi cột lưu thêm đều thỏa 3NF.

## 5 Ràng buộc và xử lý nghiệp vụ

PK/FK bảo đảm định danh và tham chiếu; CHECK bảo vệ miền giá trị, XOR chủ tài khoản, khoảng thời gian, số tiền và trạng thái. Trigger cùng transaction giữ tính loại trừ của subtype và các quy tắc thay đổi. Lịch xe/tài xế phải kiểm tra khoảng nửa mở [bắt đầu, kết thúc): hai lịch tiếp giáp không trùng; xác nhận được khóa và thực hiện nguyên tử để không giữ một phần đơn nhiều xe.

Phụ thu thuê có tài xế cố định 20%; tự lái là 0%. SQL tạo mới và migration 09 chặn tỷ lệ khác, không tự chuyển giá lịch sử. Cọc là trả trước, không phải thế chấp và không cộng hai lần. QR/chọn chuyển khoản chưa chứng minh đã nhận tiền. Nhân viên chỉ ghi thu/hoàn sau đối soát; số dư bằng nghĩa vụ phải trả trừ thu ròng. Trả sớm giảm phần nguyên ngày chưa dùng theo chính sách snapshot; chuyển tự lái phải tránh giảm trùng phụ thu.

## 6 SQL dữ liệu và truy vấn

Thứ tự tạo mới: 01_xe.sql, 03_bieu_gia.sql, 08_ho_so_tai_khoan.sql, 09_quan_ly_xe_gia.sql, 10_dat_thue.sql, migration 07, 14_dia_chi_nhan_xe.sql, 16_giao_nhan_quyet_toan.sql, migration 08 và 09. Quản trị viên tạo SQL Login riêng rồi chạy 12_quyen_ung_dung.sql với biến AppLogin. Database mới không chạy migration 06 dành cho mô hình giá giờ cũ.

19_du_lieu_khoi_tao.sql nạp 6 xe, 6 biểu giá/12 mức giá, 4 hồ sơ khách, 2 tài xế và 1 cửa hàng, không tạo đơn hoặc tài khoản khách. Đây là dữ liệu hư cấu dùng cho đồ án. Dữ liệu kiểm thử nằm trong SQL/tests và chỉ dùng trên database riêng. Không chạy script dọn kiểm thử trên sổ dữ liệu đang sử dụng.

Các truy vấn trong SQL/kiem_tra kiểm tra lớp con, trạng thái hồ sơ, giá, liên kết và đối soát tiền; file 20 trả các tập lỗi phải rỗng. Truy vấn báo cáo thu/hoàn nhóm PAYMENT trước khi kết hợp chi tiết để tránh nhân tổng tiền do quan hệ một-nhiều. Khoảng ngày dòng tiền theo PaymentTime; công nợ/xe quá hạn phản ánh trạng thái hiện tại, không phải doanh thu kế toán hoặc ảnh chụp lịch sử cùng khoảng ngày.

## 7 Kiểm chứng và giới hạn

Bộ chạy SQL/tests/chay_kiem_tra.ps1 tạo database riêng, chạy schema, migration, dữ liệu thử, Java/JDBC và tùy chọn giao diện; tự dọn sau chạy. Tài khoản ứng dụng dùng role thuexe_app, không phải sysadmin. Kết quả lượt kiểm tra hiện hành lưu trong OOP_QUAN_LY_THUE_XE/docs/KET_QUA_KIEM_THU.md; không lấy video thay bằng chứng kiểm thử.

Kiểm tra chỉ đọc trên database nhóm ngày 29/11/2026 có 7 nhóm kết quả đều 0 vi phạm trong phạm vi query. Đây không phải bằng chứng mọi tổ hợp đồng thời đều đúng. Không sửa dữ liệu thật để giả lập hoàn tất; các tình huống tiền và lịch phải được chạy trên database thử. Chưa nghiệm thu môi trường Mac.

## 8 Tài liệu tham khảo

[1] Mã nguồn và tài liệu nhóm: https://github.com/huang-1705/PROJECT_OOP_DATABASE

[2] ERD và mô tả trong CSDL_QUAN_LY_THUE_XE/P1_THIET_KE_ERD; các script SQL là nguồn tên cột/ràng buộc vật lý.

[3] Microsoft Learn, Primary and foreign key constraints: https://learn.microsoft.com/en-us/sql/relational-databases/tables/primary-and-foreign-key-constraints

[4] Microsoft Learn, Unique constraints and check constraints: https://learn.microsoft.com/en-us/sql/relational-databases/tables/unique-constraints-and-check-constraints

[5] Microsoft Learn, Description of database normalization basics: https://learn.microsoft.com/en-us/office/troubleshoot/access/database-normalization-description
