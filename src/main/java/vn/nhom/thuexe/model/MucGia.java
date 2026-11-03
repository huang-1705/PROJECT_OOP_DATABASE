package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class MucGia {
    private final long maMucGia;
    private final int gioToiThieu;
    private final Integer gioToiDa; // null nếu không giới hạn
    private final BigDecimal donGiaGio; // VND

    public MucGia(long maMucGia, int gioToiThieu, Integer gioToiDa, BigDecimal donGiaGio) {
        if (maMucGia <= 0) {
            throw new IllegalArgumentException("Mã mức giá phải dương");
        }
        if (gioToiThieu < 1 || (gioToiDa != null && gioToiDa < gioToiThieu)) {
            throw new IllegalArgumentException("Khoảng giờ không hợp lệ");
        }
        Objects.requireNonNull(donGiaGio, "Thiếu đơn giá giờ");
        if (donGiaGio.signum() <= 0) {
            throw new IllegalArgumentException("Đơn giá giờ phải dương");
        }
        this.maMucGia = maMucGia;
        this.gioToiThieu = gioToiThieu;
        this.gioToiDa = gioToiDa;
        this.donGiaGio = donGiaGio;
    }

    public long getMaMucGia() { return maMucGia; }
    public int getGioToiThieu() { return gioToiThieu; }
    public Integer getGioToiDa() { return gioToiDa; }
    public BigDecimal getDonGiaGio() { return donGiaGio; }

    public boolean apDungCho(int soGio) {
        return soGio >= gioToiThieu && (gioToiDa == null || soGio <= gioToiDa);
    }
}
