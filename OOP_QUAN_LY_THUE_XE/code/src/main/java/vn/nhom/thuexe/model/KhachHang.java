package vn.nhom.thuexe.model;

import vn.nhom.thuexe.service.KiemTra;

import java.time.LocalDate;

public record KhachHang(
        long ma,
        String hoTen,
        LocalDate ngaySinh,
        String dienThoai,
        String email,
        String diaChi,
        String cccd,
        TrangThai trangThai,
        byte[] phienBan) {
    public enum TrangThai {
        HOAT_DONG,
        NGUNG_SU_DUNG
    }

    public KhachHang {
        hoTen = KiemTra.chuoi(hoTen, "Họ tên", 100);
        dienThoai = KiemTra.chuoi(dienThoai, "Điện thoại", 20);
        email = KiemTra.email(email);
        diaChi = KiemTra.tuyChon(diaChi, "Địa chỉ", 255);
        cccd = KiemTra.tuyChon(cccd, "CCCD", 20);
        KiemTra.ngaySinh(ngaySinh);
        if (cccd != null && !cccd.matches("[0-9]{9}|[0-9]{12}")) {
            throw new IllegalArgumentException("CCCD cần 9 hoặc 12 chữ số");
        }
        java.util.Objects.requireNonNull(trangThai, "Thiếu trạng thái khách");
        phienBan = phienBan == null ? null : phienBan.clone();
    }

    @Override
    public byte[] phienBan() {
        return phienBan == null ? null : phienBan.clone();
    }

    @Override
    public String toString() {
        return ma + " - " + hoTen + " - " + dienThoai;
    }
}
