package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.*;

import java.util.*;

public final class DonThueView extends BorderPane {
    private final PhienDangNhap phien;
    private final DatThueService service = new DatThueService();
    private final ListView<DonThue> list = new ListView<>();
    private final Label message = Ui.nhan("");
    private final TextArea detail = new TextArea();
    private final ComboBox<String> trangThai = new ComboBox<>();
    private final TextField timKiem = new TextField();
    private List<DonThue> duLieu = List.of();

    public DonThueView(PhienDangNhap p) {
        phien = p;
        detail.setEditable(false);
        detail.setWrapText(true);
        list.setId("don-nhan-vien");
        list.setPlaceholder(Ui.nhan("Không có đơn phù hợp với bộ lọc."));
        trangThai
                .getItems()
                .addAll(
                        "Tất cả",
                        "Chờ duyệt",
                        "Đã xác nhận",
                        "Đang thuê",
                        "Đã trả xe",
                        "Hoàn tất",
                        "Đã hủy",
                        "Từ chối");
        trangThai.setValue("Tất cả");
        trangThai.setAccessibleText("Lọc trạng thái đơn nhân viên");
        timKiem.setPromptText("Tìm mã đơn, tên khách hoặc biển số");
        timKiem.setAccessibleText("Tìm đơn thuê");
        trangThai.valueProperty().addListener((o, cu, moi) -> loc());
        timKiem.textProperty().addListener((o, cu, moi) -> loc());
        list.setCellFactory(
                v ->
                        new ListCell<>() {
                            @Override
                            protected void updateItem(DonThue b, boolean empty) {
                                super.updateItem(b, empty);
                                setText(
                                        empty || b == null
                                                ? null
                                                : "#"
                                                        + b.ma()
                                                        + " · "
                                                        + b.tenKhach()
                                                        + " · "
                                                        + Ui.trangThaiDon(b.trangThai())
                                                        + " · "
                                                        + Ui.ngayGio(b.batDau()));
                                setWrapText(true);
                                prefWidthProperty().bind(list.widthProperty().subtract(24));
                                setMaxWidth(Double.MAX_VALUE);
                            }
                        });
        list.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> hien(b));
        var bar = new FlowPane(10, 10);
        bar.getChildren()
                .add(
                        Ui.nut(
                                staff() ? "Giao nhận / thu hoàn" : "Biên bản / thanh toán",
                                () -> Ui.thu(message, this::xuLy)));
        if (staff()) {
            bar.getChildren().add(Ui.nut("Lập đơn hộ khách", this::lapHo));
        }
        bar.getChildren()
                .addAll(
                        Ui.nut("Nạp lại", this::nap),
                        Ui.nut(
                                staff() ? "Ghi nhận khách đồng ý" : "Đồng ý điều khoản",
                                () -> Ui.thu(message, this::dongY)),
                        Ui.nut("Hủy yêu cầu chờ duyệt", () -> lyDo(false)));
        if (staff()) {
            bar.getChildren()
                    .addAll(
                            Ui.nut("Cọc / phí muộn", () -> Ui.thu(message, this::dieuKhoan)),
                            Ui.nut("Xác nhận đơn", () -> Ui.thu(message, this::xacNhan)),
                            Ui.nut(
                                    "Duyệt địa chỉ giao xe",
                                    () -> Ui.thu(message, this::duyetDiaChi)),
                            Ui.nut("Từ chối", () -> lyDo(true)),
                            Ui.nut("Người lái tự lái", () -> Ui.thu(message, this::nguoiLai)),
                            Ui.nut("Địa điểm phục vụ", this::diaDiem),
                            Ui.nut(
                                    "Báo cáo thu / hoàn",
                                    () -> {
                                        var dialog =
                                                Ui.hopThoai(
                                                        getScene().getWindow(),
                                                        "Báo cáo thu / hoàn",
                                                        new BaoCaoView(phien));
                                        dialog.getDialogPane().setPrefSize(1000, 760);
                                        dialog.show();
                                    }));
        }
        var top = new VBox(12, bar, new FlowPane(12, 10, trangThai, timKiem), message);
        top.setPadding(new Insets(20));
        setTop(top);
        var split = new SplitPane(list, detail);
        split.setDividerPositions(.42);
        setCenter(split);
        sceneProperty()
                .addListener(
                        (o, a, b) -> {
                            if (a == null && b != null) {
                                nap();
                            }
                        });
    }

    private boolean staff() {
        return phien.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN;
    }

    private void xuLy() {
        var b = chon();
        var view = new XuLyDonView(phien, b.ma());
        var dialog =
                Ui.hopThoai(
                        getScene().getWindow(),
                        (staff() ? "Giao nhận / thu hoàn · đơn #" : "Biên bản / thanh toán · đơn #")
                                + b.ma(),
                        view);
        dialog.getDialogPane().setPrefSize(1080, 760);
        dialog.setOnHidden(e -> nap());
        dialog.show();
    }

    private void lapHo() {
        var view = new DanhMucView(() -> phien);
        var d = Ui.hopThoai(getScene().getWindow(), "Lập đơn hộ khách", view);
        d.getDialogPane().setPrefSize(1100, 740);
        d.setOnHidden(e -> nap());
        d.show();
    }

    private DonThue chon() {
        var b = list.getSelectionModel().getSelectedItem();
        if (b == null) {
            throw new IllegalArgumentException("Chọn một đơn thuê trước");
        }
        return b;
    }

    private void nap() {
        Ui.chay(
                this,
                message,
                () -> service.donThue(phien),
                rows -> {
                    duLieu = rows;
                    loc();
                });
    }

    private void loc() {
        var cu = list.getSelectionModel().getSelectedItem();
        var q = timKiem.getText().strip().toLowerCase(Locale.ROOT);
        var rows =
                duLieu.stream()
                        .filter(
                                b ->
                                        trangThai.getValue().equals("Tất cả")
                                                || Ui.trangThaiDon(b.trangThai())
                                                        .equals(trangThai.getValue()))
                        .filter(
                                b ->
                                        Long.toString(b.ma()).contains(q)
                                                || b.tenKhach().toLowerCase(Locale.ROOT).contains(q)
                                                || b.chiTiet().stream()
                                                        .anyMatch(
                                                                d ->
                                                                        d.bienSo()
                                                                                .toLowerCase(
                                                                                        Locale.ROOT)
                                                                                .contains(q)))
                        .toList();
        list.getItems().setAll(rows);
        if (cu != null) {
            rows.stream()
                    .filter(b -> b.ma() == cu.ma())
                    .findFirst()
                    .ifPresent(b -> list.getSelectionModel().select(b));
        }
        if (list.getSelectionModel().getSelectedItem() == null) {
            hien(null);
        }
        message.setText(rows.size() + " / " + duLieu.size() + " đơn thuê");
    }

    private void hien(DonThue b) {
        if (b == null) {
            detail.clear();
            return;
        }
        StringBuilder s =
                new StringBuilder(
                        "Đơn #"
                                + b.ma()
                                + " · "
                                + Ui.trangThaiDon(b.trangThai())
                                + "\nKhách: "
                                + b.tenKhach()
                                + "\n"
                                + b.batDau()
                                + " → "
                                + b.ketThuc()
                                + "\n"
                                + (b.hinhThuc().equals("WITH_DRIVER") ? "Có tài xế" : "Tự lái")
                                + "\nCách nhận: "
                                + Ui.ten(b.nhanXe().cachNhan())
                                + "\nNhận: "
                                + b.noiNhan()
                                + "\nNgười nhận: "
                                + b.nhanXe().nguoiNhan()
                                + " · "
                                + b.nhanXe().dienThoai()
                                + "\nChỉ dẫn: "
                                + Objects.toString(b.nhanXe().ghiChu(), "")
                                + (b.nhanXe().cachNhan() == ThongTinNhanXe.CachNhan.GIAO_TAN_NOI
                                        ? "\nĐịa chỉ: "
                                                + (b.xacNhanDiaChi() == null
                                                        ? "chờ nhân viên kiểm tra"
                                                        : "đã xác nhận phục vụ được")
                                        : "")
                                + "\nTrả xe: liên hệ cửa hàng để hẹn nhân viên tới lấy.\n\n");
        for (var d : b.chiTiet()) {
            s.append(d.bienSo())
                    .append(" · ")
                    .append(d.tenXe())
                    .append("\n")
                    .append(d.soNgay())
                    .append(" ngày × ")
                    .append(Ui.tien(d.donGia()))
                    .append("\nTiền xe: ")
                    .append(Ui.tien(d.tienXe()))
                    .append("\nTài xế: ")
                    .append(d.tyLeTaiXe())
                    .append("% = ")
                    .append(Ui.tien(d.tienTaiXe()))
                    .append("\nGiảm trả sớm: ")
                    .append(d.tyLeTraSom())
                    .append("% / nguyên ngày chưa dùng\nPhí muộn: ")
                    .append(Ui.tien(d.phiMuon()))
                    .append(" / giờ\n\n");
        }
        s.append("Tổng tiền thuê: ")
                .append(Ui.tien(b.tong()))
                .append("\nCọc thỏa thuận ban đầu: ")
                .append(Ui.tien(b.coc()))
                .append(" · Cọc cần đủ theo các xe còn thuê: ")
                .append(Ui.tien(b.cocCanDu()))
                .append(" (là khoản trả trước, không cộng vào tiền thuê)\n")
                .append(
                        b.lapDieuKhoan() == null
                                ? "Chưa có điều khoản cọc/phí muộn"
                                : b.dongYDieuKhoan() == null
                                        ? "Đang chờ khách đồng ý điều khoản"
                                        : "Khách đã đồng ý điều khoản: " + b.dongYDieuKhoan())
                .append("\nGhi chú: ")
                .append(Objects.toString(b.ghiChu(), ""));
        if (b.lyDo() != null) {
            s.append("\nLý do: ").append(b.lyDo());
        }
        detail.setText(s.toString());
    }

    private void dieuKhoan() {
        var b = chon();
        var f = new Ui.Form();
        f.chu("Cọc yêu cầu (VND)", b.coc());
        f.chu("Phí muộn / giờ / xe (VND)", b.chiTiet().getFirst().phiMuon());
        var m =
                Ui.nhan(
                        "Thay điều khoản sẽ yêu cầu khách đồng ý lại. Giá thuê đã chốt được giữ"
                                + " nguyên.");
        var body = new VBox(12, f, m);
        var d = Ui.hopThoai(getScene().getWindow(), "Đề xuất điều khoản", body);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Gửi điều khoản cho khách",
                                () ->
                                        Ui.thu(
                                                m,
                                                () -> {
                                                    var coc = f.so("Cọc yêu cầu (VND)");
                                                    var muon = f.so("Phí muộn / giờ / xe (VND)");
                                                    Ui.chay(
                                                            body,
                                                            m,
                                                            () -> {
                                                                service.deXuatDieuKhoan(
                                                                        phien,
                                                                        b.ma(),
                                                                        b.phienBan(),
                                                                        coc,
                                                                        muon);
                                                                return 0;
                                                            },
                                                            v -> {
                                                                d.close();
                                                                nap();
                                                            });
                                                })));
        d.show();
    }

    private void dongY() {
        var b = chon();
        var f = new Ui.Form();
        if (staff()) {
            f.chu("Căn cứ khách đồng ý tại quầy", "");
        }
        var m =
                Ui.nhan(
                        "Đồng ý tiền thuê "
                                + Ui.tien(b.tong())
                                + ", cọc "
                                + Ui.tien(b.coc())
                                + ", phí muộn "
                                + Ui.tien(b.chiTiet().getFirst().phiMuon())
                                + " / giờ / xe. Cọc là trả trước. Hãy đọc chi tiết trước khi xác"
                                + " nhận.");
        var body = new VBox(12, f, m);
        var d = Ui.hopThoai(getScene().getWindow(), "Đồng ý điều khoản", body);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Tôi xác nhận đồng ý",
                                () -> {
                                    String note =
                                            staff() ? f.chu("Căn cứ khách đồng ý tại quầy") : null;
                                    Ui.chay(
                                            body,
                                            m,
                                            () -> {
                                                service.dongYDieuKhoan(
                                                        phien, b.ma(), b.phienBan(), note);
                                                return 0;
                                            },
                                            v -> {
                                                d.close();
                                                nap();
                                            });
                                }));
        d.show();
    }

    private void xacNhan() {
        var b = chon();
        if (b.hinhThuc().equals("SELF_DRIVE")) {
            var alert =
                    new Alert(
                            Alert.AlertType.CONFIRMATION,
                            "Xác nhận toàn bộ xe và giữ lịch cho đơn #" + b.ma() + "?",
                            ButtonType.OK,
                            ButtonType.CANCEL);
            alert.initOwner(getScene().getWindow());
            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                Ui.chay(
                        this,
                        message,
                        () -> {
                            service.xacNhan(phien, b.ma(), b.phienBan(), Map.of());
                            return 0;
                        },
                        v -> nap());
            }
            return;
        }
        Ui.chay(
                this,
                message,
                () -> new HoSoService().taiXe(phien),
                drivers -> {
                    var f = new Ui.Form();
                    var choices = new LinkedHashMap<Long, ComboBox<TaiXe>>();
                    var checks = new LinkedHashMap<Long, CheckBox>();
                    var plans = new LinkedHashMap<Long, TextArea>();
                    for (var ct : b.chiTiet()) {
                        choices.put(ct.ma(), f.chon("Tài xế xe " + ct.bienSo(), drivers, null));
                        checks.put(
                                ct.ma(),
                                f.them(
                                        "Giấy phép xe " + ct.bienSo(),
                                        new CheckBox("Đã đối chiếu hạng giấy phép phù hợp xe")));
                        var plan = new TextArea();
                        plan.setPrefRowCount(2);
                        plan.setWrapText(true);
                        plans.put(ct.ma(), f.them("Phục vụ/nghỉ xe " + ct.bienSo(), plan));
                    }
                    var m =
                            Ui.nhan(
                                    "Một tài xế cho mỗi xe. Hệ thống kiểm tra trạng thái, hạn giấy"
                                        + " phép và lịch; nhân viên đối chiếu hạng với xe và ghi kế"
                                        + " hoạch phục vụ/nghỉ.");
                    var body = new VBox(12, f, m);
                    var d =
                            Ui.hopThoai(
                                    getScene().getWindow(), "Phân công và xác nhận", Ui.cuon(body));
                    body.getChildren()
                            .add(
                                    Ui.nut(
                                            "Xác nhận toàn bộ đơn",
                                            () ->
                                                    Ui.thu(
                                                            m,
                                                            () -> {
                                                                var map =
                                                                        new LinkedHashMap<
                                                                                Long,
                                                                                DatThueService
                                                                                        .PhanCong>();
                                                                for (var ct : b.chiTiet()) {
                                                                    var driver =
                                                                            choices.get(ct.ma())
                                                                                    .getValue();
                                                                    if (driver == null) {
                                                                        throw new IllegalArgumentException(
                                                                                "Chọn tài xế cho"
                                                                                    + " từng xe");
                                                                    }
                                                                    map.put(
                                                                            ct.ma(),
                                                                            new DatThueService
                                                                                    .PhanCong(
                                                                                    driver.ma(),
                                                                                    checks.get(
                                                                                                    ct
                                                                                                            .ma())
                                                                                            .isSelected(),
                                                                                    plans.get(
                                                                                                    ct
                                                                                                            .ma())
                                                                                            .getText()));
                                                                }
                                                                Ui.chay(
                                                                        body,
                                                                        m,
                                                                        () -> {
                                                                            service.xacNhan(
                                                                                    phien,
                                                                                    b.ma(),
                                                                                    b.phienBan(),
                                                                                    map);
                                                                            return 0;
                                                                        },
                                                                        v -> {
                                                                            d.close();
                                                                            nap();
                                                                        });
                                                            })));
                    d.show();
                });
    }

    private void lyDo(boolean reject) {
        Ui.thu(
                message,
                () -> {
                    var b = chon();
                    var input = new TextInputDialog();
                    input.initOwner(getScene().getWindow());
                    input.setTitle(reject ? "Từ chối đơn" : "Hủy yêu cầu");
                    input.setHeaderText("Lý do cho đơn #" + b.ma());
                    input.showAndWait()
                            .ifPresent(
                                    reason ->
                                            Ui.chay(
                                                    this,
                                                    message,
                                                    () -> {
                                                        service.ketThucChoDuyet(
                                                                phien,
                                                                b.ma(),
                                                                b.phienBan(),
                                                                reject,
                                                                reason);
                                                        return 0;
                                                    },
                                                    v -> nap()));
                });
    }

    private void diaDiem() {
        var f = new Ui.Form();
        f.chu("Tên địa điểm", "");
        f.chu("Địa chỉ", "");
        f.chu("Điện thoại", "");
        var m =
                Ui.nhan(
                        "Thêm địa điểm cửa hàng hỗ trợ để khách chọn. Không ghi địa chỉ mẫu như địa"
                                + " chỉ thật.");
        var body = new VBox(12, f, m);
        var d = Ui.hopThoai(getScene().getWindow(), "Thêm địa điểm phục vụ", body);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Lưu địa điểm",
                                () -> {
                                    var loc =
                                            new DatThueService.DiaDiem(
                                                    0,
                                                    f.chu("Tên địa điểm"),
                                                    f.chu("Địa chỉ"),
                                                    f.chu("Điện thoại"),
                                                    "HOAT_DONG");
                                    Ui.chay(
                                            body,
                                            m,
                                            () -> {
                                                service.luuDiaDiem(phien, loc);
                                                return 0;
                                            },
                                            v -> {
                                                d.close();
                                                message.setText("Đã lưu địa điểm.");
                                            });
                                }));
        d.show();
    }

    private void duyetDiaChi() {
        var b = chon();
        if (b.nhanXe().cachNhan() != ThongTinNhanXe.CachNhan.GIAO_TAN_NOI) {
            throw new IllegalArgumentException("Đơn này nhận tại cửa hàng");
        }
        var confirm =
                new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Đã tra cứu và xác nhận có thể giao/đón tại địa chỉ này?\n\n"
                                + b.noiNhan()
                                + "\nLiên hệ: "
                                + b.nhanXe().nguoiNhan()
                                + " · "
                                + b.nhanXe().dienThoai(),
                        ButtonType.OK,
                        ButtonType.CANCEL);
        confirm.initOwner(getScene().getWindow());
        confirm.setHeaderText("Kiểm tra địa chỉ đơn #" + b.ma());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Ui.chay(
                    this,
                    message,
                    () -> {
                        service.xacNhanDiaChi(phien, b.ma(), b.phienBan());
                        return 0;
                    },
                    v -> nap());
        }
    }

    private void nguoiLai() {
        var b = chon();
        if (!b.hinhThuc().equals("SELF_DRIVE")) {
            throw new IllegalArgumentException("Chọn đơn tự lái");
        }
        Ui.chay(
                this,
                message,
                () -> new NguoiLaiService().nguoiLai(phien, b.ma()),
                nguoi -> {
                    var f = new Ui.Form();
                    var xe =
                            f.chon(
                                    "Chi tiết xe",
                                    b.chiTiet().stream()
                                            .filter(d -> d.trangThai().equals("CHUA_GIAO"))
                                            .toList(),
                                    null);
                    xe.setConverter(
                            new javafx.util.StringConverter<>() {
                                @Override
                                public String toString(DonThue.ChiTiet d) {
                                    return d == null ? "" : d.bienSo() + " - " + d.tenXe();
                                }

                                @Override
                                public DonThue.ChiTiet fromString(String s) {
                                    throw new UnsupportedOperationException();
                                }
                            });
                    var name = f.chu("Họ tên người lái", "");
                    var id = f.chu("Giấy tờ nhận dạng", "");
                    var license = f.chu("Số giấy phép", "");
                    var cls = f.chu("Hạng giấy phép", "");
                    var expiry = f.ngay("Hạn giấy phép", null);
                    var check =
                            f.them(
                                    "Đối chiếu giấy phép",
                                    new CheckBox("Đã kiểm tra giấy tờ và hạng phù hợp xe"));
                    xe.valueProperty()
                            .addListener(
                                    (o, a, ct) -> {
                                        var n =
                                                nguoi.stream()
                                                        .filter(
                                                                x ->
                                                                        ct != null
                                                                                && x.maChiTiet()
                                                                                        == ct.ma())
                                                        .findFirst()
                                                        .orElse(null);
                                        name.setText(n == null ? "" : n.hoTen());
                                        id.setText(n == null ? "" : n.cccd());
                                        license.setText(n == null ? "" : n.soGiayPhep());
                                        cls.setText(n == null ? "" : n.hangGiayPhep());
                                        expiry.setValue(n == null ? null : n.hanGiayPhep());
                                        check.setSelected(false);
                                    });
                    var m =
                            Ui.nhan(
                                    "Cần đủ người lái đã kiểm tra trước khi giao từng xe. Khách"
                                            + " đứng tên đơn có thể khác người lái.");
                    var box = new VBox(12, f, m);
                    var d = Ui.hopThoai(getScene().getWindow(), "Xác minh người lái tự lái", box);
                    box.getChildren()
                            .add(
                                    Ui.nut(
                                            "Lưu xác minh",
                                            () ->
                                                    Ui.thu(
                                                            m,
                                                            () -> {
                                                                if (xe.getValue() == null) {
                                                                    throw new IllegalArgumentException(
                                                                            "Chọn xe");
                                                                }
                                                                var n =
                                                                        new NguoiLaiService
                                                                                .NguoiLai(
                                                                                xe.getValue().ma(),
                                                                                name.getText(),
                                                                                id.getText(),
                                                                                license.getText(),
                                                                                cls.getText(),
                                                                                f.ngay(
                                                                                        "Hạn giấy"
                                                                                            + " phép"),
                                                                                check.isSelected());
                                                                Ui.chay(
                                                                        box,
                                                                        m,
                                                                        () -> {
                                                                            new NguoiLaiService()
                                                                                    .xacMinh(
                                                                                            phien,
                                                                                            n);
                                                                            return 0;
                                                                        },
                                                                        v -> {
                                                                            d.close();
                                                                            nap();
                                                                        });
                                                            })));
                    d.show();
                });
    }
}
