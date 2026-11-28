package vn.nhom.thuexe.repository;

import vn.nhom.thuexe.config.KetNoiDatabase;

import java.sql.*;
import java.util.*;

public final class Database {
    @FunctionalInterface
    public interface CongViec<T> {
        T chay(Connection c) throws Exception;
    }

    @FunctionalInterface
    public interface DocDong<T> {
        T doc(ResultSet r) throws SQLException;
    }

    private Database() {}

    public static <T> T doc(CongViec<T> job) {
        try (var c = KetNoiDatabase.moUngDung()) {
            return job.chay(c);
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw loi(ex);
        }
    }

    public static <T> T ghi(CongViec<T> job) {
        return giaoDich(job, "Exclusive");
    }

    public static <T> T docNhatQuan(CongViec<T> job) {
        return giaoDich(job, "Shared");
    }

    private static <T> T giaoDich(CongViec<T> job, String lockMode) {
        return doc(
                c -> {
                    c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                    c.setAutoCommit(false);
                    try {
                        try (var begin = c.createStatement()) {
                            begin.execute("SET IMPLICIT_TRANSACTIONS OFF; BEGIN TRANSACTION;");
                        }
                        try (var s = c.prepareCall("{? = call sys.sp_getapplock(?,?,?,?)}")) {
                            s.registerOutParameter(1, Types.INTEGER);
                            s.setString(2, "thuexe-write");
                            s.setString(3, lockMode);
                            s.setString(4, "Transaction");
                            s.setInt(5, 10000);
                            s.setQueryTimeout(15);
                            s.execute();
                            if (s.getInt(1) < 0) {
                                throw new IllegalStateException(
                                        "Dữ liệu đang được cập nhật. Vui lòng thử lại sau.");
                            }
                        }
                        T result = job.chay(c);
                        c.commit();
                        return result;
                    } catch (Exception ex) {
                        c.rollback();
                        throw ex;
                    }
                });
    }

    public static PreparedStatement lenh(Connection c, String sql, Object... args)
            throws SQLException {
        var s = c.prepareStatement(sql);
        s.setQueryTimeout(15);
        for (int i = 0; i < args.length; i++) {
            s.setObject(i + 1, args[i]);
        }
        return s;
    }

    public static int sua(Connection c, String sql, Object... args) throws SQLException {
        try (var s = lenh(c, sql, args)) {
            return s.executeUpdate();
        }
    }

    public static <T> List<T> danhSach(Connection c, String sql, DocDong<T> map, Object... args)
            throws SQLException {
        try (var s = lenh(c, sql, args);
                var r = s.executeQuery()) {
            var list = new ArrayList<T>();
            while (r.next()) {
                list.add(map.doc(r));
            }
            return List.copyOf(list);
        }
    }

    public static long maMoi(Connection c, String sequence) throws SQLException {
        if (!Set.of("VehicleIDSequence", "ScheduleIDSequence", "TierIDSequence")
                .contains(sequence)) {
            throw new IllegalArgumentException("Dãy mã không hợp lệ");
        }
        return danhSach(c, "SELECT NEXT VALUE FOR dbo." + sequence, r -> r.getLong(1)).getFirst();
    }

    public static void dungMotDong(int changed) {
        if (changed != 1) {
            throw new IllegalStateException(
                    "Dữ liệu đã được người khác sửa. Nạp lại trước khi lưu.");
        }
    }

    private static IllegalStateException loi(Exception ex) {
        if (ex instanceof SQLException sql
                && (sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627)) {
            return new IllegalStateException(
                    "Thông tin bị trùng (tên đăng nhập, CCCD, biển số hoặc giấy phép).", ex);
        }
        return new IllegalStateException(
                "Không thể xử lý dữ liệu. Vui lòng thử lại sau hoặc liên hệ cửa hàng để được hỗ"
                    + " trợ.",
                ex);
    }
}
