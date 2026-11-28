
package vn.nhom.thuexe.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhienDangNhapBaoMatTest {

    private PhienDangNhap taoPhienKhach() {
        return new PhienDangNhap(
                101,
                201,
                PhienDangNhap.VaiTro.KHACH_HANG,
                "Khach Kiem Thu"
        );
    }

    @Test
    void phienMoiCoThongTinDung() {
        var phien = taoPhienKhach();

        assertTrue(phien.hoatDong());
        assertEquals(101, phien.maTaiKhoan());
        assertEquals(201, phien.maHoSo());
        assertEquals(
                PhienDangNhap.VaiTro.KHACH_HANG,
                phien.vaiTro()
        );
    }

    @Test
    void dangXuatPhaiVoHieuHoaPhien() {
        var phien = taoPhienKhach();

        phien.dangXuat();

        assertFalse(phien.hoatDong());
    }

    @Test
    void phienDaDangXuatKhongDuocXemHoSo() {
        var phien = taoPhienKhach();

        phien.dangXuat();

        assertThrows(
                SecurityException.class,
                () -> DangNhapService.chuHoSo(
                        null, phien, phien.maHoSo()
                )
        );
    }

    @Test
    void phienNhanVienDaDangXuatKhongDuocSuDungQuyen() {
        var phien = new PhienDangNhap(
                102,
                202,
                PhienDangNhap.VaiTro.NHAN_VIEN,
                "Nhan Vien Test"
        );

        phien.dangXuat();

        assertThrows(
                SecurityException.class,
                () -> DangNhapService.nhanVien(null, phien)
        );
    }

    @Test
    void khongCoPhienDangNhapPhaiBiTuChoi() {
        assertThrows(
                SecurityException.class,
                () -> DangNhapService.kiemTra(null, null)
        );
    }
}
