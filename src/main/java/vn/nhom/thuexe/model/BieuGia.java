package vn.nhom.thuexe.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Biểu giá đang soạn; chưa có thao tác công bố.
public final class BieuGia {
    /** Một khoảng giá theo số giờ, thuộc về biểu giá xe. */
    public record MucGia(long maMucGia, int gioToiThieu, Integer gioToiDa, BigDecimal donGiaGio) {
        public MucGia {
            if (maMucGia <= 0) throw new IllegalArgumentException("Mã mức giá phải dương");
            if (gioToiThieu < 1 || (gioToiDa != null && gioToiDa < gioToiThieu))
                throw new IllegalArgumentException("Khoảng giờ không hợp lệ");
            Objects.requireNonNull(donGiaGio, "Thiếu đơn giá giờ");
            if (donGiaGio.signum() <= 0) throw new IllegalArgumentException("Đơn giá giờ phải dương");
        }

        public long getMaMucGia() { return maMucGia; }
        public int getGioToiThieu() { return gioToiThieu; }
        public Integer getGioToiDa() { return gioToiDa; }
        public BigDecimal getDonGiaGio() { return donGiaGio; }
        public int gioTu() { return gioToiThieu; }
        public Integer gioDen() { return gioToiDa; }
        public boolean apDungCho(int soGio) { return apDung(soGio); }
        public boolean apDung(int soGio) {
            return soGio >= gioToiThieu && (gioToiDa == null || soGio <= gioToiDa);
        }
    }

    private final long maBieuGia;
    private final Xe xe;
    private final LocalDateTime hieuLucTu;
    private final LocalDateTime hieuLucDen; // null nếu chưa xác định kết thúc
    private final List<MucGia> cacMucGia = new ArrayList<>();

    public BieuGia(long maBieuGia, Xe xe, LocalDateTime hieuLucTu, LocalDateTime hieuLucDen) {
        if (maBieuGia <= 0) {
            throw new IllegalArgumentException("Mã biểu giá phải dương");
        }
        this.xe = Objects.requireNonNull(xe, "Thiếu xe");
        this.hieuLucTu = Objects.requireNonNull(hieuLucTu, "Thiếu thời điểm bắt đầu");
        if (hieuLucDen != null && !hieuLucDen.isAfter(hieuLucTu)) {
            throw new IllegalArgumentException("Kết thúc phải sau thời điểm bắt đầu");
        }
        this.maBieuGia = maBieuGia;
        this.hieuLucDen = hieuLucDen;
    }

    public long getMaBieuGia() { return maBieuGia; }
    public Xe getXe() { return xe; }
    public LocalDateTime getHieuLucTu() { return hieuLucTu; }
    public LocalDateTime getHieuLucDen() { return hieuLucDen; }
    public List<MucGia> getCacMucGia() { return List.copyOf(cacMucGia); }

    public void themMucGia(MucGia mucGia) {
        Objects.requireNonNull(mucGia, "Thiếu mức giá");
        for (MucGia mucCu : cacMucGia) {
            if (mucCu.getMaMucGia() == mucGia.getMaMucGia()) {
                throw new IllegalArgumentException("Trùng mã mức giá trong biểu giá");
            }
            boolean chongKhoang = (mucCu.getGioToiDa() == null
                    || mucGia.getGioToiThieu() <= mucCu.getGioToiDa())
                    && (mucGia.getGioToiDa() == null
                    || mucCu.getGioToiThieu() <= mucGia.getGioToiDa());
            if (chongKhoang) {
                throw new IllegalArgumentException("Các mức giá bị chồng khoảng giờ");
            }
        }
        cacMucGia.add(mucGia);
    }
}
