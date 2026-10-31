package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

public final class OTo extends Xe {
    private final int soCho;
    private final Double sucChuaHanhLy; // lít; null nếu chưa biết

    public OTo(long maXe, String bienSo, String hang, String dongXe,
            int namSanXuat, String mauSac, LoaiNangLuong loaiNangLuong,
            TrangThaiXe trangThai, int soCho, Double sucChuaHanhLy) {
        super(maXe, bienSo, hang, dongXe, namSanXuat, mauSac, loaiNangLuong, trangThai);
        if (soCho <= 0) {
            throw new IllegalArgumentException("Số chỗ phải dương");
        }
        if (sucChuaHanhLy != null && (!Double.isFinite(sucChuaHanhLy) || sucChuaHanhLy < 0)) {
            throw new IllegalArgumentException("Sức chứa hành lý không được âm");
        }
        this.soCho = soCho;
        this.sucChuaHanhLy = sucChuaHanhLy;
    }

    public int getSoCho() { return soCho; }
    public Double getSucChuaHanhLy() { return sucChuaHanhLy; }

    @Override
    public String toString() {
        return "Ô tô: " + super.toString() + ", số chỗ=" + soCho
                + ", sức chứa hành lý (lít)=" + sucChuaHanhLy;
    }
}
