package vn.nhom.thuexe.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Biểu giá đang soạn; chưa có thao tác công bố.
public final class BieuGia {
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
