package vn.nhom.thuexe.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class KiemTra {
    private KiemTra() {}

    public static String chuoi(String s, String ten, int max) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(ten + " không được trống");
        }
        s = s.strip();
        if (s.length() > max) {
            throw new IllegalArgumentException(ten + " tối đa " + max + " ký tự");
        }
        return s;
    }

    public static String tuyChon(String s, String ten, int max) {
        return s == null || s.isBlank() ? null : chuoi(s, ten, max);
    }

    public static String email(String s) {
        s = tuyChon(s, "Email", 254);
        if (s != null && !s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        return s;
    }

    public static void ngaySinh(LocalDate d) {
        if (d != null && (d.isBefore(LocalDate.of(1900, 1, 1)) || d.isAfter(LocalDate.now()))) {
            throw new IllegalArgumentException("Ngày sinh không hợp lệ");
        }
    }

    public static BigDecimal tien(BigDecimal n, String ten) {
        if (n == null || n.signum() < 0 || n.scale() > 2 || n.precision() - n.scale() > 16) {
            throw new IllegalArgumentException(ten + " phải không âm, tối đa 16 chữ số và 2 số lẻ");
        }
        return n;
    }

    public static BigDecimal phanTram(BigDecimal n, String ten) {
        tien(n, ten);
        if (n.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException(ten + " phải từ 0 đến 100");
        }
        return n;
    }
}
