package vn.nhom.thuexe.service;

import vn.nhom.thuexe.model.HopDong;
import vn.nhom.thuexe.model.KetQuaKiemTraLich;
import vn.nhom.thuexe.model.XeChoThue;
import vn.nhom.thuexe.model.enums.TrangThaiHopDong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;
import vn.nhom.thuexe.repository.KhoHopDongTrongBoNho;
import vn.nhom.thuexe.repository.KhoXeTrongBoNho;

import java.time.LocalDateTime;
import java.util.*;

/** Kiểm tra xe sẵn sàng và khoảng thời gian đã được hợp đồng khác giữ. */
public class DichVuLichThue {
    private final KhoHopDongTrongBoNho khoHopDong;
    private final KhoXeTrongBoNho khoXe;

    public DichVuLichThue(KhoHopDongTrongBoNho khoHopDong, KhoXeTrongBoNho khoXe) {
        this.khoHopDong = Objects.requireNonNull(khoHopDong);
        this.khoXe = Objects.requireNonNull(khoXe);
    }

    public KetQuaKiemTraLich kiemTra(long maXe, LocalDateTime batDau, LocalDateTime ketThuc) {
        return kiemTra(maXe, batDau, ketThuc, null);
    }

    KetQuaKiemTraLich kiemTra(
            long maXe, LocalDateTime batDau, LocalDateTime ketThuc, Long boQuaHopDong) {
        if (batDau == null || ketThuc == null || !ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời gian thuê không hợp lệ");
        }
        XeChoThue xe =
                khoXe.tim(maXe)
                        .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe " + maXe));
        if (xe.trangThai() != TrangThaiXe.SAN_SANG) {
            return new KetQuaKiemTraLich(
                    maXe, xe.trangThai(), false, List.of(), "Xe hiện không ở trạng thái sẵn sàng");
        }

        List<Long> xungDot =
                khoHopDong.tatCa().stream()
                        .filter(h -> !Objects.equals(h.getMaHopDong(), boQuaHopDong))
                        .filter(h -> dangGiuLich(h.getTrangThai()))
                        .filter(h -> h.getChiTiet().stream().anyMatch(ct -> ct.maXe() == maXe))
                        .filter(h -> trungKhoang(batDau, ketThuc, h.getBatDau(), h.getKetThuc()))
                        .map(HopDong::getMaHopDong)
                        .toList();
        if (!xungDot.isEmpty()) {
            return new KetQuaKiemTraLich(
                    maXe,
                    xe.trangThai(),
                    false,
                    xungDot,
                    "Xe đã có lịch trong khoảng thời gian này");
        }
        return new KetQuaKiemTraLich(
                maXe, xe.trangThai(), true, List.of(), "Xe sẵn sàng và không trùng lịch");
    }

    static boolean dangGiuLich(TrangThaiHopDong trangThai) {
        return trangThai == TrangThaiHopDong.DA_XAC_NHAN
                || trangThai == TrangThaiHopDong.DANG_THUE
                || trangThai == TrangThaiHopDong.DA_TRA_XE
                || trangThai == TrangThaiHopDong.HOAN_TAT;
    }

    static boolean trungKhoang(
            LocalDateTime batDauMoi,
            LocalDateTime ketThucMoi,
            LocalDateTime batDauCu,
            LocalDateTime ketThucCu) {
        return batDauMoi.isBefore(ketThucCu) && ketThucMoi.isAfter(batDauCu);
    }
}
