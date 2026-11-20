package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Báo giá ngày do booking chốt độc lập với lớp BieuGia đang thuộc phần quản lý giá. */
public record BaoGia(
        long maBieuGia,
        long maMucGia,
        int soNgayTinhTien,
        BigDecimal donGiaNgay,
        BigDecimal tienXe,
        BigDecimal tyLeGiamTraSom) {
    /** Mức giá ngày mẫu/đầu vào từ phần danh mục giá; biên khoảng gồm cả hai đầu. */
    public record MucGiaNgay(
            long maMucGia, int ngayToiThieu, Integer ngayToiDa, BigDecimal donGiaNgay) {
        public MucGiaNgay {
            if (maMucGia <= 0
                    || ngayToiThieu < 1
                    || (ngayToiDa != null && ngayToiDa < ngayToiThieu)) {
                throw new IllegalArgumentException("Mã hoặc khoảng ngày không hợp lệ");
            }
            Objects.requireNonNull(donGiaNgay, "Thiếu đơn giá ngày");
            if (donGiaNgay.signum() <= 0) {
                throw new IllegalArgumentException("Đơn giá ngày phải dương");
            }
        }

        public boolean apDung(int days) {
            return days >= ngayToiThieu && (ngayToiDa == null || days <= ngayToiDa);
        }
    }

    public BaoGia {
        if (maBieuGia <= 0 || maMucGia <= 0 || soNgayTinhTien < 1) {
            throw new IllegalArgumentException("Thông tin báo giá không hợp lệ");
        }
        Objects.requireNonNull(donGiaNgay);
        Objects.requireNonNull(tienXe);
        Objects.requireNonNull(tyLeGiamTraSom);
        if (donGiaNgay.signum() <= 0
                || tienXe.signum() < 0
                || tyLeGiamTraSom.signum() < 0
                || tyLeGiamTraSom.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Giá trị báo giá không hợp lệ");
        }
    }
}
