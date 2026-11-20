package vn.nhom.thuexe.repository;

import vn.nhom.thuexe.config.KetNoiDatabase;
import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class XeRepository {
    public List<Xe> docTatCa() throws SQLException, IOException {
        try (var c = KetNoiDatabase.mo()) {
            return docTatCa(c);
        }
    }

    public List<Xe> docTatCa(java.sql.Connection connection) throws SQLException {
        return doc(connection, null);
    }

    public List<Xe> doc(java.sql.Connection connection, Long ma) throws SQLException {
        String sql =
                """
                SELECT v.*, c.VehicleID AS CarID, c.SeatCapacity,
                       m.VehicleID AS MotorbikeID, m.MotorbikeType, m.EngineCapacity
                FROM dbo.VEHICLE v
                LEFT JOIN dbo.CAR c ON c.VehicleID = v.VehicleID
                LEFT JOIN dbo.MOTORBIKE m ON m.VehicleID = v.VehicleID
                WHERE (? IS NULL OR v.VehicleID=?) ORDER BY v.VehicleID
                """;
        List<Xe> result = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            statement.setObject(1, ma);
            statement.setObject(2, ma);
            statement.setQueryTimeout(10);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    long id = rows.getLong("VehicleID");
                    boolean car = rows.getObject("CarID") != null;
                    boolean bike = rows.getObject("MotorbikeID") != null;
                    if (car == bike) {
                        throw new SQLException("Xe " + id + " phải thuộc đúng một loại con");
                    }
                    try {
                        LoaiNangLuong energy = LoaiNangLuong.valueOf(rows.getString("EnergyType"));
                        TrangThaiXe status = TrangThaiXe.valueOf(rows.getString("VehicleStatus"));
                        Xe xe;
                        if (car) {
                            xe =
                                    new OTo(
                                            id,
                                            rows.getString("LicensePlate"),
                                            rows.getString("Brand"),
                                            rows.getString("Model"),
                                            rows.getInt("ManufactureYear"),
                                            rows.getString("Color"),
                                            energy,
                                            status,
                                            rows.getInt("SeatCapacity"));
                        } else {
                            Double capacity = rows.getObject("EngineCapacity", Double.class);
                            xe =
                                    new XeMay(
                                            id,
                                            rows.getString("LicensePlate"),
                                            rows.getString("Brand"),
                                            rows.getString("Model"),
                                            rows.getInt("ManufactureYear"),
                                            rows.getString("Color"),
                                            energy,
                                            status,
                                            rows.getString("MotorbikeType"),
                                            capacity);
                        }
                        xe.setCongSuatDongCo(rows.getObject("MotorPower", Double.class));
                        result.add(xe);
                    } catch (IllegalArgumentException | NullPointerException ex) {
                        throw new SQLException("Dữ liệu xe " + id + " không hợp lệ", ex);
                    }
                }
            }
        }
        return List.copyOf(result);
    }
}
