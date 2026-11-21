package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DonThue(
        long ma,
        long maKhach,
        String tenKhach,
        LocalDateTime batDau,
        LocalDateTime ketThuc,
        String hinhThuc,
        String trangThai,
        BigDecimal coc,
        String noiNhan,
        ThongTinNhanXe nhanXe,
        LocalDateTime xacNhanDiaChi,
        LocalDateTime lapDieuKhoan,
        LocalDateTime dongYDieuKhoan,
        String phuongThucCoc,
        String ghiChu,
        String lyDo,
        byte[] phienBan,
        List<ChiTiet> chiTiet) {
    public record ChiTiet(
            long ma,
            long maXe,
            String bienSo,
            String tenXe,
            int soNgay,
            BigDecimal donGia,
            BigDecimal tienXe,
            BigDecimal tyLeTaiXe,
            BigDecimal tienTaiXe,
            BigDecimal tyLeTraSom,
            BigDecimal phiMuon,
            Long maTaiXe,
            String trangThai) {
        public BigDecimal tong() {
            return tienXe.add(tienTaiXe);
        }
    }

    public DonThue {
        phienBan = phienBan.clone();
        chiTiet = List.copyOf(chiTiet);
    }

    @Override
    public byte[] phienBan() {
        return phienBan.clone();
    }

    public BigDecimal tong() {
        return chiTiet.stream()
                .filter(d -> !d.trangThai().equals("HUY_CHUA_GIAO"))
                .map(ChiTiet::tong)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal cocCanDu() {
        return coc.min(tong());
    }

    @Override
    public String toString() {
        return "#" + ma + " · " + tenKhach + " · " + trangThai + " · " + batDau;
    }
}
