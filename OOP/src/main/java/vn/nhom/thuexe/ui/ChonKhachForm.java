package vn.nhom.thuexe.ui;

import javafx.beans.property.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.HoSoService;
import vn.nhom.thuexe.service.PhienDangNhap;

import java.text.Normalizer;
import java.util.*;

public final class ChonKhachForm extends VBox {
    private final PhienDangNhap phien;
    private final TextField tim = new TextField();
    private final ListView<KhachHang> ketQua = new ListView<>();
    private final Label message = Ui.nhan("");
    private final ReadOnlyObjectWrapper<KhachHang> daChon = new ReadOnlyObjectWrapper<>();
    private List<KhachHang> data;

    public ChonKhachForm(PhienDangNhap p, List<KhachHang> khach) {
        super(8);
        phien = p;
        data = List.copyOf(khach);
        var label = Ui.nhan("Khách hàng đứng tên đơn");
        label.setLabelFor(tim);
        tim.setPromptText("Tìm theo tên, số điện thoại hoặc CCCD");
        tim.setAccessibleText("Tìm khách hàng");
        ketQua.setAccessibleText("Kết quả tìm khách hàng");
        ketQua.setPrefHeight(130);
        ketQua.setPlaceholder(
                Ui.nhan("Không tìm thấy hồ sơ phù hợp. Có thể thêm hồ sơ khách hàng mới."));
        ketQua.setCellFactory(
                l ->
                        new ListCell<>() {
                            @Override
                            protected void updateItem(KhachHang k, boolean empty) {
                                super.updateItem(k, empty);
                                setText(
                                        empty || k == null
                                                ? null
                                                : k.hoTen()
                                                        + " · #"
                                                        + k.ma()
                                                        + "\nĐT: "
                                                        + k.dienThoai()
                                                        + " · CCCD: "
                                                        + Objects.toString(k.cccd(), "chưa có"));
                            }
                        });
        ketQua.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (o, a, b) -> {
                            daChon.set(b);
                            message.setText(
                                    b == null
                                            ? "Chọn đúng khách trước khi lập đơn."
                                            : "Đã chọn: " + b.hoTen() + " · #" + b.ma());
                        });
        tim.textProperty().addListener((o, a, b) -> loc());
        var actions =
                new FlowPane(
                        10,
                        8,
                        Ui.nut("Nạp lại khách hàng", () -> nap(null)),
                        Ui.nut(
                                "Thêm khách mới",
                                () ->
                                        HoSoKhachDialog.mo(
                                                getScene().getWindow(),
                                                phien,
                                                null,
                                                false,
                                                this::nap)));
        getChildren().addAll(label, tim, ketQua, actions, message);
        loc();
    }

    public KhachHang daChon() {
        return daChon.get();
    }

    public ReadOnlyObjectProperty<KhachHang> daChonProperty() {
        return daChon.getReadOnlyProperty();
    }

    private static String timKiem(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }

    private void loc() {
        ketQua.getSelectionModel().clearSelection();
        String q = timKiem(tim.getText().strip());
        ketQua.getItems()
                .setAll(
                        data.stream()
                                .filter(k -> k.trangThai() == KhachHang.TrangThai.HOAT_DONG)
                                .filter(
                                        k ->
                                                timKiem(
                                                                k.hoTen()
                                                                        + " "
                                                                        + k.dienThoai()
                                                                        + " "
                                                                        + Objects.toString(
                                                                                k.cccd(), ""))
                                                        .contains(q))
                                .toList());
        message.setText(ketQua.getItems().size() + " hồ sơ. Chọn đúng khách trước khi lập đơn.");
    }

    private void nap(Long maMoi) {
        ketQua.getSelectionModel().clearSelection();
        Ui.chay(
                this,
                message,
                () -> new HoSoService().khachHang(phien),
                rows -> {
                    data = rows;
                    tim.clear();
                    loc();
                    if (maMoi != null) {
                        ketQua.getItems().stream()
                                .filter(k -> k.ma() == maMoi)
                                .findFirst()
                                .ifPresent(
                                        k -> {
                                            ketQua.getSelectionModel().select(k);
                                            ketQua.scrollTo(k);
                                        });
                    }
                });
    }
}
