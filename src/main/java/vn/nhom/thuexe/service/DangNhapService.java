package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.KhachHang;
import vn.nhom.thuexe.repository.*;

import java.sql.*;
import java.util.*;

public final class DangNhapService {
    private static final String SQL =
            """
            SELECT a.AccountID,a.CustomerID,a.EmployeeID,a.PasswordHash,a.AccountStatus,
              COALESCE(k.FullName,e.FullName) FullName,k.CustomerStatus,e.EmployeeStatus
            FROM dbo.ACCOUNT a LEFT JOIN dbo.CUSTOMER k ON a.CustomerID=k.CustomerID
            LEFT JOIN dbo.EMPLOYEE e ON a.EmployeeID=e.EmployeeID
            """;
    private static final String GIA_BAM = MatKhau.bam("NoAccountDummyValue".toCharArray());

    private record TaiKhoan(
            long id,
            Long khach,
            Long nhanVien,
            String hash,
            String status,
            String ten,
            String khachStatus,
            String nvStatus) {
        boolean hoatDong() {
            return status.equals("HOAT_DONG")
                    && (khach != null
                            ? "HOAT_DONG".equals(khachStatus)
                            : "DANG_LAM".equals(nvStatus));
        }
    }

    private static TaiKhoan map(ResultSet r) throws SQLException {
        return new TaiKhoan(
                r.getLong(1),
                r.getObject(2, Long.class),
                r.getObject(3, Long.class),
                r.getString(4),
                r.getString(5),
                r.getString(6),
                r.getString(7),
                r.getString(8));
    }

    public PhienDangNhap dangNhap(String username, char[] password) {
        try {
            String ten = tenDangNhap(username);
            return doc(
                    c -> {
                        var rows =
                                danhSach(c, SQL + " WHERE a.Username=?", DangNhapService::map, ten);
                        TaiKhoan a = rows.isEmpty() ? null : rows.getFirst();
                        boolean dung = MatKhau.dung(password, a == null ? GIA_BAM : a.hash());
                        if (!dung || a == null || !a.hoatDong()) {
                            throw new SecurityException(
                                    "Sai tài khoản/mật khẩu hoặc hồ sơ đã bị khóa.");
                        }
                        return new PhienDangNhap(
                                a.id(),
                                a.khach() != null ? a.khach() : a.nhanVien(),
                                a.khach() != null
                                        ? PhienDangNhap.VaiTro.KHACH_HANG
                                        : PhienDangNhap.VaiTro.NHAN_VIEN,
                                a.ten());
                    });
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    public long dangKy(String username, char[] password, KhachHang khach) {
        String ten, hash;
        try {
            ten = tenDangNhap(username);
            hash = MatKhau.bam(password);
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
        if (khach.ma() != 0 || khach.trangThai() != KhachHang.TrangThai.HOAT_DONG) {
            throw new IllegalArgumentException("Đăng ký chỉ tạo hồ sơ khách hàng mới hoạt động");
        }
        return ghi(
                c -> {
                    long id = new HoSoRepository().themKhach(c, khach);
                    sua(
                            c,
                            "INSERT dbo.ACCOUNT(Username,PasswordHash,CustomerID) VALUES(?,?,?)",
                            ten,
                            hash,
                            id);
                    return id;
                });
    }

    public static String tenDangNhap(String value) {
        String s = KiemTra.chuoi(value, "Tên đăng nhập", 50).toLowerCase(Locale.ROOT);
        if (!s.matches("[a-z0-9_.-]{3,50}")) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập cần 3–50 ký tự a-z, 0-9, dấu chấm, gạch ngang hoặc gạch dưới");
        }
        return s;
    }

    public static void kiemTra(Connection c, PhienDangNhap p) throws SQLException {
        if (p == null || !p.hoatDong()) {
            throw new SecurityException("Vui lòng đăng nhập lại để tiếp tục.");
        }
        var rows = danhSach(c, SQL + " WHERE a.AccountID=?", DangNhapService::map, p.maTaiKhoan());
        if (rows.isEmpty() || !rows.getFirst().hoatDong()) {
            p.dangXuat();
            throw new SecurityException("Tài khoản hoặc hồ sơ không còn hoạt động.");
        }
        var a = rows.getFirst();
        if ((p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG
                        && !Objects.equals(a.khach(), p.maHoSo()))
                || (p.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN
                        && !Objects.equals(a.nhanVien(), p.maHoSo()))) {
            p.dangXuat();
            throw new SecurityException("Thông tin tài khoản đã thay đổi. Vui lòng đăng nhập lại.");
        }
    }

    public static void nhanVien(Connection c, PhienDangNhap p) throws SQLException {
        kiemTra(c, p);
        if (p.vaiTro() != PhienDangNhap.VaiTro.NHAN_VIEN) {
            throw new SecurityException("Chức năng chỉ dành cho nhân viên.");
        }
    }

    public static void chuHoSo(Connection c, PhienDangNhap p, long khach) throws SQLException {
        kiemTra(c, p);
        if (p.vaiTro() != PhienDangNhap.VaiTro.NHAN_VIEN && p.maHoSo() != khach) {
            throw new SecurityException(
                    "Chỉ có thể xem hoặc chỉnh sửa hồ sơ thuộc tài khoản đang đăng nhập.");
        }
    }
}
