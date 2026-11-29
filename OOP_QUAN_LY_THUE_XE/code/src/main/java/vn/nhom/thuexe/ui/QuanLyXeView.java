package vn.nhom.thuexe.ui;

import java.math.BigDecimal;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.BieuGiaRepository;
import vn.nhom.thuexe.service.*;

import java.time.*;
import java.util.*;

public final class QuanLyXeView extends BorderPane {
    private final PhienDangNhap phien;
    private final ListView<PhienBanXe> list = new ListView<>();
    private final Label message = Ui.nhan("");
    private List<PhienBanXe> data = List.of();
    private final TextField search = new TextField();
    private final ComboBox<String> locLoai = new ComboBox<>(), locTrangThai = new ComboBox<>();

    public QuanLyXeView(PhienDangNhap p) {
        phien = p;
        search.setPromptText("Tìm tên xe / biển số");
        search.setAccessibleText("Tìm xe quản lý");
        locLoai.getItems().addAll("Tất cả loại xe", "Ô tô", "Xe máy");
        locLoai.setValue("Tất cả loại xe");
        locTrangThai.getItems().add("Tất cả tình trạng");
        for (var state : TrangThaiXe.values()) {
            locTrangThai.getItems().add(Ui.ten(state));
        }
        locTrangThai.setValue("Tất cả tình trạng");
        locLoai.setAccessibleText("Lọc loại xe");
        locTrangThai.setAccessibleText("Lọc tình trạng xe");
        var labelLoai = Ui.nhan("Loại xe");
        labelLoai.setLabelFor(locLoai);
        var labelTrangThai = Ui.nhan("Tình trạng vận hành");
        labelTrangThai.setLabelFor(locTrangThai);
        var filters =
                new FlowPane(
                        14,
                        10,
                        new VBox(5, labelLoai, locLoai),
                        new VBox(5, labelTrangThai, locTrangThai),
                        Ui.nut(
                                "Xóa bộ lọc",
                                () -> {
                                    search.clear();
                                    locLoai.setValue("Tất cả loại xe");
                                    locTrangThai.setValue("Tất cả tình trạng");
                                }));
        search.textProperty().addListener((o, a, b) -> loc());
        locLoai.valueProperty().addListener((o, a, b) -> loc());
        locTrangThai.valueProperty().addListener((o, a, b) -> loc());
        list.setAccessibleText("Danh sách xe quản lý");
        list.setPlaceholder(Ui.nhan("Không có xe phù hợp. Thử xóa bộ lọc hoặc nạp lại dữ liệu."));
        var bar =
                new FlowPane(
                        10,
                        10,
                        Ui.nut("Nạp lại", this::nap),
                        Ui.nut("Thêm xe", () -> sua(null)),
                        Ui.nut("Sửa xe", () -> Ui.thu(message, () -> sua(chon()))),
                        Ui.nut("Biểu giá", () -> Ui.thu(message, () -> gia(chon()))));
        var top = new VBox(14, bar, search, filters, message);
        top.setPadding(new Insets(20));
        setTop(top);
        setCenter(list);
        sceneProperty()
                .addListener(
                        (o, a, b) -> {
                            if (a == null && b != null) {
                                nap();
                            }
                        });
    }

    private PhienBanXe chon() {
        var x = list.getSelectionModel().getSelectedItem();
        if (x == null) {
            throw new IllegalArgumentException("Chọn một xe trước");
        }
        return x;
    }

    private void loc() {
        var q = search.getText().strip().toLowerCase(Locale.ROOT);
        list.getSelectionModel().clearSelection();
        list.getItems()
                .setAll(
                        data.stream()
                                .filter(x -> x.toString().toLowerCase(Locale.ROOT).contains(q))
                                .filter(
                                        x ->
                                                locLoai.getValue().equals("Tất cả loại xe")
                                                        || (locLoai.getValue().equals("Ô tô")
                                                                ? x.xe() instanceof OTo
                                                                : x.xe() instanceof XeMay))
                                .filter(
                                        x ->
                                                locTrangThai.getValue().equals("Tất cả tình trạng")
                                                        || Ui.ten(x.xe().getTrangThai())
                                                                .equals(locTrangThai.getValue()))
                                .toList());
        message.setText(list.getItems().size() + " / " + data.size() + " xe hiển thị");
    }

    private void nap() {
        Ui.chay(
                this,
                message,
                () -> new XeService().tatCa(),
                r -> {
                    data = r;
                    loc();
                });
    }

    private void sua(PhienBanXe cu) {
        var x = cu == null ? null : cu.xe();
        var f = new Ui.Form();
        var loai =
                f.chon(
                        "Loại xe",
                        List.of("Ô tô", "Xe máy"),
                        x instanceof XeMay ? "Xe máy" : "Ô tô");
        loai.setDisable(cu != null);
        f.chu("Biển số", x == null ? "" : x.getBienSo());
        f.chu("Hãng", x == null ? "" : x.getHang());
        f.chu("Dòng xe", x == null ? "" : x.getDongXe());
        f.chu("Năm sản xuất", x == null ? Year.now().getValue() : x.getNamSanXuat());
        f.chu("Màu", x == null ? "" : x.getMauSac());
        var energy =
                f.chon(
                        "Năng lượng",
                        List.of(LoaiNangLuong.values()),
                        x == null ? LoaiNangLuong.XANG : x.getLoaiNangLuong());
        var status =
                f.chon(
                        "Tình trạng",
                        List.of(TrangThaiXe.values()),
                        x == null ? TrangThaiXe.SAN_SANG : x.getTrangThai());
        f.chu("Công suất kW (có thể trống)", x == null ? null : x.getCongSuatDongCo());
        var seat = f.chu("Số chỗ ô tô", x instanceof OTo o ? o.getSoCho() : 5);
        var type = f.chu("Kiểu xe máy", x instanceof XeMay m ? m.getKieuXeMay() : "");
        var cc =
                f.chu(
                        "Dung tích cc (xe máy xăng)",
                        x instanceof XeMay m ? m.getDungTichXiLanh() : null);
        Runnable fields =
                () -> {
                    boolean car = loai.getValue().equals("Ô tô");
                    seat.setDisable(!car);
                    type.setDisable(car);
                    cc.setDisable(car || energy.getValue() == LoaiNangLuong.DIEN);
                };
        loai.valueProperty().addListener((o, a, b) -> fields.run());
        energy.valueProperty()
                .addListener(
                        (o, a, b) -> {
                            if (b == LoaiNangLuong.DIEN) {
                                cc.clear();
                            }
                            fields.run();
                        });
        fields.run();
        var msg = Ui.nhan("Để trống thông số chưa biết. Loại xe được giữ sau khi tạo.");
        var body = new VBox(12, Ui.cuon(f), msg);
        var d = Ui.hopThoai(getScene().getWindow(), cu == null ? "Thêm xe" : "Sửa xe", body);
        body.setPrefHeight(620);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Lưu xe",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    long id = x == null ? 1 : x.getMaXe();
                                                    Xe moi;
                                                    if (loai.getValue().equals("Ô tô")) {
                                                        moi =
                                                                new OTo(
                                                                        id,
                                                                        f.chu("Biển số"),
                                                                        f.chu("Hãng"),
                                                                        f.chu("Dòng xe"),
                                                                        f.nguyen("Năm sản xuất"),
                                                                        f.chu("Màu"),
                                                                        energy.getValue(),
                                                                        status.getValue(),
                                                                        f.nguyen("Số chỗ ô tô"));
                                                    } else {
                                                        moi =
                                                                new XeMay(
                                                                        id,
                                                                        f.chu("Biển số"),
                                                                        f.chu("Hãng"),
                                                                        f.chu("Dòng xe"),
                                                                        f.nguyen("Năm sản xuất"),
                                                                        f.chu("Màu"),
                                                                        energy.getValue(),
                                                                        status.getValue(),
                                                                        f.chu("Kiểu xe máy"),
                                                                        energy.getValue()
                                                                                        == LoaiNangLuong
                                                                                                .DIEN
                                                                                ? null
                                                                                : f.soThucTrong(
                                                                                        "Dung tích"
                                                                                            + " cc (xe"
                                                                                            + " máy xăng)"));
                                                    }
                                                    moi.setCongSuatDongCo(
                                                            f.soThucTrong(
                                                                    "Công suất kW (có thể trống)"));
                                                    Ui.chay(
                                                            body,
                                                            msg,
                                                            () ->
                                                                    new XeService()
                                                                            .luu(
                                                                                    phien,
                                                                                    moi,
                                                                                    cu == null
                                                                                            ? null
                                                                                            : cu
                                                                                                    .phienBan(),
                                                                                    cu == null),
                                                            v -> {
                                                                d.close();
                                                                nap();
                                                            });
                                                })));
        d.show();
    }

    private void gia(PhienBanXe xe) {
        var prices = new ListView<BieuGiaRepository.BanGia>();
        prices.setPrefHeight(180);
        prices.setPlaceholder(Ui.nhan("Xe chưa có biểu giá. Chọn Tạo bản nháp để thêm."));
        prices.setCellFactory(
                l ->
                        new ListCell<>() {
                            @Override
                            protected void updateItem(BieuGiaRepository.BanGia ban, boolean empty) {
                                super.updateItem(ban, empty);
                                setText(
                                        empty || ban == null
                                                ? null
                                                : "#"
                                                        + ban.gia().getMaBieuGia()
                                                        + " · "
                                                        + Ui.ten(ban.gia().getTrangThai())
                                                        + " · Từ "
                                                        + ngayGio(ban.gia().getHieuLucTu()));
                            }
                        });
        var detail = new TextArea();
        detail.setEditable(false);
        detail.setWrapText(true);
        detail.setPrefRowCount(7);
        var msg = Ui.nhan("");
        var body = new VBox(12, Ui.nhan(xe.toString()), prices, detail, msg);
        body.setPadding(new Insets(12));
        var d = Ui.hopThoai(getScene().getWindow(), "Biểu giá theo phiên bản", body);
        Runnable nap =
                () ->
                        Ui.chay(
                                body,
                                msg,
                                () -> new BieuGiaService().tatCa(phien, xe.xe().getMaXe()),
                                r -> {
                                    prices.getItems().setAll(r);
                                    detail.clear();
                                });
        prices.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (o, a, b) -> {
                            if (b == null) {
                                return;
                            }
                            var g = b.gia();
                            StringBuilder s =
                                    new StringBuilder(
                                            "Từ "
                                                    + ngayGio(g.getHieuLucTu())
                                                    + " đến "
                                                    + (g.getHieuLucDen() == null
                                                            ? "không giới hạn"
                                                            : ngayGio(g.getHieuLucDen()))
                                                    + "\nGiới hạn ưu đãi: "
                                                    + g.getGioiHanUuDai()
                                                    + "% · giảm trả sớm: "
                                                    + g.getTyLeGiamTraSom()
                                                    + "% · tài xế: "
                                                    + g.getPhuThuTaiXe()
                                                    + "%\n");
                            for (var m : g.getCacMucGia()) {
                                s.append(m.ngayToiThieu())
                                        .append("–")
                                        .append(Objects.toString(m.ngayToiDa(), "∞"))
                                        .append(" ngày: ")
                                        .append(Ui.tien(m.donGiaNgay()))
                                        .append(" / ngày\n");
                            }
                            detail.setText(s.toString());
                        });
        body.getChildren()
                .add(
                        new FlowPane(
                                10,
                                10,
                                Ui.nut("Nạp lại", nap),
                                Ui.nut("Tạo bản nháp", () -> suaGia(xe, null, nap)),
                                Ui.nut(
                                        "Sửa bản nháp",
                                        () ->
                                                Ui.thu(
                                                        msg,
                                                        () -> {
                                                            var b =
                                                                    prices.getSelectionModel()
                                                                            .getSelectedItem();
                                                            if (b == null) {
                                                                throw new IllegalArgumentException(
                                                                        "Chọn biểu giá");
                                                            }
                                                            if (b.gia().getTrangThai()
                                                                    != TrangThaiBieuGia.DANG_SOAN) {
                                                                throw new IllegalStateException(
                                                                        "Không sửa giá đã công bố");
                                                            }
                                                            suaGia(xe, b, nap);
                                                        })),
                                Ui.nut(
                                        "Công bố",
                                        () ->
                                                Ui.thu(
                                                        msg,
                                                        () -> {
                                                            var b =
                                                                    prices.getSelectionModel()
                                                                            .getSelectedItem();
                                                            if (b == null) {
                                                                throw new IllegalArgumentException(
                                                                        "Chọn biểu giá");
                                                            }
                                                            var f = new Ui.Form();
                                                            var opened =
                                                                    prices.getItems().stream()
                                                                            .filter(
                                                                                    v ->
                                                                                            v.gia()
                                                                                                                    .getTrangThai()
                                                                                                            == TrangThaiBieuGia
                                                                                                                    .DA_CONG_BO
                                                                                                    && v.gia()
                                                                                                                    .getHieuLucDen()
                                                                                                            == null)
                                                                            .toList();
                                                            var old =
                                                                    f.chon(
                                                                            "Kết thúc bản đang mở"
                                                                                + " (nếu thay thế)",
                                                                            opened,
                                                                            null);
                                                            var m =
                                                                    Ui.nhan(
                                                                            "Bản công bố sẽ khóa"
                                                                                + " đơn giá. Nếu"
                                                                                + " thay thế, bản"
                                                                                + " cũ kết thúc"
                                                                                + " đúng lúc bản"
                                                                                + " mới bắt đầu.");
                                                            var box = new VBox(12, f, m);
                                                            var dialog =
                                                                    Ui.hopThoai(
                                                                            getScene().getWindow(),
                                                                            "Công bố biểu giá",
                                                                            box);
                                                            box.getChildren()
                                                                    .add(
                                                                            Ui.nut(
                                                                                    "Xác nhận công"
                                                                                        + " bố",
                                                                                    () -> {
                                                                                        Long
                                                                                                previous =
                                                                                                        old
                                                                                                                                .getValue()
                                                                                                                        == null
                                                                                                                ? null
                                                                                                                : old.getValue()
                                                                                                                        .gia()
                                                                                                                        .getMaBieuGia();
                                                                                        Ui.chay(
                                                                                                box,
                                                                                                m,
                                                                                                () -> {
                                                                                                    new BieuGiaService()
                                                                                                            .congBo(
                                                                                                                    phien,
                                                                                                                    xe.xe()
                                                                                                                            .getMaXe(),
                                                                                                                    b.gia()
                                                                                                                            .getMaBieuGia(),
                                                                                                                    b
                                                                                                                            .phienBan(),
                                                                                                                    previous);
                                                                                                    return 0;
                                                                                                },
                                                                                                v -> {
                                                                                                    dialog
                                                                                                            .close();
                                                                                                    nap
                                                                                                            .run();
                                                                                                });
                                                                                    }));
                                                            dialog.show();
                                                        }))));
        d.show();
        nap.run();
    }

    private static String ngayGio(LocalDateTime value) {
        return java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").format(value);
    }

    private void suaGia(PhienBanXe xe, BieuGiaRepository.BanGia cu, Runnable reload) {
        var g = cu == null ? null : cu.gia();
        var f = new Ui.Form();
        f.chu(
                "Hiệu lực từ (yyyy-MM-ddTHH:mm)",
                g == null
                        ? LocalDateTime.now().plusMinutes(5).withSecond(0).withNano(0)
                        : g.getHieuLucTu());
        f.chu("Hiệu lực đến (có thể trống)", g == null ? null : g.getHieuLucDen());
        f.chu("Giới hạn ưu đãi dài ngày %", g == null ? 20 : g.getGioiHanUuDai());
        f.chu("Giảm nguyên ngày trả sớm %", g == null ? 80 : g.getTyLeGiamTraSom());

        var tiers = new TextArea();
        tiers.setPromptText(
                "Mỗi dòng: ngày từ, ngày đến, giá/ngày. Dùng * cho không giới hạn.\n"
                    + "Ví dụ: 1,3,500000\n"
                    + "4,*,450000");
        tiers.setPrefRowCount(6);
        if (g != null) {
            tiers.setText(
                    g.getCacMucGia().stream()
                            .map(
                                    m ->
                                            m.ngayToiThieu()
                                                    + ","
                                                    + Objects.toString(m.ngayToiDa(), "*")
                                                    + ","
                                                    + m.donGiaNgay())
                            .reduce((a, b) -> a + "\n" + b)
                            .orElse(""));
        }
        var msg =
                Ui.nhan(
                        "Mức công bố phải liên tục từ 1 đến *. Đơn giá không tăng, tổng tiền không"
                            + " giảm khi qua mốc.");
        var body =
                new VBox(
                        12, f, Ui.nhan("Phụ thu có tài xế: 20% (cố định)"),
                        Ui.nhan("Các mức giá (VND, không dấu phân cách nghìn)"), tiers, msg);
        body.setPadding(new Insets(10));
        var dialog = Ui.hopThoai(getScene().getWindow(), "Soạn biểu giá", Ui.cuon(body));
        body.getChildren()
                .add(
                        Ui.nut(
                                "Lưu bản nháp",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    var moi =
                                                            new BieuGia(
                                                                    g == null
                                                                            ? 1
                                                                            : g.getMaBieuGia(),
                                                                    xe.xe(),
                                                                    f.thoiDiem(
                                                                            "Hiệu lực từ"
                                                                                + " (yyyy-MM-ddTHH:mm)",
                                                                            false),
                                                                    f.thoiDiem(
                                                                            "Hiệu lực đến (có thể"
                                                                                + " trống)",
                                                                            true),
                                                                    f.so(
                                                                            "Giới hạn ưu đãi dài"
                                                                                + " ngày %"),
                                                                    f.so(
                                                                            "Giảm nguyên ngày trả"
                                                                                + " sớm %"),
                                                                    BigDecimal.valueOf(20));
                                                    int i = 0;
                                                    for (String line :
                                                            tiers.getText()
                                                                    .lines()
                                                                    .filter(s -> !s.isBlank())
                                                                    .toList()) {
                                                        var v = line.split(",", -1);
                                                        if (v.length != 3) {
                                                            throw new IllegalArgumentException(
                                                                    "Mỗi mức giá cần đúng 3 cột:"
                                                                        + " từ, đến, giá");
                                                        }
                                                        try {
                                                            moi.themMucGia(
                                                                    new BieuGia.MucGia(
                                                                            ++i,
                                                                            Integer.parseInt(
                                                                                    v[0].strip()),
                                                                            v[1].strip().equals("*")
                                                                                    ? null
                                                                                    : Integer
                                                                                            .valueOf(
                                                                                                    v[
                                                                                                            1]
                                                                                                            .strip()),
                                                                            new java.math
                                                                                    .BigDecimal(
                                                                                    v[2].strip())));
                                                        } catch (NumberFormatException ex) {
                                                            throw new IllegalArgumentException(
                                                                    "Sai số ở dòng mức giá " + i);
                                                        }
                                                    }
                                                    Ui.chay(
                                                            body,
                                                            msg,
                                                            () ->
                                                                    new BieuGiaService()
                                                                            .luuNhap(
                                                                                    phien,
                                                                                    moi,
                                                                                    cu == null
                                                                                            ? null
                                                                                            : cu
                                                                                                    .phienBan(),
                                                                                    cu == null),
                                                            id -> {
                                                                dialog.close();
                                                                reload.run();
                                                            });
                                                })));
        dialog.show();
    }
}
