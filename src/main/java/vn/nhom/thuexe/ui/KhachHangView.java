package vn.nhom.thuexe.ui;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import vn.nhom.thuexe.service.PhienDangNhap;

import java.util.function.Consumer;

public final class KhachHangView extends TabPane {
    public KhachHangView(PhienDangNhap phien, Consumer<String> capNhatTen) {
        if (phien == null
                || !phien.hoatDong()
                || phien.vaiTro() != PhienDangNhap.VaiTro.KHACH_HANG) {
            throw new SecurityException("Cần đăng nhập bằng tài khoản khách hàng");
        }

        var don = new DonCuaToiView(phien, () -> getSelectionModel().select(0));
        var hoSo = new HoSoCaNhanView(phien, capNhatTen);
        var danhMuc =
                new DanhMucView(
                        () -> phien,
                        id -> {
                            don.moDon(id);
                            getSelectionModel().select(1);
                        });

        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        getTabs()
                .addAll(
                        new Tab("Danh sách xe", danhMuc),
                        new Tab("Đơn thuê của tôi", don),
                        new Tab("Hồ sơ của tôi", hoSo));
        getSelectionModel()
                .selectedIndexProperty()
                .addListener(
                        (o, cu, moi) -> {
                            if (moi.intValue() == 1) {
                                don.nap();
                            }
                            if (moi.intValue() == 2) {
                                hoSo.nap();
                            }
                        });
    }
}
