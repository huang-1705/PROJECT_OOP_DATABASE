package vn.nhom.thuexe.ui;

import javafx.scene.layout.VBox;
import javafx.stage.Window;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.HoSoService;
import vn.nhom.thuexe.service.PhienDangNhap;

import java.util.List;
import java.util.function.Consumer;

public final class HoSoKhachDialog {
    private HoSoKhachDialog() {}

    public static void mo(
            Window owner, PhienDangNhap phien, KhachHang k, boolean caNhan, Consumer<Long> daLuu) {
        var f = new Ui.Form();
        f.chu("Họ tên", k == null ? "" : k.hoTen());
        f.ngay("Ngày sinh", k == null ? null : k.ngaySinh());
        f.chu("Điện thoại", k == null ? "" : k.dienThoai());
        f.chu("Email", k == null ? null : k.email());
        f.chu("Địa chỉ", k == null ? null : k.diaChi());
        f.chu("CCCD", k == null ? null : k.cccd());
        var state =
                f.chon(
                        "Trạng thái",
                        List.of(KhachHang.TrangThai.values()),
                        k == null ? KhachHang.TrangThai.HOAT_DONG : k.trangThai());
        state.setDisable(caNhan);
        f.hienTruong("Trạng thái", !caNhan);
        var msg =
                Ui.nhan(
                        "Họ tên và điện thoại bắt buộc. Bổ sung CCCD trước nhận cọc hoặc xác nhận"
                            + " thuê. CCCD không được đổi khi còn đơn đã xác nhận hoặc đã nhận cọc"
                            + " chưa xử lý xong xe hoặc thu/hoàn.");
        var body = new VBox(12, f, msg);
        var d = Ui.hopThoai(owner, caNhan ? "Hồ sơ của tôi" : "Hồ sơ khách hàng", Ui.cuon(body));
        d.getDialogPane().setPrefHeight(660);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Lưu hồ sơ",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    var n =
                                                            new KhachHang(
                                                                    k == null ? 0 : k.ma(),
                                                                    f.chu("Họ tên"),
                                                                    f.ngay("Ngày sinh"),
                                                                    f.chu("Điện thoại"),
                                                                    f.chu("Email"),
                                                                    f.chu("Địa chỉ"),
                                                                    f.chu("CCCD"),
                                                                    state.getValue(),
                                                                    k == null
                                                                            ? null
                                                                            : k.phienBan());
                                                    Ui.chay(
                                                            body,
                                                            msg,
                                                            () ->
                                                                    new HoSoService()
                                                                            .luuKhach(phien, n),
                                                            id -> {
                                                                d.close();
                                                                daLuu.accept(id);
                                                            });
                                                })));
        d.show();
    }
}
