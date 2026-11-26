package vn.nhom.thuexe.service;

public final class PhienDangNhap {
    public enum VaiTro {
        KHACH_HANG,
        NHAN_VIEN
    }

    private final long maTaiKhoan, maHoSo;
    private final VaiTro vaiTro;
    private final String hoTen;
    private volatile boolean hoatDong = true;

    PhienDangNhap(long account, long owner, VaiTro role, String name) {
        maTaiKhoan = account;
        maHoSo = owner;
        vaiTro = role;
        hoTen = name;
    }

    public long maTaiKhoan() {
        return maTaiKhoan;
    }

    public long maHoSo() {
        return maHoSo;
    }

    public VaiTro vaiTro() {
        return vaiTro;
    }

    public String hoTen() {
        return hoTen;
    }

    public boolean hoatDong() {
        return hoatDong;
    }

    public void dangXuat() {
        hoatDong = false;
    }
}
