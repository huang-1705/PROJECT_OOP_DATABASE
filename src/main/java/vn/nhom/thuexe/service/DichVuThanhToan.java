package vn.nhom.thuexe.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.KhoHopDongTrongBoNho;

/** Ghi nhận tiền nhân viên đã thu/hoàn; không gọi cổng thanh toán. */
public class DichVuThanhToan {
    private final KhoHopDongTrongBoNho kho;
    private final AtomicLong sequence = new AtomicLong(5000);
    private final Set<String> operationKeys = new HashSet<>();
    private final Set<String> xeDaXuLy = new HashSet<>();
    public DichVuThanhToan(KhoHopDongTrongBoNho kho) { this.kho = Objects.requireNonNull(kho); }

    public synchronized GiaoDichThanhToan thu(long maHopDong, long maNhanVien, BigDecimal soTien,
            MucDichGiaoDich mucDich, PhuongThucThanhToan phuongThuc, BigDecimal tienKhachDua, String operationKey) {
        HopDong h = lay(maHopDong);
        if (h.getTrangThai() != TrangThaiHopDong.DA_XAC_NHAN && h.getTrangThai() != TrangThaiHopDong.DANG_THUE
                && h.getTrangThai() != TrangThaiHopDong.DA_TRA_XE)
            throw new IllegalStateException("Chỉ thu tiền cho hợp đồng đã xác nhận");
        if (mucDich == MucDichGiaoDich.HOAN_DU) throw new IllegalArgumentException("HOAN_DU phải là giao dịch hoàn");
        BigDecimal cash = phuongThuc == PhuongThucThanhToan.TIEN_MAT ? Objects.requireNonNull(tienKhachDua) : null;
        BigDecimal change = cash == null ? null : cash.subtract(soTien);
        return add(h, new GiaoDichThanhToan(sequence.incrementAndGet(), LoaiGiaoDich.THU, mucDich,
                soTien, phuongThuc, cash, change, maNhanVien, LocalDateTime.now(), operationKey));
    }

    public synchronized GiaoDichThanhToan hoan(long maHopDong, long maNhanVien, BigDecimal soTien,
            PhuongThucThanhToan phuongThuc, String operationKey) {
        HopDong h = lay(maHopDong);
        if (mucConPhaiHoan(h).signum() <= 0) throw new IllegalStateException("Hợp đồng không có số dư cần hoàn");
        if (soTien.compareTo(mucConPhaiHoan(h)) > 0) throw new IllegalArgumentException("Không được hoàn vượt số dư thực thu");
        if (h.getTrangThai() != TrangThaiHopDong.DA_HUY && !tatCaXeDaXuLy(h))
            throw new IllegalStateException("Chưa được hoàn cọc cuối khi còn xe chưa xử lý");
        return add(h, new GiaoDichThanhToan(sequence.incrementAndGet(), LoaiGiaoDich.HOAN, MucDichGiaoDich.HOAN_DU,
                soTien, phuongThuc, null, null, maNhanVien, LocalDateTime.now(), operationKey));
    }

    /** Ghi nhận hoàn tất xử lý từng xe trước khi hoàn cọc cuối. */
    public synchronized void danhDauXeDaXuLy(long maHopDong, long maXe) {
        HopDong h = lay(maHopDong);
        if (h.getChiTiet().stream().noneMatch(c -> c.maXe() == maXe)) throw new IllegalArgumentException("Xe không thuộc hợp đồng");
        xeDaXuLy.add(key(maHopDong, maXe));
        if (tatCaXeDaXuLy(h) && h.getTrangThai() == TrangThaiHopDong.DANG_THUE) {
            // Cho phép lưu trạng thái trả xe bằng một nghiệp vụ riêng khi dự án bổ sung giao nhận.
        }
    }

    public synchronized BigDecimal tongDaThu(long maHopDong) {
        return lay(maHopDong).getGiaoDich().stream().filter(g -> g.loai() == LoaiGiaoDich.THU)
                .map(GiaoDichThanhToan::soTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public synchronized BigDecimal tongDaHoan(long maHopDong) {
        return lay(maHopDong).getGiaoDich().stream().filter(g -> g.loai() == LoaiGiaoDich.HOAN)
                .map(GiaoDichThanhToan::soTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public synchronized BigDecimal conPhaiThu(long maHopDong) {
        HopDong h = lay(maHopDong);
        return h.getTongTienKeHoach().subtract(tongDaThu(maHopDong)).add(tongDaHoan(maHopDong));
    }
    public synchronized BigDecimal mucConPhaiHoan(long maHopDong) { return tongDaThu(maHopDong).subtract(tongDaHoan(maHopDong)); }
    public synchronized BigDecimal mucConPhaiHoan(HopDong h) { return tongDaThu(h.getMaHopDong()).subtract(tongDaHoan(h.getMaHopDong())); }

    private GiaoDichThanhToan add(HopDong h, GiaoDichThanhToan gd) {
        if (gd.operationKey() != null && !gd.operationKey().isBlank() && !operationKeys.add(gd.operationKey()))
            throw new IllegalArgumentException("OperationKey đã được sử dụng");
        h.themGiaoDich(gd);
        return gd;
    }
    private boolean tatCaXeDaXuLy(HopDong h) { return h.getChiTiet().stream().allMatch(c -> xeDaXuLy.contains(key(h.getMaHopDong(), c.maXe()))); }
    private String key(long hopDong, long xe) { return hopDong + ":" + xe; }
    private HopDong lay(long id) { return kho.tim(id).orElseThrow(() -> new NoSuchElementException("Không tìm thấy hợp đồng " + id)); }
}
