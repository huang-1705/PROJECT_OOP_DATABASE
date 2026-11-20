package vn.nhom.thuexe.service;

import java.time.Duration;
import java.time.LocalDateTime;

public final class ThoiGianThue {
    private ThoiGianThue() {}

    public static int soNgayTinhTien(LocalDateTime batDau, LocalDateTime ketThuc) {
        if (batDau == null || ketThuc == null || !ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời gian thuê không hợp lệ");
        }
        Duration duration = Duration.between(batDau, ketThuc);
        long seconds = duration.getSeconds();
        long days = seconds / 86400;
        if (seconds % 86400 != 0 || duration.getNano() > 0) {
            days++;
        }
        return Math.toIntExact(Math.max(1, days));
    }
}
