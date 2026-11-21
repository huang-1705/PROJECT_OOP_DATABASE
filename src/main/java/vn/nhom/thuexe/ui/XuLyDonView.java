package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.service.*;

import java.time.*;
import java.util.*;
import java.util.function.Function;

public final class XuLyDonView extends BorderPane {
    private final PhienDangNhap phien;
    private final long maDon;
    private final Label summary = Ui.nhan(""), message = Ui.nhan("");
    private final ListView<KetQuaQuyetToan.Dong> xe =
            danhSach(
                    d ->
                            d.bienSo()
                                    + " · "
                                    + Ui.tenMa(d.trangThai())
                                    + "\nĐã chốt ban đầu: "
                                    + Ui.tien(d.tienKeHoach())
                                    + " · Giảm chuyển tự lái: "
                                    + Ui.tien(d.giamChuyen())
                                    + " · Giảm trả sớm: "
                                    + Ui.tien(d.giamTraSom())
                                    + " ("
                                    + d.ngayChuaDung()
                                    + " ngày)"
                                    + "\nPhụ phí: "
                                    + Ui.tien(d.phuPhi())
                                    + " · Phải trả: "
                                    + Ui.tien(d.phaiTra())
                                    + (d.chuyenTuLai() == null
                                            ? ""
                                            : "\nChuyển sang tự lái: "
                                                    + Ui.ngayGio(d.chuyenTuLai())));
    private final ListView<BienBanGiaoNhan> records =
            danhSach(
                    r ->
                            "#"
                                    + r.ma()
                                    + " · "
                                    + Ui.tenMa(r.loai())
                                    + " · Chi tiết #"
                                    + r.maChiTiet()
                                    + "\nThực tế: "
                                    + Ui.ngayGio(r.thucTe())
                                    + " · Km: "
                                    + r.soKm()
                                    + " · "
                                    + r.tinhTrang()
                                    + "\n"
                                    + r.diaChi()
                                    + " · Đại diện: "
                                    + r.daiDien()
                                    + " · Nhân viên #"
                                    + r.maNhanVien()
                                    + "\nGhi lúc: "
                                    + Ui.ngayGio(r.ghiLuc())
                                    + " · "
                                    + Objects.toString(r.ghiChu(), ""));
    private final ListView<ThanhToan> payments =
            danhSach(
                    t ->
                            "#"
                                    + t.ma()
                                    + " · "
                                    + Ui.tenMa(t.chieu())
                                    + " "
                                    + Ui.tien(t.soTien())
                                    + " · "
                                    + Ui.tenMa(t.mucDich())
                                    + "\n"
                                    + Ui.ngayGio(t.thoiDiem())
                                    + " · "
                                    + Ui.tenMa(t.phuongThuc())
                                    + " · Nhân viên #"
                                    + t.maNhanVien()
                                    + (t.khachDua() == null
                                            ? ""
                                            : "\nKhách đưa: "
                                                    + Ui.tien(t.khachDua())
                                                    + " · Trả tiền thừa: "
                                                    + Ui.tien(t.tienThua()))
                                    + "\nĐối chiếu: "
                                    + Objects.toString(t.maThamChieu(), "")
                                    + " · "
                                    + Objects.toString(t.ghiChu(), "")
                                    + (t.dieuChinhCho() == null
                                            ? ""
                                            : " · Điều chỉnh giao dịch #" + t.dieuChinhCho()));
    private final ListView<PhuPhi> fees =
            danhSach(
                    f ->
                            "#"
                                    + f.ma()
                                    + " · Chi tiết #"
                                    + f.maChiTiet()
                                    + " · "
                                    + Ui.tenMa(f.loai())
                                    + " · "
                                    + Ui.tien(f.soTien())
                                    + "\nCăn cứ: "
                                    + f.lyDo()
                                    + "\nKhách đồng ý: "
                                    + Objects.toString(
                                            f.canCuDongY(), "Theo phí muộn đã thỏa thuận")
                                    + " · Nhân viên #"
                                    + f.maNhanVien()
                                    + " · "
                                    + Ui.ngayGio(f.ghiLuc()));
    private KetQuaQuyetToan data;
    private final Map<String, Button> thaoTac = new HashMap<>();

    public XuLyDonView(PhienDangNhap p, long id) {
        phien = p;
        maDon = id;
        xe.setAccessibleText("Xe trong quyết toán");
        records.setAccessibleText("Biên bản của đơn");
        payments.setAccessibleText("Giao dịch tiền của đơn");
        var top = new VBox(10, Ui.nut("Nạp lại đơn", this::nap), summary, message);
        top.setPadding(new Insets(16));
        setTop(top);
        var tabs = new TabPane();
        themTab(tabs, "Xe / quyết toán", xe);
        themTab(tabs, "Biên bản", records);
        themTab(tabs, "Thu / hoàn", payments);
        themTab(tabs, "Phụ phí", fees);
        setCenter(tabs);
        if (staff()) {
            var bar =
                    new FlowPane(
                            10,
                            10,
                            nutNhanVien("Giao xe", () -> bienBan("GIAO")),
                            nutNhanVien("Nhận lại xe", () -> bienBan("NHAN")),
                            nutNhanVien("Hủy xe chưa giao", this::huyXe),
                            nutNhanVien("Chuyển sang tự lái", this::chuyen),
                            nutNhanVien("Thêm phụ phí", this::phuPhi),
                            nutNhanVien("Ghi thu / hoàn", this::ghiTien),
                            nutNhanVien("Chốt quyết toán", this::chot));
            bar.setPadding(new Insets(16));
            setBottom(bar);
        }
        xe.getSelectionModel().selectedItemProperty().addListener((o, old, next) -> capNhatNut());
        sceneProperty()
                .addListener(
                        (o, old, next) -> {
                            if (old == null && next != null) {
                                nap();
                            }
                        });
    }

    private boolean staff() {
        return phien.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN;
    }

    private Button nutNhanVien(String text, Runnable action) {
        var button = Ui.nut(text, () -> Ui.thu(message, action));
        button.setDisable(true);
        thaoTac.put(text, button);
        return button;
    }

    private void capNhatNut() {
        if (!staff() || data == null) {
            return;
        }
        var selected = xe.getSelectionModel().getSelectedItem();
        boolean open = data.chotLuc() == null;
        boolean confirmed = Set.of("DA_XAC_NHAN", "DANG_THUE").contains(data.don().trangThai());
        boolean waiting = selected != null && selected.trangThai().equals("CHUA_GIAO");
        boolean renting = selected != null && selected.trangThai().equals("DANG_THUE");
        thaoTac.get("Giao xe").setDisable(!open || !confirmed || !waiting);
        thaoTac.get("Hủy xe chưa giao").setDisable(!open || !confirmed || !waiting);
        thaoTac.get("Nhận lại xe").setDisable(!open || !renting);
        thaoTac.get("Chuyển sang tự lái")
                .setDisable(
                        !open
                                || !renting
                                || selected.chuyenTuLai() != null
                                || !data.don().hinhThuc().equals("WITH_DRIVER"));
        thaoTac.get("Thêm phụ phí")
                .setDisable(!open || selected == null || !selected.trangThai().equals("DA_TRA"));
        thaoTac.get("Chốt quyết toán").setDisable(!open || !data.duXeDeChot());
        boolean moneyState =
                Set.of(
                                "CHO_DUYET",
                                "DA_XAC_NHAN",
                                "DANG_THUE",
                                "DA_TRA_XE",
                                "HOAN_TAT",
                                "DA_HUY",
                                "TU_CHOI")
                        .contains(data.don().trangThai());
        boolean due =
                data.conPhaiThu().signum() > 0
                        || data.conPhaiThu().signum() < 0
                                && data.chotLuc() != null
                                && data.duXeDeChot();
        if (data.don().trangThai().equals("CHO_DUYET")) {
            due = data.don().dongYDieuKhoan() != null && data.cocConThieu().signum() > 0;
        }
        thaoTac.get("Ghi thu / hoàn").setDisable(!moneyState || !due);
    }

    private static <T> ListView<T> danhSach(Function<T, String> text) {
        var list = new ListView<T>();
        list.setPlaceholder(Ui.nhan("Chưa có dữ liệu."));
        list.setCellFactory(
                v ->
                        new ListCell<>() {
                            @Override
                            protected void updateItem(T value, boolean empty) {
                                super.updateItem(value, empty);
                                setWrapText(true);
                                setText(empty || value == null ? null : text.apply(value));
                            }
                        });
        return list;
    }

    private void themTab(TabPane pane, String title, javafx.scene.Node content) {
        var tab = new Tab(title, content);
        tab.setClosable(false);
        pane.getTabs().add(tab);
    }

    private void nap() {
        long selected =
                xe.getSelectionModel().getSelectedItem() == null
                        ? 0
                        : xe.getSelectionModel().getSelectedItem().maChiTiet();
        Ui.chay(
                this,
                message,
                () -> new QuyetToanService().xem(phien, maDon),
                k -> {
                    data = k;
                    xe.getItems().setAll(k.cacXe());
                    records.getItems().setAll(k.bienBan());
                    payments.getItems().setAll(k.giaoDich());
                    fees.getItems().setAll(k.phuPhi());
                    xe.getItems().stream()
                            .filter(d -> d.maChiTiet() == selected)
                            .findFirst()
                            .ifPresent(d -> xe.getSelectionModel().select(d));
                    if (xe.getSelectionModel().getSelectedItem() == null) {
                        xe.getSelectionModel().selectFirst();
                    }
                    var balance = k.conPhaiThu();
                    String debt =
                            balance.signum() < 0
                                    ? "Cần hoàn: " + Ui.tien(balance.negate())
                                    : "Còn phải thu: " + Ui.tien(balance);
                    summary.setText(
                            "Đơn #"
                                    + maDon
                                    + " · "
                                    + k.don().tenKhach()
                                    + " · "
                                    + Ui.trangThaiDon(k.don().trangThai())
                                    + "\n"
                                    + (k.chotLuc() == null
                                            ? "Tạm tính, chưa chốt"
                                            : "Đã chốt: " + Ui.ngayGio(k.chotLuc()))
                                    + " · Phải trả: "
                                    + Ui.tien(k.phaiTra())
                                    + " · Thực thu ròng: "
                                    + Ui.tien(k.thucThuRong())
                                    + " · "
                                    + debt
                                    + "\nCọc thỏa thuận ban đầu: "
                                    + Ui.tien(k.don().coc())
                                    + " · Cọc cần đủ theo các xe còn thuê: "
                                    + Ui.tien(k.don().cocCanDu())
                                    + " (nằm trong tiền đã thu, không cộng thêm)");
                    capNhatNut();
                });
    }

    private DonThue.ChiTiet chonXe() {
        var selected = xe.getSelectionModel().getSelectedItem();
        if (selected == null || data == null) {
            throw new IllegalArgumentException("Chọn một xe ở tab Xe / quyết toán");
        }
        return data.don().chiTiet().stream()
                .filter(d -> d.ma() == selected.maChiTiet())
                .findFirst()
                .orElseThrow();
    }

    private void bienBan(String type) {
        var chosen = chonXe();
        var b = data.don();
        if (type.equals("GIAO") && !chosen.trangThai().equals("CHUA_GIAO")
                || type.equals("NHAN") && !chosen.trangThai().equals("DANG_THUE")) {
            throw new IllegalStateException("Chọn xe đúng trạng thái giao/nhận");
        }
        Ui.chay(
                this,
                message,
                () -> new DatThueService().diaDiem(),
                stores -> {
                    var f = new Ui.Form();
                    var autoTime =
                            f.them("Thời gian", new CheckBox("Dùng giờ máy chủ khi bấm lưu"));
                    autoTime.setSelected(true);
                    var date = f.ngay("Ngày thực tế", LocalDate.now());
                    var clock = f.chu("Giờ thực tế (HH:mm:ss)", LocalTime.now().withNano(0));
                    date.setDisable(true);
                    clock.setDisable(true);
                    autoTime.selectedProperty()
                            .addListener(
                                    (o, a, checked) -> {
                                        date.setDisable(checked);
                                        clock.setDisable(checked);
                                    });
                    var atStore = f.them("Địa điểm thực tế", new CheckBox("Tại cửa hàng"));
                    atStore.setSelected(
                            type.equals("GIAO")
                                    && b.nhanXe().cachNhan() == ThongTinNhanXe.CachNhan.CUA_HANG);
                    var store =
                            f.chon(
                                    "Cửa hàng",
                                    stores,
                                    stores.stream()
                                            .filter(
                                                    s ->
                                                            Objects.equals(
                                                                    s.ma(), b.nhanXe().maCuaHang()))
                                            .findFirst()
                                            .orElse(null));
                    var address = f.chu("Địa chỉ thực tế", type.equals("GIAO") ? b.noiNhan() : "");
                    Runnable locations =
                            () -> {
                                store.setDisable(!atStore.isSelected());
                                address.setDisable(atStore.isSelected());
                            };
                    atStore.selectedProperty().addListener((o, a, checked) -> locations.run());
                    locations.run();
                    f.chu("Người đại diện", b.nhanXe().nguoiNhan());
                    f.chu("Số km", "");
                    f.chu("Tình trạng xe", "");
                    var maintenance = f.them("Sau nhận xe", new CheckBox("Chuyển xe sang bảo trì"));
                    maintenance.setVisible(type.equals("NHAN"));
                    maintenance.setManaged(type.equals("NHAN"));
                    var agreed =
                            f.them(
                                    "Giao trễ",
                                    new CheckBox("Đã thống nhất giữ giá và giờ trả với khách"));
                    agreed.setVisible(type.equals("GIAO"));
                    agreed.setManaged(type.equals("GIAO"));
                    f.chu("Ghi chú / thỏa thuận", "");
                    var msg =
                            Ui.nhan(
                                    type.equals("GIAO")
                                            ? "Giao sớm cần lập lại đơn. Giao trễ cần ghi thỏa"
                                                    + " thuận. Phải đủ cọc và xác minh người lái"
                                                    + " trước giao."
                                            : "Ghi địa chỉ nhân viên đã tới nhận. Phí muộn tự tính"
                                                    + " theo đơn; giảm trả sớm được tạm tính sau"
                                                    + " nhận.");
                    var body = new VBox(10, f, msg);
                    var dialog =
                            Ui.hopThoai(
                                    getScene().getWindow(),
                                    Ui.tenMa(type) + " · " + chosen.bienSo(),
                                    Ui.cuon(body));
                    dialog.getDialogPane().setPrefHeight(740);
                    UUID key = UUID.randomUUID();
                    body.getChildren()
                            .add(
                                    Ui.nut(
                                            "Lưu biên bản",
                                            () ->
                                                    Ui.thu(
                                                            msg,
                                                            () -> {
                                                                LocalDateTime actual = null;
                                                                if (!autoTime.isSelected()) {
                                                                    try {
                                                                        actual =
                                                                                Objects
                                                                                        .requireNonNull(
                                                                                                f
                                                                                                        .ngay(
                                                                                                                "Ngày thực"
                                                                                                                    + " tế"))
                                                                                        .atTime(
                                                                                                LocalTime
                                                                                                        .parse(
                                                                                                                f.chu(
                                                                                                                                "Giờ thực"
                                                                                                                                    + " tế (HH:mm:ss)")
                                                                                                                        .strip()));
                                                                    } catch (RuntimeException ex) {
                                                                        throw new IllegalArgumentException(
                                                                                "Ngày/giờ thực tế"
                                                                                    + " không hợp"
                                                                                    + " lệ");
                                                                    }
                                                                }
                                                                if (atStore.isSelected()
                                                                        && store.getValue()
                                                                                == null) {
                                                                    throw new IllegalArgumentException(
                                                                            "Chọn cửa hàng thực"
                                                                                    + " tế");
                                                                }
                                                                var request =
                                                                        new GiaoNhanService.YeuCau(
                                                                                key,
                                                                                chosen.ma(),
                                                                                type,
                                                                                actual,
                                                                                atStore.isSelected()
                                                                                        ? store.getValue()
                                                                                                .ma()
                                                                                        : null,
                                                                                address.getText(),
                                                                                f.chu(
                                                                                        "Người đại"
                                                                                            + " diện"),
                                                                                f.so("Số km"),
                                                                                f.chu(
                                                                                        "Tình trạng"
                                                                                            + " xe"),
                                                                                maintenance
                                                                                        .isSelected(),
                                                                                f.chu(
                                                                                        "Ghi chú /"
                                                                                            + " thỏa"
                                                                                            + " thuận"),
                                                                                agreed
                                                                                        .isSelected());
                                                                Ui.chay(
                                                                        body,
                                                                        msg,
                                                                        () ->
                                                                                new GiaoNhanService()
                                                                                        .ghiBienBan(
                                                                                                phien,
                                                                                                maDon,
                                                                                                b
                                                                                                        .phienBan(),
                                                                                                request),
                                                                        id -> {
                                                                            dialog.close();
                                                                            nap();
                                                                        });
                                                            })));
                    dialog.show();
                });
    }

    private void ghiTien() {
        if (data == null) {
            throw new IllegalStateException("Chưa tải được đơn. Bấm Nạp lại đơn trước.");
        }
        var b = data.don();
        var f = new Ui.Form();
        var direction =
                f.chon(
                        "Chiều tiền",
                        List.of("THU", "HOAN"),
                        data.conPhaiThu().signum() < 0 ? "HOAN" : "THU");
        var purpose =
                f.chon(
                        "Mục đích",
                        List.of("COC", "THANH_TOAN", "HOAN_DU", "DIEU_CHINH"),
                        direction.getValue().equals("HOAN")
                                ? "HOAN_DU"
                                : b.trangThai().equals("CHO_DUYET") ? "COC" : "THANH_TOAN");
        var method = f.chon("Phương thức", List.of("CASH", "BANK_TRANSFER"), "CASH");
        vietHoaDonVi(direction);
        vietHoaDonVi(purpose);
        vietHoaDonVi(method);
        f.chu(
                "Số tiền (VND)",
                b.trangThai().equals("CHO_DUYET") ? data.cocConThieu() : data.conPhaiThu().abs());
        var tendered = f.chu("Tiền khách đưa (có thể trống)", "");
        Runnable cash =
                () -> {
                    boolean enabled =
                            direction.getValue().equals("THU") && method.getValue().equals("CASH");
                    tendered.setDisable(!enabled);
                    if (!enabled) {
                        tendered.clear();
                    }
                };
        direction
                .valueProperty()
                .addListener(
                        (o, a, v) -> {
                            if (!purpose.getValue().equals("DIEU_CHINH")) {
                                purpose.setValue(v.equals("HOAN") ? "HOAN_DU" : "THANH_TOAN");
                            }
                            cash.run();
                        });
        method.valueProperty().addListener((o, a, v) -> cash.run());
        cash.run();
        f.chu("Mã đối chiếu (có thể trống)", "");
        f.chu("ID giao dịch gốc nếu điều chỉnh", "");
        f.chu("Ghi chú / căn cứ đối soát", "");
        var confirmed =
                f.them(
                        "Xác nhận thực tế",
                        new CheckBox("Đã thu/hoàn tiền thật và đối soát chứng từ"));
        var msg =
                Ui.nhan(
                        "Cọc là một phần tiền đã thu. Chỉ ghi số thực nhận, không cộng tiền khách"
                            + " đưa. Hoàn chỉ sau chốt đủ xe; điều chỉnh phải có giao dịch gốc và"
                            + " căn cứ. Đơn chờ duyệt chỉ thu cọc đã được khách chấp thuận; cọc"
                            + " chưa giữ lịch xe.");
        var body = new VBox(10, f, msg);
        var dialog =
                Ui.hopThoai(
                        getScene().getWindow(), "Ghi thu / hoàn · đơn #" + maDon, Ui.cuon(body));
        UUID key = UUID.randomUUID();
        body.getChildren()
                .add(
                        Ui.nut(
                                "Ghi nhận tiền thực tế",
                                () ->
                                        Ui.thu(
                                                msg,
                                                () -> {
                                                    Long original = null;
                                                    String text =
                                                            f.chu("ID giao dịch gốc nếu điều chỉnh")
                                                                    .strip();
                                                    if (!text.isEmpty()) {
                                                        try {
                                                            original = Long.valueOf(text);
                                                        } catch (NumberFormatException ex) {
                                                            throw new IllegalArgumentException(
                                                                    "ID giao dịch gốc phải là số"
                                                                            + " nguyên");
                                                        }
                                                    }
                                                    var request =
                                                            new ThanhToanService.YeuCau(
                                                                    key,
                                                                    direction.getValue(),
                                                                    purpose.getValue(),
                                                                    method.getValue(),
                                                                    f.so("Số tiền (VND)"),
                                                                    tendered.getText().isBlank()
                                                                            ? null
                                                                            : f.so(
                                                                                    "Tiền khách đưa"
                                                                                        + " (có thể"
                                                                                        + " trống)"),
                                                                    f.chu(
                                                                            "Mã đối chiếu (có thể"
                                                                                    + " trống)"),
                                                                    f.chu(
                                                                            "Ghi chú / căn cứ đối"
                                                                                    + " soát"),
                                                                    original,
                                                                    confirmed.isSelected());
                                                    Ui.chay(
                                                            body,
                                                            msg,
                                                            () ->
                                                                    new ThanhToanService()
                                                                            .ghiNhan(
                                                                                    phien,
                                                                                    maDon,
                                                                                    b.phienBan(),
                                                                                    request),
                                                            id -> {
                                                                dialog.close();
                                                                nap();
                                                            });
                                                })));
        dialog.show();
    }

    private void huyXe() {
        var chosen = chonXe();
        var b = data.don();
        var input = new TextInputDialog();
        input.initOwner(getScene().getWindow());
        input.setTitle("Hủy xe chưa giao");
        input.setHeaderText(chosen.bienSo() + " · Ghi lý do đã thống nhất với khách");
        input.showAndWait()
                .ifPresent(
                        reason ->
                                Ui.chay(
                                        this,
                                        message,
                                        () -> {
                                            new GiaoNhanService()
                                                    .huyChiTiet(
                                                            phien,
                                                            maDon,
                                                            b.phienBan(),
                                                            chosen.ma(),
                                                            reason);
                                            return 0;
                                        },
                                        v -> nap()));
    }

    private void phuPhi() {
        var chosen = chonXe();
        var b = data.don();
        var f = new Ui.Form();
        var type = f.chon("Loại phụ phí", List.of("HU_HONG", "NHIEN_LIEU", "KHAC"), "HU_HONG");
        vietHoaDonVi(type);
        f.chu("Số tiền (VND)", "");
        f.chu("Căn cứ phụ phí", "");
        f.chu("Căn cứ khách đồng ý", "");
        var m =
                Ui.nhan(
                        "Chỉ ghi phụ phí đã thống nhất cho xe đã nhận, trước chốt quyết toán. Phí"
                                + " muộn được tính tự động.");
        var body = new VBox(10, f, m);
        var d = Ui.hopThoai(getScene().getWindow(), "Phụ phí · " + chosen.bienSo(), body);
        UUID key = UUID.randomUUID();
        body.getChildren()
                .add(
                        Ui.nut(
                                "Ghi phụ phí",
                                () ->
                                        Ui.thu(
                                                m,
                                                () -> {
                                                    var amount = f.so("Số tiền (VND)");
                                                    var reason = f.chu("Căn cứ phụ phí");
                                                    var accepted = f.chu("Căn cứ khách đồng ý");
                                                    var category = type.getValue();
                                                    Ui.chay(
                                                            body,
                                                            m,
                                                            () ->
                                                                    new GiaoNhanService()
                                                                            .themPhuPhi(
                                                                                    phien,
                                                                                    maDon,
                                                                                    b.phienBan(),
                                                                                    chosen.ma(),
                                                                                    category,
                                                                                    amount,
                                                                                    reason,
                                                                                    accepted,
                                                                                    key),
                                                            id -> {
                                                                d.close();
                                                                nap();
                                                            });
                                                })));
        d.show();
    }

    private void chuyen() {
        var chosen = chonXe();
        var b = data.don();
        var f = new Ui.Form();
        f.chu("Họ tên người tự lái", "");
        f.chu("Giấy tờ nhận dạng", "");
        f.chu("Số giấy phép", "");
        f.chu("Hạng giấy phép", "");
        f.ngay("Hạn giấy phép", null);
        var checked =
                f.them(
                        "Đối chiếu giấy phép",
                        new CheckBox("Đã kiểm tra giấy tờ và hạng phù hợp xe"));
        f.chu("Số km bàn giao", "");
        f.chu("Tình trạng lúc chuyển", "");
        f.chu("Lý do đã thống nhất", "");
        var m =
                Ui.nhan(
                        "Mỗi xe chuyển một lần. Mốc bàn giao là giờ máy chủ khi lưu, không nhập hồi"
                                + " tố; không tự tạo giao dịch hoàn tiền.");
        var body = new VBox(10, f, m);
        var d =
                Ui.hopThoai(
                        getScene().getWindow(),
                        "Chuyển sang tự lái · " + chosen.bienSo(),
                        Ui.cuon(body));
        d.getDialogPane().setPrefHeight(700);
        UUID key = UUID.randomUUID();
        body.getChildren()
                .add(
                        Ui.nut(
                                "Xác nhận bàn giao tự lái",
                                () ->
                                        Ui.thu(
                                                m,
                                                () -> {
                                                    var n =
                                                            new NguoiLaiService.NguoiLai(
                                                                    chosen.ma(),
                                                                    f.chu("Họ tên người tự lái"),
                                                                    f.chu("Giấy tờ nhận dạng"),
                                                                    f.chu("Số giấy phép"),
                                                                    f.chu("Hạng giấy phép"),
                                                                    f.ngay("Hạn giấy phép"),
                                                                    checked.isSelected());
                                                    var km = f.so("Số km bàn giao");
                                                    var condition = f.chu("Tình trạng lúc chuyển");
                                                    var reason = f.chu("Lý do đã thống nhất");
                                                    Ui.chay(
                                                            body,
                                                            m,
                                                            () -> {
                                                                new GiaoNhanService()
                                                                        .chuyenTuLai(
                                                                                phien,
                                                                                maDon,
                                                                                b.phienBan(),
                                                                                n,
                                                                                km,
                                                                                condition,
                                                                                reason,
                                                                                key);
                                                                return 0;
                                                            },
                                                            v -> {
                                                                d.close();
                                                                nap();
                                                            });
                                                })));
        d.show();
    }

    private void chot() {
        if (data == null) {
            throw new IllegalStateException("Chưa tải được đơn. Bấm Nạp lại đơn trước.");
        }
        var b = data.don();
        var confirm =
                new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Chốt các khoản giảm/phụ phí của đơn #"
                                + maDon
                                + "? Sau chốt không thêm phụ phí. Chốt chưa tự thu/hoàn tiền.",
                        ButtonType.OK,
                        ButtonType.CANCEL);
        confirm.initOwner(getScene().getWindow());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Ui.chay(
                    this,
                    message,
                    () -> {
                        new QuyetToanService().chot(phien, maDon, b.phienBan());
                        return 0;
                    },
                    v -> nap());
        }
    }

    private static void vietHoaDonVi(ComboBox<String> field) {
        field.setConverter(
                new javafx.util.StringConverter<>() {
                    @Override
                    public String toString(String value) {
                        return value == null ? "" : Ui.tenMa(value);
                    }

                    @Override
                    public String fromString(String text) {
                        throw new UnsupportedOperationException();
                    }
                });
    }
}
