package vn.nhom.thuexe.model;

import java.math.BigDecimal;

public record MucGia(int gioTu, Integer gioDen, BigDecimal donGiaGio) {
    public MucGia {
        if (gioTu < 1 || (gioDen != null && gioDen < gioTu)) throw new IllegalArgumentException("Khoảng giờ không hợp lệ");
        if (donGiaGio == null || donGiaGio.signum() <= 0) throw new IllegalArgumentException("Đơn giá phải dương");
    }
    public boolean apDung(int soGio) { return soGio >= gioTu && (gioDen == null || soGio <= gioDen); }
}
