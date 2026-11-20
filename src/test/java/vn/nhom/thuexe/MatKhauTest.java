package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import vn.nhom.thuexe.service.MatKhau;

class MatKhauTest {
    @Test
    void bamMatKhauCoSaltVaKhongChapNhanSai() {
        var a = MatKhau.bam("Mat-khau-thu-2026".toCharArray());
        var b = MatKhau.bam("Mat-khau-thu-2026".toCharArray());
        assertNotEquals(a, b);
        assertFalse(a.contains("Mat-khau-thu-2026"));
        assertTrue(MatKhau.dung("Mat-khau-thu-2026".toCharArray(), a));
        assertFalse(MatKhau.dung("sai".toCharArray(), a));
        assertFalse(MatKhau.dung("a".toCharArray(), "pbkdf2-sha256$600000$bad$bad"));
        assertThrows(IllegalArgumentException.class, () -> MatKhau.bam("short".toCharArray()));
    }
}
