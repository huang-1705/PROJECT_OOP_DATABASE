package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import vn.nhom.thuexe.model.BieuGia.MucGia;

public record ChiTietHopDong(long maXe, String tenXe, int soGioTinhTien, BigDecimal donGiaGio,
                             BigDecimal tienXe, BigDecimal donGiaTaiXeGio, BigDecimal tienTaiXe) {
    public static ChiTietHopDong tao(XeChoThue xe, LocalDateTime batDau, LocalDateTime ketThuc,
                                     boolean coTaiXe, BigDecimal giaTaiXeGio) {
        Duration duration = Duration.between(batDau, ketThuc);
        if (duration.isZero() || duration.isNegative()) throw new IllegalArgumentException("Thời gian thuê không hợp lệ");
        long seconds = duration.getSeconds();
        int hours = Math.max(1, Math.toIntExact((seconds + 3599 + (duration.getNano() > 0 ? 1 : 0)) / 3600));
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
