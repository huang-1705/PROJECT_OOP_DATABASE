# Service đặt thuê, hợp đồng và thanh toán

`DichVuHopDong` tạo yêu cầu thuê nhiều xe từ danh mục và mức giá truyền vào, làm tròn thời lượng lên theo giờ, chụp đơn giá vào từng `ChiTietHopDong`, rồi cho phép nhân viên xác nhận hoặc từ chối.

`DichVuThanhToan` ghi nhận tiền nhân viên đã thu/hoàn bằng tiền mặt hoặc chuyển khoản. Giao dịch tiền mặt kiểm tra tiền khách đưa và tiền thừa; `operationKey` chống ghi lặp; số dư được cộng từ giao dịch thực tế. Đây chưa phải tích hợp ngân hàng.
