package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import vn.nhom.thuexe.model.DonThue;
import vn.nhom.thuexe.service.TinhTienThue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class TinhTienThueTest {
    private final LocalDateTime start = LocalDateTime.of(2026, 1, 1, 9, 0);

    private DonThue.ChiTiet xe(int days, boolean driver, int refund, String state) {
        var amount = BigDecimal.valueOf(800000L * days);
        return new DonThue.ChiTiet(
                1,
                1,
                "TEST",
                "Xe thử",
                days,
                BigDecimal.valueOf(800000),
                amount,
                BigDecimal.valueOf(driver ? 20 : 0),
                driver ? amount.multiply(new BigDecimal("0.2")) : BigDecimal.ZERO,
                BigDecimal.valueOf(refund),
                BigDecimal.valueOf(50000),
                driver ? 1L : null,
                state);
    }

    @Test
    void traSomGiamCaTienXeVaPhuThuKhongTuTaoHoanTien() {
        var r =
                TinhTienThue.tinh(
                        xe(3, true, 80, "DA_TRA"),
                        start,
                        start.plusHours(72),
                        start.plusHours(30),
                        null,
                        BigDecimal.ZERO);
        assertEquals(1, r.ngayChuaDung());
        assertEquals(0, r.giamTraSom().compareTo(BigDecimal.valueOf(768000)));
        assertEquals(0, r.phaiTra().compareTo(BigDecimal.valueOf(2112000)));
    }

    @Test
    void chuyenRoiTraSomKhongGiamTrungPhuThuTaiXe() {
        var r =
                TinhTienThue.tinh(
                        xe(4, true, 80, "DA_TRA"),
                        start,
                        start.plusDays(4),
                        start.plusDays(3),
                        start.plusDays(2),
                        BigDecimal.ZERO);
        assertEquals(0, r.giamChuyen().compareTo(BigDecimal.valueOf(320000)));
        assertEquals(0, r.giamTraSom().compareTo(BigDecimal.valueOf(640000)));
        assertEquals(0, r.phaiTra().compareTo(BigDecimal.valueOf(2880000)));
    }

    @Test
    void gioLeKhongGiamVaVanTinhToiThieuMotNgay() {
        var d = xe(2, false, 80, "DA_TRA");
        assertEquals(
                0,
                TinhTienThue.tinh(
                                d,
                                start,
                                start.plusHours(25),
                                start.plusHours(2),
                                null,
                                BigDecimal.ZERO)
                        .ngayChuaDung());
        assertEquals(
                1,
                TinhTienThue.tinh(d, start, start.plusHours(48), start, null, BigDecimal.ZERO)
                        .ngayChuaDung());
    }

    @Test
    void muonLamTronLenCaPhanGiayKhongCongNgay() {
        assertEquals(0, TinhTienThue.gioMuon(start, start));
        assertEquals(1, TinhTienThue.gioMuon(start.plusNanos(1), start));
        assertEquals(1, TinhTienThue.gioMuon(start.plusHours(1), start));
        assertEquals(2, TinhTienThue.gioMuon(start.plusHours(1).plusNanos(1), start));
        assertEquals(
                0,
                TinhTienThue.phiMuon(start.plusHours(25), start, BigDecimal.valueOf(50000))
                        .compareTo(BigDecimal.valueOf(1250000)));
    }

    @Test
    void khongGiamTraSomVanGiamChuyenVaKhongGiamPhuPhi() {
        var r =
                TinhTienThue.tinh(
                        xe(4, true, 0, "DA_TRA"),
                        start,
                        start.plusDays(4),
                        start.plusDays(3),
                        start.plusDays(2),
                        BigDecimal.valueOf(100000));
        assertEquals(0, r.giamTraSom().signum());
        assertEquals(0, r.phaiTra().compareTo(BigDecimal.valueOf(3620000)));
    }

    @Test
    void huyTruocGiaoKhongTinhTienVaKhongApGiamTraSom() {
        var r =
                TinhTienThue.tinh(
                        xe(3, true, 80, "HUY_CHUA_GIAO"),
                        start,
                        start.plusDays(3),
                        null,
                        null,
                        BigDecimal.ZERO);
        assertEquals(0, r.phaiTra().signum());
        assertEquals(0, r.ngayChuaDung());
    }

    @Test
    void giam100PhanTramVanGiuMotNgayVaDungBien24Gio() {
        var xe = xe(3, true, 100, "DA_TRA");
        var ngayDau = TinhTienThue.tinh(xe, start, start.plusDays(3), start, null, BigDecimal.ZERO);
        assertEquals(2, ngayDau.ngayChuaDung());
        assertEquals(0, ngayDau.phaiTra().compareTo(BigDecimal.valueOf(960000)));
        var dungMoc =
                TinhTienThue.tinh(
                        xe, start, start.plusDays(3), start.plusDays(2), null, BigDecimal.ZERO);
        assertEquals(1, dungMoc.ngayChuaDung());
        var quaMoc =
                TinhTienThue.tinh(
                        xe,
                        start,
                        start.plusDays(3),
                        start.plusDays(2).plusNanos(1),
                        null,
                        BigDecimal.ZERO);
        assertEquals(0, quaMoc.ngayChuaDung());
        assertEquals(0, quaMoc.phaiTra().compareTo(BigDecimal.valueOf(2880000)));
    }
}
