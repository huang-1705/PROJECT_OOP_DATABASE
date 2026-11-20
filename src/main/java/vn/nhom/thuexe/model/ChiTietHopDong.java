package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/** Một xe trong booking; các giá trị là snapshot tại lúc gửi yêu cầu. */
public record ChiTietHopDong(
        long maXe,
        String tenXe,
        long maBieuGia,
        long maMucGia,
        int soNgayTinhTien,
        BigDecimal donGiaNgay,
        BigDecimal tienXe,
        BigDecimal tyLeGiamTraSom,
        int gioTaiXeDuKien,
        BigDecimal donGiaTaiXeGio,
        BigDecimal tienTaiXe) {
    public static int soNgayTinhTien(LocalDateTime batDau, LocalDateTime ketThuc) {
        if (batDau == null || ketThuc == null || !ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời gian thuê không hợp lệ");
        }
        Duration duration = Duration.between(batDau, ketThuc);
        long seconds = duration.getSeconds();
        long days = seconds / 86400 + ((seconds % 86400 != 0 || duration.getNano() > 0) ? 1 : 0);
        return Math.toIntExact(Math.max(1, days));
    }

    public static ChiTietHopDong tao(
            XeChoThue xe,
            LocalDateTime batDau,
            LocalDateTime ketThuc,
            boolean coTaiXe,
            int gioTaiXeDuKien,
            BigDecimal giaTaiXeGio) {
        int days = soNgayTinhTien(batDau, ketThuc);
        BaoGia.MucGiaNgay tier = xe.mucGiaCho(days);
        BigDecimal driverRate =
                coTaiXe
                        ? Objects.requireNonNull(giaTaiXeGio, "Thiếu đơn giá giờ tài xế")
                        : BigDecimal.ZERO;
        if (driverRate.signum() < 0) {
            throw new IllegalArgumentException("Đơn giá tài xế không được âm");
        }
        // Khi khách gửi yêu cầu CO_TAI_XE, lịch phục vụ và giá tài xế được nhân viên thỏa thuận
        // sau.
        if (coTaiXe && gioTaiXeDuKien == 0 && driverRate.signum() != 0) {
            throw new IllegalArgumentException(
                    "Chưa thể ghi giá tài xế khi chưa có số giờ phục vụ");
        }
        if (!coTaiXe && gioTaiXeDuKien != 0) {
            throw new IllegalArgumentException("Thuê tự lái không có giờ tài xế");
        }
        BigDecimal vehicleAmount = tier.donGiaNgay().multiply(BigDecimal.valueOf(days));
        return new ChiTietHopDong(
                xe.maXe(),
                xe.tenXe(),
                xe.maBieuGia(),
                tier.maMucGia(),
                days,
                tier.donGiaNgay(),
                vehicleAmount,
                xe.tyLeGiamTraSom(),
                gioTaiXeDuKien,
                driverRate,
                driverRate.multiply(BigDecimal.valueOf(gioTaiXeDuKien)));
    }

    public ChiTietHopDong {
        if (maXe <= 0
                || maBieuGia <= 0
                || maMucGia <= 0
                || soNgayTinhTien < 1
                || gioTaiXeDuKien < 0) {
            throw new IllegalArgumentException("Snapshot chi tiết không hợp lệ");
        }
        Objects.requireNonNull(tenXe);
        Objects.requireNonNull(donGiaNgay);
        Objects.requireNonNull(tienXe);
        Objects.requireNonNull(tyLeGiamTraSom);
        Objects.requireNonNull(donGiaTaiXeGio);
        Objects.requireNonNull(tienTaiXe);
        if (donGiaNgay.signum() <= 0
                || tienXe.signum() < 0
                || tyLeGiamTraSom.signum() < 0
                || tyLeGiamTraSom.compareTo(BigDecimal.valueOf(100)) > 0
                || donGiaTaiXeGio.signum() < 0
                || tienTaiXe.signum() < 0) {
            throw new IllegalArgumentException("Giá trị snapshot không hợp lệ");
        }
    }

    public BigDecimal tongTienKeHoach() {
        return tienXe.add(tienTaiXe);
    }
}
