package vn.nhom.thuexe.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Thông tin xe và biểu giá giả lập để chạy nghiệp vụ không cần database. */
public record XeChoThue(long maXe, String tenXe, List<MucGia> mucGia) {
    public XeChoThue {
        if (maXe <= 0) throw new IllegalArgumentException("Mã xe phải dương");
        tenXe = Objects.requireNonNull(tenXe).trim();
        if (tenXe.isEmpty()) throw new IllegalArgumentException("Tên xe không được trống");
        mucGia = List.copyOf(mucGia);
        if (mucGia.isEmpty()) throw new IllegalArgumentException("Xe phải có biểu giá");
        int expected = 1;
        for (int i = 0; i < mucGia.size(); i++) {
            MucGia tier = mucGia.get(i);
            if (tier.gioTu() != expected) throw new IllegalArgumentException("Biểu giá bị hở hoặc chồng mức giờ");
            if (i < mucGia.size() - 1 && tier.gioDen() == null) throw new IllegalArgumentException("Chỉ mức cuối được không giới hạn giờ");
            expected = tier.gioDen() == null ? -1 : tier.gioDen() + 1;
        }
        if (mucGia.get(mucGia.size() - 1).gioDen() != null) throw new IllegalArgumentException("Mức cuối phải không giới hạn trên");
        BigDecimal previousMaxTotal = BigDecimal.ZERO;
        for (MucGia tier : mucGia) {
            if (tier.gioTu() > 1 && tier.donGiaGio().multiply(BigDecimal.valueOf(tier.gioTu())).compareTo(previousMaxTotal) < 0)
                throw new IllegalArgumentException("Tổng tiền không được giảm khi tăng số giờ");
            if (tier.gioDen() == null) previousMaxTotal = BigDecimal.ZERO;
            else previousMaxTotal = tier.donGiaGio().multiply(BigDecimal.valueOf(tier.gioDen()));
        }
    }
    public MucGia mucGiaCho(int gio) { return mucGia.stream().filter(m -> m.apDung(gio)).findFirst().orElseThrow(); }
}
