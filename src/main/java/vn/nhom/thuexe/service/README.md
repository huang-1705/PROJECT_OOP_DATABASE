# Service đặt thuê, hợp đồng và kiểm tra lịch

`DichVuHopDong` tạo yêu cầu thuê nhiều xe theo mã xe từ `KhoXeTrongBoNho`, kiểm tra trạng thái xe và lịch trùng, làm tròn thời lượng lên theo giờ, chụp đơn giá vào từng `ChiTietHopDong`, rồi cho phép nhân viên xác nhận hoặc từ chối có lý do.

`DichVuLichThue` kiểm tra trạng thái hiện tại (`SAN_SANG`) và lịch của hợp đồng khác. Khoảng thời gian là `[bắt đầu, kết thúc)`, nên hai lượt sát giờ không xung đột. Lịch được kiểm tra lại nguyên tử lúc nhân viên xác nhận; nếu một xe trong hợp đồng nhiều xe không khả dụng thì không xác nhận xe nào.

`CHO_DUYET`, `TU_CHOI` và `DA_HUY` không giữ lịch. `DA_XAC_NHAN`, `DANG_THUE`, `DA_TRA_XE` và `HOAN_TAT` giữ khoảng thời gian đã đặt; trả xe sớm không tự giải phóng lịch.

Kho xe và hợp đồng chỉ lưu trong RAM; chưa có UI hoặc database. Khóa đồng bộ hiện bảo vệ xác nhận giữa các service cùng dùng một kho RAM. Khi thay bằng database, thao tác kiểm tra lịch và chuyển trạng thái cần nằm trong cùng transaction có khóa phù hợp để giữ bảo đảm không xác nhận trùng.

Kiểm tra hiện bao quát lịch và trạng thái vận hành của xe, không bao gồm lịch tài xế/người lái.
