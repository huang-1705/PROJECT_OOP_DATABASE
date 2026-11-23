package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.KhachHang;
import vn.nhom.thuexe.service.*;

import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.ArrayList;
import java.util.function.Consumer;

public final class HoSoCaNhanView extends BorderPane {
    private final PhienDangNhap phien;
    private final Consumer<String> capNhatTen;
    private final Label thongBao = Ui.nhan("");
    private final VBox noiDung = new VBox(16);
    private final Button sua = Ui.nut("Cập nhật thông tin", this::sua);
    private KhachHang hoSo;

    public HoSoCaNhanView(PhienDangNhap phien, Consumer<String> capNhatTen) {
        this.phien = phien;
        this.capNhatTen = capNhatTen;
        var ten = Ui.nhan("Hồ sơ của tôi");
        ten.getStyleClass().add("page-title");
        var chuThich = Ui.nhan("Thông tin liên hệ dùng khi đặt và nhận xe.");
        chuThich.getStyleClass().add("muted");
        var top =
                new VBox(
                        8,
                        ten,
                        chuThich,
                        new FlowPane(10, 10, sua, Ui.nut("Nạp lại", this::nap)),
                        thongBao);
        top.setPadding(new Insets(20));
        setTop(top);
        noiDung.setPadding(new Insets(0, 20, 20, 20));
        setCenter(Ui.cuon(noiDung));
        sua.setDisable(true);
    }

    public void nap() {
        Ui.chay(
                this,
                thongBao,
                () -> new HoSoService().khachHang(phien, phien.maHoSo()),
                khach -> {
                    hoSo = khach;
                    hien();
                    capNhatTen.accept(khach.hoTen());
                });
    }


    private static boolean coNoiDung(String text) {
        return text != null && !text.isBlank();
    }

    static int demThongTin(KhachHang k) {
        int soMuc = 0;

        if (coNoiDung(k.hoTen())) soMuc++;
        if (k.ngaySinh() != null) soMuc++;
        if (coNoiDung(k.dienThoai())) soMuc++;
        if (coNoiDung(k.email())) soMuc++;
        if (coNoiDung(k.diaChi())) soMuc++;
        if (coNoiDung(k.cccd())) soMuc++;

        return soMuc;
    }


    private void hien() {
        noiDung.getChildren().clear();
        int soMuc = demThongTin(hoSo);

        var thongKe = Ui.nhan(
                "Thông tin đã cung cấp: " + soMuc + "/6 mục");

        var tienDo = new ProgressBar(soMuc / 6.0);
        tienDo.setPrefWidth(400);

        var conThieu = new ArrayList<String>();

        if (hoSo.ngaySinh() == null) {
            conThieu.add("ngày sinh");
        }
        if (!coNoiDung(hoSo.email())) {
            conThieu.add("email");
        }
        if (!coNoiDung(hoSo.diaChi())) {
            conThieu.add("địa chỉ");
        }

        var goiY = Ui.nhan(
                conThieu.isEmpty()
                        ? "Các thông tin bổ sung đã được cung cấp."
                        : "Có thể bổ sung: "
                                + String.join(", ", conThieu)
                                + ".");

        var tongQuan = new VBox(8, thongKe, tienDo, goiY);

        var f = new Ui.Form();
        f.setPadding(Insets.EMPTY);
        f.them("Họ tên", Ui.nhan(hoSo.hoTen()));
        f.them(
                "Ngày sinh",
                Ui.nhan(
                        hoSo.ngaySinh() == null
                                ? "Chưa bổ sung"
                                : DateTimeFormatter.ofPattern("dd/MM/yyyy")
                                        .format(hoSo.ngaySinh())));
        f.them("Điện thoại", Ui.nhan(hoSo.dienThoai()));
        f.them("Email", Ui.nhan(Objects.toString(hoSo.email(), "Chưa bổ sung")));
        f.them("Địa chỉ", Ui.nhan(Objects.toString(hoSo.diaChi(), "Chưa bổ sung")));
        f.them("CCCD", Ui.nhan(Objects.toString(hoSo.cccd(), "Chưa bổ sung")));
        for (var node : f.getChildren()) {
            if (node instanceof Label label) {
                label.setWrapText(true);
            }
        }
        var luuY =
                Ui.nhan(
                        !coNoiDung(hoSo.cccd())
                                ? "Bạn cần bổ sung CCCD trước khi nộp cọc hoặc cửa hàng xác nhận đơn"
                                      + " thuê."
                                : "Khi nhận xe, mang giấy tờ để nhân viên đối chiếu. Tự lái cần"
                                        + " giấy phép phù hợp.");
        luuY.setWrapText(true);
        noiDung.getChildren().addAll(tongQuan, f, luuY);
        sua.setDisable(false);
    }

    private void sua() {
        if (hoSo == null) {
            return;
        }
        HoSoKhachDialog.mo(getScene().getWindow(), phien, hoSo, true, id -> nap());
    }
}
