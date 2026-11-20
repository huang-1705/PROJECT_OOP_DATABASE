package vn.nhom.thuexe.tools;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.*;
import vn.nhom.thuexe.service.DichVuHopDong;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DemoDanhSachXe {
    public static void main(String[] args) {
        System.setProperty("javafx.cachedir", "target/javafx-cache");
        Application.launch(GiaoDien.class, args);
    }

    public static class GiaoDien extends Application {
        private record XeHienThi(
                long id,
                String ten,
                String loai,
                String thongSo,
                String nangLuong,
                String trangThai) {}

        private static final DateTimeFormatter DATE_TIME =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        private final List<XeHienThi> danhMuc =
                List.of(
                        new XeHienThi(1, "Toyota Vios 2022", "Ô tô", "5 chỗ", "Xăng", "Sẵn sàng"),
                        new XeHienThi(2, "Honda City 2023", "Ô tô", "5 chỗ", "Xăng", "Sẵn sàng"),
                        new XeHienThi(
                                3, "Mitsubishi Xpander 2022", "Ô tô", "7 chỗ", "Xăng", "Bảo trì"),
                        new XeHienThi(4, "VinFast VF 5 2024", "Ô tô", "5 chỗ", "Điện", "Sẵn sàng"),
                        new XeHienThi(5, "Honda Wave 2021", "Xe máy", "Xe số", "Xăng", "Sẵn sàng"),
                        new XeHienThi(
                                6, "Honda Vision 2023", "Xe máy", "Xe tay ga", "Xăng", "Sẵn sàng"),
                        new XeHienThi(
                                7, "Yamaha Janus 2022", "Xe máy", "Xe tay ga", "Xăng", "Bảo trì"),
                        new XeHienThi(
                                8, "VinFast Evo 2024", "Xe máy", "Xe tay ga", "Điện", "Sẵn sàng"));
        private final KhoXeTrongBoNho khoXe = new KhoXeTrongBoNho();
        private final KhoHopDongTrongBoNho khoHopDong = new KhoHopDongTrongBoNho();
        private final DichVuHopDong dichVu = new DichVuHopDong(khoHopDong, khoXe);
        private final Set<Long> daChon = new LinkedHashSet<>();
        private final TilePane danhSach = new TilePane(20, 20);
        private final Label soLuong = new Label(), gioHang = new Label();
        private final DatePicker ngayNhan = new DatePicker(LocalDate.now().plusDays(1));
        private final DatePicker ngayTra = new DatePicker(LocalDate.now().plusDays(1));
        private final ComboBox<LocalTime> gioNhan = new ComboBox<>(), gioTra = new ComboBox<>();
        private final TextField diaChiNhan = new TextField();
        private final ComboBox<HinhThucThue> hinhThuc = new ComboBox<>();
        private String loaiDangLoc = "Tất cả";
        private boolean chiXeTrongLich;

        @Override
        public void start(Stage stage) {
            napDuLieuMau();
            Label ten = new Label("THUÊ XE");
            ten.setStyle("-fx-font-size:22;-fx-font-weight:bold;-fx-text-fill:#25865b;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Button danhMucBtn = new Button("Danh sách xe"),
                    donBtn = new Button("Đơn thuê"),
                    taiKhoan = new Button("Tài khoản");
            danhMucBtn.getStyleClass().add("selected");
            taiKhoan.setDisable(true);
            danhMucBtn.setOnAction(e -> hienDanhMuc());
            donBtn.setOnAction(e -> hienDonThue());
            HBox menu = new HBox(14, ten, spacer, danhMucBtn, donBtn, taiKhoan);
            menu.setAlignment(Pos.CENTER_LEFT);
            menu.setPadding(new Insets(20, 32, 20, 32));
            menu.setStyle(
                    "-fx-background-color:white;-fx-border-color:#e2e6e3;-fx-border-width:0 0 1"
                        + " 0;");

            Label title = new Label("Chọn xe và thời gian thuê");
            title.setStyle("-fx-font-size:26;-fx-font-weight:bold;");
            Label desc =
                    new Label(
                            "Chọn lịch và địa điểm để xem xe sẵn sàng. Yêu cầu gửi đi chưa giữ lịch"
                                + " cho đến khi nhân viên xác nhận.");
            desc.getStyleClass().add("muted");
            ngayTra.setValue(LocalDate.now().plusDays(2));
            for (int h = 0; h < 24; h++) {
                for (int m : new int[] {0, 30}) {
                    LocalTime t = LocalTime.of(h, m);
                    gioNhan.getItems().add(t);
                    gioTra.getItems().add(t);
                }
            }
            gioNhan.setValue(LocalTime.of(8, 0));
            gioTra.setValue(LocalTime.of(8, 0));
            diaChiNhan.setPromptText("Nhập địa chỉ nhận xe");
            diaChiNhan.setPrefColumnCount(24);
            hinhThuc.getItems().setAll(HinhThucThue.values());
            hinhThuc.setValue(HinhThucThue.TU_LAI);
            hinhThuc.setPrefWidth(210);
            hinhThuc.setStyle("-fx-font-family:'Segoe UI';-fx-font-size:15px;");
            hinhThuc.setButtonCell(taoOChonHinhThuc());
            hinhThuc.setCellFactory(list -> taoOChonHinhThuc());
            Button timXe = new Button("Tìm xe sẵn sàng");
            timXe.getStyleClass().add("selected");
            timXe.setOnAction(
                    e -> {
                        apDungBoLoc(loaiDangLoc);
                    });
            GridPane filters = new GridPane();
            filters.setHgap(10);
            filters.setVgap(8);
            filters.addRow(0, new Label("Ngày nhận"), ngayNhan, new Label("Giờ nhận"), gioNhan);
            filters.addRow(1, new Label("Ngày trả"), ngayTra, new Label("Giờ trả"), gioTra);
            filters.addRow(2, new Label("Địa chỉ nhận xe"), diaChiNhan);
            Label nhanHinhThuc = new Label("Hình thức thuê");
            nhanHinhThuc.setStyle(
                    "-fx-font-family:'Segoe UI';-fx-font-size:14px;-fx-font-weight:bold;");
            filters.addRow(3, nhanHinhThuc, hinhThuc, timXe);
            Label diaDiemNote = new Label("Khi trả xe, liên hệ cửa hàng để hẹn nhân viên đến lấy.");
            diaDiemNote.getStyleClass().add("muted");
            ToggleGroup group = new ToggleGroup();
            HBox filtersType = new HBox(8);
            for (String type : List.of("Tất cả", "Ô tô", "Xe máy")) {
                ToggleButton b = new ToggleButton(type);
                b.setToggleGroup(group);
                b.setSelected(type.equals("Tất cả"));
                b.setOnAction(
                        e -> {
                            apDungBoLoc(type);
                        });
                filtersType.getChildren().add(b);
            }
            HBox cart = new HBox(12, gioHang, new Region());
            HBox.setHgrow(cart.getChildren().get(1), Priority.ALWAYS);
            Button xemHopDong = new Button("Xem hợp đồng / gửi yêu cầu");
            xemHopDong.setOnAction(e -> taoHopDong());
            cart.getChildren().add(xemHopDong);
            VBox header =
                    new VBox(12, title, desc, filters, diaDiemNote, filtersType, soLuong, cart);
            header.setPadding(new Insets(26, 32, 18, 32));
            danhSach.setPadding(new Insets(6, 32, 32, 32));
            danhSach.setPrefTileWidth(280);
            danhSach.setAlignment(Pos.TOP_LEFT);
            ScrollPane scroll = new ScrollPane(danhSach);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setStyle("-fx-background-color:transparent;-fx-background:#f5f7f5;");
            BorderPane root = new BorderPane(scroll, new VBox(menu, header), null, null, null);
            Scene scene = new Scene(root, 1160, 820);
            var stylesheet = getClass().getResource("/vn/nhom/thuexe/css/demo-xe.css");
            if (stylesheet != null) {
                scene.getStylesheets().add(stylesheet.toExternalForm());
            }
            stage.setTitle("Danh sách xe — Bản xem trước");
            stage.setScene(scene);
            stage.setMinWidth(860);
            stage.setMinHeight(620);
            loc("Tất cả");
            stage.show();
        }

        private void napDuLieuMau() {
            for (XeHienThi item : danhMuc) {
                TrangThaiXe status =
                        item.trangThai().equals("Sẵn sàng")
                                ? TrangThaiXe.SAN_SANG
                                : TrangThaiXe.BAO_TRI;
                List<BaoGia.MucGiaNgay> rates =
                        List.of(
                                new BaoGia.MucGiaNgay(
                                        item.id() * 10 + 1, 1, 2, new BigDecimal("700000")),
                                new BaoGia.MucGiaNgay(
                                        item.id() * 10 + 2, 3, null, new BigDecimal("600000")));
                khoXe.them(
                        new XeChoThue(
                                item.id(),
                                item.ten(),
                                status,
                                item.id() * 100,
                                rates,
                                new BigDecimal("80")));
            }
        }

        private LocalDateTime layNhan() {
            return LocalDateTime.of(
                    Objects.requireNonNull(ngayNhan.getValue()),
                    Objects.requireNonNull(gioNhan.getValue()));
        }

        private LocalDateTime layTra() {
            return LocalDateTime.of(
                    Objects.requireNonNull(ngayTra.getValue()),
                    Objects.requireNonNull(gioTra.getValue()));
        }

        private boolean khoangThoiGianHopLe() {
            try {
                return layTra().isAfter(layNhan());
            } catch (RuntimeException ex) {
                return false;
            }
        }

        private void loc(String loai) {
            if (!khoangThoiGianHopLe()) {
                canhBao("Thời gian trả phải sau thời gian nhận.");
                return;
            }
            danhSach.getChildren().clear();
            Set<Long> khaDung =
                    chiXeTrongLich
                            ? dichVu.xeKhaDung(layNhan(), layTra()).stream()
                                    .map(XeChoThue::maXe)
                                    .collect(java.util.stream.Collectors.toSet())
                            : Set.of();
            for (XeHienThi item : danhMuc) {
                if (!loai.equals("Tất cả") && !loai.equals(item.loai())) {
                    continue;
                }
                KetQuaKiemTraLich avail = dichVu.kiemTraLich(item.id(), layNhan(), layTra());
                if (chiXeTrongLich && !khaDung.contains(item.id())) {
                    continue;
                }
                Label image = new Label("Ảnh " + item.loai().toLowerCase());
                image.setAlignment(Pos.CENTER);
                image.setMaxWidth(Double.MAX_VALUE);
                image.setPrefHeight(130);
                image.setStyle(
                        "-fx-background-color:#eaf0ec;-fx-text-fill:#728478;-fx-background-radius:8;");
                Label name = new Label(item.ten());
                name.setWrapText(true);
                name.setStyle("-fx-font-size:17;-fx-font-weight:bold;");
                Label info = new Label(item.thongSo() + "   •   " + item.nangLuong());
                info.getStyleClass().add("muted");
                Label status =
                        new Label(
                                avail.khaDung()
                                        ? "Sẵn sàng trong khoảng đã chọn"
                                        : avail.thongBao());
                status.setWrapText(true);
                status.setStyle("-fx-text-fill:" + (avail.khaDung() ? "#25865b" : "#946315") + ";");
                Button choose =
                        new Button(
                                daChon.contains(item.id())
                                        ? "Bỏ khỏi danh sách thuê"
                                        : "Thêm vào danh sách thuê");
                choose.setMaxWidth(Double.MAX_VALUE);
                choose.setDisable(!avail.khaDung());
                choose.setOnAction(
                        e -> {
                            if (!daChon.add(item.id())) {
                                daChon.remove(item.id());
                            }
                            loc(loai);
                        });
                Button details = new Button("Xem chi tiết");
                details.setMaxWidth(Double.MAX_VALUE);
                details.setOnAction(
                        e ->
                                new Alert(
                                                Alert.AlertType.INFORMATION,
                                                item.loai()
                                                        + " • "
                                                        + item.thongSo()
                                                        + " • "
                                                        + item.nangLuong()
                                                        + "\n"
                                                        + status.getText())
                                        .showAndWait());
                VBox card = new VBox(10, image, name, info, status, choose, details);
                card.setPrefWidth(280);
                card.setMinWidth(280);
                card.setMaxWidth(280);
                card.setPadding(new Insets(16));
                card.setStyle(
                        "-fx-background-color:white;-fx-background-radius:12;-fx-border-radius:12;-fx-border-color:#dfe6e0;");
                danhSach.getChildren().add(card);
            }
            soLuong.setText(danhSach.getChildren().size() + " xe hiển thị");
            gioHang.setText("Đã chọn " + daChon.size() + " xe");
        }

        /** Khi áp dụng lọc mới, xóa các xe đang chọn để giỏ không giữ lựa chọn ẩn trong kết quả. */
        private void apDungBoLoc(String loai) {
            if (!daChon.isEmpty()) {
                daChon.clear();
            }
            loaiDangLoc = loai;
            chiXeTrongLich = true;
            loc(loai);
        }

        private void taoHopDong() {
            if (daChon.isEmpty()) {
                canhBao("Hãy thêm ít nhất một xe.");
                return;
            }
            if (!khoangThoiGianHopLe()) {
                canhBao("Thời gian trả phải sau thời gian nhận.");
                return;
            }
            if (diaChiNhan.getText() == null || diaChiNhan.getText().isBlank()) {
                canhBao("Vui lòng nhập địa chỉ nhận xe.");
                diaChiNhan.requestFocus();
                return;
            }
            TextInputDialog nameDialog = new TextInputDialog();
            nameDialog.setTitle("Xác nhận hợp đồng điện tử");
            nameDialog.setHeaderText("Xem nội dung và ký xác nhận yêu cầu thuê");
            nameDialog.setContentText("Họ tên khách hàng ký:");
            nameDialog
                    .showAndWait()
                    .ifPresent(
                            name -> {
                                if (name.isBlank()) {
                                    canhBao("Tên người ký không được để trống.");
                                    return;
                                }
                                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                                confirm.setTitle("Hợp đồng thuê xe");
                                confirm.setHeaderText("Xác nhận thông tin trước khi ký");
                                String cars =
                                        danhMuc.stream()
                                                .filter(x -> daChon.contains(x.id()))
                                                .map(XeHienThi::ten)
                                                .reduce((a, b) -> a + "\n• " + b)
                                                .orElse("");
                                int days = ChiTietHopDong.soNgayTinhTien(layNhan(), layTra());
                                BigDecimal total = BigDecimal.ZERO;
                                StringBuilder quotes = new StringBuilder();
                                for (XeHienThi item : danhMuc) {
                                    if (daChon.contains(item.id())) {
                                        XeChoThue car = khoXe.tim(item.id()).orElseThrow();
                                        BaoGia.MucGiaNgay tier = car.mucGiaCho(days);
                                        BigDecimal carAmount =
                                                tier.donGiaNgay()
                                                        .multiply(BigDecimal.valueOf(days));
                                        total = total.add(carAmount);
                                        quotes.append("\n• ")
                                                .append(item.ten())
                                                .append(": xe ")
                                                .append(tien(carAmount));
                                    }
                                }
                                String taiXeNote =
                                        hinhThuc.getValue() == HinhThucThue.CO_TAI_XE
                                                ? "\n"
                                                      + "Phí và thời gian phục vụ tài xế sẽ được"
                                                      + " nhân viên trao đổi trước khi xác nhận."
                                                : "";
                                confirm.setContentText(
                                        "Khách hàng: "
                                                + name.trim()
                                                + "\nXe và báo giá:"
                                                + quotes
                                                + "\nTổng tiền xe dự kiến: "
                                                + tien(total)
                                                + "\nThời gian: "
                                                + layNhan().format(DATE_TIME)
                                                + " đến "
                                                + layTra().format(DATE_TIME)
                                                + " ("
                                                + days
                                                + " ngày tính tiền)\nHình thức: "
                                                + tenHinhThuc(hinhThuc.getValue())
                                                + "\nĐịa chỉ nhận xe: "
                                                + diaChiNhan.getText().trim()
                                                + taiXeNote
                                                + "\n\n"
                                                + "Biểu giá là dữ liệu mẫu; chưa phát sinh thanh"
                                                + " toán. Nhấn OK để ký tên và gửi yêu cầu.");
                                confirm.showAndWait()
                                        .filter(b -> b == ButtonType.OK)
                                        .ifPresent(
                                                b -> {
                                                    try {
                                                        HopDong contract =
                                                                dichVu.guiYeuCau(
                                                                        1,
                                                                        new ArrayList<>(daChon),
                                                                        layNhan(),
                                                                        layTra(),
                                                                        hinhThuc.getValue(),
                                                                        diaChiNhan.getText().trim(),
                                                                        "Liên hệ cửa hàng để hẹn"
                                                                            + " nhân viên lấy xe",
                                                                        BigDecimal.ZERO,
                                                                        0,
                                                                        BigDecimal.ZERO,
                                                                        BigDecimal.ZERO,
                                                                        name.trim());
                                                        daChon.clear();
                                                        loc(loaiDangLoc);
                                                        new Alert(
                                                                        Alert.AlertType.INFORMATION,
                                                                        "Đã gửi hợp đồng #"
                                                                                + contract
                                                                                        .getMaHopDong()
                                                                                + " ở trạng thái"
                                                                                + " CHO_DUYET. Yêu"
                                                                                + " cầu chưa giữ"
                                                                                + " lịch và đang"
                                                                                + " chờ nhân viên"
                                                                                + " kiểm tra.")
                                                                .showAndWait();
                                                    } catch (RuntimeException ex) {
                                                        canhBao(ex.getMessage());
                                                    }
                                                });
                            });
        }

        private void hienDanhMuc() {
            chiXeTrongLich = false;
            loc(loaiDangLoc);
        }

        private void hienDonThue() {
            String content =
                    dichVu.tatCa().stream()
                            .map(
                                    h ->
                                            "Hợp đồng #"
                                                    + h.getMaHopDong()
                                                    + " — "
                                                    + h.getTrangThai()
                                                    + " — "
                                                    + h.getTenKhachKy()
                                                    + " — "
                                                    + h.getBatDau().format(DATE_TIME)
                                                    + " đến "
                                                    + h.getKetThuc().format(DATE_TIME)
                                                    + " — "
                                                    + h.getChiTiet().size()
                                                    + " xe")
                            .reduce((a, b) -> a + "\n\n" + b)
                            .orElse("Chưa có đơn thuê trong phiên chạy này.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION, content);
            alert.setTitle("Đơn thuê của khách hàng");
            alert.setHeaderText("Danh sách yêu cầu đã gửi (dữ liệu trong bộ nhớ)");
            alert.showAndWait();
        }

        private void canhBao(String message) {
            new Alert(
                            Alert.AlertType.WARNING,
                            message == null ? "Không thể xử lý yêu cầu." : message)
                    .showAndWait();
        }

        private String tien(BigDecimal amount) {
            return String.format("%,.0f đ", amount);
        }

        private ListCell<HinhThucThue> taoOChonHinhThuc() {
            return new ListCell<>() {
                @Override
                protected void updateItem(HinhThucThue item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : tenHinhThuc(item));
                    setStyle("-fx-font-family:'Segoe UI';-fx-font-size:15px;");
                }
            };
        }

        private String tenHinhThuc(HinhThucThue value) {
            return switch (value) {
                case TU_LAI -> "Tự lái";
                case CO_TAI_XE -> "Có tài xế";
            };
        }
    }
}
