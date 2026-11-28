package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.DonThue;
import vn.nhom.thuexe.model.ThongTinNhanXe;
import vn.nhom.thuexe.service.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public final class DonCuaToiView extends BorderPane {
    private final PhienDangNhap phien;
    private final DatThueService service = new DatThueService();
    private final ListView<DonThue> danhSach = new ListView<>();
    private final ComboBox<String> trangThai = new ComboBox<>();
    private final Label thongBao = Ui.nhan("");
    private final Label tieuDe = Ui.nhan("Chọn một đơn để xem chi tiết");
    private final Label huongDan = Ui.nhan("");
    private final Label chiTiet = Ui.nhan("");
    private final Button lichSu = Ui.nut("Biên bản / thanh toán", this::xemLichSu);
    private final Button dongY = Ui.nut("Đồng ý điều khoản", this::dongY);
    private final Button huongDanCoc = Ui.nut("Xem hướng dẫn chuyển khoản", this::xemHuongDanCoc);
    private final Button huy = Ui.nut("Hủy yêu cầu chờ duyệt", this::huy);
    private final Button taiXe = Ui.nut("Tài xế phụ trách", this::xemTaiXe);
    private List<DonThue> duLieu = List.of();
    private Long donCanMo;

    public DonCuaToiView(PhienDangNhap phien, Runnable chonXe) {
        this.phien = phien;
        var ten = Ui.nhan("Đơn thuê của tôi");
        ten.getStyleClass().add("page-title");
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
        trangThai.setAccessibleText("Lọc trạng thái đơn của tôi");
        trangThai.valueProperty().addListener((o, cu, moi) -> loc());
        var top =
                new VBox(
                        10,
                        ten,
                        new FlowPane(
                                10,
                                10,
                                Ui.nhan("Trạng thái"),
                                trangThai,
                                Ui.nut("Nạp lại", this::nap),
                                Ui.nut("Đặt xe mới", chonXe)),
                        thongBao);
        top.setPadding(new Insets(20));
        setTop(top);

        danhSach.setId("don-cua-toi");
        danhSach.setAccessibleText("Danh sách đơn của tôi");
        var trong = Ui.nhan("Chưa có đơn phù hợp. Chọn Đặt xe mới để bắt đầu.");
        trong.setWrapText(true);
        trong.setMaxWidth(260);
        danhSach.setPlaceholder(trong);
        danhSach.setCellFactory(
                v ->
                        new ListCell<>() {
                            @Override
                            protected void updateItem(DonThue don, boolean empty) {
                                super.updateItem(don, empty);
                                setText(null);
                                setGraphic(null);
                                if (empty || don == null) {
                                    return;
                                }
                                var ma =
                                        Ui.nhan(
                                                "Đơn #"
                                                        + don.ma()
                                                        + " · "
                                                        + Ui.trangThaiDon(don.trangThai()));
                                ma.setStyle("-fx-font-weight: bold;");
                                var ngay =
                                        Ui.nhan(
                                                Ui.ngayGio(don.batDau())
                                                        + "\nđến "
                                                        + Ui.ngayGio(don.ketThuc()));
                                var tong =
                                        Ui.nhan(
                                                don.chiTiet().size()
                                                        + " xe · Tiền thuê "
                                                        + Ui.tien(don.tong()));
                                var box = new VBox(6, ma, ngay, tong);
                                box.setPadding(new Insets(10, 6, 10, 6));
                                box.prefWidthProperty().bind(widthProperty().subtract(30));
                                for (var node : box.getChildren()) {
                                    ((Label) node).setWrapText(true);
                                }
                                setGraphic(box);
                            }
                        });
        danhSach.getSelectionModel().selectedItemProperty().addListener((o, cu, moi) -> hien(moi));
        tieuDe.getStyleClass().add("section-title");
        tieuDe.setWrapText(true);
        huongDan.setWrapText(true);
        huongDan.getStyleClass().add("muted");
        chiTiet.setWrapText(true);
        var noiDung =
                new VBox(
                        14,
                        tieuDe,
                        huongDan,
                        new FlowPane(10, 10, lichSu, taiXe, dongY, huongDanCoc, huy),
                        chiTiet);
        noiDung.setPadding(new Insets(20));
        var split = new SplitPane(danhSach, Ui.cuon(noiDung));
        split.setDividerPositions(.36);
        setCenter(split);
        hien(null);
    }

    public void moDon(long ma) {
        donCanMo = ma;
        trangThai.setValue("Tất cả");
    }

    public void nap() {
        var chon = danhSach.getSelectionModel().getSelectedItem();
        if (donCanMo == null && chon != null) {
            donCanMo = chon.ma();
        }
        Ui.chay(
                this,
                thongBao,
                () -> service.donThue(phien),
                rows -> {
                    duLieu = rows;
                    loc();
                    donCanMo = null;
                });
    }

    private void loc() {
        var chon = danhSach.getSelectionModel().getSelectedItem();
        Long ma = donCanMo != null ? donCanMo : chon == null ? null : chon.ma();
        var rows =
                duLieu.stream()
                        .filter(
                                d ->
                                        trangThai.getValue().equals("Tất cả")
                                                || Ui.trangThaiDon(d.trangThai())
                                                        .equals(trangThai.getValue()))
                        .toList();
        danhSach.getItems().setAll(rows);
        var canChon = rows.stream().filter(d -> Objects.equals(d.ma(), ma)).findFirst();
        if (canChon.isPresent()) {
            danhSach.getSelectionModel().select(canChon.get());
        } else if (!rows.isEmpty()) {
            danhSach.getSelectionModel().selectFirst();
        } else {
            hien(null);
        }
        thongBao.setText(rows.size() + " / " + duLieu.size() + " đơn thuê");
    }

    private void hien(DonThue don) {
        taiXe.setDisable(don == null || don.chiTiet().stream().noneMatch(d -> d.maTaiXe() != null));
        lichSu.setDisable(don == null);
        dongY.setDisable(
                don == null
                        || !don.trangThai().equals("CHO_DUYET")
                        || don.lapDieuKhoan() == null
                        || don.dongYDieuKhoan() != null);
        huongDanCoc.setDisable(
                don == null
                        || !java.util.Set.of("CHO_DUYET", "DA_XAC_NHAN").contains(don.trangThai())
                        || don.cocCanDu().signum() == 0
                        || !"BANK_TRANSFER".equals(don.phuongThucCoc()));
        huy.setDisable(don == null || !don.trangThai().equals("CHO_DUYET"));
        if (don == null) {
            tieuDe.setText("Chọn một đơn để xem chi tiết");
            huongDan.setText("Yêu cầu thuê và lịch sử thuê xe sẽ hiển thị tại đây.");
            chiTiet.setText("");
            return;
        }
        tieuDe.setText("Đơn #" + don.ma() + " · " + Ui.trangThaiDon(don.trangThai()));
        huongDan.setText(huongDan(don));
        var text = new StringBuilder();
        text.append("Nhận xe: ")
                .append(Ui.ngayGio(don.batDau()))
                .append("\nTrả dự kiến: ")
                .append(Ui.ngayGio(don.ketThuc()))
                .append("\nHình thức: ")
                .append(don.hinhThuc().equals("WITH_DRIVER") ? "Có tài xế" : "Tự lái")
                .append("\nCách nhận: ")
                .append(Ui.ten(don.nhanXe().cachNhan()))
                .append("\nĐịa chỉ nhận: ")
                .append(don.noiNhan())
                .append("\nNgười nhận: ")
                .append(don.nhanXe().nguoiNhan())
                .append(" · ")
                .append(don.nhanXe().dienThoai());
        if (don.nhanXe().cachNhan() == ThongTinNhanXe.CachNhan.GIAO_TAN_NOI) {
            text.append("\nPhục vụ tận nơi: ")
                    .append(
                            don.xacNhanDiaChi() == null
                                    ? "chờ cửa hàng kiểm tra địa chỉ"
                                    : "cửa hàng đã xác nhận địa chỉ");
        }
        if (don.nhanXe().ghiChu() != null) {
            text.append("\nChỉ dẫn nhận xe: ").append(don.nhanXe().ghiChu());
        }
        text.append("\nTrả xe: liên hệ cửa hàng để hẹn nhân viên đến lấy.\n");
        for (var xe : don.chiTiet()) {
            if (xe.trangThai().equals("HUY_CHUA_GIAO")) {
                text.append("\nXe đã hủy không tính tiền; giá gốc giữ để tra cứu.");
            }
            text.append("\n")
                    .append(xe.tenXe())
                    .append(" · ")
                    .append(xe.bienSo())
                    .append("\n")
                    .append(Ui.tenMa(xe.trangThai()))
                    .append(" · ")
                    .append(xe.soNgay())
                    .append(" ngày × ")
                    .append(Ui.tien(xe.donGia()))
                    .append("\nTiền xe: ")
                    .append(Ui.tien(xe.tienXe()))
                    .append(" · Phụ thu tài xế: ")
                    .append(Ui.tien(xe.tienTaiXe()))
                    .append("\nGiảm trả sớm: ")
                    .append(xe.tyLeTraSom().stripTrailingZeros().toPlainString())
                    .append("% phần nguyên ngày chưa dùng")
                    .append("\nPhí muộn đã thỏa thuận: ")
                    .append(Ui.tien(xe.phiMuon()))
                    .append(" / giờ\n");
        }
        text.append("\nTiền thuê theo đơn: ")
                .append(Ui.tien(don.tong()))
                .append("\nCọc thỏa thuận ban đầu: ")
                .append(Ui.tien(don.coc()))
                .append(" · Cọc cần đủ theo các xe còn thuê: ")
                .append(Ui.tien(don.cocCanDu()))
                .append(" (trả trước, không cộng thêm vào tiền thuê)")
                .append("\nGiảm tiền và phụ phí thực tế xem trong Biên bản / thanh toán.");
        if (don.phuongThucCoc() != null) {
            text.append("\nCách thanh toán cọc: ")
                    .append(
                            don.phuongThucCoc().equals("BANK_TRANSFER")
                                    ? "Chuyển khoản"
                                    : "Tại cửa hàng");
            if (don.phuongThucCoc().equals("BANK_TRANSFER")) {
                text.append(
                        "\n"
                            + "Chọn chuyển khoản chưa chứng minh đã trả tiền. Xem giao dịch thực tế"
                            + " trong Biên bản / thanh toán.");
            }
        }
        if (don.ghiChu() != null) {
            text.append("\nGhi chú đơn: ").append(don.ghiChu());
        }
        if (don.lyDo() != null) {
            text.append("\nLý do hủy / từ chối: ").append(don.lyDo());
        }
        chiTiet.setText(text.toString());
    }

    private String huongDan(DonThue don) {
        return switch (don.trangThai()) {
            case "CHO_DUYET" ->
                    don.lapDieuKhoan() == null
                            ? "Chờ cửa hàng đề xuất cọc và phí muộn. Gửi yêu cầu chưa giữ lịch xe."
                            : don.dongYDieuKhoan() == null
                                    ? "Cửa hàng đã đề xuất điều khoản. Đọc chi tiết rồi chọn Đồng ý"
                                            + " điều khoản."
                                    : don.phuongThucCoc() != null
                                                    && don.phuongThucCoc().equals("BANK_TRANSFER")
                                            ? "Đã chọn chuyển khoản tiền cọc. Nhân viên ghi nhận"
                                                    + " khi đối soát được tiền; đơn chưa được giữ"
                                                    + " lịch dù đã cọc."
                                            : "Đã đồng ý điều khoản. Yêu cầu đang chờ cửa hàng xác"
                                                  + " nhận và giữ lịch xe.";
            case "DA_XAC_NHAN" ->
                    "Đơn đã giữ lịch. Liên hệ cửa hàng để đối soát cọc trước khi nhận xe.";
            case "DANG_THUE" ->
                    "Đơn đang trong thời gian thuê. Khi cần trả xe, vui lòng liên hệ cửa hàng để"
                        + " hẹn nhận lại.";
            case "DA_TRA_XE" ->
                    "Cửa hàng đã nhận lại xe. Theo dõi quyết toán và khoản cần thu / hoàn.";
            case "HOAN_TAT" -> "Đơn đã hoàn tất. Có thể xem lại biên bản và lịch sử thu / hoàn.";
            case "DA_HUY" ->
                    "Yêu cầu đã hủy. Nếu có tiền đã thu, xem tiến độ hoàn trong lịch sử thanh"
                            + " toán.";
            case "TU_CHOI" ->
                    "Cửa hàng đã từ chối yêu cầu. Nếu đã nộp cọc, xem tiến độ hoàn trong lịch sử"
                            + " thanh toán; liên hệ cửa hàng để đối soát.";
            default -> "Liên hệ cửa hàng nếu cần hỗ trợ với đơn này.";
        };
    }

    private void xemTaiXe() {
        var don = danhSach.getSelectionModel().getSelectedItem();
        if (don == null) {
            return;
        }
        Ui.chay(
                this,
                thongBao,
                () -> service.taiXePhuTrach(phien, don.ma()),
                rows -> {
                    var noiDung = new VBox(14);
                    noiDung.setPadding(new Insets(16));
                    if (rows.isEmpty()) {
                        noiDung.getChildren().add(Ui.nhan("Chưa phân công tài xế cho đơn này."));
                    }
                    for (var t : rows) {
                        String trangThai =
                                t.chuyenTuLai() == null
                                        ? Ui.tenMa(t.trangThaiXe())
                                        : "Đã chuyển tự lái từ " + Ui.ngayGio(t.chuyenTuLai());
                        noiDung.getChildren()
                                .add(
                                        Ui.nhan(
                                                t.bienSo()
                                                        + " · "
                                                        + t.hoTen()
                                                        + "\nĐiện thoại: "
                                                        + t.dienThoai()
                                                        + "\nKế hoạch phục vụ: "
                                                        + Objects.toString(
                                                                t.keHoach(), "Chưa ghi nhận")
                                                        + "\n"
                                                        + trangThai));
                    }
                    var cuon = Ui.cuon(noiDung);
                    cuon.setPrefViewportHeight(300);
                    Ui.hopThoai(getScene().getWindow(), "Tài xế phụ trách · đơn #" + don.ma(), cuon)
                            .show();
                });
    }

    private DonThue chon() {
        var don = danhSach.getSelectionModel().getSelectedItem();
        if (don == null) {
            throw new IllegalArgumentException("Chọn một đơn thuê trước");
        }
        return don;
    }

    private void xemLichSu() {
        Ui.thu(
                thongBao,
                () -> {
                    var don = chon();
                    var dialog =
                            Ui.hopThoai(
                                    getScene().getWindow(),
                                    "Biên bản / thanh toán · đơn #" + don.ma(),
                                    new XuLyDonView(phien, don.ma()));
                    dialog.getDialogPane().setPrefSize(1080, 760);
                    dialog.setOnHidden(e -> nap());
                    dialog.show();
                });
    }

    private void dongY() {
        Ui.thu(
                thongBao,
                () -> {
                    var don = chon();
                    var dieuKhoan = new StringBuilder();
                    for (var xe : don.chiTiet()) {
                        dieuKhoan
                                .append("\n\n")
                                .append(xe.tenXe())
                                .append(" · ")
                                .append(xe.bienSo())
                                .append("\nPhí trả muộn: ")
                                .append(Ui.tien(xe.phiMuon()))
                                .append(" / giờ")
                                .append("\nGiảm trả sớm: ")
                                .append(xe.tyLeTraSom().stripTrailingZeros().toPlainString())
                                .append(
                                        "% giá trị phần nguyên ngày chưa dùng, gồm phụ thu tài xế"
                                                + " khi có.");
                    }
                    var doc =
                            Ui.nhan(
                                    "Tiền thuê "
                                            + Ui.tien(don.tong())
                                            + "; cọc trả trước "
                                            + Ui.tien(don.coc())
                                            + ". Cọc nằm trong tiền đã trả, không cộng thêm vào"
                                            + " tiền thuê."
                                            + dieuKhoan
                                            + "\n\n"
                                            + "Đồng ý điều khoản chưa có nghĩa là đã thanh toán"
                                            + " hoặc đã được giữ lịch xe.");
                    doc.setWrapText(true);
                    var xacNhan =
                            new CheckBox("Tôi đã đọc và đồng ý điều khoản trong chi tiết đơn");
                    xacNhan.setWrapText(true);
                    var taiCuaHang = new RadioButton("Thanh toán tại cửa hàng khi nhận xe");
                    var chuyenKhoan = new RadioButton("Đặt cọc trực tuyến bằng chuyển khoản");
                    var cachThanhToan = new ToggleGroup();
                    taiCuaHang.setToggleGroup(cachThanhToan);
                    chuyenKhoan.setToggleGroup(cachThanhToan);
                    var chonCach =
                            new VBox(
                                    8,
                                    Ui.nhan("Chọn cách thanh toán tiền cọc"),
                                    taiCuaHang,
                                    chuyenKhoan);
                    var thongTinCoc = Ui.nhan("Số tiền cọc: " + Ui.tien(don.coc()));
                    var msg = Ui.nhan("");
                    var body = new VBox(16, doc, thongTinCoc, chonCach, xacNhan, msg);
                    body.setPadding(new Insets(16));
                    var dialog =
                            Ui.hopThoai(getScene().getWindow(), "Đồng ý điều khoản", Ui.cuon(body));
                    dialog.getDialogPane().setPrefHeight(700);
                    var luu =
                            Ui.nut(
                                    "Tôi xác nhận đồng ý",
                                    () ->
                                            Ui.thu(
                                                    msg,
                                                    () -> {
                                                        String phuongThuc =
                                                                chuyenKhoan.isSelected()
                                                                        ? "BANK_TRANSFER"
                                                                        : taiCuaHang.isSelected()
                                                                                ? "CUA_HANG"
                                                                                : null;
                                                        if (phuongThuc == null) {
                                                            throw new IllegalArgumentException(
                                                                    "Chọn cách thanh toán tiền"
                                                                            + " cọc");
                                                        }
                                                        Ui.chay(
                                                                body,
                                                                msg,
                                                                () -> {
                                                                    service.dongYDieuKhoan(
                                                                            phien,
                                                                            don.ma(),
                                                                            don.phienBan(),
                                                                            null,
                                                                            phuongThuc);
                                                                    return phuongThuc;
                                                                },
                                                                ketQua -> {
                                                                    dialog.close();
                                                                    if (ketQua.equals(
                                                                            "BANK_TRANSFER")) {
                                                                        moHuongDanCoc(don.ma());
                                                                    } else {
                                                                        var gio =
                                                                                don.batDau()
                                                                                        .format(
                                                                                                DateTimeFormatter
                                                                                                        .ofPattern(
                                                                                                                "HH:mm"));
                                                                        var ngay =
                                                                                don.batDau()
                                                                                        .format(
                                                                                                DateTimeFormatter
                                                                                                        .ofPattern(
                                                                                                                "dd/MM/uuuu"));
                                                                        Ui.hopThoai(
                                                                                        getScene()
                                                                                                .getWindow(),
                                                                                        "Thanh toán"
                                                                                            + " cọc tại"
                                                                                            + " cửa hàng",
                                                                                        Ui.nhan(
                                                                                                "Lịch nhận"
                                                                                                    + " dự kiến:"
                                                                                                    + " "
                                                                                                        + ngay
                                                                                                        + " lúc "
                                                                                                        + gio
                                                                                                        + ". Yêu"
                                                                                                        + " cầu đang"
                                                                                                        + " chờ duyệt;"
                                                                                                        + " chỉ giữ"
                                                                                                        + " lịch"
                                                                                                        + " khi cửa"
                                                                                                        + " hàng"
                                                                                                        + " xác nhận."
                                                                                                        + " Cửa hàng"
                                                                                                        + " ghi nhận"
                                                                                                        + " cọc sau"
                                                                                                        + " khi thực"
                                                                                                        + " nhận"
                                                                                                        + " tiền."))
                                                                                .show();
                                                                        nap();
                                                                    }
                                                                });
                                                    }));
                    luu.disableProperty()
                            .bind(
                                    xacNhan.selectedProperty()
                                            .not()
                                            .or(cachThanhToan.selectedToggleProperty().isNull()));
                    body.getChildren().add(luu);
                    dialog.show();
                });
    }

    private void hienChuyenKhoan(DonThue don, java.math.BigDecimal conCoc) {
        var imageUrl = getClass().getResource("/vn/nhom/thuexe/qr-tien-coc.png");
        if (imageUrl == null) {
            Ui.loi(thongBao, new IllegalStateException("Không tìm thấy mã QR thanh toán"));
            return;
        }
        var qr = new ImageView(new Image(imageUrl.toExternalForm()));
        qr.setFitWidth(240);
        qr.setFitHeight(240);
        qr.setPreserveRatio(true);
        qr.setSmooth(false);
        var chuTaiKhoan = Ui.nhan("Chủ tài khoản: NGUYEN HOANG THAI DUY");
        chuTaiKhoan.setStyle("-fx-font-weight: bold;");
        var noiDung = Ui.nhan("Nội dung cần nhập: Tien coc thue xe HD " + don.ma());
        noiDung.setStyle("-fx-font-weight: bold;");
        var body =
                new VBox(
                        10,
                        Ui.nhan("Đặt cọc đơn thuê #" + don.ma() + " · Đối soát tại cửa hàng"),
                        qr,
                        Ui.nhan("Số tài khoản: 0945751009"),
                        chuTaiKhoan,
                        noiDung,
                        Ui.nhan("Cọc còn cần nộp theo sổ đã đối soát: " + Ui.tien(conCoc)),
                        Ui.nhan(
                                "Kiểm tra người nhận, sửa số tiền và nội dung trong ứng dụng ngân"
                                    + " hàng theo đơn này. Nếu vừa chuyển mà cửa hàng chưa đối"
                                    + " soát, không chuyển lặp; liên hệ cửa hàng. Đã cọc chưa đồng"
                                    + " nghĩa đã giữ lịch xe. Nếu đơn bị hủy/từ chối, cửa hàng đối"
                                    + " soát hoàn cọc."));
        body.setPadding(new Insets(18));
        body.setAlignment(javafx.geometry.Pos.CENTER);
        var dialog = Ui.hopThoai(getScene().getWindow(), "Hướng dẫn đặt cọc", Ui.cuon(body));
        dialog.getDialogPane().setPrefSize(420, 600);
        dialog.show();
    }

    private void moHuongDanCoc(long ma) {
        Ui.chay(
                this,
                thongBao,
                () -> new QuyetToanService().huongDanCoc(phien, ma),
                k -> {
                    if (k.cocConThieu().signum() > 0) {
                        hienChuyenKhoan(k.don(), k.cocConThieu());
                    } else {
                        Ui.hopThoai(
                                        getScene().getWindow(),
                                        "Tiền cọc đã đủ",
                                        Ui.nhan(
                                                "Sổ thu/hoàn đã ghi nhận đủ mức cọc hiện tại. Không"
                                                        + " cần chuyển thêm tiền cọc."))
                                .show();
                    }
                    nap();
                });
    }

    private void xemHuongDanCoc() {
        Ui.thu(
                thongBao,
                () -> {
                    var don = chon();
                    if (!"BANK_TRANSFER".equals(don.phuongThucCoc())) {
                        throw new IllegalStateException("Đơn này chưa chọn chuyển khoản tiền cọc");
                    }
                    moHuongDanCoc(don.ma());
                });
    }

    private void huy() {
        Ui.thu(
                thongBao,
                () -> {
                    var don = chon();
                    var form = new Ui.Form();
                    form.chu("Lý do hủy", "");
                    var msg =
                            Ui.nhan(
                                    "Chỉ hủy yêu cầu đang chờ duyệt. Đơn đã xác nhận cần liên hệ"
                                            + " cửa hàng.");
                    msg.setWrapText(true);
                    var body = new VBox(12, form, msg);
                    var dialog =
                            Ui.hopThoai(getScene().getWindow(), "Hủy yêu cầu #" + don.ma(), body);
                    body.getChildren()
                            .add(
                                    Ui.nut(
                                            "Xác nhận hủy yêu cầu",
                                            () ->
                                                    Ui.thu(
                                                            msg,
                                                            () -> {
                                                                var lyDo = form.chu("Lý do hủy");
                                                                Ui.chay(
                                                                        body,
                                                                        msg,
                                                                        () -> {
                                                                            service.ketThucChoDuyet(
                                                                                    phien,
                                                                                    don.ma(),
                                                                                    don.phienBan(),
                                                                                    false,
                                                                                    lyDo);
                                                                            return 0;
                                                                        },
                                                                        v -> {
                                                                            dialog.close();
                                                                            nap();
                                                                        });
                                                            })));
                    dialog.show();
                });
    }
}
