package vn.nhom.thuexe.repository;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public final class BieuGiaRepository {
    public record BanGia(BieuGia gia, byte[] phienBan) {
        public BanGia {
            phienBan = phienBan.clone();
        }

        @Override
        public byte[] phienBan() {
            return phienBan.clone();
        }

        @Override
        public String toString() {
            return gia.getMaBieuGia() + " - " + gia.getTrangThai() + " - " + gia.getHieuLucTu();
        }
    }

    public List<BanGia> tatCa(Connection c, long vehicle) throws SQLException {
        Xe xe =
                new XeRepository()
                        .doc(c, vehicle).stream()
                                .findFirst()
                                .orElseThrow(
                                        () -> new IllegalArgumentException("Không tìm thấy xe"));
        var result =
                danhSach(
                        c,
                        "SELECT * FROM dbo.PRICE_SCHEDULE WHERE VehicleID=? ORDER BY EffectiveFrom"
                            + " DESC",
                        r -> {
                            var g =
                                    new BieuGia(
                                            r.getLong("ScheduleID"),
                                            xe,
                                            r.getObject("EffectiveFrom", LocalDateTime.class),
                                            r.getObject("EffectiveTo", LocalDateTime.class),
                                            r.getBigDecimal("MaxLongRentalDiscountPercent"),
                                            r.getBigDecimal("EarlyReturnRefundPercent"),
                                            r.getBigDecimal("DriverSurchargePercent"));
                            return new Object[] {
                                new BanGia(g, r.getBytes("Version")), r.getString("ScheduleStatus")
                            };
                        },
                        vehicle);
        var output = new ArrayList<BanGia>();
        for (var row : result) {
            var b = (BanGia) row[0];
            for (var m :
                    danhSach(
                            c,
                            "SELECT * FROM dbo.PRICE_TIER WHERE ScheduleID=? ORDER BY MinDays",
                            r ->
                                    new BieuGia.MucGia(
                                            r.getLong("TierID"),
                                            r.getInt("MinDays"),
                                            r.getObject("MaxDays", Integer.class),
                                            r.getBigDecimal("DailyRate")),
                            b.gia().getMaBieuGia())) {
                b.gia().themMucGia(m);
            }
            if (row[1].equals("DA_CONG_BO")) {
                b.gia().congBo();
            }
            output.add(b);
        }
        return List.copyOf(output);
    }
}
