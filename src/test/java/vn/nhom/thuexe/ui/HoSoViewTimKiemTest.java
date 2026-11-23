
package vn.nhom.thuexe.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HoSoViewTimKiemTest {

    @Test
    void timKiemKhongDauTiengViet() {
        assertEquals("nguyen van an",
                HoSoView.chuanHoaTimKiem("Nguyễn Văn An"));

        assertEquals("dang minh huy",
                HoSoView.chuanHoaTimKiem("Đặng Minh Huy"));

        assertEquals("tran quoc bao",
                HoSoView.chuanHoaTimKiem("TRẦN QUỐC BẢO"));
    }

    @Test
    void timKiemKhongPhanBietChuHoa() {
        String ten = HoSoView.chuanHoaTimKiem("Nguyễn Văn An");
        String tuKhoa = HoSoView.chuanHoaTimKiem("NGUYEN");

        assertTrue(ten.contains(tuKhoa));
    }

    @Test
    void vanTimDuocBangSoDienThoaiVaGiayPhep() {
        assertTrue(HoSoView.chuanHoaTimKiem("0901234567")
                .contains("090123"));

        assertTrue(HoSoView.chuanHoaTimKiem("GPLX123456")
                .contains("gplx123"));
    }

    @Test
    void tuKhoaKhongTonTai() {
        String ten = HoSoView.chuanHoaTimKiem("Đặng Minh Huy");

        assertFalse(ten.contains(
                HoSoView.chuanHoaTimKiem("khongco")));
    }
}
