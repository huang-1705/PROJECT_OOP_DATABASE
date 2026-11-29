# Demo Chương 22 Database Recovery Techniques

Chọn một mục bên dưới để tới phần cần xem, sau đó bấm Play trên video.

<a name="muc-luc"></a>

## Mục lục

- [1. Giao dịch và ROLLBACK](#chuong22-1) — 00:45
- [2. COMMIT và sao lưu](#chuong22-2) — 00:29
- [3. Khôi phục và đối chiếu dữ liệu](#chuong22-3) — 00:46

[Tải video đầy đủ](DEMO_Chuong22.mp4)

[Script SQL thực hành](DEMO_Chuong22.sql) · [Báo cáo](../BAO_CAO_Chuong22.docx) · [Slide](../SLIDE_Chuong22.pptx)

<a name="chuong22-1"></a>

## 1. Giao dịch và ROLLBACK

Xem dữ liệu ban đầu, chuyển tiền chưa COMMIT rồi ROLLBACK.

Đoạn trong video đầy đủ: 00:00–00:45.

https://github.com/user-attachments/assets/c90fe61c-1a0d-4b3b-be57-5655af20bae9

[Về mục lục](#muc-luc)

<a name="chuong22-2"></a>

## 2. COMMIT và sao lưu

Nạp tiền rồi COMMIT, tạo full backup và kiểm tra bản sao lưu.

Đoạn trong video đầy đủ: 00:45–01:14.

https://github.com/user-attachments/assets/51ae8959-2cd3-48b5-b517-35404d59e912

[Về mục lục](#muc-luc)

<a name="chuong22-3"></a>

## 3. Khôi phục và đối chiếu dữ liệu

Xóa nhầm đã COMMIT, RESTORE sang CSDL mới rồi đối chiếu số dư.

Đoạn trong video đầy đủ: 01:14–01:59.

https://github.com/user-attachments/assets/f280d243-97b2-41c1-bb1d-c9fa12868ad5

[Về mục lục](#muc-luc)

Phần thực hành minh họa ROLLBACK và full backup/RESTORE sang CSDL mới. ARIES và phục hồi theo thời điểm bằng log backup được trình bày trong báo cáo, chưa được triển khai trong video này.
