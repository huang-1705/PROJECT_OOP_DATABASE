package vn.nhom.thuexe.model;

public record PhienBanXe(Xe xe, byte[] phienBan) {
    public PhienBanXe {
        phienBan = phienBan.clone();
    }

    @Override
    public byte[] phienBan() {
        return phienBan.clone();
    }

    @Override
    public String toString() {
        return xe.getBienSo() + " - " + xe.getHang() + " " + xe.getDongXe();
    }
}
