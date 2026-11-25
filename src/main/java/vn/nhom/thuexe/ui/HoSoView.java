package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.*;

import java.time.LocalDate;
import java.util.*;
import java.text.Normalizer;

public final class HoSoView extends BorderPane {
    private final PhienDangNhap phien;
    private final boolean caNhan;
    private final ComboBox<String> loai = new ComboBox<>();
    private final ComboBox<String> boLoc = new ComboBox<>();
    private final TextField search = new TextField();
    private final ListView<Object> list = new ListView<>();
    private final Label message = Ui.nhan("");
    private List<?> data = List.of();

    public HoSoView(PhienDangNhap p, boolean self) {
        phien = p;
        caNhan = self;
        loai.getItems().addAll("Khách hàng", "Tài xế");
        loai.setValue("Khách hàng");
        loai.setVisible(!self);
        loai.setManaged(!self);
        loai.valueProperty().addListener((o, a, b) -> {
                capNhatBoLoc();
                nap();
                });

        capNhatBoLoc();

        boLoc.valueProperty().addListener((o, a, b) -> loc());

        boLoc.setVisible(!self);
        boLoc.setManaged(!self);
        search.setPromptText("Tìm tên, điện thoại, giấy tờ");
        search.textProperty().addListener((o, a, b) -> loc());
        var add =
                Ui.nut(
                        "Thêm hồ sơ",
                        () -> {
                            if (loai.getValue().equals("Khách hàng")) {
                                khach(null);
                            } else {
                                taiXe(null);
                            }
                        });
        add.setVisible(!self);
        add.setManaged(!self);
        var top =
                new VBox(
                        12,
                        new FlowPane(
                                10,
                                10,
                                loai,
                                boLoc,
                                Ui.nut("Nạp lại", this::nap),
                                add,
                                Ui.nut(
                                        "Sửa hồ sơ",
                                        () ->
                                                Ui.thu(
                                                        message,
                                                        () -> {
                                                            var x =
                                                                    list.getSelectionModel()
                                                                            .getSelectedItem();
                                                            if (x == null) {
                                                                throw new IllegalArgumentException(
                                                                        "Chọn hồ sơ trước");
                                                            }
                                                            if (x instanceof KhachHang k) {
                                                                khach(k);
                                                            } else {
                                                                taiXe((TaiXe) x);
                                                            }
                                                        })),
                                Ui.nut(
                                        "Lịch tài xế",
                                        () ->
                                                Ui.thu(
                                                        message,
                                                        () -> {
                                                            var x =
                                                                    list.getSelectionModel()
                                                                            .getSelectedItem();
                                                            if (!(x instanceof TaiXe t)) {
                                                                throw new IllegalArgumentException(
                                                                        "Chọn hồ sơ tài xế");
                                                            }
                                                            Ui.chay(
                                                                    this,
                                                                    message,
                                                                    () ->
                                                                            new DatThueService()
                                                                                    .lichTaiXe(
                                                                                            phien,
                                                                                            t.ma()),
                                                                    r ->
                                                                            Ui.hopThoai(
                                                                                            getScene()
                                                                                                    .getWindow(),
                                                                                            "Lịch của"
                                                                                                + " "
                                                                                                    + t
                                                                                                            .hoTen(),
                                                                                            Ui.nhan(
                                                                                                    r
                                                                                                                    .isEmpty()
                                                                                                            ? "Chưa có"
                                                                                                                  + " lịch"
                                                                                                                  + " đã xác"
                                                                                                                  + " nhận"
                                                                                                            : r
                                                                                                                    .stream()
                                                                                                                    .map(
                                                                                                                            b ->
                                                                                                                                    "#"
                                                                                                                                            + b
                                                                                                                                                    .ma()
                                                                                                                                            + " · "
                                                                                                                                            + b
                                                                                                                                                    .batDau()
                                                                                                                                            + " → "
                                                                                                                                            + b
                                                                                                                                                    .ketThuc())
                                                                                                                    .reduce(
                                                                                                                            (a,
                                                                                                                                    b) ->
                                                                                                                                    a
                                                                                                                                            + "\n"
                                                                                                                                            + b)
                                                                                                                    .orElse(
                                                                                                                            "")))
                                                                                    .show());
                                                        }))),
                        search,
                        message);
        top.setPadding(new Insets(20));
        setTop(top);
        setCenter(list);
        
        list.setCellFactory(view -> new ListCell<>() {
        @Override
        protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                setText(null);
                return;
                }

                if (item instanceof TaiXe t) {
                setText(
                        t.toString()
                        + " | GPLX đến: "
                        + t.hanGiayPhep()
                        + canhBaoGiayPhep(
                                t.hanGiayPhep(),
                                LocalDate.now())
                );
                } else {
                setText(item.toString());
                }
        }
        });

        sceneProperty()
                .addListener(
                        (o, a, b) -> {
                            if (a == null && b != null) {
                                nap();
                            }
                        });
    }

    private void nap() {
        boolean khach = loai.getValue().equals("Khách hàng");
        Ui.chay(
                this,
                message,
                () ->
                        caNhan
                                ? List.of(new HoSoService().khachHang(phien, phien.maHoSo()))
                                : khach
                                        ? new HoSoService().khachHang(phien)
                                        : new HoSoService().taiXe(phien),
                r -> {
                    data = r;
                    loc();
                });
    }

        static String canhBaoGiayPhep(LocalDate han, LocalDate ngay) {
        if (han.isBefore(ngay)) {
                return " [GPLX ĐÃ HẾT HẠN]";
        }

        if (!han.isAfter(ngay.plusDays(30))) {
                return " [GPLX SẮP HẾT HẠN]";
        }

        return "";
        }



     static String chuanHoaTimKiem(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
        }

    
        private void loc() {
        var q = chuanHoaTimKiem(search.getText().strip());
        var ngay = LocalDate.now();

        list.getItems()
                .setAll(
                        data.stream()
                                .filter(
                                        o -> phuHopBoLoc(
                                                o,
                                                boLoc.getValue(),
                                                ngay))
                                .filter(
                                        o -> {
                                                String s =
                                                        o instanceof KhachHang k
                                                                ? k.toString()
                                                                        + " "
                                                                        + Objects.toString(k.cccd(), "")
                                                                : o.toString()
                                                                        + " "
                                                                        + ((TaiXe) o).dienThoai()
                                                                        + " "
                                                                        + ((TaiXe) o).soGiayPhep();

                                                return chuanHoaTimKiem(s).contains(q);
                                        })
                                .toList());
        }


    private void khach(KhachHang k) {
        HoSoKhachDialog.mo(getScene().getWindow(), phien, k, caNhan, id -> nap());
    }

        private void capNhatBoLoc() {
        if ("Tài xế".equals(loai.getValue())) {
                boLoc.getItems().setAll(
                        "Tất cả",
                        "Đang làm việc",
                        "Nghỉ việc",
                        "GPLX sắp hết hạn",
                        "GPLX đã hết hạn");
        } else {
                boLoc.getItems().setAll(
                        "Tất cả",
                        "Thiếu CCCD",
                        "Đã có CCCD");
        }

        boLoc.setValue("Tất cả");
        }


private static boolean phuHopBoLoc(
        Object o,
        String luaChon,
        LocalDate ngay
) {
    if (luaChon == null || "Tất cả".equals(luaChon)) {
        return true;
    }

    if (o instanceof KhachHang k) {
        boolean thieuCccd =
                k.cccd() == null || k.cccd().isBlank();

        return switch (luaChon) {
            case "Thiếu CCCD" -> thieuCccd;
            case "Đã có CCCD" -> !thieuCccd;
            default -> true;
        };
    }

    if (o instanceof TaiXe t) {
        return switch (luaChon) {
            case "Đang làm việc" ->
                    t.trangThai() == TaiXe.TrangThai.DANG_LAM;

            case "Nghỉ việc" ->
                    t.trangThai() == TaiXe.TrangThai.NGHI_VIEC;

            case "GPLX sắp hết hạn" ->
                    !t.hanGiayPhep().isBefore(ngay)
                    && !t.hanGiayPhep().isAfter(
                            ngay.plusDays(30));

            case "GPLX đã hết hạn" ->
                    t.hanGiayPhep().isBefore(ngay);

            default -> true;
        };
    }

    return false;
}


    private void taiXe(TaiXe t) {
        var f = new Ui.Form();
        f.chu("Họ tên", t == null ? "" : t.hoTen());
        f.ngay("Ngày sinh", t == null ? null : t.ngaySinh());
        f.chu("Điện thoại", t == null ? "" : t.dienThoai());
        f.chu("Email", t == null ? null : t.email());
        f.chu("Địa chỉ", t == null ? null : t.diaChi());
        f.ngay("Ngày vào làm", t == null ? LocalDate.now() : t.ngayVaoLam());
        var state =
                f.chon(
                        "Trạng thái",
                        List.of(TaiXe.TrangThai.values()),
                        t == null ? TaiXe.TrangThai.DANG_LAM : t.trangThai());
        f.chu("Số giấy phép", t == null ? "" : t.soGiayPhep());
        f.chu("Hạng giấy phép", t == null ? "" : t.hangGiayPhep());
        f.ngay("Hạn giấy phép", t == null ? null : t.hanGiayPhep());
        f.chu("Kinh nghiệm năm (có thể trống)", t == null ? null : t.namKinhNghiem());
        var msg = Ui.nhan("Tài xế hưởng lương cố định. Không khai báo phí lái theo giờ.");
        var body = new VBox(12, Ui.cuon(f), msg);
        body.setPrefHeight(620);
        var d = Ui.hopThoai(getScene().getWindow(), "Hồ sơ tài xế", body);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Lưu tài xế",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    var n =
                                                            new TaiXe(
                                                                    t == null ? 0 : t.ma(),
                                                                    f.chu("Họ tên"),
                                                                    f.ngay("Ngày sinh"),
                                                                    f.chu("Điện thoại"),
                                                                    f.chu("Email"),
                                                                    f.chu("Địa chỉ"),
                                                                    f.ngay("Ngày vào làm"),
                                                                    state.getValue(),
                                                                    f.chu("Số giấy phép"),
                                                                    f.chu("Hạng giấy phép"),
                                                                    f.ngay("Hạn giấy phép"),
                                                                    f.soNguyenTrong(
                                                                            "Kinh nghiệm năm (có"
                                                                                + " thể trống)"),
                                                                    t == null
                                                                            ? null
                                                                            : t.phienBan());
                                                    Ui.chay(
                                                            body,
                                                            msg,
                                                            () ->
                                                                    new HoSoService()
                                                                            .luuTaiXe(phien, n),
                                                            id -> {
                                                                d.close();
                                                                nap();
                                                            });
                                                })));
        d.show();
    }
}
        
