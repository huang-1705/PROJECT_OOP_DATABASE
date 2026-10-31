package vn.nhom.thuexe.model;

import java.util.Objects;
import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

// Lớp cha chứa thông tin chung của ô tô và xe máy.
public abstract class Xe {
    private final long maXe;
    private final String bienSo;
    private final String hang;
    private final String dongXe;
    private final int namSanXuat;
    private final String mauSac;
    private final LoaiNangLuong loaiNangLuong;
    private TrangThaiXe trangThai;
    private Double congSuatDongCo; // kW; null nếu chưa biết hoặc không áp dụng
    private Double dungLuongPin;  // kWh
    private Double quangDuongDuKien; // km

    protected Xe(long maXe, String bienSo, String hang, String dongXe,
            int namSanXuat, String mauSac, LoaiNangLuong loaiNangLuong, TrangThaiXe trangThai) {
        if (maXe <= 0) {
            throw new IllegalArgumentException("Mã xe phải dương");
        }
        if (namSanXuat < 1900 || namSanXuat > java.time.Year.now().getValue() + 1) {
            throw new IllegalArgumentException("Năm sản xuất không hợp lệ");
        }
        this.maXe = maXe;
        this.bienSo = kiemTraChuoi(bienSo, "Biển số");
        this.hang = kiemTraChuoi(hang, "Hãng");
        this.dongXe = kiemTraChuoi(dongXe, "Dòng xe");
        this.namSanXuat = namSanXuat;
        this.mauSac = kiemTraChuoi(mauSac, "Màu sắc");
        this.loaiNangLuong = Objects.requireNonNull(loaiNangLuong, "Thiếu loại năng lượng");
        setTrangThai(trangThai);
    }

    protected static String kiemTraChuoi(String giaTri, String tenThuocTinh) {
        if (giaTri == null || giaTri.isBlank()) {
            throw new IllegalArgumentException(tenThuocTinh + " không được trống");
        }
        return giaTri.trim();
    }

    protected static void kiemTraSoDuong(Double giaTri, String tenThuocTinh) {
        if (giaTri != null && (!Double.isFinite(giaTri) || giaTri <= 0)) {
            throw new IllegalArgumentException(tenThuocTinh + " phải dương nếu được cung cấp");
        }
    }

    public long getMaXe() { return maXe; }
    public String getBienSo() { return bienSo; }
    public String getHang() { return hang; }
    public String getDongXe() { return dongXe; }
    public int getNamSanXuat() { return namSanXuat; }
    public String getMauSac() { return mauSac; }
    public LoaiNangLuong getLoaiNangLuong() { return loaiNangLuong; }
    public TrangThaiXe getTrangThai() { return trangThai; }
    public Double getCongSuatDongCo() { return congSuatDongCo; }
    public Double getDungLuongPin() { return dungLuongPin; }
    public Double getQuangDuongDuKien() { return quangDuongDuKien; }

    public void setTrangThai(TrangThaiXe trangThai) {
        this.trangThai = Objects.requireNonNull(trangThai, "Thiếu trạng thái xe");
    }

    public void setThongSoDien(Double congSuat, Double dungLuong, Double quangDuong) {
        if (loaiNangLuong != LoaiNangLuong.DIEN) {
            throw new IllegalArgumentException("Thông số điện chỉ áp dụng cho xe điện");
        }
        kiemTraSoDuong(congSuat, "Công suất");
        kiemTraSoDuong(dungLuong, "Dung lượng pin");
        kiemTraSoDuong(quangDuong, "Quãng đường");
        this.congSuatDongCo = congSuat;
        this.dungLuongPin = dungLuong;
        this.quangDuongDuKien = quangDuong;
    }

    @Override
    public String toString() {
        return "Mã xe=" + maXe + ", biển số=" + bienSo + ", hãng=" + hang
                + ", dòng=" + dongXe + ", năm=" + namSanXuat + ", màu=" + mauSac
                + ", năng lượng=" + loaiNangLuong + ", trạng thái=" + trangThai;
    }
}
