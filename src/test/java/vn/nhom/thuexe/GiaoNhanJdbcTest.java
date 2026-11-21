package vn.nhom.thuexe;

import static org.junit.jupiter.api.Assertions.*;

import static vn.nhom.thuexe.repository.Database.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.*;
import vn.nhom.thuexe.repository.*;
import vn.nhom.thuexe.service.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

@EnabledIfSystemProperty(named = "app.integration", matches = "true")
class GiaoNhanJdbcTest {
    private final DatThueService dat = new DatThueService();
    private final GiaoNhanService giao = new GiaoNhanService();
    private final QuyetToanService quyet = new QuyetToanService();
    private final ThanhToanService tien = new ThanhToanService();
    private PhienDangNhap nv;
    private long booking, location;
    private LocalDateTime start;

    private LocalDateTime now() {
        return doc(
                c ->
                        danhSach(
                                        c,
                                        "SELECT SYSDATETIME()",
                                        r -> r.getObject(1, LocalDateTime.class))
                                .getFirst());
    }

    long tao(boolean driver, int cars, int deposit, int hoursAgo) {
        return tao(driver, cars, deposit, hoursAgo, null);
    }

    long tao(boolean driver, int cars, int deposit, int hoursAgo, Long maKhach) {
        doc(
                c -> {
                    if (!c.getCatalog().equals("QUAN_LY_THUE_XE_VERIFY_HOANG")) {
                        throw new IllegalStateException(
                                "Chỉ tạo dữ liệu giao nhận trên database thử");
                    }
                    return 0;
                });
        nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        var customer =
                new HoSoService()
                        .khachHang(nv).stream()
                                .filter(k -> "000000000001".equals(k.cccd()))
                                .findFirst()
                                .orElseThrow();
        if (maKhach != null) {
            customer = new HoSoService().khachHang(nv, maKhach);
        }
        location =
                dat.diaDiem().stream()
                        .filter(l -> l.ten().equals("Cửa hàng kiểm thử"))
                        .findFirst()
                        .orElseThrow()
                        .ma();
        var tu = now().plusDays(10);
        var den = tu.plusDays(4);
        var prices = new ArrayList<DatThueService.GiaThue>();
        for (int i = 0; i < cars; i++) {
            String suffix = UUID.randomUUID().toString().substring(0, 12);
            long id =
                    new XeService()
                            .luu(
                                    nv,
                                    new OTo(
                                            1,
                                            "GN-" + suffix,
                                            "Toyota",
                                            "Vios thử",
                                            2024,
                                            "Trắng",
                                            LoaiNangLuong.XANG,
                                            TrangThaiXe.SAN_SANG,
                                            5),
                                    null,
                                    true);
            var xe =
                    new XeService()
                            .tatCa().stream()
                                    .filter(x -> x.xe().getMaXe() == id)
                                    .findFirst()
                                    .orElseThrow()
                                    .xe();
            var gia =
                    new BieuGia(
                            1,
                            xe,
                            now().minusSeconds(3),
                            null,
                            BigDecimal.valueOf(20),
                            BigDecimal.valueOf(80),
                            BigDecimal.valueOf(20));
            gia.themMucGia(new BieuGia.MucGia(1, 1, null, BigDecimal.valueOf(800000)));
            long bg = new BieuGiaService().luuNhap(nv, gia, null, true);
            var ban = new BieuGiaService().tatCa(nv, id).getFirst();
            new BieuGiaService().congBo(nv, id, bg, ban.phienBan(), null);
            prices.add(
                    dat.timXe(tu, den, driver).stream()
                            .filter(x -> x.duLieu().xe().getMaXe() == id)
                            .findFirst()
                            .orElseThrow()
                            .gia());
        }
        booking =
                dat.gui(
                        nv,
                        customer.ma(),
                        prices,
                        tu,
                        den,
                        driver,
                        new ThongTinNhanXe(
                                ThongTinNhanXe.CachNhan.CUA_HANG,
                                location,
                                null,
                                customer.hoTen(),
                                customer.dienThoai(),
                                null),
                        "Kiểm thử giao nhận");
        dat.deXuatDieuKhoan(
                nv,
                booking,
                don().phienBan(),
                BigDecimal.valueOf(deposit),
                BigDecimal.valueOf(50000));
        dat.dongYDieuKhoan(nv, booking, don().phienBan(), "Khách đồng ý tại quầy, dữ liệu thử");
        var assignments = new HashMap<Long, DatThueService.PhanCong>();
        if (driver) {
            for (var d : don().chiTiet()) {
                long t =
                        new HoSoService()
                                .luuTaiXe(
                                        nv,
                                        new TaiXe(
                                                0,
                                                "Tài xế thử giao nhận",
                                                null,
                                                "0900",
                                                null,
                                                null,
                                                LocalDate.now(),
                                                TaiXe.TrangThai.DANG_LAM,
                                                "GN-"
                                                        + UUID.randomUUID()
                                                                .toString()
                                                                .substring(0, 12),
                                                "B",
                                                LocalDate.now().plusYears(5),
                                                5,
                                                null));
                assignments.put(
                        d.ma(),
                        new DatThueService.PhanCong(t, true, "Đã chốt lịch phục vụ và nghỉ"));
            }
        }
        dat.xacNhan(nv, booking, don().phienBan(), assignments);
        start = now().minusHours(hoursAgo);
        ghi(
                c -> {
                    sua(
                            c,
                            "UPDATE dbo.BOOKING SET"
                                + " PlannedStart=?,PlannedEnd=?,CreatedAt=?,SubmittedAt=?,TermsSetAt=?,TermsAcceptedAt=?,ConfirmedAt=?"
                                + " WHERE BookingID=?",
                            start,
                            start.plusDays(4),
                            start.minusHours(2),
                            start.minusHours(2),
                            start.minusMinutes(90),
                            start.minusMinutes(80),
                            start.minusHours(1),
                            booking);
                    if (driver) {
                        sua(
                                c,
                                "UPDATE dbo.BOOKING_DETAIL SET DriverQualificationVerifiedAt=?"
                                        + " WHERE BookingID=?",
                                start.minusMinutes(1),
                                booking);
                    }
                    return 0;
                });
        if (!driver) {
            for (var d : don().chiTiet()) {
                String identity = "ID" + UUID.randomUUID().toString().substring(0, 12);
                new NguoiLaiService()
                        .xacMinh(
                                nv,
                                new NguoiLaiService.NguoiLai(
                                        d.ma(),
                                        "Người lái thử",
                                        identity,
                                        identity,
                                        "B",
                                        LocalDate.now().plusYears(5),
                                        true));
            }
            ghi(
                    c -> {
                        sua(
                                c,
                                "UPDATE dbo.SELF_DRIVE_RECIPIENT SET VerifiedAt=? WHERE DetailID IN"
                                        + " (SELECT DetailID FROM dbo.BOOKING_DETAIL WHERE"
                                        + " BookingID=?)",
                                start.minusMinutes(1),
                                booking);
                        return 0;
                    });
        }
        return booking;
    }

    private DonThue don() {
        return dat.donThue(nv).stream().filter(b -> b.ma() == booking).findFirst().orElseThrow();
    }

    private KetQuaQuyetToan xem() {
        return quyet.xem(nv, booking);
    }

    private GiaoNhanService.YeuCau bb(
            long d, String type, LocalDateTime time, int km, boolean maintenance) {
        return new GiaoNhanService.YeuCau(
                UUID.randomUUID(),
                d,
                type,
                time,
                location,
                null,
                "Đại diện thử",
                BigDecimal.valueOf(km),
                "Đã kiểm tra",
                maintenance,
                "Khách đồng ý giờ giao trễ, giữ giá/giờ trả đã chốt",
                true);
    }

    private long luu(GiaoNhanService.YeuCau b) {
        return giao.ghiBienBan(nv, booking, don().phienBan(), b);
    }

    private ThanhToanService.YeuCau payment(String direction, String purpose, BigDecimal amount) {
        return new ThanhToanService.YeuCau(
                UUID.randomUUID(),
                direction,
                purpose,
                "CASH",
                amount,
                direction.equals("THU") ? amount.add(BigDecimal.valueOf(50000)) : null,
                null,
                "Tiền thực tế trong kiểm thử",
                null,
                true);
    }

    private long ghiTien(ThanhToanService.YeuCau n) {
        return tien.ghiNhan(nv, booking, don().phienBan(), n);
    }

    @Test
    void cccdChiDuocDoiSauKhiTraXeChotVaHoanHetTien() {
        nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        String so =
                String.format(
                        "%012d",
                        Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 999999999999L));
        var hoSo = new HoSoService();
        long khach =
                hoSo.luuKhach(
                        nv,
                        new KhachHang(
                                0,
                                "Khách đối chiếu CCCD",
                                null,
                                "0901234567",
                                null,
                                null,
                                so,
                                KhachHang.TrangThai.HOAT_DONG,
                                null));
        tao(false, 1, 2000000, 1, khach);
        ghiTien(payment("THU", "COC", BigDecimal.valueOf(2000000)));
        long xe = don().chiTiet().getFirst().ma();
        luu(bb(xe, "GIAO", null, 100, false));
        var k = hoSo.khachHang(nv, khach);
        var doi =
                new KhachHang(
                        k.ma(),
                        k.hoTen(),
                        k.ngaySinh(),
                        k.dienThoai(),
                        k.email(),
                        k.diaChi(),
                        null,
                        k.trangThai(),
                        k.phienBan());
        assertThrows(IllegalStateException.class, () -> hoSo.luuKhach(nv, doi));
        luu(bb(xe, "NHAN", null, 200, false));
        assertThrows(IllegalStateException.class, () -> hoSo.luuKhach(nv, doi));
        quyet.chot(nv, booking, don().phienBan());
        assertTrue(xem().conPhaiThu().signum() < 0);
        assertThrows(IllegalStateException.class, () -> hoSo.luuKhach(nv, doi));
        ghiTien(payment("HOAN", "HOAN_DU", xem().conPhaiThu().negate()));
        assertEquals("HOAN_TAT", don().trangThai());
        hoSo.luuKhach(nv, doi);
        assertNull(hoSo.khachHang(nv, khach).cccd());
    }

    @Test
    void huyBotXeGiamCocCanDuVaVanGiaoDuocXeConLai() {
        tao(false, 2, 5000000, 1);
        var ds = don().chiTiet();
        giao.huyChiTiet(nv, booking, don().phienBan(), ds.getFirst().ma(), "Khách chỉ lấy một xe");
        assertEquals(0, don().coc().compareTo(BigDecimal.valueOf(5000000)));
        assertEquals(0, don().cocCanDu().compareTo(BigDecimal.valueOf(3200000)));
        ghiTien(payment("THU", "COC", BigDecimal.valueOf(3200000)));
        assertThrows(
                IllegalArgumentException.class,
                () -> ghiTien(payment("THU", "COC", BigDecimal.ONE)));
        luu(bb(ds.getLast().ma(), "GIAO", null, 100, false));
        assertEquals("DANG_THUE", don().trangThai());
        assertEquals(1, xem().bienBan().size());
    }

    @Test
    void huyBotXeKhongTuHoanCocDaThuTruocKhiXuLyHetXe() {
        tao(false, 2, 5000000, 1);
        ghiTien(payment("THU", "COC", BigDecimal.valueOf(5000000)));
        var ds = don().chiTiet();
        giao.huyChiTiet(nv, booking, don().phienBan(), ds.getFirst().ma(), "Khách hủy một xe");
        assertEquals(1, xem().giaoDich().size());
        assertThrows(
                IllegalStateException.class,
                () -> ghiTien(payment("HOAN", "HOAN_DU", BigDecimal.valueOf(1800000))));
        luu(bb(ds.getLast().ma(), "GIAO", null, 100, false));
        assertEquals(0, xem().thucThuRong().compareTo(BigDecimal.valueOf(5000000)));
    }

    @Test
    void xeQuaHanChuaTraVanKhoaSuaHoSoDuDaHetLichDuKien() {
        tao(false, 1, 0, 100);
        var d = don().chiTiet().getFirst();
        luu(bb(d.ma(), "GIAO", start, 100, false));
        var x =
                new XeService()
                        .tatCa().stream()
                                .filter(v -> v.xe().getMaXe() == d.maXe())
                                .findFirst()
                                .orElseThrow();
        assertThrows(
                IllegalStateException.class,
                () -> new XeService().luu(nv, x.xe(), x.phienBan(), false));
        luu(bb(d.ma(), "NHAN", null, 200, false));
        new XeService().luu(nv, x.xe(), x.phienBan(), false);
    }

    @Test
    void baoCaoBaXeHaiGiaoDichKhongNhanTienLenSauPhepNoi() {
        nv =
                new DangNhapService()
                        .dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        var tu = now().toLocalDate().minusDays(1);
        var den = tu.plusDays(2);
        var service = new ThongKeService();
        var truoc = service.xem(nv, tu, den);
        var thuTruoc =
                truoc.dongTien().stream()
                        .map(ThongKeService.DongTien::thu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        tao(false, 3, 5000000, 1);
        ghiTien(payment("THU", "COC", BigDecimal.valueOf(5000000)));
        ghiTien(payment("THU", "THANH_TOAN", BigDecimal.valueOf(4600000)));
        var sau = service.xem(nv, tu, den);
        var thuSau =
                sau.dongTien().stream()
                        .map(ThongKeService.DongTien::thu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, thuSau.subtract(thuTruoc).compareTo(BigDecimal.valueOf(9600000)));
        assertEquals(truoc.soDonCoGiaoDich() + 1, sau.soDonCoGiaoDich());
        assertEquals(truoc.soDonBatDau() + 1, sau.soDonBatDau());
        assertEquals(truoc.soXeBatDau() + 3, sau.soXeBatDau());
        assertTrue(sau.congNo().stream().noneMatch(d -> d.don() == booking));
    }

    @Test
    void cocPhaiDuTruocGiaoVaLapThaoTacKhongGhiHaiLan() {
        tao(false, 1, 500000, 1);
        long d = don().chiTiet().getFirst().ma();
        assertThrows(IllegalStateException.class, () -> luu(bb(d, "GIAO", now(), 1000, false)));
        var n = payment("THU", "COC", BigDecimal.valueOf(500000));
        var before = don().phienBan();
        long id = tien.ghiNhan(nv, booking, before, n);
        assertEquals(id, tien.ghiNhan(nv, booking, before, n));
        assertEquals(1, xem().giaoDich().size());
        assertEquals(
                0, xem().giaoDich().getFirst().tienThua().compareTo(BigDecimal.valueOf(50000)));
        assertThrows(
                IllegalStateException.class,
                () -> luu(bb(d, "GIAO", start.plusMinutes(30), 1000, false)));
        var form = bb(d, "GIAO", now(), 1000, false);
        assertThrows(
                IllegalArgumentException.class,
                () -> luu(bb(d, "GIAO", start.minusSeconds(1), 1000, false)));
        assertThrows(
                IllegalArgumentException.class,
                () -> luu(bb(d, "GIAO", now().plusDays(1), 1000, false)));
        var noAgreement =
                new GiaoNhanService.YeuCau(
                        UUID.randomUUID(),
                        d,
                        "GIAO",
                        null,
                        location,
                        null,
                        "Đại diện thử",
                        BigDecimal.valueOf(1000),
                        "Bình thường",
                        false,
                        null,
                        false);
        assertThrows(IllegalArgumentException.class, () -> luu(noAgreement));
        before = don().phienBan();
        long record = giao.ghiBienBan(nv, booking, before, form);
        assertEquals(record, giao.ghiBienBan(nv, booking, before, form));
        assertThrows(IllegalStateException.class, () -> luu(bb(d, "GIAO", now(), 1000, false)));
        assertEquals(1, xem().bienBan().size());
        assertEquals("DANG_THUE", don().trangThai());
    }

    @Test
    void haiXeTraRiengBaoTriVaHaiGiaoDichKhongNhanTong() {
        tao(false, 2, 0, 72);
        var a = don().chiTiet().get(0);
        var b = don().chiTiet().get(1);
        luu(bb(a.ma(), "GIAO", start.plusHours(1), 1000, false));
        luu(bb(b.ma(), "GIAO", start.plusHours(1), 1000, false));
        luu(bb(a.ma(), "NHAN", start.plusHours(30), 1200, true));
        assertEquals("DANG_THUE", don().trangThai());
        assertEquals("DANG_THUE", don().chiTiet().get(1).trangThai());
        assertThrows(IllegalStateException.class, () -> quyet.chot(nv, booking, don().phienBan()));
        assertEquals(
                TrangThaiXe.BAO_TRI,
                new XeService()
                        .tatCa().stream()
                                .filter(x -> x.xe().getMaXe() == a.maXe())
                                .findFirst()
                                .orElseThrow()
                                .xe()
                                .getTrangThai());
        luu(bb(b.ma(), "NHAN", start.plusHours(40), 1300, false));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        giao.themPhuPhi(
                                nv,
                                booking,
                                don().phienBan(),
                                a.ma(),
                                "HU_HONG",
                                new BigDecimal("9999999999999999.99"),
                                "Phụ phí vượt giới hạn tổng tiền",
                                "Khách đồng ý",
                                UUID.randomUUID()));
        assertTrue(xem().phuPhi().isEmpty());
        giao.themPhuPhi(
                nv,
                booking,
                don().phienBan(),
                a.ma(),
                "HU_HONG",
                BigDecimal.valueOf(100000),
                "Biên bản ghi vết xước",
                "Khách đồng ý mức bồi thường",
                UUID.randomUUID());
        assertEquals("DA_TRA_XE", don().trangThai());
        quyet.chot(nv, booking, don().phienBan());
        var amount = xem().phaiTra();
        var beforeReport = new ThongKeService().xem(nv, LocalDate.now(), LocalDate.now());
        var beforeThu =
                beforeReport.dongTien().stream()
                        .map(ThongKeService.DongTien::thu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        ghiTien(payment("THU", "THANH_TOAN", BigDecimal.valueOf(500000)));
        ghiTien(payment("THU", "THANH_TOAN", xem().conPhaiThu()));
        assertEquals(0, amount.compareTo(xem().thucThuRong()));
        assertEquals(2, xem().giaoDich().size());
        var afterReport = new ThongKeService().xem(nv, LocalDate.now(), LocalDate.now());
        var afterThu =
                afterReport.dongTien().stream()
                        .map(ThongKeService.DongTien::thu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, amount.compareTo(afterThu.subtract(beforeThu)));
        assertTrue(
                new ThongKeService()
                        .xem(nv, LocalDate.now().plusYears(2), LocalDate.now().plusYears(2))
                        .dongTien()
                        .isEmpty());
        assertEquals("HOAN_TAT", don().trangThai());
    }

    @Test
    void traSomChiHoanSauChotVaKhongVuotTienThucGiu() {
        tao(false, 1, 0, 1);
        var d = don().chiTiet().getFirst();
        ghiTien(payment("THU", "THANH_TOAN", xem().phaiTra()));
        luu(bb(d.ma(), "GIAO", now(), 1000, false));
        luu(bb(d.ma(), "NHAN", now(), 1100, false));
        var refund = xem().conPhaiThu().negate();
        assertTrue(refund.signum() > 0);
        assertThrows(
                IllegalStateException.class, () -> ghiTien(payment("HOAN", "HOAN_DU", refund)));
        quyet.chot(nv, booking, don().phienBan());
        assertThrows(
                IllegalArgumentException.class,
                () -> ghiTien(payment("HOAN", "HOAN_DU", refund.add(BigDecimal.ONE))));
        var form = payment("HOAN", "HOAN_DU", refund);
        var version = don().phienBan();
        long id = tien.ghiNhan(nv, booking, version, form);
        assertEquals(id, tien.ghiNhan(nv, booking, version, form));
        assertEquals(0, xem().conPhaiThu().signum());
        assertEquals("HOAN_TAT", don().trangThai());
    }

    @Test
    void nhanKhongDuocLuiKmHoacGioVaPhiMuonTinhMotLan() {
        tao(false, 1, 0, 120);
        long d = don().chiTiet().getFirst().ma();
        assertThrows(IllegalStateException.class, () -> luu(bb(d, "NHAN", now(), 1000, false)));
        luu(bb(d, "GIAO", start.plusHours(1), 1000, false));
        assertThrows(
                IllegalStateException.class,
                () -> luu(bb(d, "NHAN", start.plusMinutes(30), 1100, false)));
        assertThrows(IllegalStateException.class, () -> luu(bb(d, "NHAN", now(), 999, false)));
        var returned = bb(d, "NHAN", don().ketThuc().plusHours(1).plusSeconds(1), 1200, false);
        var version = don().phienBan();
        long id = giao.ghiBienBan(nv, booking, version, returned);
        assertEquals(id, giao.ghiBienBan(nv, booking, version, returned));
        assertEquals(1, xem().phuPhi().size());
        assertEquals(0, xem().phuPhi().getFirst().soTien().compareTo(BigDecimal.valueOf(100000)));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        giao.themPhuPhi(
                                nv,
                                booking,
                                don().phienBan(),
                                d,
                                "MUON",
                                BigDecimal.ONE,
                                "Ghi lặp",
                                "Đồng ý",
                                UUID.randomUUID()));
    }

    @Test
    void huyHetTruocGiaoGiuTrangThaiHuyVaHoanDu() {
        tao(false, 1, 500000, 1);
        ghiTien(payment("THU", "COC", BigDecimal.valueOf(500000)));
        giao.huyChiTiet(
                nv,
                booking,
                don().phienBan(),
                don().chiTiet().getFirst().ma(),
                "Khách đổi kế hoạch");
        assertEquals("DA_HUY", don().trangThai());
        assertEquals(0, xem().phaiTra().signum());
        quyet.chot(nv, booking, don().phienBan());
        ghiTien(payment("HOAN", "HOAN_DU", BigDecimal.valueOf(500000)));
        assertEquals("DA_HUY", don().trangThai());
        assertEquals(0, xem().conPhaiThu().signum());
    }

    @Test
    void chuyenTuLaiMotLanGiaiPhongTaiXeDungMocVaKhongDoiXeKhac() {
        tao(true, 2, 0, 47);
        var a = don().chiTiet().get(0);
        var b = don().chiTiet().get(1);
        luu(bb(a.ma(), "GIAO", start.plusHours(1), 1000, false));
        luu(bb(b.ma(), "GIAO", start.plusHours(1), 1000, false));
        var who =
                new NguoiLaiService.NguoiLai(
                        a.ma(),
                        "Khách chuyển tự lái",
                        "MODE" + a.ma(),
                        "GPLX" + a.ma(),
                        "B",
                        LocalDate.now().plusYears(5),
                        true);
        var key = UUID.randomUUID();
        var version = don().phienBan();
        giao.chuyenTuLai(
                nv,
                booking,
                version,
                who,
                BigDecimal.valueOf(1100),
                "Bình thường",
                "Khách đã thống nhất chuyển",
                key);
        giao.chuyenTuLai(
                nv,
                booking,
                version,
                who,
                BigDecimal.valueOf(1100),
                "Bình thường",
                "Khách đã thống nhất chuyển",
                key);
        assertThrows(
                IllegalStateException.class,
                () ->
                        giao.chuyenTuLai(
                                nv,
                                booking,
                                don().phienBan(),
                                who,
                                BigDecimal.valueOf(1100),
                                "Bình thường",
                                "Chuyển lần hai",
                                UUID.randomUUID()));
        var rows = xem().cacXe();
        assertNotNull(rows.get(0).chuyenTuLai());
        assertNull(rows.get(1).chuyenTuLai());
        var from = now().plusMinutes(1);
        var until = from.plusHours(2);
        assertFalse(
                doc(c -> new DonThueRepository().trungTaiXe(c, a.maTaiXe(), from, until, 0))
                        .booleanValue());
        assertTrue(
                doc(c -> new DonThueRepository().trungTaiXe(c, b.maTaiXe(), from, until, 0))
                        .booleanValue());
        luu(bb(a.ma(), "NHAN", now(), 1200, false));
        assertEquals(0, xem().cacXe().get(0).giamChuyen().compareTo(BigDecimal.valueOf(320000)));
        assertEquals(0, xem().cacXe().get(0).giamTraSom().compareTo(BigDecimal.valueOf(1280000)));
    }

    @Test
    void khachKhongGhiTienNguoiKhacKhongXemVaSoGhiKhongDuocSuaXoa() {
        tao(false, 1, 0, 1);
        String user = "gn_" + UUID.randomUUID().toString().substring(0, 8);
        var auth = new DangNhapService();
        auth.dangKy(
                user,
                "Test-password-2026".toCharArray(),
                new KhachHang(
                        0,
                        "Khách khác",
                        null,
                        "0900",
                        null,
                        null,
                        null,
                        KhachHang.TrangThai.HOAT_DONG,
                        null));
        var other = auth.dangNhap(user, "Test-password-2026".toCharArray());
        assertThrows(SecurityException.class, () -> quyet.xem(other, booking));
        assertThrows(
                SecurityException.class,
                () -> new ThongKeService().xem(other, LocalDate.now(), LocalDate.now()));
        assertThrows(
                SecurityException.class,
                () ->
                        tien.ghiNhan(
                                other,
                                booking,
                                don().phienBan(),
                                payment("THU", "THANH_TOAN", BigDecimal.ONE)));
        for (String table : List.of("PAYMENT", "HANDOVER_RECORD", "SURCHARGE")) {
            for (String permission : List.of("UPDATE", "DELETE")) {
                assertEquals(
                        0,
                        doc(c ->
                                        danhSach(
                                                        c,
                                                        "SELECT HAS_PERMS_BY_NAME(?,'OBJECT',?)",
                                                        r -> r.getInt(1),
                                                        "dbo." + table,
                                                        permission)
                                                .getFirst())
                                .intValue());
            }
        }
    }

    @Test
    void loiSauKhiChenBienBanPhaiRollbackCaTrangThaiVaPhi() {
        tao(false, 1, 0, 120);
        long detail = don().chiTiet().getFirst().ma();
        luu(bb(detail, "GIAO", start.plusHours(1), 1000, false));
        ghi(
                c -> {
                    sua(
                            c,
                            "UPDATE dbo.BOOKING_DETAIL SET LateHourlyFeeSnapshot=? WHERE"
                                    + " DetailID=?",
                            new BigDecimal("9999999999999999.99"),
                            detail);
                    return 0;
                });
        try {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> luu(bb(detail, "NHAN", don().ketThuc().plusHours(2), 1200, false)));
            assertEquals(1, xem().bienBan().size());
            assertTrue(xem().phuPhi().isEmpty());
            assertEquals("DANG_THUE", don().chiTiet().getFirst().trangThai());
        } finally {
            ghi(
                    c -> {
                        sua(
                                c,
                                "UPDATE dbo.BOOKING_DETAIL SET LateHourlyFeeSnapshot=50000 WHERE"
                                        + " DetailID=?",
                                detail);
                        return 0;
                    });
        }
    }

    @Test
    void dieuChinhGiuGiaoDichGocVaChiGhiPhanChenhLech() {
        tao(false, 1, 0, 1);
        long original = ghiTien(payment("THU", "THANH_TOAN", BigDecimal.valueOf(100000)));
        var change =
                new ThanhToanService.YeuCau(
                        UUID.randomUUID(),
                        "THU",
                        "DIEU_CHINH",
                        "BANK_TRANSFER",
                        BigDecimal.valueOf(50000),
                        null,
                        "DOC-01",
                        "Đối soát thu thiếu 50000",
                        original,
                        true);
        var version = don().phienBan();
        long id = tien.ghiNhan(nv, booking, version, change);
        assertEquals(id, tien.ghiNhan(nv, booking, version, change));
        assertEquals(2, xem().giaoDich().size());
        assertEquals(0, xem().thucThuRong().compareTo(BigDecimal.valueOf(150000)));
        var wrong =
                new ThanhToanService.YeuCau(
                        UUID.randomUUID(),
                        "THU",
                        "DIEU_CHINH",
                        "CASH",
                        BigDecimal.ONE,
                        null,
                        null,
                        "Sai giao dịch gốc",
                        Long.MAX_VALUE,
                        true);
        assertThrows(IllegalArgumentException.class, () -> ghiTien(wrong));
    }

    @Test
    void haiLanGuiCungBienBanChiGhiMotDong() throws Exception {
        tao(false, 1, 0, 1);
        var form = bb(don().chiTiet().getFirst().ma(), "GIAO", now(), 1000, false);
        var version = don().phienBan();
        var startGate = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Long> job =
                    () -> {
                        startGate.await();
                        return giao.ghiBienBan(nv, booking, version, form);
                    };
            var first = pool.submit(job);
            var second = pool.submit(job);
            startGate.countDown();
            assertEquals(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
            assertEquals(1, xem().bienBan().size());
        } finally {
            pool.shutdownNow();
        }
    }
}
