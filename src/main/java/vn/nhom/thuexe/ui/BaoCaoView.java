package vn.nhom.thuexe.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import vn.nhom.thuexe.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class BaoCaoView extends BorderPane {
    private final PhienDangNhap phien;
    private final Ui.Form form = new Ui.Form();
    private final Label message = Ui.nhan("");
    private final TextArea result = new TextArea();
    private final ComboBox<String> trangThai;

    public BaoCaoView(PhienDangNhap p) {
        phien = p;
        form.ngay("Từ ngày giao dịch", LocalDate.now().withDayOfMonth(1));
        form.ngay("Đến ngày giao dịch", LocalDate.now());
        trangThai =
                form.chon(
                        "Trạng thái đơn hiện tại",
                        java.util.List.of(
                                "ALL",
                                "CHO_DUYET",
                                "DA_XAC_NHAN",
                                "DANG_THUE",
                                "DA_TRA_XE",
                                "HOAN_TAT",
                                "DA_HUY",
                                "TU_CHOI"),
                        "ALL");
        trangThai.setConverter(
                new javafx.util.StringConverter<>() {
                    @Override
                    public String toString(String value) {
                        return value == null || value.equals("ALL")
                                ? "Tất cả trạng thái"
                                : Ui.trangThaiDon(value);
                    }

                    @Override
                    public String fromString(String text) {
                        throw new UnsupportedOperationException();
                    }
                });
        result.setEditable(false);
        result.setWrapText(true);
        result.setAccessibleText("Kết quả báo cáo");
        var top = new VBox(10, form, Ui.nut("Xem báo cáo", this::nap), message);
        top.setPadding(new Insets(12));
        setTop(top);
        setCenter(result);
        sceneProperty()
                .addListener(
                        (o, old, next) -> {
                            if (old == null && next != null) {
                                nap();
                            }
                        });
    }

    private void nap() {
        Ui.thu(
                message,
                () -> {
                    var tu = form.ngay("Từ ngày giao dịch");
                    var den = form.ngay("Đến ngày giao dịch");
                    var status = trangThai.getValue().equals("ALL") ? null : trangThai.getValue();
                    Ui.chay(
                            this,
                            message,
                            () -> new ThongKeService().xem(phien, tu, den, status),
                            b -> {
                                var text = new StringBuilder("DÒNG TIỀN THEO NGÀY GIAO DỊCH\n");
                                BigDecimal thu = BigDecimal.ZERO;
                                BigDecimal hoan = BigDecimal.ZERO;
                                for (var d : b.dongTien()) {
                                    thu = thu.add(d.thu());
                                    hoan = hoan.add(d.hoan());
                                    text.append(d.ngay())
                                            .append(" · Thu ")
                                            .append(Ui.tien(d.thu()))
                                            .append(" · Hoàn ")
                                            .append(Ui.tien(d.hoan()))
                                            .append(" · ")
                                            .append(d.giaoDich())
                                            .append(" giao dịch / ")
                                            .append(d.soDon())
                                            .append(" đơn trong ngày\n");
                                }
                                text.append("Tổng thu: ")
                                        .append(Ui.tien(thu))
                                        .append(" · Tổng hoàn: ")
                                        .append(Ui.tien(hoan))
                                        .append(" · Thu ròng: ")
                                        .append(Ui.tien(thu.subtract(hoan)))
                                        .append("\nSố đơn có giao dịch trong kỳ: ")
                                        .append(b.soDonCoGiaoDich())
                                        .append("\nLịch thuê bắt đầu trong kỳ: ")
                                        .append(b.soDonBatDau())
                                        .append(" đơn / ")
                                        .append(b.soXeBatDau())
                                        .append(
                                                " lượt xe (không tính xe hủy trước giao).\n"
                                                    + "Số liệu phản ánh dòng tiền thực thu/hoàn,"
                                                    + " không phải doanh thu kế toán.\n\n");
                                text.append("XE ĐANG QUÁ HẠN CHƯA TRẢ — HIỆN TẠI\n");
                                for (var d : b.quaHan()) {
                                    text.append("Đơn #")
                                            .append(d.don())
                                            .append(" · ")
                                            .append(d.bienSo())
                                            .append(" · ")
                                            .append(d.khach())
                                            .append(" · Hẹn trả ")
                                            .append(Ui.ngayGio(d.henTra()))
                                            .append('\n');
                                }
                                if (b.quaHan().isEmpty()) {
                                    text.append("Không có xe quá hạn chưa trả.\n");
                                }
                                text.append(
                                        "\n"
                                            + "CÔNG NỢ / TẠM TÍNH HIỆN TẠI — KHÔNG LỌC THEO NGÀY"
                                            + " GIAO DỊCH\n");
                                for (var d : b.congNo()) {
                                    text.append("Đơn #")
                                            .append(d.don())
                                            .append(" · ")
                                            .append(d.khach())
                                            .append(" · ")
                                            .append(Ui.trangThaiDon(d.trangThai()))
                                            .append(
                                                    d.daChot()
                                                            ? " · Đã chốt"
                                                            : " · Chưa chốt, tạm tính")
                                            .append(
                                                    d.conThu().signum() < 0
                                                            ? " · Cần hoàn "
                                                            : " · Còn thu ")
                                            .append(Ui.tien(d.conThu().abs()))
                                            .append('\n');
                                }
                                if (b.congNo().isEmpty()) {
                                    text.append(
                                            "Không có khoản còn phải thu hoặc hoàn ở các đơn thuộc"
                                                + " phạm vi báo cáo.\n");
                                }
                                result.setText(text.toString());
                            });
                });
    }
}
