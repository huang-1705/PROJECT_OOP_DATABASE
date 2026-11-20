package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class HopDong {
    private final long maHopDong;
    private final long maKhachHang;
    private final LocalDateTime batDau, ketThuc, taoLuc;
    private final HinhThucThue hinhThuc;
    private final String diaDiemNhan, diaDiemTra;
    private final List<ChiTietHopDong> chiTiet;
    private final BigDecimal cocYeuCau, phiMuonMoiGio;
    private volatile TrangThaiHopDong trangThai = TrangThaiHopDong.CHO_DUYET;
    private volatile Long maNhanVienXacNhan;
    private volatile LocalDateTime xacNhanLuc;
    private volatile String lyDoTuChoi;
    private final String tenKhachKy;
    private final LocalDateTime kyLuc;

    public HopDong(
            long maHopDong,
            long maKhachHang,
            LocalDateTime batDau,
            LocalDateTime ketThuc,
            HinhThucThue hinhThuc,
            String diaDiemNhan,
            String diaDiemTra,
            List<ChiTietHopDong> chiTiet,
            BigDecimal cocYeuCau,
            BigDecimal phiMuonMoiGio,
            String tenKhachKy) {
        if (maHopDong <= 0 || maKhachHang <= 0) {
            throw new IllegalArgumentException("Mã hợp đồng/khách hàng không hợp lệ");
        }
        this.maHopDong = maHopDong;
        this.maKhachHang = maKhachHang;
        this.batDau = Objects.requireNonNull(batDau);
        this.ketThuc = Objects.requireNonNull(ketThuc);
        if (!ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời điểm trả phải sau thời điểm nhận");
        }
        this.hinhThuc = Objects.requireNonNull(hinhThuc);
        this.diaDiemNhan = required(diaDiemNhan);
        this.diaDiemTra = required(diaDiemTra);
        this.chiTiet = List.copyOf(chiTiet);
        if (this.chiTiet.isEmpty()) {
            throw new IllegalArgumentException("Hợp đồng phải có ít nhất một xe");
        }
        if (this.chiTiet.stream().map(ChiTietHopDong::maXe).distinct().count()
                != this.chiTiet.size()) {
            throw new IllegalArgumentException("Không được chọn trùng xe");
        }
        this.cocYeuCau = nonNegative(cocYeuCau, "Cọc");
        this.phiMuonMoiGio = nonNegative(phiMuonMoiGio, "Phí muộn");
        this.tenKhachKy = required(tenKhachKy);
        this.kyLuc = thoiGianNghiepVu();
        taoLuc = kyLuc;
    }

    private static LocalDateTime thoiGianNghiepVu() {
        return LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    private static String required(String s) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException("Thông tin không được trống");
        }
        return s.trim();
    }

    private static BigDecimal nonNegative(BigDecimal n, String label) {
        if (n == null || n.signum() < 0) {
            throw new IllegalArgumentException(label + " không được âm");
        }
        return n;
    }

    public synchronized void xacNhan(long maNhanVien) {
        if (trangThai != TrangThaiHopDong.CHO_DUYET) {
            throw new IllegalStateException("Chỉ xác nhận hợp đồng đang chờ duyệt");
        }
        if (maNhanVien <= 0) {
            throw new IllegalArgumentException("Mã nhân viên không hợp lệ");
        }
        trangThai = TrangThaiHopDong.DA_XAC_NHAN;
        maNhanVienXacNhan = maNhanVien;
        xacNhanLuc = thoiGianNghiepVu();
    }

    public synchronized void tuChoi(String lyDo) {
        if (trangThai != TrangThaiHopDong.CHO_DUYET) {
            throw new IllegalStateException("Hợp đồng không ở trạng thái chờ duyệt");
        }
        if (lyDo == null || lyDo.isBlank()) {
            throw new IllegalArgumentException("Cần ghi lý do từ chối");
        }
        lyDoTuChoi = lyDo.trim();
        trangThai = TrangThaiHopDong.TU_CHOI;
    }

    public long getMaHopDong() {
        return maHopDong;
    }

    public long getMaKhachHang() {
        return maKhachHang;
    }

    public LocalDateTime getBatDau() {
        return batDau;
    }

    public LocalDateTime getKetThuc() {
        return ketThuc;
    }

    public LocalDateTime getTaoLuc() {
        return taoLuc;
    }

    public HinhThucThue getHinhThuc() {
        return hinhThuc;
    }

    public String getDiaDiemNhan() {
        return diaDiemNhan;
    }

    public String getDiaDiemTra() {
        return diaDiemTra;
    }

    public List<ChiTietHopDong> getChiTiet() {
        return chiTiet;
    }

    public BigDecimal getCocYeuCau() {
        return cocYeuCau;
    }

    public BigDecimal getPhiMuonMoiGio() {
        return phiMuonMoiGio;
    }

    public TrangThaiHopDong getTrangThai() {
        return trangThai;
    }

    public Long getMaNhanVienXacNhan() {
        return maNhanVienXacNhan;
    }

    public LocalDateTime getXacNhanLuc() {
        return xacNhanLuc;
    }

    public String getLyDoTuChoi() {
        return lyDoTuChoi;
    }

    public String getTenKhachKy() {
        return tenKhachKy;
    }

    public LocalDateTime getKyLuc() {
        return kyLuc;
    }

    public BigDecimal getTongTienKeHoach() {
        return chiTiet.stream()
                .map(ChiTietHopDong::tongTienKeHoach)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
