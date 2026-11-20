package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.TrangThaiXe;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Snapshot xe và mức giá mẫu trong RAM, chờ tích hợp repository của danh mục xe. */
public record XeChoThue(
        long maXe,
        String tenXe,
        TrangThaiXe trangThai,
        long maBieuGia,
        List<BaoGia.MucGiaNgay> mucGia,
        BigDecimal tyLeGiamTraSom) {
    public XeChoThue {
        if (maXe <= 0 || maBieuGia <= 0) {
            throw new IllegalArgumentException("Mã xe/biểu giá phải dương");
        }
        tenXe = Objects.requireNonNull(tenXe).trim();
        if (tenXe.isEmpty()) {
            throw new IllegalArgumentException("Tên xe không được trống");
        }
        Objects.requireNonNull(trangThai, "Thiếu trạng thái xe");
        mucGia = List.copyOf(mucGia);
        Objects.requireNonNull(tyLeGiamTraSom, "Thiếu tỷ lệ giảm trả sớm");
        if (tyLeGiamTraSom.signum() < 0 || tyLeGiamTraSom.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Tỷ lệ giảm trả sớm phải từ 0 đến 100");
        }
        if (mucGia.isEmpty()
                || mucGia.getFirst().ngayToiThieu() != 1
                || mucGia.getLast().ngayToiDa() != null) {
            throw new IllegalArgumentException("Biểu giá phải bao phủ từ 1 ngày trở lên");
        }
        BigDecimal giaTruoc = null, tongTruoc = null;
        for (int i = 0; i < mucGia.size(); i++) {
            BaoGia.MucGiaNgay tier = mucGia.get(i);
            if (i > 0) {
                BaoGia.MucGiaNgay previous = mucGia.get(i - 1);
                if (previous.ngayToiDa() == null
                        || (long) previous.ngayToiDa() + 1 != tier.ngayToiThieu()) {
                    throw new IllegalArgumentException("Biểu giá bị hở hoặc chồng mức ngày");
                }
                if (tier.donGiaNgay().compareTo(giaTruoc) > 0
                        || tier.donGiaNgay()
                                        .multiply(BigDecimal.valueOf(tier.ngayToiThieu()))
                                        .compareTo(tongTruoc)
                                < 0) {
                    throw new IllegalArgumentException("Biểu giá giảm tổng tiền qua mốc");
                }
            }
            giaTruoc = tier.donGiaNgay();
            if (tier.ngayToiDa() != null) {
                tongTruoc = tier.donGiaNgay().multiply(BigDecimal.valueOf(tier.ngayToiDa()));
            }
        }
    }

    public BaoGia.MucGiaNgay mucGiaCho(int soNgay) {
        return mucGia.stream()
                .filter(m -> m.apDung(soNgay))
                .findFirst()
                .orElseThrow(
                        () ->
                                new IllegalStateException(
                                        "Không tìm thấy mức giá cho " + soNgay + " ngày"));
    }
}
