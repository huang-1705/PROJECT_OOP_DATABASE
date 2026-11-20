package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PhuPhi(
        long ma,
        long maChiTiet,
        long maNhanVien,
        String loai,
        BigDecimal soTien,
        String lyDo,
        LocalDateTime ghiLuc,
        LocalDateTime khachDongY,
        String canCuDongY,
        UUID thaoTac) {}
