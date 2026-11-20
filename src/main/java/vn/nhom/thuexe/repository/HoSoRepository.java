package vn.nhom.thuexe.repository;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;

import java.sql.*;
import java.util.*;

public final class HoSoRepository {
    public static KhachHang khach(ResultSet r) throws SQLException {
        return new KhachHang(
                r.getLong("CustomerID"),
                r.getString("FullName"),
                r.getObject("DateOfBirth", java.time.LocalDate.class),
                r.getString("Phone"),
                r.getString("Email"),
                r.getString("Address"),
                r.getString("CCCD"),
                KhachHang.TrangThai.valueOf(r.getString("CustomerStatus")),
                r.getBytes("Version"));
    }

    public static TaiXe taiXe(ResultSet r) throws SQLException {
        return new TaiXe(
                r.getLong("EmployeeID"),
                r.getString("FullName"),
                r.getObject("DateOfBirth", java.time.LocalDate.class),
                r.getString("Phone"),
                r.getString("Email"),
                r.getString("Address"),
                r.getObject("HireDate", java.time.LocalDate.class),
                TaiXe.TrangThai.valueOf(r.getString("EmployeeStatus")),
                r.getString("LicenseNumber"),
                r.getString("LicenseClass"),
                r.getObject("LicenseExpiryDate", java.time.LocalDate.class),
                r.getObject("ExperienceYears", Integer.class),
                r.getBytes("Version"));
    }

    public long themKhach(Connection c, KhachHang k) throws SQLException {
        return danhSach(
                        c,
                        """
INSERT dbo.CUSTOMER(FullName,DateOfBirth,Phone,Email,Address,CCCD,CustomerStatus)
OUTPUT INSERTED.CustomerID VALUES(?,?,?,?,?,?,?)
""",
                        r -> r.getLong(1),
                        k.hoTen(),
                        k.ngaySinh(),
                        k.dienThoai(),
                        k.email(),
                        k.diaChi(),
                        k.cccd(),
                        k.trangThai().name())
                .getFirst();
    }

    public void suaKhach(Connection c, KhachHang k) throws SQLException {
        dungMotDong(
                sua(
                        c,
                        """
UPDATE dbo.CUSTOMER SET FullName=?,DateOfBirth=?,Phone=?,Email=?,Address=?,CCCD=?,CustomerStatus=?
WHERE CustomerID=? AND Version=?
""",
                        k.hoTen(),
                        k.ngaySinh(),
                        k.dienThoai(),
                        k.email(),
                        k.diaChi(),
                        k.cccd(),
                        k.trangThai().name(),
                        k.ma(),
                        k.phienBan()));
    }

    public List<KhachHang> khachHang(Connection c) throws SQLException {
        return danhSach(c, "SELECT * FROM dbo.CUSTOMER ORDER BY CustomerID", HoSoRepository::khach);
    }

    public KhachHang khachHang(Connection c, long id) throws SQLException {
        return danhSach(
                        c,
                        "SELECT * FROM dbo.CUSTOMER WHERE CustomerID=?",
                        HoSoRepository::khach,
                        id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));
    }

    public List<TaiXe> taiXe(Connection c) throws SQLException {
        return danhSach(
                c,
                "SELECT e.*,d.LicenseNumber,d.LicenseClass,d.LicenseExpiryDate,d.ExperienceYears"
                    + " FROM dbo.EMPLOYEE e JOIN dbo.DRIVER d ON e.EmployeeID=d.EmployeeID ORDER BY"
                    + " e.EmployeeID",
                HoSoRepository::taiXe);
    }

    public long luuTaiXe(Connection c, TaiXe t) throws SQLException {
        long id = t.ma();
        if (id == 0) {
            id =
                    danhSach(
                                    c,
                                    """
INSERT dbo.EMPLOYEE(FullName,DateOfBirth,Phone,Email,Address,HireDate,EmployeeStatus)
OUTPUT INSERTED.EmployeeID VALUES(?,?,?,?,?,?,?)
""",
                                    r -> r.getLong(1),
                                    t.hoTen(),
                                    t.ngaySinh(),
                                    t.dienThoai(),
                                    t.email(),
                                    t.diaChi(),
                                    t.ngayVaoLam(),
                                    t.trangThai().name())
                            .getFirst();
            sua(
                    c,
                    "INSERT"
                        + " dbo.DRIVER(EmployeeID,LicenseNumber,LicenseClass,LicenseExpiryDate,ExperienceYears)"
                        + " VALUES(?,?,?,?,?)",
                    id,
                    t.soGiayPhep(),
                    t.hangGiayPhep(),
                    t.hanGiayPhep(),
                    t.namKinhNghiem());
        } else {
            dungMotDong(
                    sua(
                            c,
                            """
UPDATE dbo.EMPLOYEE SET FullName=?,DateOfBirth=?,Phone=?,Email=?,Address=?,HireDate=?,EmployeeStatus=?
WHERE EmployeeID=? AND Version=? AND EXISTS(SELECT 1 FROM dbo.DRIVER WHERE EmployeeID=?)
""",
                            t.hoTen(),
                            t.ngaySinh(),
                            t.dienThoai(),
                            t.email(),
                            t.diaChi(),
                            t.ngayVaoLam(),
                            t.trangThai().name(),
                            id,
                            t.phienBan(),
                            id));
            dungMotDong(
                    sua(
                            c,
                            "UPDATE dbo.DRIVER SET"
                                + " LicenseNumber=?,LicenseClass=?,LicenseExpiryDate=?,ExperienceYears=?"
                                + " WHERE EmployeeID=?",
                            t.soGiayPhep(),
                            t.hangGiayPhep(),
                            t.hanGiayPhep(),
                            t.namKinhNghiem(),
                            id));
        }
        return id;
    }
}
