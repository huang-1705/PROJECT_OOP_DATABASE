package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record KetQuaQuyetToan(
        DonThue don,
        LocalDateTime chotLuc,
        List<Dong> cacXe,
        List<BienBanGiaoNhan> bienBan,
        List<PhuPhi> phuPhi,
        List<ThanhToan> giaoDich) {
    public record Dong(
            long maChiTiet,
            String bienSo,
            String trangThai,
            int ngayChuaDung,
            BigDecimal tienKeHoach,
            BigDecimal giamChuyen,
            BigDecimal giamTraSom,
            BigDecimal phuPhi,
            LocalDateTime chuyenTuLai) {
        public BigDecimal phaiTra() {
            return tienKeHoach.subtract(giamChuyen).subtract(giamTraSom).add(phuPhi);
        }
    }

    public KetQuaQuyetToan {
        cacXe = List.copyOf(cacXe);
        bienBan = List.copyOf(bienBan);
        phuPhi = List.copyOf(phuPhi);
        giaoDich = List.copyOf(giaoDich);
    }

    public BigDecimal phaiTra() {
        return cacXe.stream().map(Dong::phaiTra).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal thucThuRong() {
        return giaoDich.stream()
                .map(t -> t.chieu().equals("THU") ? t.soTien() : t.soTien().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal conPhaiThu() {
        return phaiTra().subtract(thucThuRong());
    }

    public BigDecimal cocConThieu() {
        return don.cocCanDu()
                .subtract(thucThuRong())
                .max(BigDecimal.ZERO)
                .min(conPhaiThu().max(BigDecimal.ZERO));
    }

    public boolean duXeDeChot() {
        return !cacXe.isEmpty()
                && cacXe.stream()
                        .allMatch(
                                d ->
                                        d.trangThai().equals("DA_TRA")
                                                || d.trangThai().equals("HUY_CHUA_GIAO"));
    }
}
