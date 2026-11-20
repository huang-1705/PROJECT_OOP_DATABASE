package vn.nhom.thuexe.tools;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.repository.XeRepository;

import java.util.List;
import java.util.Locale;

public class DemoXeDatabase {
    public static void main(String[] args) {
        System.setProperty("javafx.cachedir", "target/javafx-cache");
        Application.launch(GiaoDien.class, args);
    }

    public static class GiaoDien extends Application {
        private final TilePane cards = new TilePane(20, 20);
        private final Label message = new Label();
        private final Button reload = new Button("Nạp lại dữ liệu");
        private final TextField search = new TextField();
        private List<Xe> vehicles = List.of();
        private String selected = "Tất cả";
        private boolean loaded;

        @Override
        public void start(Stage stage) {
            Label title = new Label("Danh sách xe");
            title.setStyle("-fx-font-size:26;-fx-font-weight:bold;");
            HBox filters = new HBox(10);
            ToggleGroup group = new ToggleGroup();
            for (String type : List.of("Tất cả", "Ô tô", "Xe máy")) {
                ToggleButton button = new ToggleButton(type);
                button.setToggleGroup(group);
                button.setSelected(type.equals(selected));
                button.setOnAction(
                        e -> {
                            button.setSelected(true);
                            selected = type;
                            if (loaded) {
                                hienXe();
                            }
                        });
                filters.getChildren().add(button);
            }
            Region space = new Region();
            HBox.setHgrow(space, Priority.ALWAYS);
            filters.getChildren().addAll(space, reload);
            search.setPromptText("Tìm tên xe hoặc biển số");
            search.textProperty()
                    .addListener(
                            (o, oldValue, newValue) -> {
                                if (loaded) {
                                    hienXe();
                                }
                            });
            VBox top = new VBox(14, title, search, filters, message);
            top.setPadding(new Insets(28, 32, 20, 32));
            cards.setPadding(new Insets(4, 32, 32, 32));
            cards.setAlignment(Pos.TOP_LEFT);
            ScrollPane scroll = new ScrollPane(cards);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            BorderPane root = new BorderPane(scroll, top, null, null, null);
            Scene scene = new Scene(root, 1040, 760);
            scene.getStylesheets()
                    .add(
                            getClass()
                                    .getResource("/vn/nhom/thuexe/css/demo-xe.css")
                                    .toExternalForm());
            stage.setTitle("Danh sách xe — SQL Server");
            stage.setScene(scene);
            stage.setMinWidth(680);
            stage.setMinHeight(540);
            stage.show();
            reload.setOnAction(e -> napXe());
            napXe();
        }

        private void napXe() {
            reload.setDisable(true);
            loaded = false;
            vehicles = List.of();
            cards.getChildren().clear();
            message.setText("Đang đọc dữ liệu SQL Server…");
            Task<List<Xe>> task =
                    new Task<>() {
                        @Override
                        protected List<Xe> call() throws Exception {
                            return new XeRepository().docTatCa();
                        }
                    };
            task.setOnSucceeded(
                    e -> {
                        vehicles = task.getValue();
                        loaded = true;
                        reload.setDisable(false);
                        hienXe();
                    });
            task.setOnFailed(
                    e -> {
                        reload.setDisable(false);
                        message.setText(
                                "Không đọc được dữ liệu. Kiểm tra SQL Server và"
                                    + " config/database.properties, rồi nạp lại.");
                        message.setWrapText(true);
                        System.err.println(
                                "Đọc xe thất bại: "
                                        + task.getException().getClass().getSimpleName());
                    });
            Thread thread = new Thread(task, "doc-xe-jdbc");
            thread.setDaemon(true);
            thread.start();
        }

        private void hienXe() {
            cards.getChildren().clear();
            String keyword = search.getText().strip().toLowerCase(Locale.ROOT);
            for (Xe xe : vehicles) {
                boolean car = xe instanceof OTo;
                if (selected.equals("Ô tô") && !car || selected.equals("Xe máy") && car) {
                    continue;
                }
                String nameText = xe.getHang() + " " + xe.getDongXe() + " " + xe.getNamSanXuat();
                if (!(nameText + " " + xe.getBienSo()).toLowerCase(Locale.ROOT).contains(keyword)) {
                    continue;
                }
                Label image = new Label(car ? "Ảnh ô tô" : "Ảnh xe máy");
                image.setAlignment(Pos.CENTER);
                image.setMaxWidth(Double.MAX_VALUE);
                image.setPrefHeight(150);
                image.setStyle(
                        "-fx-background-color:#eaf0ec;-fx-text-fill:#728478;-fx-background-radius:8;");
                Label name = new Label(nameText);
                name.setWrapText(true);
                name.setStyle("-fx-font-size:17;-fx-font-weight:bold;");
                String detail = car ? ((OTo) xe).getSoCho() + " chỗ" : ((XeMay) xe).getKieuXeMay();
                Label info = new Label(detail + " • " + tenNangLuong(xe));
                Button more = new Button("Xem chi tiết");
                more.setMaxWidth(Double.MAX_VALUE);
                more.setOnAction(
                        e -> {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.initOwner(cards.getScene().getWindow());
                            alert.setHeaderText(name.getText());
                            alert.setTitle("Thông tin xe");
                            alert.getDialogPane().setContent(bangChiTiet(xe));
                            alert.getDialogPane().setMinWidth(440);
                            alert.showAndWait();
                        });
                VBox card =
                        new VBox(
                                12,
                                image,
                                name,
                                info,
                                new Label(xe.getBienSo()),
                                new Label(tenTrangThai(xe)),
                                more);
                card.setMinWidth(280);
                card.setMaxWidth(280);
                card.setPrefWidth(280);
                card.setPadding(new Insets(16));
                card.setStyle(
                        "-fx-background-color:white;-fx-background-radius:12;-fx-border-radius:12;-fx-border-color:#dfe6e0;");
                cards.getChildren().add(card);
            }
            message.setText(
                    vehicles.isEmpty()
                            ? "Database chưa có xe."
                            : cards.getChildren().isEmpty()
                                    ? "Không có xe phù hợp."
                                    : cards.getChildren().size() + " xe hiển thị từ SQL Server");
        }

        private String tenNangLuong(Xe xe) {
            return switch (xe.getLoaiNangLuong()) {
                case XANG -> "Xăng";
                case DIEN -> "Điện";
            };
        }

        private String tenTrangThai(Xe xe) {
            return switch (xe.getTrangThai()) {
                case SAN_SANG -> "Sẵn sàng";
                case BAO_TRI -> "Bảo trì";
                case NGUNG_PHUC_VU -> "Ngừng phục vụ";
            };
        }

        private String thongSo(Double value, String unit) {
            return value == null
                    ? "Chưa có thông tin"
                    : java.text.NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
                                    .format(value)
                            + " "
                            + unit;
        }

        private GridPane bangChiTiet(Xe xe) {
            GridPane grid = new GridPane();
            grid.setHgap(24);
            grid.setVgap(10);
            grid.setPadding(new Insets(8));
            themDong(grid, "Mã xe", Long.toString(xe.getMaXe()));
            themDong(grid, "Biển số", xe.getBienSo());
            themDong(grid, "Loại xe", xe instanceof OTo ? "Ô tô" : "Xe máy");
            themDong(grid, "Hãng", xe.getHang());
            themDong(grid, "Dòng xe", xe.getDongXe());
            themDong(grid, "Năm sản xuất", Integer.toString(xe.getNamSanXuat()));
            themDong(grid, "Màu sắc", xe.getMauSac());
            themDong(grid, "Năng lượng", tenNangLuong(xe));
            themDong(grid, "Tình trạng vận hành", tenTrangThai(xe));
            themDong(grid, "Công suất động cơ", thongSo(xe.getCongSuatDongCo(), "kW"));
            if (xe instanceof OTo car) {
                themDong(grid, "Số chỗ", car.getSoCho() + " chỗ");
            } else if (xe instanceof XeMay bike) {
                themDong(grid, "Kiểu xe máy", bike.getKieuXeMay());
                themDong(
                        grid,
                        "Dung tích xi-lanh",
                        xe.getLoaiNangLuong() == LoaiNangLuong.DIEN
                                ? "Không áp dụng"
                                : thongSo(bike.getDungTichXiLanh(), "cc"));
            }
            return grid;
        }

        private void themDong(GridPane grid, String field, String value) {
            Label label = new Label(field);
            label.setStyle("-fx-text-fill:#6e7c73;");
            Label content = new Label(value);
            content.setWrapText(true);
            content.setMaxWidth(280);
            grid.addRow(grid.getRowCount(), label, content);
        }
    }
}
