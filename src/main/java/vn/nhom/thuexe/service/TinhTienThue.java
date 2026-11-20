package vn.nhom.thuexe.service;

import vn.nhom.thuexe.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public final class TinhTienThue {
    private TinhTienThue() {}

    public static long gioMuon(LocalDateTime tra, LocalDateTime henTra) {
        if (!tra.isAfter(henTra)) {
            return 0;
        }
        var d = Duration.between(henTra, tra);
        return d.toSeconds() / 3600 + (d.toSeconds() % 3600 != 0 || d.getNano() != 0 ? 1 : 0);
    }

    public static BigDecimal phiMuon(LocalDateTime tra, LocalDateTime henTra, BigDecimal donGia) {
        return KiemTra.tien(donGia.multiply(BigDecimal.valueOf(gioMuon(tra, henTra))), "Phí muộn");
    }

    public static KetQuaQuyetToan.Dong tinh(
            DonThue.ChiTiet xe,
            LocalDateTime batDau,
            LocalDateTime ketThuc,
            LocalDateTime tra,
            LocalDateTime chuyen,
            BigDecimal phuPhi) {
        if (xe.trangThai().equals("HUY_CHUA_GIAO")) {
            return new KetQuaQuyetToan.Dong(
                    xe.ma(),
                    xe.bienSo(),
                    xe.trangThai(),
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null);
        }
        int unused =
                tra == null
                        ? 0
                        : (int)
                                Math.min(
                                        xe.soNgay() - 1L,
                                        ngayConLai(tra.isBefore(batDau) ? batDau : tra, ketThuc));
        int modeDays =
                chuyen == null ? 0 : (int) Math.min(xe.soNgay(), ngayConLai(chuyen, ketThuc));
        var driverPerDay = xe.donGia().multiply(xe.tyLeTaiXe()).movePointLeft(2);
        var modeReduction =
                driverPerDay
                        .multiply(BigDecimal.valueOf(modeDays))
                        .setScale(0, RoundingMode.HALF_UP);
        var earlyReduction =
                xe.donGia()
                        .multiply(BigDecimal.valueOf(unused))
                        .add(
                                driverPerDay.multiply(
                                        BigDecimal.valueOf(Math.max(0, unused - modeDays))))
                        .multiply(xe.tyLeTraSom())
                        .movePointLeft(2)
                        .setScale(0, RoundingMode.HALF_UP);
        if (modeReduction.add(earlyReduction).compareTo(xe.tong()) > 0) {
            throw new IllegalStateException("Khoản giảm vượt tiền thuê đã chốt");
        }
        return new KetQuaQuyetToan.Dong(
                xe.ma(),
                xe.bienSo(),
                xe.trangThai(),
                unused,
                xe.tong(),
                modeReduction,
                earlyReduction,
                phuPhi,
                chuyen);
    }

    private static long ngayConLai(LocalDateTime tu, LocalDateTime den) {
        return tu.isBefore(den) ? Duration.between(tu, den).toSeconds() / 86400 : 0;
    }
}
