package vn.nhom.thuexe;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import vn.nhom.thuexe.model.KhachHang;
import vn.nhom.thuexe.service.*;
import vn.nhom.thuexe.ui.*;

public final class MainApp {
    public static void main(String[] args) {
        System.setProperty("javafx.cachedir", "target/javafx-cache");
        Application.launch(GiaoDien.class, args);
    }

    public static class GiaoDien extends Application {
        private Stage stage;
        private PhienDangNhap phien;
        private Label danhTinh;

        @Override
        public void start(Stage s) {
            stage = s;
            s.setTitle("Quản lý thuê xe");
            s.setMinWidth(900);
            s.setMinHeight(650);
            hien();
            s.show();
        }

        @Override
        public void stop() {
            if (phien != null) {
                phien.dangXuat();
            }
        }

        private void hien() {
            var menu = new HBox(12, Ui.nhan("THUÊ XE"));
            menu.setPadding(new javafx.geometry.Insets(18, 24, 18, 24));
            var gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            menu.getChildren().add(gap);
            if (phien == null) {
                menu.getChildren()
                        .addAll(
                                Ui.nut("Đăng ký", () -> dangNhap(true)),
                                Ui.nut("Đăng nhập", () -> dangNhap(false)));
            } else {
                danhTinh =
                        Ui.nhan(
                                (phien.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN
                                                ? "Nhân viên · "
                                                : "Khách hàng · ")
                                        + phien.hoTen());
                menu.getChildren()
                        .addAll(
                                danhTinh,
                                Ui.nut(
                                        "Đăng xuất",
                                        () -> {
                                            phien.dangXuat();
                                            phien = null;
                                            hien();
                                        }));
            }
            var tabs = new TabPane();
            if (phien != null && phien.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN) {
                tab(tabs, "Quản lý xe / giá", new QuanLyXeView(phien));
                tab(tabs, "Quản lý đơn thuê", new DonThueView(phien));
                tab(tabs, "Khách hàng / tài xế", new HoSoView(phien, false));
            } else if (phien == null) {
                tab(tabs, "Danh sách xe", new DanhMucView(() -> phien));
            } else {
                tabs = new KhachHangView(phien, ten -> danhTinh.setText("Khách hàng · " + ten));
            }
            var root = new BorderPane(tabs, menu, null, null, null);
            var scene = new Scene(root, 1120, 800);
            scene.getStylesheets()
                    .add(
                            getClass()
                                    .getResource("/vn/nhom/thuexe/css/ung-dung.css")
                                    .toExternalForm());
            stage.setScene(scene);
        }

        private void tab(TabPane tabs, String title, javafx.scene.Node content) {
            var t = new Tab(title, content);
            t.setClosable(false);
            tabs.getTabs().add(t);
        }

        private void dangNhap(boolean dangKy) {
            var f = new Ui.Form();
            f.chu("Tên đăng nhập", "");
            var password = f.matKhau("Mật khẩu");
            if (dangKy) {
                f.matKhau("Nhập lại mật khẩu");
                f.chu("Họ tên", "");
                f.chu("Điện thoại", "");
            }
            var message =
                    Ui.nhan(
                            dangKy
                                    ? "Mật khẩu từ 8 đến 128 ký tự. Tài khoản đăng ký là khách"
                                            + " hàng."
                                    : "Vui lòng nhập tên đăng nhập và mật khẩu.");
            var body = new VBox(12, f, message);
            body.setPadding(new javafx.geometry.Insets(12));
            var d = Ui.hopThoai(stage, dangKy ? "Đăng ký khách hàng" : "Đăng nhập", body);
            var submit =
                    Ui.nut(
                            dangKy ? "Đăng ký" : "Đăng nhập",
                            () ->
                                    Ui.thu(
                                            message,
                                            () -> {
                                                String user = f.chu("Tên đăng nhập");
                                                char[] secret = password.getText().toCharArray();
                                                if (dangKy
                                                        && !password.getText()
                                                                .equals(
                                                                        f.chu(
                                                                                "Nhập lại mật"
                                                                                    + " khẩu"))) {
                                                    java.util.Arrays.fill(secret, '\0');
                                                    throw new IllegalArgumentException(
                                                            "Mật khẩu nhập lại không khớp.");
                                                }
                                                password.clear();
                                                if (dangKy) {
                                                    char[] copy = secret;
                                                    KhachHang k;
                                                    try {
                                                        k =
                                                                new KhachHang(
                                                                        0,
                                                                        f.chu("Họ tên"),
                                                                        null,
                                                                        f.chu("Điện thoại"),
                                                                        null,
                                                                        null,
                                                                        null,
                                                                        KhachHang.TrangThai
                                                                                .HOAT_DONG,
                                                                        null);
                                                    } catch (RuntimeException ex) {
                                                        java.util.Arrays.fill(copy, '\0');
                                                        throw ex;
                                                    }
                                                    Ui.chay(
                                                            body,
                                                            message,
                                                            () ->
                                                                    new DangNhapService()
                                                                            .dangKy(user, copy, k),
                                                            id -> {
                                                                d.close();
                                                                dangNhap(false);
                                                            });
                                                } else {
                                                    Ui.chay(
                                                            body,
                                                            message,
                                                            () ->
                                                                    new DangNhapService()
                                                                            .dangNhap(user, secret),
                                                            p -> {
                                                                phien = p;
                                                                d.close();
                                                                hien();
                                                            });
                                                }
                                            }));
            body.getChildren().add(submit);
            d.show();
        }
    }
}
