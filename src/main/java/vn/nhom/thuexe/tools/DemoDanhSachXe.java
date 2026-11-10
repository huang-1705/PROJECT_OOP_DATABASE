package vn.nhom.thuexe.tools;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DemoDanhSachXe {
    public static void main(String[] args) {
        System.setProperty("javafx.cachedir", "target/javafx-cache");
        Application.launch(GiaoDien.class, args);
    }

    public static class GiaoDien extends Application {
    private final TilePane danhSach = new TilePane(20, 20);
    private final Label soLuong = new Label();
    private final String[][] xe = {
        {"Toyota Vios 2022", "Ô tô", "5 chỗ", "Xăng", "Sẵn sàng"},
        {"Honda City 2023", "Ô tô", "5 chỗ", "Xăng", "Sẵn sàng"},
        {"Mitsubishi Xpander 2022", "Ô tô", "7 chỗ", "Xăng", "Bảo trì"},
        {"VinFast VF 5 2024", "Ô tô", "5 chỗ", "Điện", "Sẵn sàng"},
        {"Honda Wave 2021", "Xe máy", "Xe số", "Xăng", "Sẵn sàng"},
        {"Honda Vision 2023", "Xe máy", "Xe tay ga", "Xăng", "Sẵn sàng"},
        {"Yamaha Janus 2022", "Xe máy", "Xe tay ga", "Xăng", "Bảo trì"},
        {"VinFast Evo 2024", "Xe máy", "Xe tay ga", "Điện", "Sẵn sàng"}
    };

    @Override
    public void start(Stage stage) {
        Label ten = new Label("THUÊ XE");
        ten.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #25865b;");
        Region khoangTrong = new Region();
        HBox.setHgrow(khoangTrong, Priority.ALWAYS);
        Button danhMuc = new Button("Danh sách xe");
        danhMuc.getStyleClass().add("selected");
        Button don = new Button("Đơn thuê"); don.setDisable(true);
        Button taiKhoan = new Button("Tài khoản"); taiKhoan.setDisable(true);
        HBox menu = new HBox(14, ten, khoangTrong, danhMuc, don, taiKhoan);
        menu.setAlignment(Pos.CENTER_LEFT);
        menu.setPadding(new Insets(20, 32, 20, 32));
        menu.setStyle("-fx-background-color: white; -fx-border-color: #e2e6e3; -fx-border-width: 0 0 1 0;");
        danhMuc.setOnAction(e -> loc("Tất cả"));

        Label tieuDe = new Label("Chọn chiếc xe phù hợp");
        tieuDe.setStyle("-fx-font-size: 26; -fx-font-weight: bold;");
        Label moTa = new Label("Khám phá ô tô và xe máy cho chuyến đi của bạn.");
        moTa.getStyleClass().add("muted");
        HBox boLoc = new HBox(10);
        ToggleGroup nhom = new ToggleGroup();
        for (String loai : new String[]{"Tất cả", "Ô tô", "Xe máy"}) {
            ToggleButton nut = new ToggleButton(loai);
            nut.setToggleGroup(nhom);
            nut.setSelected(loai.equals("Tất cả"));
            nut.setOnAction(e -> { nut.setSelected(true); loc(loai); });
            boLoc.getChildren().add(nut);
        }
        VBox dauTrang = new VBox(10, tieuDe, moTa, boLoc, soLuong);
        dauTrang.setPadding(new Insets(28, 32, 18, 32));
        VBox top = new VBox(menu, dauTrang);
        danhSach.setPadding(new Insets(6, 32, 32, 32));
        danhSach.setPrefTileWidth(280);
        danhSach.setAlignment(Pos.TOP_LEFT);
        ScrollPane cuon = new ScrollPane(danhSach);
        cuon.setFitToWidth(true);
        cuon.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cuon.setStyle("-fx-background-color: transparent; -fx-background: #f5f7f5;");
        BorderPane root = new BorderPane(cuon, top, null, null, null);
        Scene scene = new Scene(root, 1040, 760);
        scene.getStylesheets().add(getClass().getResource("/vn/nhom/thuexe/css/demo-xe.css").toExternalForm());
        stage.setTitle("Danh sách xe — Bản xem trước");
        stage.setScene(scene);
        stage.setMinWidth(680); stage.setMinHeight(540);
        loc("Tất cả"); stage.show();
    }

    private void loc(String loai) {
        danhSach.getChildren().clear();
        for (String[] item : xe) {
            if (!loai.equals("Tất cả") && !loai.equals(item[1])) continue;
            Label anh = new Label("Ảnh " + item[1].toLowerCase());
            anh.setAlignment(Pos.CENTER);
            anh.setMaxWidth(Double.MAX_VALUE);
            anh.setPrefHeight(150);
            anh.setStyle("-fx-background-color: #eaf0ec; -fx-text-fill: #728478; -fx-background-radius: 8;");
            Label ten = new Label(item[0]); ten.setWrapText(true);
            ten.setStyle("-fx-font-size: 17; -fx-font-weight: bold;");
            Label thongTin = new Label(item[2] + "   •   " + item[3]);
            thongTin.getStyleClass().add("muted");
            Label trangThai = new Label(item[4]);
            trangThai.setStyle("-fx-text-fill: " + (item[4].equals("Bảo trì") ? "#946315" : "#25865b") + ";");
            Button chiTiet = new Button("Xem chi tiết");
            chiTiet.setMaxWidth(Double.MAX_VALUE);
            chiTiet.setOnAction(e -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Thông tin xe"); alert.setHeaderText(item[0]);
                alert.setContentText(item[1] + " • " + item[2] + " • " + item[3]
                        + "\nTrạng thái: " + item[4] + "\n\nThông tin mẫu để xem thử giao diện.");
                alert.showAndWait();
            });
            VBox the = new VBox(12, anh, ten, thongTin, trangThai, chiTiet);
            the.setPrefWidth(280); the.setMinWidth(280); the.setMaxWidth(280);
            the.setPadding(new Insets(16));
            the.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #dfe6e0;");
            danhSach.getChildren().add(the);
        }
        soLuong.setText(danhSach.getChildren().size() + " xe trong danh sách");
    }

    }
}
