package vn.nhom.thuexe.service;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.KhoHopDongTrongBoNho;
import vn.nhom.thuexe.repository.KhoXeTrongBoNho;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/** Xử lý giỏ thuê nhiều xe, báo giá snapshot và gửi/xác nhận hợp đồng. */
public class DichVuHopDong {
    private final KhoHopDongTrongBoNho kho;
    private final KhoXeTrongBoNho khoXe;
    private final DichVuLichThue dichVuLich;

    public DichVuHopDong(KhoHopDongTrongBoNho kho, KhoXeTrongBoNho khoXe) {
        this.kho = Objects.requireNonNull(kho);
        this.khoXe = Objects.requireNonNull(khoXe);
        this.dichVuLich = new DichVuLichThue(kho, khoXe);
    }

    public HopDong guiYeuCau(
            long maKhachHang,
            List<Long> maXeChon,
            LocalDateTime batDau,
            LocalDateTime ketThuc,
            HinhThucThue hinhThuc,
            String diaDiemNhan,
            String diaDiemTra,
            BigDecimal donGiaTaiXeGio,
            int gioTaiXeDuKien,
            BigDecimal cocYeuCau,
            BigDecimal phiMuonMoiGio,
            String tenKhachKy) {
        Objects.requireNonNull(maXeChon);
        Objects.requireNonNull(batDau);
        Objects.requireNonNull(ketThuc);
        Objects.requireNonNull(hinhThuc, "Thiếu hình thức thuê");
        if (!ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời điểm trả phải sau thời điểm nhận");
        }
        if (maXeChon.isEmpty()) {
            throw new IllegalArgumentException("Chọn ít nhất một xe");
        }
        if (maXeChon.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Mã xe không được để trống");
        }
        if (maXeChon.stream().distinct().count() != maXeChon.size()) {
            throw new IllegalArgumentException("Giỏ không được có xe trùng");
        }

        synchronized (kho) {
            synchronized (khoXe) {
                List<XeChoThue> xeChon =
                        maXeChon.stream()
                                .map(
                                        id ->
                                                khoXe.tim(id)
                                                        .orElseThrow(
                                                                () ->
                                                                        new NoSuchElementException(
                                                                                "Không tìm thấy xe "
                                                                                        + id)))
                                .toList();
                List<KetQuaKiemTraLich> khongDat =
                        maXeChon.stream()
                                .map(id -> dichVuLich.kiemTra(id, batDau, ketThuc))
                                .filter(kq -> !kq.khaDung())
                                .toList();
                if (!khongDat.isEmpty()) {
                    throw loiKiemTraLich(khongDat);
                }

                List<ChiTietHopDong> details =
                        xeChon.stream()
                                .map(
                                        x ->
                                                ChiTietHopDong.tao(
                                                        x,
                                                        batDau,
                                                        ketThuc,
                                                        hinhThuc == HinhThucThue.CO_TAI_XE,
                                                        hinhThuc == HinhThucThue.CO_TAI_XE
                                                                ? gioTaiXeDuKien
                                                                : 0,
                                                        donGiaTaiXeGio))
                                .toList();
                HopDong hopDong =
                        new HopDong(
                                kho.capMaHopDong(),
                                maKhachHang,
                                batDau,
                                ketThuc,
                                hinhThuc,
                                diaDiemNhan,
                                diaDiemTra,
                                details,
                                cocYeuCau,
                                phiMuonMoiGio,
                                tenKhachKy);
                kho.them(hopDong);
                return hopDong;
            }
        }
    }

    /** Kiểm tra lại mọi xe và xác nhận toàn bộ hợp đồng dưới một khóa chung. */
    public void xacNhan(long maHopDong, long maNhanVien) {
        synchronized (kho) {
            synchronized (khoXe) {
                HopDong hopDong = lay(maHopDong);
                if (hopDong.getTrangThai() != TrangThaiHopDong.CHO_DUYET) {
                    throw new IllegalStateException("Chỉ xác nhận hợp đồng đang chờ duyệt");
                }
                List<KetQuaKiemTraLich> khongDat =
                        hopDong.getChiTiet().stream()
                                .map(
                                        ct ->
                                                dichVuLich.kiemTra(
                                                        ct.maXe(),
                                                        hopDong.getBatDau(),
                                                        hopDong.getKetThuc(),
                                                        maHopDong))
                                .filter(kq -> !kq.khaDung())
                                .toList();
                if (!khongDat.isEmpty()) {
                    throw loiKiemTraLich(khongDat);
                }
                hopDong.xacNhan(maNhanVien);
            }
        }
    }

    public void tuChoi(long maHopDong, String lyDo) {
        lay(maHopDong).tuChoi(lyDo);
    }

    public KetQuaKiemTraLich kiemTraLich(long maXe, LocalDateTime batDau, LocalDateTime ketThuc) {
        return dichVuLich.kiemTra(maXe, batDau, ketThuc);
    }

    /** Trả danh sách xe đang sẵn sàng và trống trong khoảng đã chọn để giao diện lọc lại. */
    public List<XeChoThue> xeKhaDung(LocalDateTime batDau, LocalDateTime ketThuc) {
        return khoXe.tatCa().stream()
                .filter(x -> dichVuLich.kiemTra(x.maXe(), batDau, ketThuc).khaDung())
                .toList();
    }

    public Optional<HopDong> tim(long maHopDong) {
        return kho.tim(maHopDong);
    }

    public List<HopDong> tatCa() {
        return kho.tatCa();
    }

    private HopDong lay(long id) {
        return kho.tim(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hợp đồng " + id));
    }

    private IllegalStateException loiKiemTraLich(List<KetQuaKiemTraLich> ketQua) {
        String chiTiet =
                ketQua.stream()
                        .map(
                                kq ->
                                        "xe "
                                                + kq.maXe()
                                                + ": "
                                                + kq.thongBao()
                                                + (kq.hopDongBiTrung().isEmpty()
                                                        ? ""
                                                        : " (trùng hợp đồng "
                                                                + kq.hopDongBiTrung()
                                                                + ")"))
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("");
        return new IllegalStateException("Không thể gửi/xác nhận hợp đồng: " + chiTiet);
    }
}
