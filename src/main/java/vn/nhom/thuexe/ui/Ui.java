package vn.nhom.thuexe.ui;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class Ui {
    private Ui() {}

    public static String tien(BigDecimal value) {
        var format = java.text.NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }

    public static Label nhan(String text) {
        var l = new Label(text);
        l.setWrapText(true);
        return l;
    }

    public static Button nut(String text, Runnable action) {
        var b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    public static String ten(Enum<?> e) {
        if (e == null) {
            return "";
        }
        return switch (e.name()) {
            case "SAN_SANG" -> "Sẵn sàng";
            case "BAO_TRI" -> "Bảo trì";
            case "NGUNG_PHUC_VU" -> "Ngừng phục vụ";
            case "XANG" -> "Xăng";
            case "DIEN" -> "Điện";
            case "DANG_SOAN" -> "Đang soạn";
            case "DA_CONG_BO" -> "Đã công bố";
            case "HOAT_DONG" -> "Hoạt động";
            case "NGUNG_SU_DUNG" -> "Ngừng sử dụng";
            case "DANG_LAM" -> "Đang làm";
            case "NGHI_VIEC" -> "Nghỉ việc";
            case "CUA_HANG" -> "Tại cửa hàng";
            case "GIAO_TAN_NOI" -> "Giao tận nơi";
            default -> e.name();
        };
    }

    public static String trangThaiDon(String s) {
        return switch (s) {
            case "CHO_DUYET" -> "Chờ duyệt";
            case "DA_XAC_NHAN" -> "Đã xác nhận";
            case "DA_HUY" -> "Đã hủy";
            case "TU_CHOI" -> "Từ chối";
            case "DANG_THUE" -> "Đang thuê";
            case "DA_TRA_XE" -> "Đã trả xe";
            case "HOAN_TAT" -> "Hoàn tất";
            default -> s;
        };
    }

    public static String tenMa(String code) {
        return switch (code) {
            case "CHUA_GIAO" -> "Chưa giao";
            case "DANG_THUE" -> "Đang thuê";
            case "DA_TRA" -> "Đã trả";
            case "HUY_CHUA_GIAO" -> "Hủy trước giao";
            case "GIAO" -> "Giao xe";
            case "NHAN" -> "Nhận lại xe";
            case "THU" -> "Thu";
            case "HOAN" -> "Hoàn";
            case "COC" -> "Cọc";
            case "THANH_TOAN" -> "Thanh toán";
            case "HOAN_DU" -> "Hoàn dư";
            case "DIEU_CHINH" -> "Điều chỉnh";
            case "CASH" -> "Tiền mặt";
            case "BANK_TRANSFER" -> "Chuyển khoản";
            case "MUON" -> "Trả muộn";
            case "HU_HONG" -> "Hư hỏng";
            case "NHIEN_LIEU" -> "Nhiên liệu";
            case "KHAC" -> "Khác";
            default -> code;
        };
    }

    public static String ngayGio(LocalDateTime value) {
        return value == null
                ? "chưa có"
                : java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss").format(value);
    }

    public static <T> void chay(Node owner, Label message, Callable<T> job, Consumer<T> done) {
        var scene = owner.getScene();
        owner.setDisable(true);
        message.setText("Đang xử lý…");
        message.getStyleClass().remove("error");
        Task<T> task =
                new Task<>() {
                    @Override
                    protected T call() throws Exception {
                        return job.call();
                    }
                };
        task.setOnSucceeded(
                e -> {
                    owner.setDisable(false);
                    if (conHienThi(owner, scene)) {
                        message.setText("");
                        done.accept(task.getValue());
                    }
                });
        task.setOnFailed(
                e -> {
                    owner.setDisable(false);
                    if (conHienThi(owner, scene)) {
                        loi(message, task.getException());
                    }
                });
        var thread = new Thread(task, "database-ui");
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean conHienThi(Node owner, Scene scene) {
        return scene != null
                && owner.getScene() == scene
                && scene.getWindow() != null
                && scene.getWindow().isShowing()
                && scene.getWindow().getScene() == scene;
    }

    public static void thu(Label message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            loi(message, ex);
        }
    }

    public static void loi(Label label, Throwable ex) {
        label.setText(
                ex.getMessage() == null
                        ? "Không thể thực hiện thao tác. Vui lòng nạp lại dữ liệu và thử lại."
                        : ex.getMessage());
        if (!label.getStyleClass().contains("error")) {
            label.getStyleClass().add("error");
        }
    }

    public static ScrollPane cuon(Node content) {
        var s = new ScrollPane(content);
        s.setFitToWidth(true);
        return s;
    }

    public static Dialog<Void> hopThoai(Window owner, String title, Node content) {
        var d = new Dialog<Void>();
        d.initOwner(owner);
        d.setTitle(title);
        d.getDialogPane().setContent(content);
        d.getDialogPane()
                .getButtonTypes()
                .add(new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        d.getDialogPane().setPrefWidth(660);
        d.setResizable(true);
        d.getDialogPane()
                .getStylesheets()
                .add(Ui.class.getResource("/vn/nhom/thuexe/css/ung-dung.css").toExternalForm());
        return d;
    }

    public static class Form extends GridPane {
        private final Map<String, Node> fields = new LinkedHashMap<>();

        public Form() {
            setHgap(18);
            setVgap(12);
            setPadding(new Insets(20));
        }

        public <T extends Node> T them(String name, T n) {
            var label = nhan(name);
            label.setLabelFor(n);
            n.setAccessibleText(name);
            addRow(getRowCount(), label, n);
            fields.put(name, n);
            if (n instanceof Region r) {
                r.setMaxWidth(Double.MAX_VALUE);
                GridPane.setHgrow(r, Priority.ALWAYS);
            }
            return n;
        }

        public TextField chu(String name, Object value) {
            return them(name, new TextField(value == null ? "" : value.toString()));
        }

        public PasswordField matKhau(String name) {
            return them(name, new PasswordField());
        }

        public DatePicker ngay(String name, LocalDate value) {
            var p = new DatePicker(value);
            var format =
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
                            .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            p.setConverter(
                    new javafx.util.StringConverter<>() {
                        @Override
                        public String toString(LocalDate d) {
                            return d == null ? "" : format.format(d);
                        }

                        @Override
                        public LocalDate fromString(String s) {
                            return s == null || s.isBlank()
                                    ? null
                                    : LocalDate.parse(s.strip(), format);
                        }
                    });
            p.getEditor().setText(value == null ? "" : format.format(value));
            p.setPromptText("dd/MM/yyyy");
            return them(name, p);
        }

        public <T> ComboBox<T> chon(String name, List<T> values, T selected) {
            var b = new ComboBox<T>(javafx.collections.FXCollections.observableArrayList(values));
            b.setValue(selected);
            b.setConverter(
                    new javafx.util.StringConverter<>() {
                        @Override
                        public String toString(T v) {
                            return v instanceof Enum<?> e ? ten(e) : Objects.toString(v, "");
                        }

                        @Override
                        public T fromString(String s) {
                            throw new UnsupportedOperationException();
                        }
                    });
            return them(name, b);
        }

        public String chu(String name) {
            return ((TextInputControl) fields.get(name)).getText();
        }

        public void hienTruong(String name, boolean show) {
            var field = fields.get(name);
            field.setVisible(show);
            field.setManaged(show);
            for (var n : getChildren()) {
                if (n instanceof Label l && l.getLabelFor() == field) {
                    l.setVisible(show);
                    l.setManaged(show);
                }
            }
        }

        public LocalDate ngay(String name) {
            var p = (DatePicker) fields.get(name);
            try {
                p.commitValue();
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(name + " không hợp lệ");
            }
            return p.getValue();
        }

        public BigDecimal so(String name) {
            try {
                return new BigDecimal(chu(name).strip());
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(name + ": nhập số, dùng dấu chấm cho phần lẻ");
            }
        }

        public int nguyen(String name) {
            try {
                return Integer.parseInt(chu(name).strip());
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(name + " phải là số nguyên");
            }
        }

        public Double soThucTrong(String name) {
            if (chu(name).isBlank()) {
                return null;
            }
            try {
                return Double.valueOf(chu(name).strip());
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(name + " phải là số");
            }
        }

        public Integer soNguyenTrong(String name) {
            return chu(name).isBlank() ? null : nguyen(name);
        }

        public LocalDateTime thoiDiem(String name, boolean trong) {
            if (trong && chu(name).isBlank()) {
                return null;
            }
            try {
                return LocalDateTime.parse(chu(name).strip());
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException(
                        name + ": nhập yyyy-MM-ddTHH:mm (ví dụ 2026-12-01T09:00)");
            }
        }
    }
}
