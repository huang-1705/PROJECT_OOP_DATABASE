package vn.nhom.thuexe.service;

import static vn.nhom.thuexe.repository.Database.*;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.TrangThaiXe;
import vn.nhom.thuexe.repository.*;

import java.math.*;
import java.sql.*;
import java.time.*;
import java.util.*;

public final class DatThueService {
    private static final BigDecimal TY_LE_COC = new BigDecimal("0.15");
    private static final BigDecimal PHI_MUON_O_TO = new BigDecimal("20000");
    private static final BigDecimal PHI_MUON_XE_MAY = new BigDecimal("10000");

    public record DiaDiem(long ma, String ten, String diaChi, String dienThoai, String trangThai) {
        @Override
        public String toString() {
            return ten + " - " + diaChi;
        }
    }

    public record GiaThue(
            long maXe,
            long maBieuGia,
            long maMucGia,
            int soNgay,
            BigDecimal giaNgay,
            BigDecimal tienXe,
            BigDecimal tyLeTaiXe,
            BigDecimal tienTaiXe,
            BigDecimal tyLeTraSom) {
        public BigDecimal tong() {
            return tienXe.add(tienTaiXe);
        }
    }

    public record XeHienThi(PhienBanXe duLieu, GiaThue gia, boolean khaDung, String lyDo) {}

    public record PhanCong(long maTaiXe, boolean daDoiChieuGiayPhep, String keHoach) {}

    private final DonThueRepository kho = new DonThueRepository();

    public static BigDecimal tinhTienCoc(BigDecimal tongTienThue) {
        return tongTienThue.multiply(TY_LE_COC).setScale(0, RoundingMode.HALF_UP);
    }

    public static BigDecimal phiMuonTheoLoai(Xe xe) {
        return xe instanceof OTo ? PHI_MUON_O_TO : PHI_MUON_XE_MAY;
    }

    private static LocalDateTime bayGio(Connection c) throws SQLException {
        return danhSach(c, "SELECT SYSDATETIME()", r -> r.getObject(1, LocalDateTime.class))
                .getFirst();
    }

    public List<DiaDiem> diaDiem() {
        return doc(
                c ->
                        danhSach(
                                c,
                                "SELECT * FROM dbo.LOCATION WHERE LocationStatus='HOAT_DONG' ORDER"
                                        + " BY LocationID",
                                r ->
                                        new DiaDiem(
                                                r.getLong(1),
                                                r.getString(2),
                                                r.getString(3),
                                                r.getString(4),
                                                r.getString(5))));
    }

    public void luuDiaDiem(PhienDangNhap p, DiaDiem d) {
        var ten = KiemTra.chuoi(d.ten(), "Tên địa điểm", 100);
        var address = KiemTra.chuoi(d.diaChi(), "Địa chỉ", 255);
        var phone = KiemTra.tuyChon(d.dienThoai(), "Điện thoại", 20);
        if (!Set.of("HOAT_DONG", "NGUNG_PHUC_VU").contains(d.trangThai())) {
            throw new IllegalArgumentException("Trạng thái địa điểm không hợp lệ");
        }
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    if (d.ma() == 0) {
                        sua(
                                c,
                                "INSERT"
                                    + " dbo.LOCATION(LocationName,DetailedAddress,ContactPhone,LocationStatus)"
                                    + " VALUES(?,?,?,?)",
                                ten,
                                address,
                                phone,
                                d.trangThai());
                    } else {
                        dungMotDong(
                                sua(
                                        c,
                                        "UPDATE dbo.LOCATION SET"
                                            + " LocationName=?,DetailedAddress=?,ContactPhone=?,LocationStatus=?"
                                            + " WHERE LocationID=?",
                                        ten,
                                        address,
                                        phone,
                                        d.trangThai(),
                                        d.ma()));
                    }
                    return null;
                });
    }

    private GiaThue baoGia(Connection c, long id, int ngay, boolean driver, LocalDateTime now)
            throws SQLException {
        var gia =
                new BieuGiaRepository()
                        .tatCa(c, id).stream()
                                .map(BieuGiaRepository.BanGia::gia)
                                .filter(b -> b.coHieuLucTai(now))
                                .toList();
        if (gia.size() != 1) {
            throw new IllegalStateException("Xe chưa có đúng một biểu giá công bố đang hiệu lực");
        }
        var b = gia.getFirst();
        var m = b.timMucGia(ngay, now);
        var tien = m.donGiaNgay().multiply(BigDecimal.valueOf(ngay)).setScale(2);
        KiemTra.tien(tien, "Tổng tiền xe");
        var pct = (driver ? b.getPhuThuTaiXe() : BigDecimal.ZERO).setScale(2);
        var extra = tien.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        KiemTra.tien(extra, "Phụ thu tài xế");
        return new GiaThue(
                id,
                b.getMaBieuGia(),
                m.maMucGia(),
                ngay,
                m.donGiaNgay().setScale(2),
                tien,
                pct,
                extra,
                b.getTyLeGiamTraSom().setScale(2));
    }

    public List<XeHienThi> timXe(LocalDateTime tu, LocalDateTime den, boolean driver) {
        int days = ThoiGianThue.soNgayTinhTien(tu, den);
        return docNhatQuan(
                c -> {
                    var now = bayGio(c);
                    if (tu.isBefore(now)) {
                        throw new IllegalArgumentException("Giờ nhận phải từ hiện tại trở đi");
                    }
                    var versions = new HashMap<Long, byte[]>();
                    danhSach(
                            c,
                            "SELECT VehicleID,Version FROM dbo.VEHICLE",
                            r -> {
                                versions.put(r.getLong(1), r.getBytes(2));
                                return 0;
                            });
                    var result = new ArrayList<XeHienThi>();
                    for (var x : new XeRepository().docTatCa(c)) {
                        GiaThue gia = null;
                        String reason = "";
                        if (x.getTrangThai() != TrangThaiXe.SAN_SANG) {
                            reason = "Xe bảo trì hoặc ngừng phục vụ";
                        } else if (kho.trungXe(c, x.getMaXe(), tu, den, 0)) {
                            reason = "Xe đã có lịch hoặc chưa được trả";
                        }
                        try {
                            gia = baoGia(c, x.getMaXe(), days, driver, now);
                        } catch (IllegalStateException ex) {
                            if (reason.isEmpty()) {
                                reason = ex.getMessage();
                            }
                        }
                        result.add(
                                new XeHienThi(
                                        new PhienBanXe(x, versions.get(x.getMaXe())),
                                        gia,
                                        reason.isEmpty(),
                                        reason));
                    }
                    return List.copyOf(result);
                });
    }

    public long gui(
            PhienDangNhap p,
            long khach,
            List<GiaThue> daXem,
            LocalDateTime tu,
            LocalDateTime den,
            boolean driver,
            ThongTinNhanXe nhan,
            String ghiChu) {
        return gui(p, khach, daXem, tu, den, driver, nhan, ghiChu, null);
    }

    /** Customer submission after explicitly accepting the automatically calculated terms. */
    public long gui(
            PhienDangNhap p,
            long khach,
            List<GiaThue> daXem,
            LocalDateTime tu,
            LocalDateTime den,
            boolean driver,
            ThongTinNhanXe nhan,
            String ghiChu,
            String phuongThucCoc) {
        boolean tuDongDongY = p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG;
        if (tuDongDongY
                && (phuongThucCoc == null
                        || !Set.of("CUA_HANG", "BANK_TRANSFER").contains(phuongThucCoc))) {
            throw new IllegalArgumentException("Chọn cách thanh toán tiền cọc hợp lệ");
        }
        if (!tuDongDongY && phuongThucCoc != null) {
            throw new IllegalArgumentException(
                    "Nhân viên lập hộ không chọn phương thức cọc thay khách");
        }
        int ngay = ThoiGianThue.soNgayTinhTien(tu, den);
        if (daXem.isEmpty()
                || daXem.stream().map(GiaThue::maXe).distinct().count() != daXem.size()) {
            throw new IllegalArgumentException("Chọn ít nhất một xe, không trùng xe");
        }
        var note = KiemTra.tuyChon(ghiChu, "Ghi chú", 1000);
        Objects.requireNonNull(nhan, "Thiếu thông tin nhận xe");
        return ghi(
                c -> {
                    DangNhapService.chuHoSo(c, p, khach);
                    var now = bayGio(c);
                    if (tu.isBefore(now)) {
                        throw new IllegalArgumentException("Giờ nhận phải từ hiện tại trở đi");
                    }
                    var k = new HoSoRepository().khachHang(c, khach);
                    if (k.trangThai() != KhachHang.TrangThai.HOAT_DONG) {
                        throw new IllegalStateException("Khách đã ngừng sử dụng");
                    }
                    String diaChi = nhan.diaChi();
                    if (nhan.cachNhan() == ThongTinNhanXe.CachNhan.CUA_HANG) {
                        var cuaHang =
                                danhSach(
                                        c,
                                        "SELECT DetailedAddress FROM dbo.LOCATION WHERE"
                                                + " LocationID=? AND LocationStatus='HOAT_DONG'",
                                        r -> r.getString(1),
                                        nhan.maCuaHang());
                        if (cuaHang.isEmpty()) {
                            throw new IllegalArgumentException("Cửa hàng không còn phục vụ");
                        }
                        diaChi = cuaHang.getFirst();
                    }
                    for (var g : daXem) {
                        if (!baoGia(c, g.maXe(), ngay, driver, now).equals(g)) {
                            throw new IllegalStateException(
                                    "Giá thuê đã thay đổi. Vui lòng nạp lại danh sách và kiểm tra"
                                        + " giá trước khi gửi yêu cầu.");
                        }
                        var status =
                                danhSach(
                                        c,
                                        "SELECT VehicleStatus FROM dbo.VEHICLE WHERE VehicleID=?",
                                        r -> r.getString(1),
                                        g.maXe());
                        if (status.isEmpty()
                                || !status.getFirst().equals("SAN_SANG")
                                || kho.trungXe(c, g.maXe(), tu, den, 0)) {
                            throw new IllegalStateException(
                                    "Xe không còn khả dụng. Vui lòng chọn xe khác hoặc đổi thời"
                                        + " gian thuê.");
                        }
                    }
                    KiemTra.tien(
                            daXem.stream()
                                    .map(GiaThue::tong)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add),
                            "Tổng tiền thuê nhiều xe");
                    var coc =
                            tinhTienCoc(
                                    daXem.stream()
                                            .map(GiaThue::tong)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                    if (tuDongDongY && coc.signum() > 0) {
                        kiemTraHoSoNhanCoc(c, khach);
                    }
                    long id =
                            danhSach(
                                            c,
                                            """
INSERT dbo.BOOKING(CustomerID,CreatedByEmployeeID,PickupLocationID,PickupMethod,PickupAddressSnapshot,
    PickupContactName,PickupContactPhone,PickupNote,PlannedStart,PlannedEnd,RentalMode,Note)
OUTPUT INSERTED.BookingID VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
""",
                                            r -> r.getLong(1),
                                            khach,
                                            p.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN
                                                    ? p.maHoSo()
                                                    : null,
                                            nhan.maCuaHang(),
                                            nhan.cachNhan().name(),
                                            diaChi,
                                            nhan.nguoiNhan(),
                                            nhan.dienThoai(),
                                            nhan.ghiChu(),
                                            tu,
                                            den,
                                            driver ? "WITH_DRIVER" : "SELF_DRIVE",
                                            note)
                                    .getFirst();
                    var xeTheoMa =
                            new XeRepository()
                                    .docTatCa(c).stream()
                                            .collect(
                                                    java.util.stream.Collectors.toMap(
                                                            Xe::getMaXe, x -> x));
                    for (var g : daXem) {
                        sua(
                                c,
                                """
INSERT dbo.BOOKING_DETAIL(BookingID,VehicleID,TierID,PlannedBilledDays,DailyRateSnapshot,VehicleAmountSnapshot,
    DriverSurchargePercentSnapshot,DriverAmountSnapshot,EarlyReturnRefundPercentSnapshot,LateHourlyFeeSnapshot)
VALUES(?,?,?,?,?,?,?,?,?,?)
""",
                                id,
                                g.maXe(),
                                g.maMucGia(),
                                g.soNgay(),
                                g.giaNgay(),
                                g.tienXe(),
                                g.tyLeTaiXe(),
                                g.tienTaiXe(),
                                g.tyLeTraSom(),
                                phiMuonTheoLoai(
                                        Objects.requireNonNull(
                                                xeTheoMa.get(g.maXe()), "Không tìm thấy loại xe")));
                    }
                    if (tuDongDongY) {
                        sua(
                                c,
                                "UPDATE dbo.BOOKING SET RequiredDeposit=?,TermsSetAt=SYSDATETIME(),"
                                    + "TermsAcceptedAt=SYSDATETIME(),TermsAcceptedByAccountID=?,DepositPaymentMethod=?"
                                    + " WHERE BookingID=?",
                                coc,
                                p.maTaiKhoan(),
                                phuongThucCoc,
                                id);
                    }
                    return id;
                });
    }

    public List<DonThue> donThue(PhienDangNhap p) {
        return docNhatQuan(
                c -> {
                    DangNhapService.kiemTra(c, p);
                    return kho.doc(
                            c,
                            p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG ? p.maHoSo() : null,
                            null);
                });
    }

    private DonThue lay(Connection c, PhienDangNhap p, long id, byte[] version)
            throws SQLException {
        DangNhapService.kiemTra(c, p);
        var b =
                kho
                        .doc(
                                c,
                                p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG ? p.maHoSo() : null,
                                id)
                        .stream()
                        .findFirst()
                        .orElseThrow(() -> new SecurityException("Không được truy cập đơn này"));
        if (!Arrays.equals(version, b.phienBan())) {
            throw new IllegalStateException("Đơn đã thay đổi. Nạp lại trước khi thao tác.");
        }
        if (!b.trangThai().equals("CHO_DUYET")) {
            throw new IllegalStateException("Chỉ áp dụng khi đơn chờ duyệt");
        }
        return b;
    }

    public void deXuatDieuKhoan(
            PhienDangNhap p, long id, byte[] version, BigDecimal coc, BigDecimal muon) {
        KiemTra.tien(coc, "Tiền cọc");
        KiemTra.tien(muon, "Phí muộn mỗi giờ");
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var don = lay(c, p, id, version);
                    if (!new GiaoNhanRepository().thanhToan(c, id).isEmpty()) {
                        throw new IllegalStateException(
                                "Đơn đã nhận cọc, không sửa điều khoản. Cần hủy và đối soát hoàn"
                                        + " trước khi lập lại.");
                    }
                    if (coc.compareTo(don.tong()) > 0) {
                        throw new IllegalArgumentException(
                                "Cọc trả trước không được vượt tổng tiền thuê");
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING_DETAIL SET LateHourlyFeeSnapshot=? WHERE"
                                    + " BookingID=?",
                            muon,
                            id);
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET"
                                + " RequiredDeposit=?,TermsSetAt=SYSDATETIME(),TermsAcceptedAt=NULL,TermsAcceptedByAccountID=NULL,TermsAcceptanceNote=NULL,DepositPaymentMethod=NULL"
                                + " WHERE BookingID=?",
                            coc,
                            id);
                    return null;
                });
    }

    public void dongYDieuKhoan(PhienDangNhap p, long id, byte[] version, String ghiNhanTaiQuay) {
        dongYDieuKhoan(p, id, version, ghiNhanTaiQuay, null);
    }

    public void dongYDieuKhoan(
            PhienDangNhap p, long id, byte[] version, String ghiNhanTaiQuay, String phuongThucCoc) {
        if (phuongThucCoc != null && !Set.of("CUA_HANG", "BANK_TRANSFER").contains(phuongThucCoc)) {
            throw new IllegalArgumentException("Chọn cách thanh toán tiền cọc hợp lệ");
        }
        ghi(
                c -> {
                    var b = lay(c, p, id, version);
                    if (!new GiaoNhanRepository().thanhToan(c, id).isEmpty()) {
                        throw new IllegalStateException(
                                "Đơn đã nhận cọc, không thay đổi chấp thuận hoặc phương thức cọc.");
                    }
                    if (b.lapDieuKhoan() == null) {
                        throw new IllegalStateException(
                                "Nhân viên chưa lập điều khoản cọc/phí muộn");
                    }
                    if (b.coc().signum() > 0) {
                        kiemTraHoSoNhanCoc(c, b.maKhach());
                    }
                    String note =
                            p.vaiTro() == PhienDangNhap.VaiTro.NHAN_VIEN
                                    ? KiemTra.chuoi(
                                            ghiNhanTaiQuay, "Căn cứ khách đồng ý tại quầy", 500)
                                    : null;
                    if (p.vaiTro() == PhienDangNhap.VaiTro.KHACH_HANG && phuongThucCoc == null) {
                        throw new IllegalArgumentException("Chọn cách thanh toán tiền cọc");
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET"
                                + " TermsAcceptedAt=SYSDATETIME(),TermsAcceptedByAccountID=?,TermsAcceptanceNote=?,DepositPaymentMethod=?"
                                + " WHERE BookingID=?",
                            p.maTaiKhoan(),
                            note,
                            phuongThucCoc,
                            id);
                    return null;
                });
    }

    static void kiemTraHoSoNhanCoc(Connection c, long khach) throws SQLException {
        if (new HoSoRepository().khachHang(c, khach).cccd() == null) {
            throw new IllegalStateException("Bổ sung CCCD trong hồ sơ khách trước khi nhận cọc.");
        }
    }

    public void xacNhan(PhienDangNhap p, long id, byte[] version, Map<Long, PhanCong> phanCong) {
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var b = lay(c, p, id, version);
                    var now = bayGio(c);
                    if (!b.batDau().isAfter(now)) {
                        throw new IllegalStateException(
                                "Đã quá giờ nhận dự kiến. Cần lập lại yêu cầu.");
                    }
                    if (b.dongYDieuKhoan() == null) {
                        throw new IllegalStateException(
                                "Khách chưa đồng ý điều khoản cọc/phí muộn");
                    }
                    if (b.nhanXe().cachNhan() == ThongTinNhanXe.CachNhan.GIAO_TAN_NOI
                            && b.xacNhanDiaChi() == null) {
                        throw new IllegalStateException(
                                "Nhân viên cần tra địa chỉ và xác nhận giao tận nơi được trước khi"
                                        + " chốt đơn");
                    }
                    if (b.nhanXe().cachNhan() == ThongTinNhanXe.CachNhan.CUA_HANG
                            && danhSach(
                                            c,
                                            "SELECT LocationID FROM dbo.LOCATION WHERE LocationID=?"
                                                    + " AND LocationStatus='HOAT_DONG'",
                                            r -> r.getLong(1),
                                            b.nhanXe().maCuaHang())
                                    .isEmpty()) {
                        throw new IllegalStateException("Cửa hàng nhận xe không còn phục vụ");
                    }
                    var k = new HoSoRepository().khachHang(c, b.maKhach());
                    if (k.cccd() == null || k.trangThai() != KhachHang.TrangThai.HOAT_DONG) {
                        throw new IllegalStateException(
                                "Khách cần CCCD và hồ sơ hoạt động trước xác nhận");
                    }
                    var drivers = new HoSoRepository().taiXe(c);
                    var selected = new HashSet<Long>();
                    NguoiLaiService.kiemTraTruocXacNhan(c, id, b.batDau(), b.ketThuc());
                    for (var d : b.chiTiet()) {
                        var states =
                                danhSach(
                                        c,
                                        "SELECT VehicleStatus FROM dbo.VEHICLE WHERE VehicleID=?",
                                        r -> r.getString(1),
                                        d.maXe());
                        if (!states.getFirst().equals("SAN_SANG")
                                || kho.trungXe(c, d.maXe(), b.batDau(), b.ketThuc(), id)) {
                            throw new IllegalStateException(
                                    "Xe " + d.bienSo() + " không còn khả dụng");
                        }
                        if (b.hinhThuc().equals("WITH_DRIVER")) {
                            var a = phanCong.get(d.ma());
                            if (a == null || !a.daDoiChieuGiayPhep()) {
                                throw new IllegalArgumentException(
                                        "Cần tài xế và đối chiếu giấy phép cho từng xe");
                            }
                            var plan =
                                    KiemTra.chuoi(
                                            a.keHoach(), "Kế hoạch phục vụ/nghỉ tài xế", 1000);
                            var t =
                                    drivers.stream()
                                            .filter(x -> x.ma() == a.maTaiXe())
                                            .findFirst()
                                            .orElseThrow(
                                                    () ->
                                                            new IllegalArgumentException(
                                                                    "Không tìm thấy tài xế"));
                            if (!t.conHieuLuc(b.ketThuc().toLocalDate())
                                    || !selected.add(t.ma())
                                    || kho.trungTaiXe(c, t.ma(), b.batDau(), b.ketThuc(), id)) {
                                throw new IllegalStateException(
                                        "Tài xế nghỉ việc, giấy phép hết hạn hoặc trùng lịch");
                            }
                            sua(
                                    c,
                                    "UPDATE dbo.BOOKING_DETAIL SET"
                                        + " DriverID=?,DriverQualificationVerifiedAt=SYSDATETIME(),DriverServicePlan=?"
                                        + " WHERE DetailID=?",
                                    t.ma(),
                                    plan,
                                    d.ma());
                        } else if (!phanCong.isEmpty()) {
                            throw new IllegalArgumentException("Tự lái không phân công tài xế");
                        }
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET"
                                + " BookingStatus='DA_XAC_NHAN',ConfirmedAt=SYSDATETIME(),ConfirmedByEmployeeID=?"
                                + " WHERE BookingID=?",
                            p.maHoSo(),
                            id);
                    return null;
                });
    }

    public void ketThucChoDuyet(
            PhienDangNhap p, long id, byte[] version, boolean tuChoi, String lyDo) {
        var reason = KiemTra.chuoi(lyDo, "Lý do", 500);
        ghi(
                c -> {
                    if (tuChoi) {
                        DangNhapService.nhanVien(c, p);
                    }
                    lay(c, p, id, version);
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET BookingStatus=?,RejectCancelReason=? WHERE"
                                    + " BookingID=?",
                            tuChoi ? "TU_CHOI" : "DA_HUY",
                            reason,
                            id);
                    sua(
                            c,
                            "UPDATE dbo.BOOKING_DETAIL SET DetailStatus='HUY_CHUA_GIAO' WHERE"
                                    + " BookingID=?",
                            id);
                    return null;
                });
    }

    public record LichTaiXe(long ma, LocalDateTime batDau, LocalDateTime ketThuc) {}

    public record TaiXePhuTrach(
            String bienSo,
            String hoTen,
            String dienThoai,
            String keHoach,
            LocalDateTime chuyenTuLai,
            String trangThaiXe) {}

    public List<TaiXePhuTrach> taiXePhuTrach(PhienDangNhap p, long booking) {
        return docNhatQuan(
                c -> {
                    QuyetToanService.layDon(c, p, booking);
                    return danhSach(
                            c,
                            """
SELECT v.LicensePlate,e.FullName,e.Phone,d.DriverServicePlan,d.SelfDriveStartedAt,d.DetailStatus
FROM dbo.BOOKING_DETAIL d JOIN dbo.VEHICLE v ON v.VehicleID=d.VehicleID
JOIN dbo.EMPLOYEE e ON e.EmployeeID=d.DriverID
WHERE d.BookingID=? ORDER BY d.DetailID
""",
                            r ->
                                    new TaiXePhuTrach(
                                            r.getString(1),
                                            r.getString(2),
                                            r.getString(3),
                                            r.getString(4),
                                            r.getObject(5, LocalDateTime.class),
                                            r.getString(6)),
                            booking);
                });
    }

    public List<LichTaiXe> lichTaiXe(PhienDangNhap p, long driver) {
        return doc(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    return danhSach(
                            c,
                            """
SELECT b.BookingID,b.PlannedStart,COALESCE(d.SelfDriveStartedAt,b.PlannedEnd) AS DriverEnd
FROM dbo.BOOKING_DETAIL d JOIN dbo.BOOKING b ON b.BookingID=d.BookingID
WHERE d.DriverID=? AND d.DetailStatus<>'HUY_CHUA_GIAO'
  AND b.BookingStatus IN ('DA_XAC_NHAN','DANG_THUE','DA_TRA_XE','HOAN_TAT')
ORDER BY b.PlannedStart
""",
                            r ->
                                    new LichTaiXe(
                                            r.getLong(1),
                                            r.getObject(2, LocalDateTime.class),
                                            r.getObject(3, LocalDateTime.class)),
                            driver);
                });
    }

    public void xacNhanDiaChi(PhienDangNhap p, long id, byte[] version) {
        ghi(
                c -> {
                    DangNhapService.nhanVien(c, p);
                    var b = lay(c, p, id, version);
                    if (b.nhanXe().cachNhan() != ThongTinNhanXe.CachNhan.GIAO_TAN_NOI) {
                        throw new IllegalArgumentException(
                                "Đơn nhận tại cửa hàng không cần duyệt địa chỉ tận nơi");
                    }
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET"
                                    + " PickupVerifiedAt=SYSDATETIME(),PickupVerifiedByEmployeeID=?"
                                    + " WHERE BookingID=?",
                            p.maHoSo(),
                            id);
                    return null;
                });
    }
}
