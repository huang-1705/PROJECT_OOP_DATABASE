package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.service.*;

import java.math.BigDecimal;
import java.time.*;

class QuyTacTest {
    private BieuGia gia(int limit) {
        return new BieuGia(
                1,
                new OTo(
                        1,
                        "TEST",
                        "Toyota",
                        "Vios",
                        2022,
                        "Trắng",
                        LoaiNangLuong.XANG,
                        TrangThaiXe.SAN_SANG,
                        5),
                LocalDateTime.of(2026, 1, 1, 0, 0),
                null,
                BigDecimal.valueOf(limit),
                BigDecimal.valueOf(80),
                BigDecimal.valueOf(20));
    }

    @Test
    void lamTronNgayVaBien24Gio() {
        var t = LocalDateTime.of(2026, 1, 1, 9, 0);
        assertEquals(1, ThoiGianThue.soNgayTinhTien(t, t.plusHours(24)));
        assertEquals(2, ThoiGianThue.soNgayTinhTien(t, t.plusHours(24).plusNanos(1)));
        assertThrows(IllegalArgumentException.class, () -> ThoiGianThue.soNgayTinhTien(t, t));
    }

    @Test
    void mucGiaKhuyetChongVaTongTienGiamBiChan() {
        var b = gia(20);
        b.themMucGia(new BieuGia.MucGia(1, 1, 3, BigDecimal.valueOf(500000)));
        assertThrows(
                IllegalArgumentException.class,
                () -> b.themMucGia(new BieuGia.MucGia(2, 3, null, BigDecimal.valueOf(450000))));
        assertThrows(IllegalStateException.class, b::congBo);
        b.themMucGia(new BieuGia.MucGia(3, 4, null, BigDecimal.valueOf(450000)));
        b.congBo();
        assertEquals(2, b.getCacMucGia().size());
        assertThrows(IllegalStateException.class, () -> b.xoaMucGia(1));
        assertFalse(b.coHieuLucTai(LocalDateTime.of(2025, 12, 31, 23, 59)));
        assertTrue(b.coHieuLucTai(LocalDateTime.of(2026, 1, 1, 0, 0)));
    }

    @Test
    void khongVuotGioiHanUuDaiVaKhongGiamTongQuaMoc() {
        var b = gia(5);
        b.themMucGia(new BieuGia.MucGia(1, 1, 3, BigDecimal.valueOf(500000)));
        b.themMucGia(new BieuGia.MucGia(2, 4, null, BigDecimal.valueOf(450000)));
        assertThrows(IllegalStateException.class, b::congBo);
        var c = gia(90);
        c.themMucGia(new BieuGia.MucGia(1, 1, 3, BigDecimal.valueOf(500000)));
        c.themMucGia(new BieuGia.MucGia(2, 4, null, BigDecimal.valueOf(100000)));
        assertThrows(IllegalStateException.class, c::congBo);
    }

    @Test
    void xeDienKhongCoXiLanhVaHoSoKhongNhanNgaySinhTuongLai() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new XeMay(
                                1,
                                "EV",
                                "V",
                                "E",
                                2022,
                                "Đen",
                                LoaiNangLuong.DIEN,
                                TrangThaiXe.SAN_SANG,
                                "Tay ga",
                                100.0));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new KhachHang(
                                0,
                                "A",
                                LocalDate.now().plusDays(1),
                                "0900000000",
                                null,
                                null,
                                null,
                                KhachHang.TrangThai.HOAT_DONG,
                                null));
    }

    @Test
    void thongTinNhanXePhaiHopVoiCachNhan() {
        var d =
                new ThongTinNhanXe(
                        ThongTinNhanXe.CachNhan.GIAO_TAN_NOI,
                        null,
                        " 12 đường A ",
                        "Khách thử",
                        "0900000000",
                        null);
        assertEquals("12 đường A", d.diaChi());
        assertNull(d.maCuaHang());
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.GIAO_TAN_NOI,
                                null,
                                " ",
                                "Khách thử",
                                "0900000000",
                                null));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.GIAO_TAN_NOI,
                                1L,
                                "Địa chỉ A",
                                "Khách thử",
                                "0900000000",
                                null));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.CUA_HANG,
                                null,
                                null,
                                "Khách thử",
                                "0900000000",
                                null));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.GIAO_TAN_NOI,
                                null,
                                "Địa chỉ A",
                                "Khách thử",
                                " ",
                                null));
    }
    @Test
    void phuThuTaiXeCoDinh20PhanTram() {
        var g = gia(20);
        for (int percent : new int[] {0, 15, 21, 100}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new BieuGia(1, g.getXe(), g.getHieuLucTu(), null,
                            BigDecimal.valueOf(20), BigDecimal.valueOf(80),
                            BigDecimal.valueOf(percent)));
        }
        assertEquals(0, g.getPhuThuTaiXe().compareTo(new BigDecimal("20.00")));
    }

}
