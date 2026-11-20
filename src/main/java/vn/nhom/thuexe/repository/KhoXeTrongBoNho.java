package vn.nhom.thuexe.repository;

import vn.nhom.thuexe.model.XeChoThue;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

import java.util.*;

/** Danh mục xe tạm trong RAM; trạng thái được đọc lại lúc xác nhận hợp đồng. */
public class KhoXeTrongBoNho {
    private final Map<Long, XeChoThue> xe = new LinkedHashMap<>();

    public synchronized void them(XeChoThue xeChoThue) {
        Objects.requireNonNull(xeChoThue);
        if (xe.putIfAbsent(xeChoThue.maXe(), xeChoThue) != null) {
            throw new IllegalArgumentException("Mã xe đã tồn tại: " + xeChoThue.maXe());
        }
    }

    public synchronized Optional<XeChoThue> tim(long maXe) {
        return Optional.ofNullable(xe.get(maXe));
    }

    public synchronized void capNhatTrangThai(long maXe, TrangThaiXe trangThai) {
        XeChoThue hienTai =
                tim(maXe)
                        .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe " + maXe));
        xe.put(
                maXe,
                new XeChoThue(
                        hienTai.maXe(),
                        hienTai.tenXe(),
                        trangThai,
                        hienTai.maBieuGia(),
                        hienTai.mucGia(),
                        hienTai.tyLeGiamTraSom()));
    }

    public synchronized List<XeChoThue> tatCa() {
        return List.copyOf(xe.values());
    }
}
