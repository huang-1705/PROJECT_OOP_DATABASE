package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BienBanGiaoNhan(
        long ma,
        long maChiTiet,
        String loai,
        Long maDiaDiem,
        String diaChi,
        String daiDien,
        LocalDateTime thucTe,
        LocalDateTime ghiLuc,
        long maNhanVien,
        BigDecimal soKm,
        String tinhTrang,
        boolean baoTri,
        String ghiChu,
        UUID thaoTac) {}
