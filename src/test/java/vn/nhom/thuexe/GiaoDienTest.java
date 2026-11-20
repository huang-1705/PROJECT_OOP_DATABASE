package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.*;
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
            fx(
                    () -> {
                        tabs(stage).getSelectionModel().select(1);
                        return 0;
                    });
            doi(() -> !tabs(stage).getTabs().get(1).getContent().isDisabled());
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
