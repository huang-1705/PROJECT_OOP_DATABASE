package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;

import java.math.BigDecimal;
import java.util.*;

public final class ThanhToanService {
    public record YeuCau(
            UUID thaoTac,
            String chieu,
            String mucDich,
            String phuongThuc,
            BigDecimal soTien,
            BigDecimal khachDua,
            String maThamChieu,
            String ghiChu,
            Long dieuChinhCho,
            boolean daDoiSoatTienThucTe) {
        public YeuCau {
            Objects.requireNonNull(thaoTac, "Thiếu mã thao tác");
            if (!Set.of("THU", "HOAN").contains(chieu)
                    || !Set.of("COC", "THANH_TOAN", "HOAN_DU", "DIEU_CHINH").contains(mucDich)
                    || !Set.of("CASH", "BANK_TRANSFER").contains(phuongThuc)) {
                throw new IllegalArgumentException(
                        "Chiều, mục đích hoặc phương thức tiền không hợp lệ");
            }
            if (!daDoiSoatTienThucTe) {
                throw new IllegalArgumentException(
                        "Chỉ ghi khi đã thu/hoàn tiền thực tế và đối soát chứng từ");
            }
            KiemTra.tien(soTien, "Số tiền");
            if (soTien.signum() == 0) {
                throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
            }
            if (khachDua != null) {
                KiemTra.tien(khachDua, "Tiền khách đưa");
                if (!chieu.equals("THU")
                        || !phuongThuc.equals("CASH")
                        || khachDua.compareTo(soTien) < 0) {
                    throw new IllegalArgumentException(
                            "Tiền khách đưa chỉ dùng cho thu tiền mặt và phải đủ số tiền ghi nhận");
                }
            }
            maThamChieu = KiemTra.tuyChon(maThamChieu, "Mã đối chiếu", 100);
            ghiChu = KiemTra.tuyChon(ghiChu, "Ghi chú tiền", 1000);
            if ((mucDich.equals("COC") || mucDich.equals("THANH_TOAN")) && !chieu.equals("THU")
                    || mucDich.equals("HOAN_DU") && !chieu.equals("HOAN")) {
                throw new IllegalArgumentException("Mục đích không khớp chiều thu/hoàn");
            }
            if (mucDich.equals("DIEU_CHINH")) {
                if (dieuChinhCho == null || ghiChu == null) {
                    throw new IllegalArgumentException(
                            "Điều chỉnh cần giao dịch gốc và căn cứ đối soát");
                }
            } else if (dieuChinhCho != null) {
                throw new IllegalArgumentException(
                        "Chỉ giao dịch điều chỉnh mới tham chiếu giao dịch gốc");
            }
        }
    }

    public long ghiNhan(PhienDangNhap p, long don, byte[] version, YeuCau n) {
        return ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var k = QuyetToanService.tongHop(c, p, don);
                    var old =
                            k.giaoDich().stream()
                                    .filter(t -> t.thaoTac().equals(n.thaoTac()))
                                    .findFirst()
                                    .orElse(null);
                    if (old != null) {
                        if (old.maNhanVien() != p.maHoSo()
                                || !old.chieu().equals(n.chieu())
                                || !old.mucDich().equals(n.mucDich())
                                || !old.phuongThuc().equals(n.phuongThuc())
                                || !bangTien(old.soTien(), n.soTien())
                                || !bangTien(old.khachDua(), n.khachDua())
                                || !Objects.equals(old.maThamChieu(), n.maThamChieu())
                                || !Objects.equals(old.ghiChu(), n.ghiChu())
                                || !Objects.equals(old.dieuChinhCho(), n.dieuChinhCho())) {
                            throw new IllegalArgumentException(
                                    "Mã thao tác đã ghi với nội dung khác");
                        }
                        return old.ma();
                    }
                    QuyetToanService.dungPhienBan(k.don(), version);
                    if (!Set.of(
                                    "CHO_DUYET",
                                    "DA_XAC_NHAN",
                                    "DANG_THUE",
                                    "DA_TRA_XE",
                                    "DA_HUY",
                                    "TU_CHOI",
                                    "HOAN_TAT")
                            .contains(k.don().trangThai())) {
                        throw new IllegalStateException("Trạng thái đơn chưa cho phép ghi tiền");
                    }
                    if (k.don().trangThai().equals("CHO_DUYET")
                            && (k.don().dongYDieuKhoan() == null
                                    || !n.chieu().equals("THU")
                                    || !n.mucDich().equals("COC"))) {
                        throw new IllegalStateException(
                                "Đơn chờ duyệt chỉ thu cọc sau khi khách đồng ý điều khoản; hủy"
                                        + " hoặc từ chối rồi chốt để hoàn");
                    }
                    if (n.dieuChinhCho() != null
                            && k.giaoDich().stream().noneMatch(t -> t.ma() == n.dieuChinhCho())) {
                        throw new IllegalArgumentException(
                                "Giao dịch gốc phải thuộc cùng đơn thuê");
                    }
                    if (n.chieu().equals("THU")) {
                        BigDecimal max = k.conPhaiThu().max(BigDecimal.ZERO);
                        if (n.mucDich().equals("COC")) {
                            DatThueService.kiemTraHoSoNhanCoc(c, k.don().maKhach());
                            if (k.bienBan().stream().anyMatch(r -> r.loai().equals("GIAO"))) {
                                throw new IllegalStateException(
                                        "Đã giao xe, không thu lại nguyên cọc");
                            }
                            max = max.min(k.cocConThieu());
                        }
                        if (n.soTien().compareTo(max) > 0) {
                            throw new IllegalArgumentException(
                                    "Số thu vượt khoản còn phải thu/cọc còn thiếu: " + max);
                        }
                    } else {
                        if (k.chotLuc() == null || !k.duXeDeChot()) {
                            throw new IllegalStateException(
                                    "Chỉ hoàn sau khi xử lý đủ xe và chốt quyết toán");
                        }
                        var max = k.conPhaiThu().negate().max(BigDecimal.ZERO).min(k.thucThuRong());
                        if (n.soTien().compareTo(max) > 0) {
                            throw new IllegalArgumentException(
                                    "Số hoàn vượt nghĩa vụ hoàn/tiền thực còn giữ: " + max);
                        }
                    }
                    long id =
                            danhSach(
                                            c,
                                            """
INSERT dbo.PAYMENT(BookingID,RecordedByEmployeeID,Direction,Purpose,PaymentMethod,Amount,
    CashTendered,ReferenceCode,Note,AdjustmentOfPaymentID,OperationKey)
OUTPUT INSERTED.PaymentID VALUES(?,?,?,?,?,?,?,?,?,?,?)
""",
                                            r -> r.getLong(1),
                                            don,
                                            p.maHoSo(),
                                            n.chieu(),
                                            n.mucDich(),
                                            n.phuongThuc(),
                                            n.soTien(),
                                            n.khachDua(),
                                            n.maThamChieu(),
                                            n.ghiChu(),
                                            n.dieuChinhCho(),
                                            n.thaoTac().toString())
                                    .getFirst();
                    sua(c, "UPDATE dbo.BOOKING SET Note=Note WHERE BookingID=?", don);
                    QuyetToanService.capNhatHoanTat(c, p, don);
                    return id;
                });
    }

    private static boolean bangTien(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }
}
