package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.repository.*;

import java.util.*;

public final class HoSoService {
    private final HoSoRepository kho = new HoSoRepository();

    public List<KhachHang> khachHang(PhienDangNhap p) {
        return doc(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    return kho.khachHang(c);
                });
    }

    public KhachHang khachHang(PhienDangNhap p, long id) {
        return doc(
                c -> {
                    DangNhapService.chuHoSo(c, p, id);
                    return kho.khachHang(c, id);
                });
    }

    public long luuKhach(PhienDangNhap p, KhachHang k) {
        return ghi(
                c -> {
                    if (k.ma() == 0) {
                        DangNhapService.nhanVien(c, p);
                        return kho.themKhach(c, k);
                    }
                    DangNhapService.chuHoSo(c, p, k.ma());
                    var cu = kho.khachHang(c, k.ma());
                    if (p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG
                            && k.trangThai() != cu.trangThai()) {
                        throw new SecurityException("Khách không được tự sửa trạng thái hồ sơ.");
                    }
                    kho.suaKhach(c, k);
                    return k.ma();
                });
    }

    public List<TaiXe> taiXe(PhienDangNhap p) {
        return doc(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    return kho.taiXe(c);
                });
    }

    public long luuTaiXe(PhienDangNhap p, TaiXe t) {
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    if (t.ma() != 0) {
                        boolean coLich =
                                !danhSach(
                                                c,
                                                """
SELECT d.DetailID FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON d.BookingID=b.BookingID
WHERE d.DriverID=? AND d.DetailStatus<>'HUY_CHUA_GIAO' AND d.SelfDriveStartedAt IS NULL
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE')
  AND (b.PlannedEnd>SYSDATETIME() OR d.DetailStatus='DANG_THUE')
""",
                                                r -> r.getLong(1),
                                                t.ma())
                                        .isEmpty();
                        if (coLich) {
                            throw new IllegalStateException(
                                    "Tài xế đang có lịch đã xác nhận. Xử lý phân công trước khi sửa"
                                            + " hồ sơ.");
                        }
                    }
                    return kho.luuTaiXe(c, t);
                });
    }
}
