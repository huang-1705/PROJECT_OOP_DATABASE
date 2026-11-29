package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.TrangThaiBieuGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class BieuGia {
    public record MucGia(
            long maMucGia, int ngayToiThieu, Integer ngayToiDa, BigDecimal donGiaNgay) {
        public MucGia {
            if (maMucGia <= 0) {
                throw new IllegalArgumentException("Mã mức giá phải dương");
            }
            if (ngayToiThieu < 1 || (ngayToiDa != null && ngayToiDa < ngayToiThieu)) {
                throw new IllegalArgumentException("Khoảng ngày không hợp lệ");
            }
            Objects.requireNonNull(donGiaNgay, "Thiếu đơn giá ngày");
            if (donGiaNgay.signum() <= 0) {
                throw new IllegalArgumentException("Đơn giá ngày phải dương");
            }
        }

        public long getMaMucGia() {
            return maMucGia;
        }

        public int getNgayToiThieu() {
            return ngayToiThieu;
        }

        public Integer getNgayToiDa() {
            return ngayToiDa;
        }

        public BigDecimal getDonGiaNgay() {
            return donGiaNgay;
        }

        public int ngayTu() {
            return ngayToiThieu;
        }

        public Integer ngayDen() {
            return ngayToiDa;
        }

        public boolean apDungCho(int soNgay) {
            return apDung(soNgay);
        }

        public boolean apDung(int soNgay) {
            return soNgay >= ngayToiThieu && (ngayToiDa == null || soNgay <= ngayToiDa);
        }
    }

    private final long maBieuGia;
    private final Xe xe;
    private final LocalDateTime hieuLucTu;
    private final LocalDateTime hieuLucDen;
    private final List<MucGia> cacMucGia = new ArrayList<>();
    private TrangThaiBieuGia trangThai = TrangThaiBieuGia.DANG_SOAN;
    private final BigDecimal gioiHanUuDai;
    private final BigDecimal tyLeGiamTraSom;
    private final BigDecimal phuThuTaiXe;

    public BieuGia(long maBieuGia, Xe xe, LocalDateTime hieuLucTu, LocalDateTime hieuLucDen) {
        this(
                maBieuGia,
                xe,
                hieuLucTu,
                hieuLucDen,
                new BigDecimal("99"),
                BigDecimal.ZERO,
                new BigDecimal("20"));
    }

    public BieuGia(
            long maBieuGia,
            Xe xe,
            LocalDateTime hieuLucTu,
            LocalDateTime hieuLucDen,
            BigDecimal gioiHanUuDai,
            BigDecimal tyLeGiamTraSom,
            BigDecimal phuThuTaiXe) {
        this.gioiHanUuDai =
                vn.nhom.thuexe.service.KiemTra.phanTram(gioiHanUuDai, "Giới hạn ưu đãi");
        if (gioiHanUuDai.compareTo(BigDecimal.valueOf(100)) >= 0) {
            throw new IllegalArgumentException("Giới hạn ưu đãi phải nhỏ hơn 100%");
        }
        this.tyLeGiamTraSom =
                vn.nhom.thuexe.service.KiemTra.phanTram(tyLeGiamTraSom, "Tỷ lệ giảm trả sớm");
        this.phuThuTaiXe = vn.nhom.thuexe.service.KiemTra.phanTram(phuThuTaiXe, "Phụ thu tài xế");
        if (phuThuTaiXe.compareTo(BigDecimal.valueOf(20)) != 0) {
            throw new IllegalArgumentException("Phụ thu có tài xế cố định 20%");
        }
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

    public long getMaBieuGia() {
        return maBieuGia;
    }

    public Xe getXe() {
        return xe;
    }

    public LocalDateTime getHieuLucTu() {
        return hieuLucTu;
    }

    public LocalDateTime getHieuLucDen() {
        return hieuLucDen;
    }

    public List<MucGia> getCacMucGia() {
        return List.copyOf(cacMucGia);
    }

    public TrangThaiBieuGia getTrangThai() {
        return trangThai;
    }

    public BigDecimal getGioiHanUuDai() {
        return gioiHanUuDai;
    }

    public BigDecimal getTyLeGiamTraSom() {
        return tyLeGiamTraSom;
    }

    public BigDecimal getPhuThuTaiXe() {
        return phuThuTaiXe;
    }

    public boolean coHieuLucTai(LocalDateTime thoiDiem) {
        Objects.requireNonNull(thoiDiem, "Thiếu thời điểm kiểm tra");
        return trangThai == TrangThaiBieuGia.DA_CONG_BO
                && !thoiDiem.isBefore(hieuLucTu)
                && (hieuLucDen == null || thoiDiem.isBefore(hieuLucDen));
    }

    public MucGia timMucGia(int soNgay, LocalDateTime thoiDiemGuiYeuCau) {
        if (soNgay < 1) {
            throw new IllegalArgumentException("Số ngày tính tiền phải từ 1 trở lên");
        }
        if (!coHieuLucTai(thoiDiemGuiYeuCau)) {
            throw new IllegalStateException("Biểu giá chưa công bố hoặc ngoài thời gian hiệu lực");
        }
        return cacMucGia.stream()
                .filter(m -> m.apDungCho(soNgay))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy mức giá phù hợp"));
    }

    public void congBo() {
        if (trangThai != TrangThaiBieuGia.DANG_SOAN) {
            throw new IllegalStateException("Biểu giá đã công bố");
        }
        var cacMuc =
                cacMucGia.stream()
                        .sorted(Comparator.comparingInt(MucGia::getNgayToiThieu))
                        .toList();
        if (cacMuc.isEmpty()
                || cacMuc.getFirst().getNgayToiThieu() != 1
                || cacMuc.getLast().getNgayToiDa() != null) {
            throw new IllegalStateException("Mức giá phải bao phủ từ 1 ngày đến không giới hạn");
        }
        for (int i = 1; i < cacMuc.size(); i++) {
            MucGia truoc = cacMuc.get(i - 1);
            MucGia sau = cacMuc.get(i);
            if (truoc.getNgayToiDa() == null
                    || (long) truoc.getNgayToiDa() + 1 != sau.getNgayToiThieu()) {
                throw new IllegalStateException("Các mức giá phải liên tiếp");
            }
            BigDecimal tienTruoc =
                    truoc.getDonGiaNgay().multiply(BigDecimal.valueOf(truoc.getNgayToiDa()));
            BigDecimal tienSau =
                    sau.getDonGiaNgay().multiply(BigDecimal.valueOf(sau.getNgayToiThieu()));
            if (sau.getDonGiaNgay().compareTo(truoc.getDonGiaNgay()) > 0
                    || tienSau.compareTo(tienTruoc) < 0) {
                throw new IllegalStateException(
                        "Đơn giá không được tăng và tổng tiền không được giảm qua mốc");
            }
        }
        BigDecimal giaGoc = cacMuc.getFirst().donGiaNgay();
        BigDecimal toiThieu = giaGoc.multiply(BigDecimal.valueOf(100).subtract(gioiHanUuDai));
        for (var muc : cacMuc) {
            vn.nhom.thuexe.service.KiemTra.tien(muc.donGiaNgay(), "Đơn giá ngày");
            if (muc.donGiaNgay().multiply(BigDecimal.valueOf(100)).compareTo(toiThieu) < 0) {
                throw new IllegalStateException("Mức giá vượt giới hạn ưu đãi dài ngày");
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
            boolean chongKhoang =
                    (mucCu.getNgayToiDa() == null
                                    || mucGia.getNgayToiThieu() <= mucCu.getNgayToiDa())
                            && (mucGia.getNgayToiDa() == null
                                    || mucCu.getNgayToiThieu() <= mucGia.getNgayToiDa());
            if (chongKhoang) {
                throw new IllegalArgumentException("Các mức giá bị chồng khoảng ngày");
            }
        }
        cacMucGia.add(mucGia);
    }
}
