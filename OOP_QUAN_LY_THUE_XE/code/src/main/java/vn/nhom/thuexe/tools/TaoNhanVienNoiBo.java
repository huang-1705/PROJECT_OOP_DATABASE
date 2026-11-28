package vn.nhom.thuexe.tools;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import vn.nhom.thuexe.service.*;
import vn.nhom.thuexe.ui.Ui;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;

public final class TaoNhanVienNoiBo {
    public static void main(String[] args) {
        Application.launch(CuaSo.class, args);
    }

    private static String sql(String s) {
        return "N'" + s.replace("'", "''") + "'";
    }

    public static class CuaSo extends Application {
        @Override
        public void start(Stage stage) {
            var f = new Ui.Form();
            f.chu(
                    "Tên đăng nhập",
                    getParameters().getRaw().isEmpty() ? "" : getParameters().getRaw().getFirst());
            var password = f.matKhau("Mật khẩu");
            f.chu("Họ tên", "");
            f.chu("Điện thoại", "");
            f.chu("Chức danh", "");
            var msg =
                    Ui.nhan(
                            "Công cụ nội bộ: tạo nhân viên văn phòng tại SQL Server localhost /"
                                + " QUAN_LY_THUE_XE bằng quyền Windows đang dùng. Không chạy trên"
                                + " máy khách.");
            var root = new VBox(14, f, msg);
            root.setPadding(new javafx.geometry.Insets(20));
            root.getChildren()
                    .add(
                            Ui.nut(
                                    "Tạo tài khoản nhân viên",
                                    () ->
                                            Ui.thu(
                                                    msg,
                                                    () -> {
                                                        String
                                                                user =
                                                                        DangNhapService.tenDangNhap(
                                                                                f.chu(
                                                                                        "Tên đăng"
                                                                                            + " nhập")),
                                                                name =
                                                                        KiemTra.chuoi(
                                                                                f.chu("Họ tên"),
                                                                                "Họ tên",
                                                                                100),
                                                                phone =
                                                                        KiemTra.chuoi(
                                                                                f.chu("Điện thoại"),
                                                                                "Điện thoại",
                                                                                20),
                                                                position =
                                                                        KiemTra.tuyChon(
                                                                                f.chu("Chức danh"),
                                                                                "Chức danh",
                                                                                100);
                                                        char[] chars =
                                                                password.getText().toCharArray();
                                                        password.clear();
                                                        Ui.chay(
                                                                root,
                                                                msg,
                                                                () -> {
                                                                    String hash;
                                                                    try {
                                                                        hash = MatKhau.bam(chars);
                                                                    } finally {
                                                                        Arrays.fill(chars, '\0');
                                                                    }
                                                                    String command =
                                                                            """
USE QUAN_LY_THUE_XE;
SET XACT_ABORT ON;
BEGIN TRANSACTION;
INSERT dbo.EMPLOYEE(FullName,Phone,HireDate,EmployeeStatus) VALUES(%s,%s,CONVERT(date,GETDATE()),'DANG_LAM');
DECLARE @id bigint=SCOPE_IDENTITY();
INSERT dbo.OFFICE_EMPLOYEE(EmployeeID,Position) VALUES(@id,%s);
INSERT dbo.ACCOUNT(Username,PasswordHash,EmployeeID) VALUES(%s,%s,@id);
COMMIT;
"""
                                                                                    .formatted(
                                                                                            sql(
                                                                                                    name),
                                                                                            sql(
                                                                                                    phone),
                                                                                            position
                                                                                                            == null
                                                                                                    ? "NULL"
                                                                                                    : sql(
                                                                                                            position),
                                                                                            sql(
                                                                                                    user),
                                                                                            sql(
                                                                                                    hash));
                                                                    Path path =
                                                                            Files.createTempFile(
                                                                                    Path.of(
                                                                                            "target"),
                                                                                    "nhan-vien-",
                                                                                    ".sql");
                                                                    try {
                                                                        Files.writeString(
                                                                                path,
                                                                                command,
                                                                                StandardCharsets
                                                                                        .UTF_8);
                                                                        var process =
                                                                                new ProcessBuilder(
                                                                                                "sqlcmd",
                                                                                                "-S",
                                                                                                "localhost",
                                                                                                "-E",
                                                                                                "-C",
                                                                                                "-I",
                                                                                                "-b",
                                                                                                "-f",
                                                                                                "65001",
                                                                                                "-i",
                                                                                                path.toAbsolutePath()
                                                                                                        .toString())
                                                                                        .redirectErrorStream(
                                                                                                true)
                                                                                        .start();
                                                                        process.getInputStream()
                                                                                .readAllBytes();
                                                                        if (process.waitFor()
                                                                                != 0) {
                                                                            throw new IllegalStateException(
                                                                                    "Chưa tạo được."
                                                                                        + " Kiểm"
                                                                                        + " tra quyền"
                                                                                        + " SQL Server"
                                                                                        + " Windows"
                                                                                        + " hoặc"
                                                                                        + " tên đăng"
                                                                                        + " nhập đã"
                                                                                        + " trùng.");
                                                                        }
                                                                    } finally {
                                                                        Files.deleteIfExists(path);
                                                                    }
                                                                    return user;
                                                                },
                                                                v ->
                                                                        msg.setText(
                                                                                "Đã tạo tài khoản "
                                                                                        + v
                                                                                        + ". Có thể"
                                                                                        + " đóng"
                                                                                        + " cửa sổ"
                                                                                        + " này và"
                                                                                        + " đăng"
                                                                                        + " nhập"
                                                                                        + " vào ứng"
                                                                                        + " dụng"
                                                                                        + " Quản lý"
                                                                                        + " thuê"
                                                                                        + " xe."));
                                                    })));
            var scene = new Scene(root, 680, 510);
            scene.getStylesheets()
                    .add(
                            getClass()
                                    .getResource("/vn/nhom/thuexe/css/ung-dung.css")
                                    .toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Khởi tạo nhân viên nội bộ");
            stage.show();
        }
    }
}
