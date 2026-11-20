package vn.nhom.thuexe.ui;

import javafx.scene.control.*;

import vn.nhom.thuexe.model.ThongTinNhanXe;
import vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan;
import vn.nhom.thuexe.service.DatThueService;

import java.util.List;

public final class NhanXeForm extends Ui.Form {
    private final ComboBox<CachNhan> cach;
    private final ComboBox<DatThueService.DiaDiem> cuaHang;
    private final TextField ten, phone, note;
    private final TextArea address = new TextArea();
    private String diaChiTanNoi = "";

    public NhanXeForm(List<DatThueService.DiaDiem> stores, String name, String telephone) {
        cach = chon("Cách nhận xe", List.of(CachNhan.values()), CachNhan.CUA_HANG);
        cuaHang = chon("Cửa hàng nhận xe", stores, stores.isEmpty() ? null : stores.getFirst());
        address.setPrefRowCount(3);
        address.setWrapText(true);
        address.setPromptText(
                "Số nhà/đường, phường/xã, tỉnh/thành phố; ghi rõ điểm đón nếu thuê có tài xế");
        them("Địa chỉ nhận xe", address);
        ten = chu("Người nhận xe", name);
        phone = chu("Điện thoại người nhận", telephone);
        note = chu("Chỉ dẫn thêm (không bắt buộc)", "");
        cach.valueProperty()
                .addListener(
                        (o, old, next) -> {
                            if (old == CachNhan.GIAO_TAN_NOI) {
                                diaChiTanNoi = address.getText();
                            }
                            capNhat();
                        });
        cuaHang.valueProperty()
                .addListener(
                        (o, old, next) -> {
                            if (cach.getValue() == CachNhan.CUA_HANG) {
                                capNhat();
                            }
                        });
        capNhat();
    }

    private void capNhat() {
        boolean giao = cach.getValue() == CachNhan.GIAO_TAN_NOI;
        cuaHang.setDisable(giao);
        hienTruong("Cửa hàng nhận xe", !giao);
        address.setEditable(giao);
        address.setText(
                giao
                        ? diaChiTanNoi
                        : cuaHang.getValue() == null ? "" : cuaHang.getValue().diaChi());
    }

    public void lienHe(String name, String telephone) {
        ten.setText(name);
        phone.setText(telephone);
    }

    public ThongTinNhanXe doc() {
        Long store =
                cach.getValue() == CachNhan.CUA_HANG && cuaHang.getValue() != null
                        ? cuaHang.getValue().ma()
                        : null;
        return new ThongTinNhanXe(
                cach.getValue(),
                store,
                address.getText(),
                ten.getText(),
                phone.getText(),
                note.getText());
    }
}
