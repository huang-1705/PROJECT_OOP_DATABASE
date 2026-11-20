package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

public final class OTo extends Xe {
    private final int soCho;

    public OTo(
            long maXe,
            String bienSo,
            String hang,
            String dongXe,
            int namSanXuat,
            String mauSac,
            LoaiNangLuong loaiNangLuong,
            TrangThaiXe trangThai,
            int soCho) {
        super(maXe, bienSo, hang, dongXe, namSanXuat, mauSac, loaiNangLuong, trangThai);
        if (soCho <= 0) {
            throw new IllegalArgumentException("Số chỗ phải dương");
        }
        this.soCho = soCho;
    }

    public int getSoCho() {
        return soCho;
    }

    @Override
    public String toString() {
        return "Ô tô: " + super.toString() + ", số chỗ=" + soCho;
    }
}
