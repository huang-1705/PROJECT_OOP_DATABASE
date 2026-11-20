package vn.nhom.thuexe.model;

import vn.nhom.thuexe.service.KiemTra;

import java.time.LocalDate;

public record TaiXe(
        long ma,
        String hoTen,
        LocalDate ngaySinh,
        String dienThoai,
        String email,
        String diaChi,
        LocalDate ngayVaoLam,
        TrangThai trangThai,
        String soGiayPhep,
        String hangGiayPhep,
        LocalDate hanGiayPhep,
        Integer namKinhNghiem,
        byte[] phienBan) {
    public enum TrangThai {
        DANG_LAM,
        NGHI_VIEC
    }

    public TaiXe {
        hoTen = KiemTra.chuoi(hoTen, "Họ tên", 100);
        dienThoai = KiemTra.chuoi(dienThoai, "Điện thoại", 20);
        email = KiemTra.email(email);
        diaChi = KiemTra.tuyChon(diaChi, "Địa chỉ", 255);
        KiemTra.ngaySinh(ngaySinh);
        java.util.Objects.requireNonNull(ngayVaoLam, "Thiếu ngày vào làm");
        java.util.Objects.requireNonNull(trangThai, "Thiếu trạng thái tài xế");
        soGiayPhep = KiemTra.chuoi(soGiayPhep, "Số giấy phép", 30);
        hangGiayPhep =
                KiemTra.chuoi(hangGiayPhep, "Hạng giấy phép", 20)
                        .toUpperCase(java.util.Locale.ROOT);
        java.util.Objects.requireNonNull(hanGiayPhep, "Thiếu hạn giấy phép");
        if (namKinhNghiem != null && namKinhNghiem < 0) {
            throw new IllegalArgumentException("Kinh nghiệm không được âm");
        }
        phienBan = phienBan == null ? null : phienBan.clone();
    }

    @Override
    public byte[] phienBan() {
        return phienBan == null ? null : phienBan.clone();
    }

    public boolean conHieuLuc(LocalDate ngay) {
        return trangThai == TrangThai.DANG_LAM && !hanGiayPhep.isBefore(ngay);
    }

    @Override
    public String toString() {
        return ma + " - " + hoTen + " (" + hangGiayPhep + ")";
    }
}
