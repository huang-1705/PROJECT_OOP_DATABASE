
package vn.nhom.thuexe.ui;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CanhBaoGiayPhepTest {

    private final LocalDate ngay = LocalDate.of(2026, 11, 23);

    @Test
    void giayPhepDaHetHan() {
        String kq = HoSoView.canhBaoGiayPhep(
                ngay.minusDays(1), ngay);
        assertTrue(kq.contains("ĐÃ HẾT HẠN"));
    }

    @Test
    void giayPhepHetHanHomNay() {
        String kq = HoSoView.canhBaoGiayPhep(ngay, ngay);
        assertTrue(kq.contains("SẮP HẾT HẠN"));
    }

    @Test
    void giayPhepConMotNgay() {
        String kq = HoSoView.canhBaoGiayPhep(
                ngay.plusDays(1), ngay);
        assertTrue(kq.contains("SẮP HẾT HẠN"));
    }

    @Test
    void giayPhepConDungBaMuoiNgay() {
        String kq = HoSoView.canhBaoGiayPhep(
                ngay.plusDays(30), ngay);
        assertTrue(kq.contains("SẮP HẾT HẠN"));
    }

    @Test
    void giayPhepConTrenBaMuoiNgay() {
        String kq = HoSoView.canhBaoGiayPhep(
                ngay.plusDays(31), ngay);
        assertEquals("", kq);
    }
}
