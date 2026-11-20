package vn.nhom.thuexe.model;

import vn.nhom.thuexe.model.enums.TrangThaiXe;

import java.util.List;

/** Kết quả kiểm tra tình trạng hiện tại và lịch đặt của một xe. */
public record KetQuaKiemTraLich(
        long maXe,
        TrangThaiXe trangThaiXe,
        boolean khaDung,
        List<Long> hopDongBiTrung,
        String thongBao) {
    public KetQuaKiemTraLich {
        hopDongBiTrung = List.copyOf(hopDongBiTrung);
    }
}
