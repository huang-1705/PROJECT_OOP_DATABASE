package vn.nhom.thuexe.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.KhoHopDongTrongBoNho;

/** Xử lý giỏ thuê nhiều xe, báo giá snapshot và gửi/xác nhận hợp đồng. */
public class DichVuHopDong {
    private final KhoHopDongTrongBoNho kho;
    private final AtomicLong sequence = new AtomicLong(1000);
    public DichVuHopDong(KhoHopDongTrongBoNho kho) { this.kho = Objects.requireNonNull(kho); }

    public HopDong guiYeuCau(long maKhachHang, List<XeChoThue> xeChon, LocalDateTime batDau,
            LocalDateTime ketThuc, HinhThucThue hinhThuc, String diaDiemNhan, String diaDiemTra,
            BigDecimal donGiaTaiXeGio, BigDecimal cocYeuCau, BigDecimal phiMuonMoiGio) {
        Objects.requireNonNull(xeChon); Objects.requireNonNull(batDau); Objects.requireNonNull(ketThuc);
        if (xeChon.isEmpty()) throw new IllegalArgumentException("Chọn ít nhất một xe");
        if (xeChon.stream().map(XeChoThue::maXe).distinct().count() != xeChon.size()) throw new IllegalArgumentException("Giỏ không được có xe trùng");
        List<ChiTietHopDong> details = xeChon.stream().map(x -> ChiTietHopDong.tao(x, batDau, ketThuc,
                hinhThuc == HinhThucThue.CO_TAI_XE, donGiaTaiXeGio)).toList();
        HopDong hopDong = new HopDong(sequence.incrementAndGet(), maKhachHang, batDau, ketThuc, hinhThuc,
                diaDiemNhan, diaDiemTra, details, cocYeuCau, phiMuonMoiGio);
        kho.them(hopDong);
        return hopDong;
    }

    public void xacNhan(long maHopDong, long maNhanVien) { lay(maHopDong).xacNhan(maNhanVien); }
    public void tuChoi(long maHopDong) { lay(maHopDong).tuChoi(); }
    public Optional<HopDong> tim(long maHopDong) { return kho.tim(maHopDong); }
    public List<HopDong> tatCa() { return kho.tatCa(); }
    private HopDong lay(long id) { return kho.tim(id).orElseThrow(() -> new NoSuchElementException("Không tìm thấy hợp đồng " + id)); }
}
