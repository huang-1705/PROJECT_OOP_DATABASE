package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

public final class XeMay extends Xe {
    private final String kieuXeMay;
    private final Double dungTichXiLanh;

    public XeMay(
            long maXe,
            String bienSo,
            String hang,
            String dongXe,
            int namSanXuat,
            String mauSac,
            LoaiNangLuong loaiNangLuong,
            TrangThaiXe trangThai,
            String kieuXeMay,
            Double dungTichXiLanh) {
        super(maXe, bienSo, hang, dongXe, namSanXuat, mauSac, loaiNangLuong, trangThai);
        this.kieuXeMay = kiemTraChuoi(kieuXeMay, "Kiểu xe máy");
        kiemTraSoDuong(dungTichXiLanh, "Dung tích xi-lanh");
        if (loaiNangLuong == LoaiNangLuong.DIEN && dungTichXiLanh != null) {
            throw new IllegalArgumentException("Xe máy điện không có dung tích xi-lanh");
        }
        this.dungTichXiLanh = dungTichXiLanh;
    }

    public String getKieuXeMay() {
        return kieuXeMay;
    }

    public Double getDungTichXiLanh() {
        return dungTichXiLanh;
    }

    @Override
    public String toString() {
        return "Xe máy: "
                + super.toString()
                + ", kiểu="
                + kieuXeMay
                + ", dung tích xi-lanh (cc)="
                + dungTichXiLanh;
    }
}
