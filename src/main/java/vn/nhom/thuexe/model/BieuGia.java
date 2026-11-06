package vn.nhom.thuexe.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Comparator;
import vn.nhom.thuexe.model.enums.TrangThaiBieuGia;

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
    private TrangThaiBieuGia trangThai = TrangThaiBieuGia.DANG_SOAN;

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
    public TrangThaiBieuGia getTrangThai() { return trangThai; }

    public boolean coHieuLucTai(LocalDateTime thoiDiem) {
        Objects.requireNonNull(thoiDiem, "Thiếu thời điểm kiểm tra");
        return trangThai == TrangThaiBieuGia.DA_CONG_BO
                && !thoiDiem.isBefore(hieuLucTu)
                && (hieuLucDen == null || thoiDiem.isBefore(hieuLucDen));
    }

    public MucGia timMucGia(int soGio, LocalDateTime thoiDiemGuiYeuCau) {
        if (soGio < 1) {
            throw new IllegalArgumentException("Số giờ tính tiền phải từ 1 trở lên");
        }
        if (!coHieuLucTai(thoiDiemGuiYeuCau)) {
            throw new IllegalStateException("Biểu giá chưa công bố hoặc ngoài thời gian hiệu lực");
        }
        return cacMucGia.stream().filter(m -> m.apDungCho(soGio)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy mức giá phù hợp"));
    }

    public void congBo() {
        if (trangThai != TrangThaiBieuGia.DANG_SOAN) {
            throw new IllegalStateException("Biểu giá đã công bố");
        }
        var cacMuc = cacMucGia.stream()
                .sorted(Comparator.comparingInt(MucGia::getGioToiThieu)).toList();
        if (cacMuc.isEmpty() || cacMuc.getFirst().getGioToiThieu() != 1
                || cacMuc.getLast().getGioToiDa() != null) {
            throw new IllegalStateException("Mức giá phải bao phủ từ 1 giờ đến không giới hạn");
        }
        for (int i = 1; i < cacMuc.size(); i++) {
            MucGia truoc = cacMuc.get(i - 1);
            MucGia sau = cacMuc.get(i);
            if (truoc.getGioToiDa() == null
                    || (long) truoc.getGioToiDa() + 1 != sau.getGioToiThieu()) {
                throw new IllegalStateException("Các mức giá phải liên tiếp");
            }
            BigDecimal tienTruoc = truoc.getDonGiaGio()
                    .multiply(BigDecimal.valueOf(truoc.getGioToiDa()));
            BigDecimal tienSau = sau.getDonGiaGio()
                    .multiply(BigDecimal.valueOf(sau.getGioToiThieu()));
            if (sau.getDonGiaGio().compareTo(truoc.getDonGiaGio()) > 0
                    || tienSau.compareTo(tienTruoc) < 0) {
                throw new IllegalStateException("Đơn giá không được tăng và tổng tiền không được giảm qua mốc");
            }
        }
        trangThai = TrangThaiBieuGia.DA_CONG_BO;
    }

    public void xoaMucGia(long maMucGia) {
        if (trangThai != TrangThaiBieuGia.DANG_SOAN) {
            throw new IllegalStateException("Không xóa mức giá của biểu giá đã công bố");
        }
        if (maMucGia <= 0) {
            throw new IllegalArgumentException("Mã mức giá phải dương");
        }
        boolean daXoa = cacMucGia.removeIf(m -> m.getMaMucGia() == maMucGia);
        if (!daXoa) {
            throw new IllegalArgumentException("Không tìm thấy mức giá trong biểu giá");
        }
    }

    public void themMucGia(MucGia mucGia) {
        if (trangThai != TrangThaiBieuGia.DANG_SOAN) {
            throw new IllegalStateException("Không sửa mức giá của biểu giá đã công bố");
        }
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
