package vn.nhom.thuexe.ui;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.function.LongConsumer;
import java.util.function.Supplier;

public final class DanhMucView extends BorderPane {
    private final Supplier<PhienDangNhap> phien;
    private final DatThueService service = new DatThueService();
    private final Label message = Ui.nhan(""), gio = Ui.nhan("");
    private final TilePane cards = new TilePane(18, 18);
    private final Ui.Form f = new Ui.Form();
    private final TextField keyword = new TextField();
    private final ComboBox<String> loai = new ComboBox<>();
    private final Spinner<Integer> cho = new Spinner<>(0, 50, 0);
    private final CheckBox coTaiXe = new CheckBox("Có tài xế"),
            chiTrong = new CheckBox("Chỉ xe khả dụng");
    private final Map<Long, DatThueService.XeHienThi> chon = new LinkedHashMap<>();
    private List<DatThueService.XeHienThi> data = List.of();
    private LocalDateTime daTimTu, daTimDen;
    private boolean daTimTaiXe;
    private final boolean lapHo;
    private final LongConsumer daGuiDon;

    public DanhMucView(Supplier<PhienDangNhap> p) {
        this(p, null);
    }

    public DanhMucView(Supplier<PhienDangNhap> p, LongConsumer daGuiDon) {
        phien = p;
        this.daGuiDon = daGuiDon;
        lapHo = p.get() != null && p.get().vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN;
        LocalDate ngay = LocalDate.now().plusDays(1);
        var ngayNhan = f.ngay("Ngày nhận", ngay);
        var gioNhan = f.chu("Giờ nhận (HH:mm)", "09:00");
        var ngayTra = f.ngay("Ngày trả", ngay.plusDays(1));
        var gioTra = f.chu("Giờ trả (HH:mm)", "09:00");
        f.getChildren().clear();
        ngayNhan.setPrefWidth(165);
        ngayTra.setPrefWidth(165);
        gioNhan.setPrefWidth(80);
        gioTra.setPrefWidth(80);
        keyword.setPromptText("Tên xe hoặc biển số");
        keyword.setPrefColumnCount(24);
        loai.getItems().addAll("Tất cả", "Ô tô", "Xe máy");
        loai.setValue("Tất cả");
        chiTrong.setSelected(true);
        cho.setPrefWidth(85);
        var times =
                new FlowPane(
                        18,
                        12,
                        new VBox(5, Ui.nhan("Nhận xe"), new HBox(8, ngayNhan, gioNhan)),
                        new VBox(5, Ui.nhan("Trả xe"), new HBox(8, ngayTra, gioTra)),
                        coTaiXe,
                        Ui.nut("Tìm / nạp lại", this::nap));
        times.setAlignment(Pos.CENTER_LEFT);
        var loc = new FlowPane(12, 12, keyword, loai, Ui.nhan("Số chỗ tối thiểu"), cho, chiTrong);
        var title = Ui.nhan(lapHo ? "Chọn xe để lập đơn hộ khách" : "Danh sách xe");
        title.setStyle("-fx-font-size:24;-fx-font-weight:bold;");
        var top = new VBox(12, title, times, loc, message);
        top.setPadding(new Insets(20));
        cards.setPadding(new Insets(0, 20, 20, 20));
        cards.setAlignment(Pos.TOP_LEFT);
        var bottom =
                new HBox(
                        20,
                        gio,
                        Ui.nut(
                                lapHo ? "Tiếp tục lập đơn hộ khách" : "Gửi yêu cầu thuê",
                                () -> Ui.thu(message, this::dat)));
        bottom.setPadding(new Insets(16, 20, 16, 20));
        setTop(top);
        setCenter(Ui.cuon(cards));
        setBottom(bottom);
        keyword.textProperty().addListener((o, a, b) -> hien());
        loai.valueProperty().addListener((o, a, b) -> hien());
        cho.valueProperty().addListener((o, a, b) -> hien());
        chiTrong.selectedProperty().addListener((o, a, b) -> hien());
        sceneProperty()
                .addListener(
                        (o, a, b) -> {
                            if (a == null && b != null) {
                                nap();
                            }
                        });
    }

    private LocalDateTime thoiGian(String ngay, String gio) {
        try {
            return Objects.requireNonNull(f.ngay(ngay)).atTime(LocalTime.parse(f.chu(gio).strip()));
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Chọn ngày hợp lệ và giờ dạng HH:mm");
        }
    }

    private void nap() {
        Ui.thu(
                message,
                () -> {
                    var tu = thoiGian("Ngày nhận", "Giờ nhận (HH:mm)");
                    var den = thoiGian("Ngày trả", "Giờ trả (HH:mm)");
                    boolean driver = coTaiXe.isSelected();
                    data = List.of();
                    chon.clear();
                    cards.getChildren().clear();
                    capNhatGio();
                    daTimTu = null;
                    Ui.chay(
                            this,
                            message,
                            () -> service.timXe(tu, den, driver),
                            rows -> {
                                data = rows;
                                daTimTu = tu;
                                daTimDen = den;
                                daTimTaiXe = driver;
                                hien();
                            });
                });
    }

    private void hien() {
        cards.getChildren().clear();
        String q = keyword.getText().strip().toLowerCase(Locale.ROOT);
        for (var row : data) {
            Xe x = row.duLieu().xe();
            boolean car = x instanceof OTo;
            if (loai.getValue().equals("Ô tô") && !car || loai.getValue().equals("Xe máy") && car) {
                continue;
            }
            if (cho.getValue() > 0 && (!car || ((OTo) x).getSoCho() < cho.getValue())) {
                continue;
            }
            if (!(x.getHang() + " " + x.getDongXe() + " " + x.getBienSo())
                    .toLowerCase(Locale.ROOT)
                    .contains(q)) {
                continue;
            }
            if (chiTrong.isSelected() && !row.khaDung()) {
                continue;
            }
            var image = Ui.nhan("Chưa có ảnh xe");
            image.getStyleClass().add("vehicle-image");
            image.setAlignment(Pos.CENTER);
            image.setPrefHeight(125);
            image.setMaxWidth(Double.MAX_VALUE);
            var name = Ui.nhan(x.getHang() + " " + x.getDongXe() + " " + x.getNamSanXuat());
            name.getStyleClass().add("vehicle-name");
            var price =
                    Ui.nhan(
                            row.gia() == null
                                    ? "Chưa có giá hiệu lực"
                                    : Ui.tien(row.gia().giaNgay())
                                            + " / ngày × "
                                            + row.gia().soNgay()
                                            + " ngày");
            var total =
                    Ui.nhan(
                            row.gia() == null
                                    ? ""
                                    : "Tổng: "
                                            + Ui.tien(row.gia().tong())
                                            + (daTimTaiXe ? " (đã gồm phụ thu tài xế)" : ""));
            var check = new CheckBox("Chọn thuê");
            check.setSelected(chon.containsKey(x.getMaXe()));
            check.setDisable(!row.khaDung());
            check.setOnAction(
                    e -> {
                        if (check.isSelected()) {
                            chon.put(x.getMaXe(), row);
                        } else {
                            chon.remove(x.getMaXe());
                        }
                        capNhatGio();
                    });
            var card =
                    new VBox(
                            10,
                            image,
                            name,
                            Ui.nhan(x.getBienSo()),
                            Ui.nhan(
                                    (car
                                                    ? ((OTo) x).getSoCho() + " chỗ"
                                                    : ((XeMay) x).getKieuXeMay())
                                            + " · "
                                            + Ui.ten(x.getLoaiNangLuong())),
                            Ui.nhan(row.khaDung() ? "Trống trong khoảng đã chọn" : row.lyDo()),
                            price,
                            total,
                            Ui.nut("Chi tiết", () -> chiTiet(row)),
                            check);
            card.setPadding(new Insets(16));
            card.setPrefWidth(285);
            card.setMinWidth(285);
            card.setMaxWidth(285);
            card.getStyleClass().add("vehicle-card");
            cards.getChildren().add(card);
        }
        if (daTimTu != null) {
            message.setText(
                    cards.getChildren().isEmpty()
                            ? data.isEmpty()
                                    ? "Chưa có xe được cập nhật. Vui lòng quay lại sau."
                                    : "Không có xe phù hợp. Thử bỏ bớt bộ lọc hoặc đổi thời gian."
                            : cards.getChildren().size() + " xe hiển thị");
        }
    }

    private void capNhatGio() {
        var total =
                chon.values().stream()
                        .map(x -> x.gia().tong())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        gio.setText("Đã chọn " + chon.size() + " xe · " + Ui.tien(total));
    }

    private void chiTiet(DatThueService.XeHienThi row) {
        var x = row.duLieu().xe();
        var text =
                x.getHang()
                        + " "
                        + x.getDongXe()
                        + " "
                        + x.getNamSanXuat()
                        + "\nBiển số: "
                        + x.getBienSo()
                        + "\nMàu: "
                        + x.getMauSac()
                        + "\nNăng lượng: "
                        + Ui.ten(x.getLoaiNangLuong())
                        + "\nTình trạng vận hành: "
                        + Ui.ten(x.getTrangThai())
                        + "\nCông suất: "
                        + (x.getCongSuatDongCo() == null
                                ? "Chưa có thông tin"
                                : x.getCongSuatDongCo() + " kW");
        if (x instanceof OTo o) {
            text += "\nSố chỗ: " + o.getSoCho();
        }
        if (x instanceof XeMay m) {
            text +=
                    "\nKiểu: "
                            + m.getKieuXeMay()
                            + "\nDung tích: "
                            + (x.getLoaiNangLuong() == vn.nhom.thuexe.model.enums.LoaiNangLuong.DIEN
                                    ? "Không áp dụng"
                                    : Objects.toString(m.getDungTichXiLanh(), "Chưa có thông tin")
                                            + " cc");
        }
        if (row.gia() != null) {
            text +=
                    "\nPhụ thu tài xế: "
                            + row.gia().tyLeTaiXe()
                            + "%\nGiảm trả sớm: "
                            + row.gia().tyLeTraSom()
                            + "% cho nguyên ngày chưa dùng\nTổng tiền thuê: "
                            + Ui.tien(row.gia().tong());
        }
        Ui.hopThoai(getScene().getWindow(), "Thông tin xe", Ui.nhan(text)).show();
    }

    private void dat() {
        var p = phien.get();
        if (p == null || !p.hoatDong()) {
            throw new SecurityException("Vui lòng đăng nhập trước khi gửi yêu cầu thuê.");
        }
        if (chon.isEmpty()) {
            throw new IllegalArgumentException("Chọn ít nhất một xe");
        }
        if (!Objects.equals(daTimTu, thoiGian("Ngày nhận", "Giờ nhận (HH:mm)"))
                || !Objects.equals(daTimDen, thoiGian("Ngày trả", "Giờ trả (HH:mm)"))
                || daTimTaiXe != coTaiXe.isSelected()) {
            throw new IllegalArgumentException(
                    "Thời gian/hình thức đã thay đổi. Bấm Tìm / nạp lại để xem giá mới.");
        }
        Ui.chay(
                this,
                message,
                () ->
                        new Object[] {
                            service.diaDiem(),
                            p.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN
                                    ? new HoSoService().khachHang(p)
                                    : List.of(new HoSoService().khachHang(p, p.maHoSo()))
                        },
                arr -> {
                    @SuppressWarnings("unchecked")
                    var locs = (List<DatThueService.DiaDiem>) arr[0];
                    @SuppressWarnings("unchecked")
                    var khach = (List<KhachHang>) arr[1];
                    var form = new Ui.Form();
                    ChonKhachForm customer = lapHo ? new ChonKhachForm(p, khach) : null;
                    var contact = customer == null ? khach.getFirst() : null;
                    var nhan =
                            new NhanXeForm(
                                    locs,
                                    contact == null ? "" : contact.hoTen(),
                                    contact == null ? "" : contact.dienThoai());
                    if (customer != null) {
                        customer.daChonProperty()
                                .addListener(
                                        (o, a, b) ->
                                                nhan.lienHe(
                                                        b == null ? "" : b.hoTen(),
                                                        b == null ? "" : b.dienThoai()));
                    }
                    form.chu("Ghi chú đơn thuê", "");
                    var msg =
                            Ui.nhan(
                                    "Giao tận nơi cần nhân viên tra địa chỉ và xác nhận phục vụ"
                                        + " được. Khi trả xe, liên hệ cửa hàng để hẹn nhân viên đến"
                                        + " lấy; chưa cần báo địa điểm trả khi đặt.");
                    var body = new VBox(8);
                    if (customer != null) {
                        body.getChildren().add(customer);
                    }
                    body.getChildren()
                            .addAll(
                                    form,
                                    nhan,
                                    Ui.nhan(
                                            "Tiền thuê: "
                                                    + gio.getText()
                                                    + ". Chưa giữ lịch; cọc/phí muộn cần đồng ý"
                                                    + " trước xác nhận."),
                                    msg);
                    var d =
                            Ui.hopThoai(
                                    getScene().getWindow(),
                                    customer == null ? "Gửi yêu cầu thuê" : "Lập đơn hộ khách",
                                    Ui.cuon(body));
                    d.getDialogPane().setPrefHeight(720);
                    var gia = chon.values().stream().map(DatThueService.XeHienThi::gia).toList();
                    body.getChildren()
                            .add(
                                    Ui.nut(
                                            lapHo ? "Lập đơn hộ khách" : "Gửi yêu cầu",
                                            () ->
                                                    Ui.thu(
                                                            msg,
                                                            () -> {
                                                                if (customer != null
                                                                        && customer.daChon()
                                                                                == null) {
                                                                    throw new IllegalArgumentException(
                                                                            "Chọn khách hàng đứng"
                                                                                    + " tên đơn");
                                                                }
                                                                long k =
                                                                        customer == null
                                                                                ? p.maHoSo()
                                                                                : customer.daChon()
                                                                                        .ma();
                                                                var note =
                                                                        form.chu(
                                                                                "Ghi chú đơn thuê");
                                                                var thongTin = nhan.doc();
                                                                if (customer != null) {
                                                                    guiDon(
                                                                            p,
                                                                            k,
                                                                            gia,
                                                                            thongTin,
                                                                            note,
                                                                            null,
                                                                            body,
                                                                            msg,
                                                                            d);
                                                                } else {
                                                                    hienDieuKhoan(
                                                                            p,
                                                                            k,
                                                                            gia,
                                                                            thongTin,
                                                                            note,
                                                                            d);
                                                                }
                                                            })));
                    d.show();
                });
    }

    private void hienDieuKhoan(
            PhienDangNhap p,
            long khach,
            List<DatThueService.GiaThue> gia,
            ThongTinNhanXe thongTin,
            String ghiChu,
            Dialog<Void> hopThoaiDat) {
        var tong =
                gia.stream()
                        .map(DatThueService.GiaThue::tong)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        var coc = DatThueService.tinhTienCoc(tong);
        var rows = new ArrayList<javafx.scene.Node>();
        rows.add(
                Ui.nhan(
                        "Tiền thuê "
                                + Ui.tien(tong)
                                + "; cọc trả trước "
                                + Ui.tien(coc)
                                + ". Cọc nằm trong tiền đã trả, không cộng thêm vào tiền thuê."));
        for (var row : chon.values()) {
            var xe = row.duLieu().xe();
            var fee = DatThueService.phiMuonTheoLoai(xe);
            rows.add(
                    Ui.nhan(
                            "\n"
                                    + xe.getHang()
                                    + " "
                                    + xe.getDongXe()
                                    + " · "
                                    + xe.getBienSo()
                                    + "\nPhí trả muộn: "
                                    + Ui.tien(fee)
                                    + " / giờ"
                                    + "\nGiảm trả sớm: "
                                    + row.gia().tyLeTraSom().stripTrailingZeros().toPlainString()
                                    + "% giá trị phần nguyên ngày chưa dùng, gồm phụ thu tài xế khi"
                                    + " có."));
        }
        rows.add(
                Ui.nhan(
                        "\n"
                            + "Phí trả muộn được tính theo số giờ từ giờ hẹn trả đến giờ nhận lại,"
                            + " làm tròn lên; mỗi giờ muộn nhân phí theo loại xe."));
        rows.add(
                Ui.nhan(
                        "Đồng ý điều khoản chưa có nghĩa là đã thanh toán hoặc đã được giữ lịch xe."
                            + " Sau khi đồng ý, yêu cầu sẽ được gửi cho nhân viên duyệt."));
        rows.add(Ui.nhan("Số tiền cọc: " + Ui.tien(coc)));
        var taiCuaHang = new RadioButton("Thanh toán tại cửa hàng khi nhận xe");
        var chuyenKhoan = new RadioButton("Đặt cọc trực tuyến bằng chuyển khoản");
        var cachThanhToan = new ToggleGroup();
        taiCuaHang.setToggleGroup(cachThanhToan);
        chuyenKhoan.setToggleGroup(cachThanhToan);
        rows.addAll(
                List.of(
                        Ui.nhan("Chọn cách thanh toán tiền cọc"),
                        taiCuaHang,
                        chuyenKhoan));
        var dongY = new CheckBox("Tôi đã đọc và đồng ý điều khoản trong chi tiết đơn");
        rows.add(dongY);
        var msg = Ui.nhan("");
        rows.add(msg);
        var body = new VBox(14, rows.toArray(javafx.scene.Node[]::new));
        body.setPadding(new Insets(16));
        var dialog = Ui.hopThoai(getScene().getWindow(), "Đồng ý điều khoản", Ui.cuon(body));
        dialog.getDialogPane().setPrefHeight(700);
        body.getChildren()
                .add(
                        Ui.nut(
                                "Tôi xác nhận đồng ý",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    String method =
                                                            chuyenKhoan.isSelected()
                                                                    ? "BANK_TRANSFER"
                                                                    : taiCuaHang.isSelected()
                                                                            ? "CUA_HANG"
                                                                            : null;
                                                    if (!dongY.isSelected()) {
                                                        throw new IllegalArgumentException(
                                                                "Đọc và xác nhận đồng ý điều khoản"
                                                                    + " trước khi gửi yêu cầu.");
                                                    }
                                                    if (method == null) {
                                                        throw new IllegalArgumentException(
                                                                "Chọn cách thanh toán tiền cọc.");
                                                    }
                                                    guiDon(
                                                            p,
                                                            khach,
                                                            gia,
                                                            thongTin,
                                                            ghiChu,
                                                            method,
                                                            body,
                                                            msg,
                                                            hopThoaiDat,
                                                            dialog);
                                                })));
        dialog.show();
    }

    private void guiDon(
            PhienDangNhap p,
            long khach,
            List<DatThueService.GiaThue> gia,
            ThongTinNhanXe thongTin,
            String ghiChu,
            String phuongThucCoc,
            VBox owner,
            Label status,
            Dialog<Void>... hopThoaiDat) {
        Ui.chay(
                owner,
                status,
                () ->
                        service.gui(
                                p,
                                khach,
                                gia,
                                daTimTu,
                                daTimDen,
                                daTimTaiXe,
                                thongTin,
                                ghiChu,
                                phuongThucCoc),
                id -> {
                    for (var dialog : hopThoaiDat) {
                        dialog.close();
                    }
                    chon.clear();
                    capNhatGio();
                    hien();
                    message.setText(
                            lapHo
                                    ? "Đã lập đơn #"
                                            + id
                                            + " cho khách. Đóng cửa sổ này để trở về Quản lý đơn"
                                            + " thuê."
                                    : "Đã gửi đơn #"
                                            + id
                                            + ". Yêu cầu đang chờ nhân viên duyệt; xem tiến độ"
                                            + " trong tab Đơn thuê của tôi.");
                    if (daGuiDon != null) {
                        daGuiDon.accept(id);
                    }
                });
    }
}
