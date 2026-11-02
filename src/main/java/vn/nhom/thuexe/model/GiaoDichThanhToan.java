package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import vn.nhom.thuexe.model.enums.*;

public record GiaoDichThanhToan(long maGiaoDich, LoaiGiaoDich loai, MucDichGiaoDich mucDich,
        BigDecimal soTien, PhuongThucThanhToan phuongThuc, BigDecimal tienKhachDua,
        BigDecimal tienThua, long maNhanVien, LocalDateTime thoiGian, String operationKey) {
    public GiaoDichThanhToan {
        if (maGiaoDich <= 0 || maNhanVien <= 0) throw new IllegalArgumentException("Mã giao dịch/nhân viên không hợp lệ");
        Objects.requireNonNull(loai); Objects.requireNonNull(mucDich); Objects.requireNonNull(soTien);
        Objects.requireNonNull(phuongThuc); Objects.requireNonNull(thoiGian);
        if (soTien.signum() <= 0) throw new IllegalArgumentException("Số tiền giao dịch phải dương");
        if (loai == LoaiGiaoDich.HOAN && tienKhachDua != null) throw new IllegalArgumentException("Giao dịch hoàn không có tiền khách đưa");
        if (phuongThuc == PhuongThucThanhToan.TIEN_MAT && loai == LoaiGiaoDich.THU) {
            if (tienKhachDua == null || tienKhachDua.compareTo(soTien) < 0) throw new IllegalArgumentException("Tiền khách đưa phải đủ");
            if (tienThua == null || tienThua.compareTo(tienKhachDua.subtract(soTien)) != 0) throw new IllegalArgumentException("Tiền thừa không khớp");
        }
        operationKey = operationKey == null ? null : operationKey.trim();
    }
}
