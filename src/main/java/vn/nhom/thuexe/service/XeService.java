package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.repository.*;

import java.util.*;

public final class XeService {
    public List<PhienBanXe> tatCa() {
        return doc(
                c -> {
                    var versions = new HashMap<Long, byte[]>();
                    danhSach(
                            c,
                            "SELECT VehicleID,Version FROM dbo.VEHICLE",
                            r -> {
                                versions.put(r.getLong(1), r.getBytes(2));
                                return 0;
                            });
                    return new XeRepository()
                            .docTatCa(c).stream()
                                    .map(x -> new PhienBanXe(x, versions.get(x.getMaXe())))
                                    .toList();
                });
    }

    public long luu(PhienDangNhap p, Xe xe, byte[] version, boolean moi) {
        KiemTra.chuoi(xe.getBienSo(), "Biển số", 20);
        KiemTra.chuoi(xe.getHang(), "Hãng", 100);
        KiemTra.chuoi(xe.getDongXe(), "Dòng xe", 100);
        KiemTra.chuoi(xe.getMauSac(), "Màu", 50);
        if (xe instanceof XeMay m) {
            KiemTra.chuoi(m.getKieuXeMay(), "Kiểu xe máy", 50);
        }
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    long id = moi ? maMoi(c, "VehicleIDSequence") : xe.getMaXe();
                    if (!moi) {
                        boolean car =
                                !danhSach(
                                                c,
                                                "SELECT VehicleID FROM dbo.CAR WHERE VehicleID=?",
                                                r -> r.getLong(1),
                                                id)
                                        .isEmpty();
                        if (car != (xe instanceof OTo)) {
                            throw new IllegalArgumentException("Không đổi loại xe khi sửa");
                        }
                        if (xe.getTrangThai() != vn.nhom.thuexe.model.enums.TrangThaiXe.SAN_SANG
                                && !danhSach(
                                                c,
                                                """
SELECT d.DetailID FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE d.VehicleID=? AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE') AND b.PlannedEnd>SYSDATETIME()
""",
                                                r -> r.getLong(1),
                                                id)
                                        .isEmpty()) {
                            throw new IllegalStateException(
                                    "Xe đang có lịch đã xác nhận. Xử lý đơn thuê trước khi đổi tình"
                                        + " trạng.");
                        }
                        if (xe instanceof XeMay) {
                            sua(
                                    c,
                                    "UPDATE dbo.MOTORBIKE SET EngineCapacity=NULL WHERE"
                                        + " VehicleID=?",
                                    id);
                        }
                        dungMotDong(
                                sua(
                                        c,
                                        """
UPDATE dbo.VEHICLE SET LicensePlate=?,Brand=?,Model=?,ManufactureYear=?,Color=?,EnergyType=?,VehicleStatus=?,MotorPower=?
WHERE VehicleID=? AND Version=?
""",
                                        xe.getBienSo(),
                                        xe.getHang(),
                                        xe.getDongXe(),
                                        xe.getNamSanXuat(),
                                        xe.getMauSac(),
                                        xe.getLoaiNangLuong().name(),
                                        xe.getTrangThai().name(),
                                        xe.getCongSuatDongCo(),
                                        id,
                                        version));
                    } else {
                        sua(
                                c,
                                """
INSERT dbo.VEHICLE(LicensePlate,Brand,Model,ManufactureYear,Color,EnergyType,VehicleStatus,MotorPower,VehicleID)
VALUES(?,?,?,?,?,?,?,?,?)
""",
                                xe.getBienSo(),
                                xe.getHang(),
                                xe.getDongXe(),
                                xe.getNamSanXuat(),
                                xe.getMauSac(),
                                xe.getLoaiNangLuong().name(),
                                xe.getTrangThai().name(),
                                xe.getCongSuatDongCo(),
                                id);
                    }
                    if (xe instanceof OTo o) {
                        if (moi) {
                            sua(
                                    c,
                                    "INSERT dbo.CAR(VehicleID,SeatCapacity) VALUES(?,?)",
                                    id,
                                    o.getSoCho());
                        } else {
                            dungMotDong(
                                    sua(
                                            c,
                                            "UPDATE dbo.CAR SET SeatCapacity=? WHERE VehicleID=?",
                                            o.getSoCho(),
                                            id));
                        }
                    } else if (xe instanceof XeMay m) {
                        if (moi) {
                            sua(
                                    c,
                                    "INSERT dbo.MOTORBIKE(VehicleID,MotorbikeType,EngineCapacity)"
                                        + " VALUES(?,?,?)",
                                    id,
                                    m.getKieuXeMay(),
                                    m.getDungTichXiLanh());
                        } else {
                            dungMotDong(
                                    sua(
                                            c,
                                            "UPDATE dbo.MOTORBIKE SET"
                                                + " MotorbikeType=?,EngineCapacity=? WHERE"
                                                + " VehicleID=?",
                                            m.getKieuXeMay(),
                                            m.getDungTichXiLanh(),
                                            id));
                        }
                    } else {
                        throw new IllegalArgumentException("Loại xe không hỗ trợ");
                    }
                    return id;
                });
    }
}
