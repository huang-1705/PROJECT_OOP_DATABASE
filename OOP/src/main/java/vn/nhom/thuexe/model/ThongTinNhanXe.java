package vn.nhom.thuexe.model;

import vn.nhom.thuexe.service.KiemTra;

import java.util.Objects;

public record ThongTinNhanXe(
        CachNhan cachNhan,
        Long maCuaHang,
        String diaChi,
        String nguoiNhan,
        String dienThoai,
        String ghiChu) {
    public enum CachNhan {
        CUA_HANG,
        GIAO_TAN_NOI
    }

    public ThongTinNhanXe {
        Objects.requireNonNull(cachNhan, "Chọn cách nhận xe");
        nguoiNhan = KiemTra.chuoi(nguoiNhan, "Người nhận xe", 100);
        dienThoai =
                KiemTra.chuoi(dienThoai, "Điện thoại người nhận", 20).replaceAll("[\\s.()-]", "");
        ghiChu = KiemTra.tuyChon(ghiChu, "Chỉ dẫn giao xe", 500);
        if (cachNhan == CachNhan.CUA_HANG) {
            if (maCuaHang == null || maCuaHang <= 0) {
                throw new IllegalArgumentException("Chọn cửa hàng nhận xe");
            }
            diaChi = KiemTra.tuyChon(diaChi, "Địa chỉ cửa hàng", 500);
        } else {
            if (maCuaHang != null) {
                throw new IllegalArgumentException("Giao tận nơi không dùng mã địa điểm cửa hàng");
            }
            diaChi = KiemTra.chuoi(diaChi, "Địa chỉ giao xe", 500);
        }
    }
}
