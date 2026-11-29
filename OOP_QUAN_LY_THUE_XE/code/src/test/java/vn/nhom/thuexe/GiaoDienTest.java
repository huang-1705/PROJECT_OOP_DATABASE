package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import static vn.nhom.thuexe.repository.Database.*;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.*;

import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.util.concurrent.*;
import java.util.function.*;

@EnabledIfSystemProperty(named = "app.ui", matches = "true")
class GiaoDienTest {
    private static <T> T fx(Callable<T> job) throws Exception {
        var f = new FutureTask<>(job);
        Platform.runLater(f);
        return f.get(10, TimeUnit.SECONDS);
    }

    private static void doi(Callable<Boolean> condition) throws Exception {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(40);
        while (System.nanoTime() < end) {
            if (fx(condition)) {
                return;
            }
            Thread.sleep(75);
        }
        fail("Giao diện chưa xử lý xong trong thời gian chờ");
    }

    private static Button button(Node root, String text) {
        return root.lookupAll(".button").stream()
                .filter(n -> n instanceof Button b && b.getText().equals(text))
                .map(n -> (Button) n)
                .findFirst()
                .orElseThrow();
    }

    private static void anh(Scene scene, String file) throws Exception {
        var image = scene.snapshot(null);
        var reader = image.getPixelReader();
        var out =
                new java.awt.image.BufferedImage(
                        (int) image.getWidth(),
                        (int) image.getHeight(),
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < out.getHeight(); y++) {
            for (int x = 0; x < out.getWidth(); x++) {
                out.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        javax.imageio.ImageIO.write(out, "png", Path.of("target", file).toFile());
    }

    @Test
    void moDanhMucDangNhapNhanVienVaMoForm() throws Exception {
        vn.nhom.thuexe.repository.Database.doc(
                c -> {
                    if (!c.getCatalog().equals("QUAN_LY_THUE_XE_VERIFY_HOANG")) {
                        throw new IllegalStateException("Chỉ kiểm thử giao diện trên database thử");
                    }
                    return 0;
                });
        new vn.nhom.thuexe.service.DangNhapService()
                .dangKy(
                        "verify_ui_customer",
                        "Only-for-verification-2026".toCharArray(),
                        new vn.nhom.thuexe.model.KhachHang(
                                0,
                                "Khách kiểm thử giao diện",
                                null,
                                "0900000000",
                                null,
                                null,
                                null,
                                vn.nhom.thuexe.model.KhachHang.TrangThai.HOAT_DONG,
                                null));
        var ready = new CountDownLatch(1);
        Platform.startup(ready::countDown);
        assertTrue(ready.await(10, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
        Stage stage =
                fx(
                        () -> {
                            var s = new Stage();
                            new MainApp.GiaoDien().start(s);
                            return s;
                        });
        try {
            doi(
                    () ->
                            !stage.getScene().getRoot().lookup(".tab-pane").isDisabled()
                                    && !((TabPane) stage.getScene().getRoot().lookup(".tab-pane"))
                                            .getTabs()
                                            .getFirst()
                                            .getContent()
                                            .isDisabled());
            kiemTraTacVuNenVaLoiKetNoi(stage);
            fx(
                    () -> {
                        kiemTraFormNhanXe(stage);
                        return 0;
                    });
            fx(
                    () -> {
                        assertEquals(
                                1,
                                ((TabPane) stage.getScene().getRoot().lookup(".tab-pane"))
                                        .getTabs()
                                        .size());
                        assertTrue(stage.getScene().getRoot().lookupAll(".error").isEmpty());
                        anh(stage.getScene(), "main-khach.png");
                        button(stage.getScene().getRoot(), "Đăng nhập").fire();
                        return 0;
                    });
            fx(
                    () -> {
                        var dialog =
                                Window.getWindows().stream()
                                        .filter(w -> w != stage && w.isShowing())
                                        .findFirst()
                                        .orElseThrow();
                        for (var n : dialog.getScene().getRoot().lookupAll(".text-field")) {
                            if (n instanceof TextField text) {
                                if ("Tên đăng nhập".equals(n.getAccessibleText())) {
                                    text.setText("verify_staff");
                                }
                                if ("Mật khẩu".equals(n.getAccessibleText())) {
                                    text.setText("Only-for-verification-2026");
                                }
                            }
                        }
                        button(dialog.getScene().getRoot(), "Đăng nhập").fire();
                        return 0;
                    });
            doi(
                    () ->
                            tabs(stage).getTabs().stream()
                                    .map(Tab::getText)
                                    .toList()
                                    .equals(
                                            java.util.List.of(
                                                    "Quản lý xe / giá",
                                                    "Quản lý đơn thuê",
                                                    "Khách hàng / tài xế")));
            doi(() -> !tabs(stage).getTabs().getFirst().getContent().isDisabled());
            kiemTraChonKhach(stage);
            fx(
                    () -> {
                        anh(stage.getScene(), "main-nhan-vien.png");
                        button(stage.getScene().getRoot(), "Thêm xe").fire();
                        return 0;
                    });
            fx(
                    () -> {
                        var dialog =
                                Window.getWindows().stream()
                                        .filter(w -> w != stage && w.isShowing())
                                        .findFirst()
                                        .orElseThrow();
                        button(dialog.getScene().getRoot(), "Lưu xe").fire();
                        assertTrue(
                                dialog.getScene().getRoot().lookupAll(".label").stream()
                                        .anyMatch(
                                                n ->
                                                        n instanceof Label l
                                                                && l.getText()
                                                                        .contains(
                                                                                "không được"
                                                                                    + " trống")));
                        anh(dialog.getScene(), "form-xe.png");
                        dialog.hide();
                        return 0;
                    });
            String bienSo = kiemTraXeVaBieuGia(stage);
            long donTaiQuay = taoDonGiaoDien();
            fx(
                    () -> {
                        tabs(stage).getSelectionModel().select(1);
                        return 0;
                    });
            doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
            kiemTraThuGiaoNhan(stage, donTaiQuay);
            kiemTraLocDonNhanVien(stage, donTaiQuay);
            fx(
                    () -> {
                        button(stage.getScene().getRoot(), "Lập đơn hộ khách").fire();
                        return 0;
                    });
            doi(
                    () ->
                            Window.getWindows().stream()
                                    .filter(w -> w != stage && w.isShowing())
                                    .anyMatch(
                                            w ->
                                                    w
                                                            .getScene()
                                                            .getRoot()
                                                            .lookupAll(".button")
                                                            .stream()
                                                            .anyMatch(
                                                                    n ->
                                                                            n instanceof Button b
                                                                                    && b.getText()
                                                                                            .equals(
                                                                                                    "Tiếp tục"
                                                                                                        + " lập đơn"
                                                                                                        + " hộ khách")
                                                                                    && !b
                                                                                            .isDisabled())));
            fx(
                    () -> {
                        var dialog =
                                Window.getWindows().stream()
                                        .filter(w -> w != stage && w.isShowing())
                                        .findFirst()
                                        .orElseThrow();
                        assertNotNull(
                                button(dialog.getScene().getRoot(), "Tiếp tục lập đơn hộ khách"));
                        assertTrue(
                                dialog.getScene().getRoot().lookupAll(".button").stream()
                                        .noneMatch(
                                                n ->
                                                        n instanceof Button b
                                                                && b.getText()
                                                                        .equals(
                                                                                "Gửi yêu cầu"
                                                                                    + " thuê")));
                        anh(dialog.getScene(), "lap-don-ho-khach.png");
                        dialog.hide();
                        button(stage.getScene().getRoot(), "Đăng xuất").fire();
                        assertEquals(1, tabs(stage).getTabs().size());
                        button(stage.getScene().getRoot(), "Đăng nhập").fire();
                        return 0;
                    });
            fx(
                    () -> {
                        var dialog =
                                Window.getWindows().stream()
                                        .filter(w -> w != stage && w.isShowing())
                                        .findFirst()
                                        .orElseThrow();
                        for (var n : dialog.getScene().getRoot().lookupAll(".text-field")) {
                            if (n instanceof TextField text) {
                                if ("Tên đăng nhập".equals(n.getAccessibleText())) {
                                    text.setText("verify_ui_customer");
                                }
                                if ("Mật khẩu".equals(n.getAccessibleText())) {
                                    text.setText("Only-for-verification-2026");
                                }
                            }
                        }
                        button(dialog.getScene().getRoot(), "Đăng nhập").fire();
                        return 0;
                    });
            doi(
                    () ->
                            tabs(stage).getTabs().stream()
                                    .map(Tab::getText)
                                    .toList()
                                    .equals(
                                            java.util.List.of(
                                                    "Danh sách xe",
                                                    "Đơn thuê của tôi",
                                                    "Hồ sơ của tôi")));
            doi(() -> !tabs(stage).getTabs().getFirst().getContent().isDisabled());
            kiemTraDanhMuc(stage, bienSo);
            kiemTraKhachXemBienBan(stage, donTaiQuay);
            kiemTraViewKhach(stage);
            kiemTraThanhToanCoc(stage);
            kiemTraLienHeTaiXe(stage);
            fx(
                    () -> {
                        assertTrue(
                                stage.getScene().getRoot().lookupAll(".button").stream()
                                        .noneMatch(
                                                n ->
                                                        n instanceof Button b
                                                                && b.getText()
                                                                        .equals(
                                                                                "Lập đơn hộ"
                                                                                    + " khách")));
                        anh(stage.getScene(), "main-khach-dang-nhap.png");
                        return 0;
                    });
        } finally {
            fx(
                    () -> {
                        stage.close();
                        return 0;
                    });
            Platform.exit();
        }
    }

    private void kiemTraViewKhach(Stage stage) throws Exception {
        fx(
                () -> {
                    assertInstanceOf(vn.nhom.thuexe.ui.KhachHangView.class, tabs(stage));
                    tabs(stage).getSelectionModel().select(2);
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(2).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(2).getContent();
                    assertTrue(
                            root.lookupAll(".button").stream()
                                    .noneMatch(
                                            n ->
                                                    n instanceof Button b
                                                            && java.util.List.of(
                                                                            "Thêm hồ sơ",
                                                                            "Lịch tài xế",
                                                                            "Lập đơn hộ khách")
                                                                    .contains(b.getText())));
                    assertTrue(root.lookupAll(".combo-box").isEmpty());
                    button(root, "Cập nhật thông tin").fire();
                    var form = cuaSo("Hồ sơ của tôi").getScene().getRoot();
                    nhap(form, "Họ tên", "Khách giao diện đã cập nhật");
                    nhap(form, "Email", "khach@example.test");
                    nhap(form, "Địa chỉ", "Địa chỉ thử nghiệm trên database riêng");
                    assertTrue(
                            form.lookupAll(".combo-box").stream()
                                    .filter(n -> "Trạng thái".equals(n.getAccessibleText()))
                                    .allMatch(n -> !n.isVisible()));
                    button(form, "Lưu hồ sơ").fire();
                    return 0;
                });
        doi(
                () ->
                        !dangMo("Hồ sơ của tôi")
                                && !tabs(stage).getTabs().get(2).getContent().isDisabled());
        fx(
                () -> {
                    assertTrue(
                            stage.getScene().getRoot().lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .equals(
                                                                            "Khách hàng · Khách"
                                                                                + " giao diện đã"
                                                                                + " cập nhật")));
                    anh(stage.getScene(), "khach-ho-so-ca-nhan.png");
                    tabs(stage).getSelectionModel().select(0);
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().getFirst().getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().getFirst().getContent();
                    var chon =
                            (CheckBox)
                                    root.lookupAll(".check-box").stream()
                                            .filter(
                                                    n ->
                                                            n instanceof CheckBox c
                                                                    && c.getText()
                                                                            .equals("Chọn thuê"))
                                            .findFirst()
                                            .orElseThrow();
                    if (!chon.isSelected()) {
                        chon.fire();
                    }
                    assertTrue(
                            root.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .startsWith("Đã chọn 1 xe")));
                    anh(stage.getScene(), "khach-chon-xe.png");
                    button(root, "Gửi yêu cầu thuê").fire();
                    return 0;
                });
        doi(() -> dangMo("Gửi yêu cầu thuê"));
        fx(
                () -> {
                    var root = cuaSo("Gửi yêu cầu thuê").getScene().getRoot();
                    assertTrue(
                            root.lookupAll(".text-field").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof TextField t
                                                            && "Người nhận xe"
                                                                    .equals(t.getAccessibleText())
                                                            && t.getText()
                                                                    .equals(
                                                                            "Khách giao diện đã cập"
                                                                                    + " nhật")));
                    assertTrue(
                            root.lookupAll(".combo-box").stream()
                                    .noneMatch(n -> "Lập hộ khách".equals(n.getAccessibleText())));
                    button(root, "Gửi yêu cầu").fire();
                    return 0;
                });
        doi(() -> dangMo("Đồng ý điều khoản"));
        fx(
                () -> {
                    var root = cuaSo("Đồng ý điều khoản").getScene().getRoot();
                    root.lookupAll(".radio-button").stream()
                            .filter(n -> n instanceof RadioButton b
                                    && b.getText().equals("Thanh toán tại cửa hàng khi nhận xe"))
                            .map(n -> (RadioButton) n).findFirst().orElseThrow().fire();
                    root.lookupAll(".check-box").stream()
                            .filter(n -> n instanceof CheckBox b
                                    && b.getText().equals("Tôi đã đọc và đồng ý điều khoản trong chi tiết đơn"))
                            .map(n -> (CheckBox) n).findFirst().orElseThrow().fire();
                    button(root, "Tôi xác nhận đồng ý").fire();
                    return 0;
                });
        doi(
                () ->
                        !dangMo("Gửi yêu cầu thuê")
                                && tabs(stage).getSelectionModel().getSelectedIndex() == 1
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        long ma =
                fx(
                        () -> {
                            var root = tabs(stage).getTabs().get(1).getContent();
                            var don =
                                    (DonThue)
                                            ((ListView<?>) root.lookup("#don-cua-toi"))
                                                    .getSelectionModel()
                                                    .getSelectedItem();
                            assertEquals("CHO_DUYET", don.trangThai());
                            assertTrue(button(root, "Đồng ý điều khoản").isDisabled());
                            assertFalse(button(root, "Hủy yêu cầu chờ duyệt").isDisabled());
                            assertTrue(
                                    root.lookupAll(".label").stream()
                                            .noneMatch(
                                                    n ->
                                                            n instanceof Label l
                                                                    && l.getText()
                                                                            .matches(
                                                                                    "(?s).*\\d{4}-\\d{2}-\\d{2}T.*")));
                            return don.ma();
                        });
        var service = new DatThueService();
        var nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        var khach =
                new DangNhapService()
                        .dangNhap("verify_ui_customer", "Only-for-verification-2026".toCharArray());
        var don =
                service.donThue(khach).stream().filter(d -> d.ma() == ma).findFirst().orElseThrow();
        assertEquals(khach.maHoSo(), don.maKhach());
        service.deXuatDieuKhoan(
                nv, ma, don.phienBan(), BigDecimal.valueOf(100000), BigDecimal.valueOf(10000));
        fx(
                () -> {
                    button(tabs(stage).getTabs().get(1).getContent(), "Nạp lại").fire();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    assertFalse(button(root, "Đồng ý điều khoản").isDisabled());
                    anh(stage.getScene(), "khach-don-cho-duyet.png");
                    button(root, "Đồng ý điều khoản").fire();
                    var form = cuaSo("Đồng ý điều khoản").getScene().getRoot();
                    assertTrue(
                            form.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .contains(
                                                                            "Phí trả muộn: "
                                                                                    + vn.nhom.thuexe
                                                                                            .ui.Ui
                                                                                            .tien(
                                                                                                    BigDecimal
                                                                                                            .valueOf(
                                                                                                                    10000)))));
                    assertTrue(button(form, "Tôi xác nhận đồng ý").isDisabled());
                    ((CheckBox) form.lookup(".check-box")).setSelected(true);
                    assertTrue(button(form, "Tôi xác nhận đồng ý").isDisabled());
                    chonCachCoc(form, "Thanh toán tại cửa hàng khi nhận xe");
                    button(form, "Tôi xác nhận đồng ý").fire();
                    return 0;
                });
        doi(
                () ->
                        !dangMo("Đồng ý điều khoản")
                                && dangMo("Thanh toán cọc tại cửa hàng")
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    button(cuaSo("Thanh toán cọc tại cửa hàng").getScene().getRoot(), "Đóng")
                            .fire();
                    return 0;
                });
        assertEquals(
                "CUA_HANG",
                service.donThue(khach).stream()
                        .filter(d -> d.ma() == ma)
                        .findFirst()
                        .orElseThrow()
                        .phuongThucCoc());
        assertTrue(new QuyetToanService().xem(khach, ma).giaoDich().isEmpty());
        assertNotNull(
                service.donThue(khach).stream()
                        .filter(d -> d.ma() == ma)
                        .findFirst()
                        .orElseThrow()
                        .dongYDieuKhoan());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    assertTrue(button(root, "Đồng ý điều khoản").isDisabled());
                    button(root, "Hủy yêu cầu chờ duyệt").fire();
                    var form = cuaSo("Hủy yêu cầu #" + ma).getScene().getRoot();
                    nhap(form, "Lý do hủy", "Khách đổi kế hoạch trong kiểm thử");
                    button(form, "Xác nhận hủy yêu cầu").fire();
                    return 0;
                });
        doi(
                () ->
                        !dangMo("Hủy yêu cầu #" + ma)
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        assertEquals(
                "DA_HUY",
                service.donThue(khach).stream()
                        .filter(d -> d.ma() == ma)
                        .findFirst()
                        .orElseThrow()
                        .trangThai());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    assertTrue(button(root, "Hủy yêu cầu chờ duyệt").isDisabled());
                    chonMa((Parent) root, "Lọc trạng thái đơn của tôi", "Hoàn tất");
                    assertTrue(
                            ((ListView<?>) root.lookup("#don-cua-toi"))
                                    .getItems().stream()
                                            .allMatch(
                                                    o ->
                                                            ((DonThue) o)
                                                                    .trangThai()
                                                                    .equals("HOAN_TAT")));
                    chonMa((Parent) root, "Lọc trạng thái đơn của tôi", "Từ chối");
                    assertTrue(((ListView<?>) root.lookup("#don-cua-toi")).getItems().isEmpty());
                    assertTrue(button(root, "Biên bản / thanh toán").isDisabled());
                    anh(stage.getScene(), "khach-don-trong.png");
                    chonMa((Parent) root, "Lọc trạng thái đơn của tôi", "Tất cả");
                    stage.setWidth(stage.getWidth() + 900 - stage.getScene().getWidth());
                    stage.setHeight(stage.getHeight() + 650 - stage.getScene().getHeight());
                    return 0;
                });
        doi(() -> stage.getScene().getWidth() <= 902);
        fx(
                () -> {
                    anh(stage.getScene(), "khach-don-900.png");
                    return 0;
                });
    }

    private void kiemTraTacVuNenVaLoiKetNoi(Stage stage) throws Exception {
        var batDau = new CountDownLatch(1);
        var tiepTuc = new CountDownLatch(1);
        var callback = new java.util.concurrent.atomic.AtomicBoolean();
        var body = fx(() -> new javafx.scene.layout.VBox(new Label("Đang thử tác vụ")));
        var message = fx(() -> new Label());
        var dialog =
                fx(
                        () -> {
                            body.getChildren().add(message);
                            var d =
                                    vn.nhom.thuexe.ui.Ui.hopThoai(
                                            stage, "Kiểm tra cửa sổ đóng", body);
                            d.show();
                            vn.nhom.thuexe.ui.Ui.chay(
                                    body,
                                    message,
                                    () -> {
                                        batDau.countDown();
                                        if (!tiepTuc.await(10, TimeUnit.SECONDS)) {
                                            throw new IllegalStateException(
                                                    "Tác vụ kiểm thử hết thời gian");
                                        }
                                        return 1;
                                    },
                                    value -> callback.set(true));
                            return d;
                        });
        try {
            assertTrue(batDau.await(10, TimeUnit.SECONDS));
            fx(
                    () -> {
                        dialog.close();
                        return 0;
                    });
        } finally {
            tiepTuc.countDown();
        }
        doi(() -> !body.isDisabled());
        assertFalse(callback.get(), "Không gọi callback của cửa sổ đã đóng");

        var form =
                fx(
                        () -> {
                            var b = new javafx.scene.layout.VBox(message);
                            var d =
                                    vn.nhom.thuexe.ui.Ui.hopThoai(
                                            stage, "Kiểm tra khôi phục kết nối", b);
                            d.show();
                            return d;
                        });
        String cu = System.getProperty("app.db.config");
        try {
            System.setProperty("app.db.config", "target/khong-co-cau-hinh-ket-noi.properties");
            fx(
                    () -> {
                        vn.nhom.thuexe.ui.Ui.chay(
                                form.getDialogPane().getContent(),
                                message,
                                () -> new DatThueService().diaDiem(),
                                value -> fail("Không được nối bằng cấu hình thiếu"));
                        return 0;
                    });
            doi(() -> !form.getDialogPane().getContent().isDisabled());
            fx(
                    () -> {
                        assertTrue(message.getStyleClass().contains("error"));
                        assertFalse(message.getText().isBlank());
                        return 0;
                    });
        } finally {
            if (cu == null) {
                System.clearProperty("app.db.config");
            } else {
                System.setProperty("app.db.config", cu);
            }
        }
        var daNap = new java.util.concurrent.atomic.AtomicBoolean();
        fx(
                () -> {
                    vn.nhom.thuexe.ui.Ui.chay(
                            form.getDialogPane().getContent(),
                            message,
                            () -> new DatThueService().diaDiem(),
                            value -> daNap.set(!value.isEmpty()));
                    return 0;
                });
        doi(() -> !form.getDialogPane().getContent().isDisabled());
        assertTrue(daNap.get());
        fx(
                () -> {
                    assertFalse(message.getStyleClass().contains("error"));
                    form.close();
                    return 0;
                });
    }

    private void kiemTraLocDonNhanVien(Stage stage, long booking) throws Exception {
        fx(
                () -> {
                    tabs(stage).getSelectionModel().select(1);
                    button(tabs(stage).getTabs().get(1).getContent(), "Nạp lại").fire();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    nhap((Parent) root, "Tìm đơn thuê", "KHONG_CO_DON_NAY");
                    var list = (ListView<?>) root.lookup("#don-nhan-vien");
                    assertTrue(list.getItems().isEmpty());
                    nhap((Parent) root, "Tìm đơn thuê", Long.toString(booking));
                    assertTrue(
                            list.getItems().stream().anyMatch(o -> ((DonThue) o).ma() == booking));
                    anh(stage.getScene(), "nghiem-thu-loc-don.png");
                    nhap((Parent) root, "Tìm đơn thuê", "");
                    return 0;
                });
    }

    private void kiemTraLienHeTaiXe(Stage stage) throws Exception {
        var khach =
                new DangNhapService()
                        .dangNhap("verify_ui_customer", "Only-for-verification-2026".toCharArray());
        long booking = new GiaoNhanJdbcTest().tao(true, 1, 0, 1, khach.maHoSo());
        fx(
                () -> {
                    tabs(stage).getSelectionModel().select(1);
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var view =
                            (vn.nhom.thuexe.ui.DonCuaToiView)
                                    tabs(stage).getTabs().get(1).getContent();
                    view.moDon(booking);
                    view.nap();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    assertFalse(button(root, "Tài xế phụ trách").isDisabled());
                    button(root, "Tài xế phụ trách").fire();
                    return 0;
                });
        doi(() -> dangMo("Tài xế phụ trách · đơn #" + booking));
        fx(
                () -> {
                    var dialog = cuaSo("Tài xế phụ trách · đơn #" + booking);
                    assertTrue(
                            dialog.getScene().getRoot().lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .contains(
                                                                            "Tài xế thử giao nhận")
                                                            && l.getText().contains("0900")));
                    anh(dialog.getScene(), "nghiem-thu-tai-xe-phu-trach.png");
                    button(dialog.getScene().getRoot(), "Đóng").fire();
                    return 0;
                });
        khach.dangXuat();
    }

    private void chonCachCoc(Node root, String text) {
        ((RadioButton)
                        root.lookupAll(".radio-button").stream()
                                .filter(n -> n instanceof RadioButton r && text.equals(r.getText()))
                                .findFirst()
                                .orElseThrow())
                .fire();
    }

    private void kiemTraThanhToanCoc(Stage stage) throws Exception {
        var auth = new DangNhapService();
        var nv = auth.dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        var khach = auth.dangNhap("verify_ui_customer", "Only-for-verification-2026".toCharArray());
        var service = new DatThueService();
        var start = LocalDateTime.now().plusDays(20);
        var end = start.plusDays(1);
        var xe =
                service.timXe(start, end, false).stream()
                        .filter(x -> x.khaDung())
                        .findFirst()
                        .orElseThrow();
        var store =
                service.diaDiem().stream()
                        .filter(l -> l.trangThai().equals("HOAT_DONG"))
                        .findFirst()
                        .orElseThrow();
        long id =
                service.gui(
                        nv,
                        khach.maHoSo(),
                        java.util.List.of(xe.gia()),
                        start,
                        end,
                        false,
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.CUA_HANG,
                                store.ma(),
                                null,
                                "Khách giao diện",
                                "0900000000",
                                null),
                        null);
        service.deXuatDieuKhoan(
                nv,
                id,
                new QuyetToanService().xem(nv, id).don().phienBan(),
                BigDecimal.valueOf(100000),
                BigDecimal.valueOf(10000));
        fx(
                () -> {
                    tabs(stage).getSelectionModel().select(1);
                    var view =
                            (vn.nhom.thuexe.ui.DonCuaToiView)
                                    tabs(stage).getTabs().get(1).getContent();
                    view.moDon(id);
                    view.nap();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    button(tabs(stage).getTabs().get(1).getContent(), "Đồng ý điều khoản").fire();
                    var form = cuaSo("Đồng ý điều khoản").getScene().getRoot();
                    chonCachCoc(form, "Đặt cọc trực tuyến bằng chuyển khoản");
                    assertTrue(button(form, "Tôi xác nhận đồng ý").isDisabled());
                    ((CheckBox) form.lookup(".check-box")).setSelected(true);
                    button(form, "Tôi xác nhận đồng ý").fire();
                    return 0;
                });
        doi(
                () ->
                        dangMo("Hướng dẫn đặt cọc")
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        var k = new QuyetToanService().xem(khach, id);
        assertEquals("BANK_TRANSFER", k.don().phuongThucCoc());
        assertEquals("CHO_DUYET", k.don().trangThai());
        assertTrue(k.giaoDich().isEmpty());
        fx(
                () -> {
                    var root = cuaSo("Hướng dẫn đặt cọc").getScene().getRoot();
                    var qr =
                            (javafx.scene.image.ImageView)
                                    root.lookupAll("ImageView").stream().findFirst().orElseThrow();
                    assertNotNull(qr.getImage());
                    assertFalse(qr.getImage().isError());
                    assertTrue(
                            root.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .equals(
                                                                            "Nội dung cần nhập:"
                                                                                + " Tien coc thue"
                                                                                + " xe HD "
                                                                                    + id)));
                    anh(root.getScene(), "thanh-toan-coc-qr.png");
                    button(root, "Đóng").fire();
                    return 0;
                });
        var dialog =
                fx(
                        () -> {
                            var d =
                                    vn.nhom.thuexe.ui.Ui.hopThoai(
                                            stage,
                                            "Đối soát cọc chờ duyệt",
                                            new vn.nhom.thuexe.ui.XuLyDonView(nv, id));
                            d.show();
                            return d;
                        });
        Window finance = fx(() -> dialog.getDialogPane().getScene().getWindow());
        doi(() -> !button(finance.getScene().getRoot(), "Nạp lại đơn").isDisabled());
        ghiTienGiaoDien(finance, id, "COC", "50000", "BANK_TRANSFER");
        fx(
                () -> {
                    dialog.close();
                    button(tabs(stage).getTabs().get(1).getContent(), "Xem hướng dẫn chuyển khoản")
                            .fire();
                    return 0;
                });
        doi(
                () ->
                        dangMo("Hướng dẫn đặt cọc")
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = cuaSo("Hướng dẫn đặt cọc").getScene().getRoot();
                    assertTrue(
                            root.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .equals(
                                                                            "Cọc còn cần nộp theo"
                                                                                + " sổ đã đối soát:"
                                                                                + " "
                                                                                    + vn.nhom.thuexe
                                                                                            .ui.Ui
                                                                                            .tien(
                                                                                                    BigDecimal
                                                                                                            .valueOf(
                                                                                                                    50000)))));
                    button(root, "Đóng").fire();
                    return 0;
                });
        k = new QuyetToanService().xem(nv, id);
        new ThanhToanService()
                .ghiNhan(
                        nv,
                        id,
                        k.don().phienBan(),
                        new ThanhToanService.YeuCau(
                                java.util.UUID.randomUUID(),
                                "THU",
                                "COC",
                                "BANK_TRANSFER",
                                BigDecimal.valueOf(50000),
                                null,
                                "UI-" + id,
                                "Đã đối soát",
                                null,
                                true));
        fx(
                () -> {
                    button(tabs(stage).getTabs().get(1).getContent(), "Xem hướng dẫn chuyển khoản")
                            .fire();
                    return 0;
                });
        doi(
                () ->
                        dangMo("Tiền cọc đã đủ")
                                && !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    assertFalse(dangMo("Hướng dẫn đặt cọc"));
                    button(cuaSo("Tiền cọc đã đủ").getScene().getRoot(), "Đóng").fire();
                    return 0;
                });
        assertEquals("CHO_DUYET", new QuyetToanService().xem(khach, id).don().trangThai());
        service.ketThucChoDuyet(
                khach,
                id,
                new QuyetToanService().xem(khach, id).don().phienBan(),
                false,
                "Kết thúc luồng kiểm thử chuyển khoản");
        new QuyetToanService().chot(nv, id, new QuyetToanService().xem(nv, id).don().phienBan());
        new ThanhToanService()
                .ghiNhan(
                        nv,
                        id,
                        new QuyetToanService().xem(nv, id).don().phienBan(),
                        new ThanhToanService.YeuCau(
                                java.util.UUID.randomUUID(),
                                "HOAN",
                                "HOAN_DU",
                                "BANK_TRANSFER",
                                BigDecimal.valueOf(100000),
                                null,
                                "UI-HOAN-" + id,
                                "Hoàn sau hủy đơn",
                                null,
                                true));
    }

    private long taoDonGiaoDien() {
        var nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        long customer =
                doc(
                        c ->
                                danhSach(
                                                c,
                                                "SELECT CustomerID FROM dbo.ACCOUNT WHERE"
                                                        + " Username='verify_ui_customer'",
                                                r -> r.getLong(1))
                                        .getFirst());
        var k = new HoSoService().khachHang(nv, customer);
        new HoSoService()
                .luuKhach(
                        nv,
                        new KhachHang(
                                k.ma(),
                                k.hoTen(),
                                k.ngaySinh(),
                                k.dienThoai(),
                                k.email(),
                                k.diaChi(),
                                "000000000099",
                                k.trangThai(),
                                k.phienBan()));
        return new GiaoNhanJdbcTest().tao(false, 1, 100000, 1, customer);
    }

    private void chonMa(Parent root, String field, String value) {
        @SuppressWarnings("unchecked")
        var control =
                (ComboBox<String>)
                        root.lookupAll(".combo-box").stream()
                                .filter(n -> field.equals(n.getAccessibleText()))
                                .findFirst()
                                .orElseThrow();
        control.setValue(value);
    }

    private boolean dangMo(String title) {
        return Window.getWindows().stream()
                .anyMatch(w -> w.isShowing() && w instanceof Stage s && s.getTitle().equals(title));
    }

    private void ghiTienGiaoDien(Window finance, long booking, String purpose, String amount)
            throws Exception {
        ghiTienGiaoDien(finance, booking, purpose, amount, null);
    }

    private void ghiTienGiaoDien(
            Window finance, long booking, String purpose, String amount, String method)
            throws Exception {
        String title = "Ghi thu / hoàn · đơn #" + booking;
        fx(
                () -> {
                    button(finance.getScene().getRoot(), "Ghi thu / hoàn").fire();
                    var root = cuaSo(title).getScene().getRoot();
                    chonMa(root, "Mục đích", purpose);
                    if (method != null) {
                        chonMa(root, "Phương thức", method);
                        nhap(root, "Mã đối chiếu (có thể trống)", "UI-COC-" + booking);
                    }
                    if (amount != null) {
                        nhap(root, "Số tiền (VND)", amount);
                    }
                    ((CheckBox)
                                    root.lookupAll(".check-box").stream()
                                            .filter(
                                                    n ->
                                                            "Xác nhận thực tế"
                                                                    .equals(n.getAccessibleText()))
                                            .findFirst()
                                            .orElseThrow())
                            .setSelected(true);
                    button(root, "Ghi nhận tiền thực tế").fire();
                    return 0;
                });
        doi(
                () ->
                        !dangMo(title)
                                && !button(finance.getScene().getRoot(), "Nạp lại đơn")
                                        .isDisabled());
    }

    private void bienBanGiaoDien(Window finance, boolean giao) throws Exception {
        fx(
                () -> {
                    button(finance.getScene().getRoot(), giao ? "Giao xe" : "Nhận lại xe").fire();
                    return 0;
                });
        String prefix = giao ? "Giao xe · " : "Nhận lại xe · ";
        doi(
                () ->
                        Window.getWindows().stream()
                                .anyMatch(
                                        w ->
                                                w.isShowing()
                                                        && w instanceof Stage s
                                                        && s.getTitle().startsWith(prefix)));
        Window dialog =
                fx(
                        () ->
                                Window.getWindows().stream()
                                        .filter(
                                                w ->
                                                        w.isShowing()
                                                                && w instanceof Stage s
                                                                && s.getTitle().startsWith(prefix))
                                        .findFirst()
                                        .orElseThrow());
        fx(
                () -> {
                    var root = dialog.getScene().getRoot();
                    nhap(root, "Số km", giao ? "1000" : "1100");
                    nhap(root, "Tình trạng xe", "Bình thường, đã kiểm tra cùng khách");
                    nhap(root, "Ghi chú / thỏa thuận", "Khách đồng ý giữ giá và giờ trả đã chốt");
                    if (giao) {
                        ((CheckBox)
                                        root.lookupAll(".check-box").stream()
                                                .filter(
                                                        n ->
                                                                "Giao trễ"
                                                                        .equals(
                                                                                n
                                                                                        .getAccessibleText()))
                                                .findFirst()
                                                .orElseThrow())
                                .setSelected(true);
                    } else {
                        nhap(
                                root,
                                "Địa chỉ thực tế",
                                "12 đường kiểm thử, nơi nhân viên tới nhận xe");
                    }
                    button(root, "Lưu biên bản").fire();
                    return 0;
                });
        doi(
                () ->
                        !dialog.isShowing()
                                && !button(finance.getScene().getRoot(), "Nạp lại đơn")
                                        .isDisabled());
    }

    private void kiemTraThuGiaoNhan(Stage stage, long booking) throws Exception {
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    button(root, "Nạp lại").fire();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    @SuppressWarnings("unchecked")
                    var list = (ListView<DonThue>) root.lookup("#don-nhan-vien");
                    list.getSelectionModel()
                            .select(
                                    list.getItems().stream()
                                            .filter(b -> b.ma() == booking)
                                            .findFirst()
                                            .orElseThrow());
                    button(root, "Giao nhận / thu hoàn").fire();
                    return 0;
                });
        Window finance = fx(() -> cuaSo("Giao nhận / thu hoàn · đơn #" + booking));
        doi(() -> !button(finance.getScene().getRoot(), "Nạp lại đơn").isDisabled());
        ghiTienGiaoDien(finance, booking, "COC", "100000");
        ghiTienGiaoDien(finance, booking, "THANH_TOAN", null);
        bienBanGiaoDien(finance, true);
        bienBanGiaoDien(finance, false);
        fx(
                () -> {
                    anh(finance.getScene(), "quyet-toan-tam-tinh.png");
                    Platform.runLater(
                            () -> button(finance.getScene().getRoot(), "Chốt quyết toán").fire());
                    return 0;
                });
        fx(
                () -> {
                    var alert =
                            Window.getWindows().stream()
                                    .filter(
                                            w ->
                                                    w.isShowing()
                                                            && w != stage
                                                            && w != finance
                                                            && w
                                                                    .getScene()
                                                                    .getRoot()
                                                                    .lookupAll(".button")
                                                                    .stream()
                                                                    .anyMatch(
                                                                            n ->
                                                                                    n
                                                                                                    instanceof
                                                                                                    Button
                                                                                                                    b
                                                                                            && b.getText()
                                                                                                    .equals(
                                                                                                            "OK")))
                                    .findFirst()
                                    .orElseThrow();
                    button(alert.getScene().getRoot(), "OK").fire();
                    return 0;
                });
        doi(
                () ->
                        !button(finance.getScene().getRoot(), "Nạp lại đơn").isDisabled()
                                && finance.getScene().getRoot().lookupAll(".label").stream()
                                        .anyMatch(
                                                n ->
                                                        n instanceof Label l
                                                                && l.getText()
                                                                        .contains("Đã chốt:")));
        ghiTienGiaoDien(finance, booking, "HOAN_DU", null);
        var nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        var result = new QuyetToanService().xem(nv, booking);
        assertEquals("HOAN_TAT", result.don().trangThai());
        assertEquals(3, result.giaoDich().size());
        assertEquals(2, result.bienBan().size());
        assertEquals(0, result.conPhaiThu().signum());
        fx(
                () -> {
                    for (String action :
                            java.util.List.of(
                                    "Giao xe",
                                    "Nhận lại xe",
                                    "Chốt quyết toán",
                                    "Ghi thu / hoàn")) {
                        assertTrue(button(finance.getScene().getRoot(), action).isDisabled());
                    }
                    return 0;
                });
        fx(
                () -> {
                    anh(finance.getScene(), "quyet-toan-nhan-vien.png");
                    finance.setWidth(900);
                    finance.setHeight(650);
                    return 0;
                });
        doi(() -> finance.getScene().getWidth() < 950 && finance.getScene().getHeight() < 670);
        fx(
                () -> {
                    finance.getScene().getRoot().applyCss();
                    finance.getScene().getRoot().layout();
                    anh(finance.getScene(), "quyet-toan-900.png");
                    finance.setWidth(1080);
                    finance.setHeight(760);
                    return 0;
                });
        doi(() -> finance.getScene().getWidth() > 1000);
        fx(
                () -> {
                    ((TabPane) finance.getScene().getRoot().lookup(".tab-pane"))
                            .getSelectionModel()
                            .select(2);
                    anh(finance.getScene(), "so-thu-hoan.png");
                    button(finance.getScene().getRoot(), "Đóng").fire();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    button(tabs(stage).getTabs().get(1).getContent(), "Báo cáo thu / hoàn").fire();
                    return 0;
                });
        doi(
                () ->
                        !button(cuaSo("Báo cáo thu / hoàn").getScene().getRoot(), "Xem báo cáo")
                                .isDisabled());
        fx(
                () -> {
                    var report = cuaSo("Báo cáo thu / hoàn");
                    chonMa(report.getScene().getRoot(), "Trạng thái đơn hiện tại", "CHO_DUYET");
                    button(report.getScene().getRoot(), "Xem báo cáo").fire();
                    return 0;
                });
        doi(
                () ->
                        !button(cuaSo("Báo cáo thu / hoàn").getScene().getRoot(), "Xem báo cáo")
                                .isDisabled());
        fx(
                () -> {
                    var report = cuaSo("Báo cáo thu / hoàn");
                    assertTrue(
                            ((TextArea) report.getScene().getRoot().lookup(".text-area"))
                                    .getText()
                                    .contains(
                                            "Tổng thu: "
                                                    + vn.nhom.thuexe.ui.Ui.tien(BigDecimal.ZERO)));
                    chonMa(report.getScene().getRoot(), "Trạng thái đơn hiện tại", "ALL");
                    button(report.getScene().getRoot(), "Xem báo cáo").fire();
                    return 0;
                });
        doi(
                () ->
                        !button(cuaSo("Báo cáo thu / hoàn").getScene().getRoot(), "Xem báo cáo")
                                .isDisabled());
        fx(
                () -> {
                    var report = cuaSo("Báo cáo thu / hoàn");
                    assertTrue(
                            ((TextArea) report.getScene().getRoot().lookup(".text-area"))
                                    .getText()
                                    .contains("Thu ròng:"));
                    anh(report.getScene(), "bao-cao-thu-hoan.png");
                    button(report.getScene().getRoot(), "Đóng").fire();
                    return 0;
                });
    }

    private void kiemTraKhachXemBienBan(Stage stage, long booking) throws Exception {
        fx(
                () -> {
                    tabs(stage).getSelectionModel().select(1);
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
        fx(
                () -> {
                    var root = tabs(stage).getTabs().get(1).getContent();
                    @SuppressWarnings("unchecked")
                    var list = (ListView<DonThue>) root.lookup("#don-cua-toi");
                    list.getSelectionModel()
                            .select(
                                    list.getItems().stream()
                                            .filter(d -> d.ma() == booking)
                                            .findFirst()
                                            .orElseThrow());
                    button(root, "Biên bản / thanh toán").fire();
                    return 0;
                });
        Window finance = fx(() -> cuaSo("Biên bản / thanh toán · đơn #" + booking));
        doi(() -> !button(finance.getScene().getRoot(), "Nạp lại đơn").isDisabled());
        fx(
                () -> {
                    assertTrue(
                            finance.getScene().getRoot().lookupAll(".button").stream()
                                    .noneMatch(
                                            n ->
                                                    n instanceof Button b
                                                            && java.util.List.of(
                                                                            "Giao xe",
                                                                            "Nhận lại xe",
                                                                            "Ghi thu / hoàn",
                                                                            "Chốt quyết toán")
                                                                    .contains(b.getText())));
                    anh(finance.getScene(), "quyet-toan-khach.png");
                    button(finance.getScene().getRoot(), "Đóng").fire();
                    return 0;
                });
        doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
    }

    private TabPane tabs(Stage stage) {
        return (TabPane) stage.getScene().getRoot().lookup(".tab-pane");
    }

    private Window cuaSo(String title) {
        return Window.getWindows().stream()
                .filter(w -> w.isShowing() && w instanceof Stage s && s.getTitle().equals(title))
                .findFirst()
                .orElseThrow();
    }

    private void nhap(Parent root, String name, String value) {
        ((TextInputControl)
                        root.lookupAll(".text-input").stream()
                                .filter(n -> name.equals(n.getAccessibleText()))
                                .findFirst()
                                .orElseThrow())
                .setText(value);
    }

    @SuppressWarnings("unchecked")
    private ListView<vn.nhom.thuexe.model.PhienBanXe> danhSachXe(Stage stage) {
        return (ListView<vn.nhom.thuexe.model.PhienBanXe>)
                tabs(stage).getTabs().getFirst().getContent().lookupAll(".list-view").stream()
                        .filter(n -> "Danh sách xe quản lý".equals(n.getAccessibleText()))
                        .findFirst()
                        .orElseThrow();
    }

    @SuppressWarnings("unchecked")
    private ListView<vn.nhom.thuexe.repository.BieuGiaRepository.BanGia> danhSachGia() {
        return (ListView<vn.nhom.thuexe.repository.BieuGiaRepository.BanGia>)
                cuaSo("Biểu giá theo phiên bản").getScene().getRoot().lookup(".list-view");
    }

    private String kiemTraXeVaBieuGia(Stage stage) throws Exception {
        String plate = "UI-" + java.util.UUID.randomUUID().toString().substring(0, 8);
        fx(
                () -> {
                    button(stage.getScene().getRoot(), "Thêm xe").fire();
                    var form = cuaSo("Thêm xe").getScene().getRoot();
                    nhap(form, "Biển số", plate);
                    nhap(form, "Hãng", "Toyota");
                    nhap(form, "Dòng xe", "Vios kiểm thử");
                    nhap(form, "Năm sản xuất", "2024");
                    nhap(form, "Màu", "Trắng");
                    button(form, "Lưu xe").fire();
                    return 0;
                });
        doi(
                () ->
                        !danhSachXe(stage).isDisabled()
                                && danhSachXe(stage).getItems().stream()
                                        .anyMatch(x -> x.xe().getBienSo().equals(plate)));
        fx(
                () -> {
                    var list = danhSachXe(stage);
                    list.getSelectionModel()
                            .select(
                                    list.getItems().stream()
                                            .filter(x -> x.xe().getBienSo().equals(plate))
                                            .findFirst()
                                            .orElseThrow());
                    button(stage.getScene().getRoot(), "Sửa xe").fire();
                    var form = cuaSo("Sửa xe").getScene().getRoot();
                    nhap(form, "Màu", "Xanh");
                    nhap(form, "Số chỗ ô tô", "7");
                    button(form, "Lưu xe").fire();
                    return 0;
                });
        doi(
                () ->
                        !danhSachXe(stage).isDisabled()
                                && danhSachXe(stage).getItems().stream()
                                        .anyMatch(
                                                x ->
                                                        x.xe().getBienSo().equals(plate)
                                                                && x.xe().getMauSac().equals("Xanh")
                                                                && ((vn.nhom.thuexe.model.OTo)
                                                                                        x.xe())
                                                                                .getSoCho()
                                                                        == 7));
        fx(
                () -> {
                    var root = tabs(stage).getTabs().getFirst().getContent();
                    ((TextField) root.lookup(".text-field")).setText(plate);
                    assertEquals(1, danhSachXe(stage).getItems().size());
                    danhSachXe(stage).getSelectionModel().selectFirst();
                    @SuppressWarnings("unchecked")
                    var loai =
                            (ComboBox<String>)
                                    root.lookupAll(".combo-box").stream()
                                            .filter(
                                                    n ->
                                                            "Lọc loại xe"
                                                                    .equals(n.getAccessibleText()))
                                            .findFirst()
                                            .orElseThrow();
                    @SuppressWarnings("unchecked")
                    var state =
                            (ComboBox<String>)
                                    root.lookupAll(".combo-box").stream()
                                            .filter(
                                                    n ->
                                                            "Lọc tình trạng xe"
                                                                    .equals(n.getAccessibleText()))
                                            .findFirst()
                                            .orElseThrow();
                    loai.setValue("Xe máy");
                    assertTrue(danhSachXe(stage).getItems().isEmpty());
                    assertNull(danhSachXe(stage).getSelectionModel().getSelectedItem());
                    loai.setValue("Ô tô");
                    assertEquals(1, danhSachXe(stage).getItems().size());
                    state.setValue("Bảo trì");
                    assertTrue(danhSachXe(stage).getItems().isEmpty());
                    state.setValue("Sẵn sàng");
                    assertEquals(1, danhSachXe(stage).getItems().size());
                    anh(stage.getScene(), "quan-ly-xe-bo-loc.png");
                    button(root, "Xóa bộ lọc").fire();
                    assertEquals("", ((TextField) root.lookup(".text-field")).getText());
                    assertEquals("Tất cả loại xe", loai.getValue());
                    assertEquals("Tất cả tình trạng", state.getValue());
                    danhSachXe(stage)
                            .getSelectionModel()
                            .select(
                                    danhSachXe(stage).getItems().stream()
                                            .filter(x -> x.xe().getBienSo().equals(plate))
                                            .findFirst()
                                            .orElseThrow());
                    button(stage.getScene().getRoot(), "Biểu giá").fire();
                    return 0;
                });
        doi(
                () ->
                        !button(
                                        cuaSo("Biểu giá theo phiên bản").getScene().getRoot(),
                                        "Tạo bản nháp")
                                .isDisabled());
        fx(
                () -> {
                    button(cuaSo("Biểu giá theo phiên bản").getScene().getRoot(), "Tạo bản nháp")
                            .fire();
                    var form = cuaSo("Soạn biểu giá").getScene().getRoot();
                    nhap(
                            form,
                            "Hiệu lực từ (yyyy-MM-ddTHH:mm)",
                            java.time.LocalDateTime.now().minusSeconds(5).withNano(0).toString());
                    ((TextArea) form.lookup(".text-area")).setText("1,3,500000\n4,*,450000");
                    button(form, "Lưu bản nháp").fire();
                    return 0;
                });
        doi(() -> !danhSachGia().isDisabled() && danhSachGia().getItems().size() == 1);
        fx(
                () -> {
                    assertEquals(
                            vn.nhom.thuexe.model.enums.TrangThaiBieuGia.DANG_SOAN,
                            danhSachGia().getItems().getFirst().gia().getTrangThai());
                    danhSachGia().getSelectionModel().selectFirst();
                    button(cuaSo("Biểu giá theo phiên bản").getScene().getRoot(), "Công bố").fire();
                    button(cuaSo("Công bố biểu giá").getScene().getRoot(), "Xác nhận công bố")
                            .fire();
                    return 0;
                });
        doi(
                () ->
                        !danhSachGia().isDisabled()
                                && danhSachGia().getItems().getFirst().gia().getTrangThai()
                                        == vn.nhom.thuexe.model.enums.TrangThaiBieuGia.DA_CONG_BO);
        fx(
                () -> {
                    danhSachGia().applyCss();
                    danhSachGia().layout();
                    assertTrue(
                            danhSachGia().lookupAll(".list-cell").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof ListCell<?> c
                                                            && c.getText() != null
                                                            && c.getText().contains("Đã công bố")));
                    danhSachGia().getSelectionModel().selectFirst();
                    anh(cuaSo("Biểu giá theo phiên bản").getScene(), "nghiem-thu-bieu-gia.png");
                    cuaSo("Biểu giá theo phiên bản").hide();
                    ((TextField)
                                    tabs(stage)
                                            .getTabs()
                                            .getFirst()
                                            .getContent()
                                            .lookup(".text-field"))
                            .clear();
                    return 0;
                });
        return plate;
    }

    private void kiemTraDanhMuc(Stage stage, String bienSo) throws Exception {
        fx(
                () -> {
                    var root = tabs(stage).getTabs().getFirst().getContent();
                    ((TextField)
                                    root.lookupAll(".text-field").stream()
                                            .filter(
                                                    n ->
                                                            n instanceof TextField t
                                                                    && "Tên xe hoặc biển số"
                                                                            .equals(
                                                                                    t
                                                                                            .getPromptText()))
                                            .findFirst()
                                            .orElseThrow())
                            .setText(bienSo);
                    assertEquals(
                            1,
                            root.lookupAll(".check-box").stream()
                                    .filter(
                                            n ->
                                                    n instanceof CheckBox c
                                                            && c.getText().equals("Chọn thuê"))
                                    .count());
                    assertTrue(
                            root.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText().contains("7 chỗ")));
                    @SuppressWarnings("unchecked")
                    var loai = (ComboBox<String>) root.lookup(".combo-box");
                    loai.setValue("Xe máy");
                    assertTrue(
                            root.lookupAll(".check-box").stream()
                                    .noneMatch(
                                            n ->
                                                    n instanceof CheckBox c
                                                            && c.getText().equals("Chọn thuê")));
                    loai.setValue("Ô tô");
                    @SuppressWarnings("unchecked")
                    var cho = (Spinner<Integer>) root.lookup(".spinner");
                    cho.getValueFactory().setValue(8);
                    assertTrue(
                            root.lookupAll(".check-box").stream()
                                    .noneMatch(
                                            n ->
                                                    n instanceof CheckBox c
                                                            && c.getText().equals("Chọn thuê")));
                    cho.getValueFactory().setValue(7);
                    assertTrue(
                            root.lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText()
                                                                    .contains(
                                                                            vn.nhom.thuexe.ui.Ui
                                                                                    .tien(
                                                                                            new java
                                                                                                    .math
                                                                                                    .BigDecimal(
                                                                                                    "500000")))));
                    button(root, "Chi tiết").fire();
                    var detail = cuaSo("Thông tin xe");
                    assertTrue(
                            detail.getScene().getRoot().lookupAll(".label").stream()
                                    .anyMatch(
                                            n ->
                                                    n instanceof Label l
                                                            && l.getText().contains(bienSo)
                                                            && l.getText().contains("Xanh")));
                    anh(detail.getScene(), "nghiem-thu-chi-tiet-xe.png");
                    detail.hide();
                    anh(stage.getScene(), "nghiem-thu-danh-muc.png");
                    return 0;
                });
    }

    private void kiemTraChonKhach(Stage stage) throws Exception {
        var service = new vn.nhom.thuexe.service.HoSoService();
        var nv =
                new vn.nhom.thuexe.service.DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        for (int i = 1; i <= 3; i++) {
            service.luuKhach(
                    nv,
                    new vn.nhom.thuexe.model.KhachHang(
                            0,
                            "Nguyễn Khách Trùng",
                            null,
                            "0900111222",
                            null,
                            null,
                            "00000000001" + i,
                            i == 3
                                    ? vn.nhom.thuexe.model.KhachHang.TrangThai.NGUNG_SU_DUNG
                                    : vn.nhom.thuexe.model.KhachHang.TrangThai.HOAT_DONG,
                            null));
        }
        var khach = service.khachHang(nv);
        var picker = fx(() -> new vn.nhom.thuexe.ui.ChonKhachForm(nv, khach));
        var dialog =
                fx(
                        () -> {
                            var d =
                                    vn.nhom.thuexe.ui.Ui.hopThoai(
                                            stage, "Chọn khách kiểm thử", picker);
                            d.show();
                            return d;
                        });
        fx(
                () -> {
                    var text =
                            (TextField)
                                    picker.lookupAll(".text-field").stream()
                                            .filter(
                                                    n ->
                                                            "Tìm khách hàng"
                                                                    .equals(n.getAccessibleText()))
                                            .findFirst()
                                            .orElseThrow();
                    @SuppressWarnings("unchecked")
                    var list =
                            (ListView<vn.nhom.thuexe.model.KhachHang>) picker.lookup(".list-view");
                    assertNull(picker.daChon());
                    text.setText("nguyen khach trung");
                    assertEquals(2, list.getItems().size());
                    list.getSelectionModel().selectFirst();
                    assertNotNull(picker.daChon());
                    text.setText("0900111222");
                    assertNull(picker.daChon());
                    assertEquals(2, list.getItems().size());
                    text.setText("000000000012");
                    assertEquals(1, list.getItems().size());
                    list.getSelectionModel().selectFirst();
                    assertEquals("000000000012", picker.daChon().cccd());
                    text.setText("khong ton tai");
                    assertNull(picker.daChon());
                    assertTrue(list.getItems().isEmpty());
                    button(picker, "Thêm khách mới").fire();
                    return 0;
                });
        fx(
                () -> {
                    var form =
                            Window.getWindows().stream()
                                    .filter(
                                            w ->
                                                    w.isShowing()
                                                            && w instanceof Stage s
                                                            && s.getTitle()
                                                                    .equals("Hồ sơ khách hàng"))
                                    .findFirst()
                                    .orElseThrow();
                    for (var n : form.getScene().getRoot().lookupAll(".text-field")) {
                        if (n instanceof TextField t) {
                            if ("Họ tên".equals(t.getAccessibleText())) {
                                t.setText("Khách thêm ngay khi lập đơn");
                            }
                            if ("Điện thoại".equals(t.getAccessibleText())) {
                                t.setText("0900333444");
                            }
                            if ("CCCD".equals(t.getAccessibleText())) {
                                t.setText("000000000014");
                            }
                        }
                    }
                    button(form.getScene().getRoot(), "Lưu hồ sơ").fire();
                    return 0;
                });
        doi(
                () ->
                        picker.daChon() != null
                                && picker.daChon().hoTen().equals("Khách thêm ngay khi lập đơn"));
        long id = fx(() -> picker.daChon().ma());
        assertEquals(
                0,
                vn.nhom.thuexe.repository.Database.doc(
                                c ->
                                        vn.nhom.thuexe.repository.Database.danhSach(
                                                        c,
                                                        "SELECT COUNT(*) FROM dbo.ACCOUNT WHERE"
                                                                + " CustomerID=?",
                                                        r -> r.getInt(1),
                                                        id)
                                                .getFirst())
                        .intValue());
        fx(
                () -> {
                    anh(dialog.getDialogPane().getScene(), "chon-khach-lap-don.png");
                    dialog.close();
                    return 0;
                });
    }

    private void kiemTraFormNhanXe(Stage stage) throws Exception {
        var form =
                new vn.nhom.thuexe.ui.NhanXeForm(
                        java.util.List.of(
                                new vn.nhom.thuexe.service.DatThueService.DiaDiem(
                                        1,
                                        "Cửa hàng kiểm thử",
                                        "12 đường A, phường B, thành phố C",
                                        null,
                                        "HOAT_DONG")),
                        "Người nhận kiểm thử",
                        "0900000000");
        var d = vn.nhom.thuexe.ui.Ui.hopThoai(stage, "Thông tin nhận xe", form);
        d.show();
        assertEquals(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.CUA_HANG, form.doc().cachNhan());
        var address = (TextArea) form.lookupAll(".text-area").stream().findFirst().orElseThrow();
        assertFalse(address.isEditable());
        anh(d.getDialogPane().getScene(), "nhan-xe-cua-hang.png");
        @SuppressWarnings("unchecked")
        var cach =
                (ComboBox<vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan>)
                        form.lookupAll(".combo-box").stream()
                                .filter(n -> "Cách nhận xe".equals(n.getAccessibleText()))
                                .findFirst()
                                .orElseThrow();
        cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.GIAO_TAN_NOI);
        assertTrue(address.isEditable());
        assertThrows(IllegalArgumentException.class, form::doc);
        address.setText("34 đường D, phường E, thành phố F");
        assertNull(form.doc().maCuaHang());
        assertTrue(
                form.lookupAll(".label").stream()
                        .noneMatch(n -> n instanceof Label l && l.getText().equals("Nơi trả")));
        anh(d.getDialogPane().getScene(), "nhan-xe-tan-noi.png");
        cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.CUA_HANG);
        cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.GIAO_TAN_NOI);
        assertEquals("34 đường D, phường E, thành phố F", form.doc().diaChi());
        d.close();
    }
}
