package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ThanhToan(
        long ma,
        long maDon,
        long maNhanVien,
        LocalDateTime thoiDiem,
        String chieu,
        String mucDich,
        String phuongThuc,
        BigDecimal soTien,
        BigDecimal khachDua,
        BigDecimal tienThua,
        String maThamChieu,
        String ghiChu,
        Long dieuChinhCho,
        UUID thaoTac) {}
