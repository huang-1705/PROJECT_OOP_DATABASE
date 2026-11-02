package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record ChiTietHopDong(long maXe, String tenXe, int soGioTinhTien, BigDecimal donGiaGio,
                             BigDecimal tienXe, BigDecimal donGiaTaiXeGio, BigDecimal tienTaiXe) {
    public static ChiTietHopDong tao(XeChoThue xe, LocalDateTime batDau, LocalDateTime ketThuc,
                                     boolean coTaiXe, BigDecimal giaTaiXeGio) {
        long minutes = Duration.between(batDau, ketThuc).toMinutes();
        if (minutes <= 0) throw new IllegalArgumentException("Thời gian thuê không hợp lệ");
        int hours = Math.max(1, Math.toIntExact((minutes + 59) / 60));
        MucGia tier = xe.mucGiaCho(hours);
        BigDecimal vehicleCost = tier.donGiaGio().multiply(BigDecimal.valueOf(hours));
        BigDecimal driverRate = coTaiXe ? Objects.requireNonNull(giaTaiXeGio, "Thiếu đơn giá tài xế") : BigDecimal.ZERO;
        if (driverRate.signum() < 0) throw new IllegalArgumentException("Đơn giá tài xế không được âm");
        return new ChiTietHopDong(xe.maXe(), xe.tenXe(), hours, tier.donGiaGio(), vehicleCost,
                driverRate, driverRate.multiply(BigDecimal.valueOf(hours)));
    }
    public ChiTietHopDong {
        Objects.requireNonNull(tenXe); Objects.requireNonNull(donGiaGio); Objects.requireNonNull(tienXe);
        Objects.requireNonNull(donGiaTaiXeGio); Objects.requireNonNull(tienTaiXe);
    }
    public BigDecimal tongTienKeHoach() { return tienXe.add(tienTaiXe); }
}
