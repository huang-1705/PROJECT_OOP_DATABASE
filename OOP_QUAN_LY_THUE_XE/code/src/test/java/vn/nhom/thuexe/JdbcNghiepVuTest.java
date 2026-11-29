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
class JdbcNghiepVuTest {
    private final String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    private final DangNhapService auth = new DangNhapService();
    private final DatThueService dat = new DatThueService();
    private PhienDangNhap nv, a, b;
    private long vehicle, location;
    private final LocalDateTime tu = LocalDateTime.now().plusDays(3).withNano(0),
            den = tu.plusDays(4);

    @BeforeEach
    void taoDuLieu() {
        doc(
                c -> {
                    if (!c.getCatalog().equals("QUAN_LY_THUE_XE_VERIFY_HOANG")) {
                        throw new IllegalStateException("Chỉ chạy trên database kiểm thử");
                    }
                    return 0;
                });
        nv = auth.dangNhap("verify_staff", "Only-for-verification-2026".toCharArray());
        for (String who : List.of("a", "b")) {
            auth.dangKy(
                    who + suffix,
                    "Test-password-2026".toCharArray(),
                    new KhachHang(
                            0,
                            who + suffix,
                            null,
                            "0900000000",
                            null,
                            null,
                            null,
                            KhachHang.TrangThai.HOAT_DONG,
                            null));
        }
        a = auth.dangNhap("a" + suffix, "Test-password-2026".toCharArray());
        b = auth.dangNhap("b" + suffix, "Test-password-2026".toCharArray());
        var k = new HoSoService().khachHang(a, a.maHoSo());
        new HoSoService()
                .luuKhach(
                        a,
                        new KhachHang(
                                k.ma(),
                                k.hoTen(),
                                null,
                                k.dienThoai(),
                                null,
                                null,
                                cccd(),
                                k.trangThai(),
                                k.phienBan()));
        vehicle =
                new XeService()
                        .luu(
                                nv,
                                new OTo(
                                        1,
                                        "T-" + suffix,
                                        "Toyota",
                                        "Vios",
                                        2022,
                                        "Trắng",
                                        LoaiNangLuong.XANG,
                                        TrangThaiXe.SAN_SANG,
                                        5),
                                null,
                                true);
        var xe =
                new XeService()
                        .tatCa().stream()
                                .filter(x -> x.xe().getMaXe() == vehicle)
                                .findFirst()
                                .orElseThrow()
                                .xe();
        var g =
                new BieuGia(
                        1,
                        xe,
                        LocalDateTime.now().minusSeconds(5),
                        null,
                        BigDecimal.valueOf(20),
                        BigDecimal.valueOf(80),
                        BigDecimal.valueOf(20));
        g.themMucGia(new BieuGia.MucGia(1, 1, 3, BigDecimal.valueOf(500000)));
        g.themMucGia(new BieuGia.MucGia(2, 4, null, BigDecimal.valueOf(450000)));
        long id = new BieuGiaService().luuNhap(nv, g, null, true);
        var saved = new BieuGiaService().tatCa(nv, vehicle).getFirst();
        new BieuGiaService().congBo(nv, vehicle, id, saved.phienBan(), null);
        dat.luuDiaDiem(
                nv,
                new DatThueService.DiaDiem(
                        0, "CHECK-" + suffix, "Địa chỉ kiểm thử", null, "HOAT_DONG"));
        location =
                dat.diaDiem().stream()
                        .filter(x -> x.ten().equals("CHECK-" + suffix))
                        .findFirst()
                        .orElseThrow()
                        .ma();
    }

    private String cccd() {
        return String.format(
                "%012d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 999999999999L));
    }

    private DatThueService.GiaThue gia(boolean driver) {
        return dat.timXe(tu, den, driver).stream()
                .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                .findFirst()
                .orElseThrow()
                .gia();
    }

    private DonThue don(long id) {
        return dat.donThue(nv).stream().filter(x -> x.ma() == id).findFirst().orElseThrow();
    }

    private ThongTinNhanXe nhanTaiCuaHang() {
        return new ThongTinNhanXe(
                ThongTinNhanXe.CachNhan.CUA_HANG,
                location,
                null,
                "Khách kiểm thử",
                "0900000000",
                null);
    }

    private long gui(boolean driver) {
        return dat.gui(
                nv, a.maHoSo(), List.of(gia(driver)), tu, den, driver, nhanTaiCuaHang(), null);
    }

    private long themXeCoGia() {
        return themXeCoGia(BigDecimal.valueOf(600000));
    }

    private long themXeCoGia(BigDecimal giaNgay) {
        long id =
                new XeService()
                        .luu(
                                nv,
                                new OTo(
                                        1,
                                        "M-" + UUID.randomUUID().toString().substring(0, 12),
                                        "Honda",
                                        "City",
                                        2023,
                                        "Đen",
                                        LoaiNangLuong.XANG,
                                        TrangThaiXe.SAN_SANG,
                                        5),
                                null,
                                true);
        var x =
                new XeService()
                        .tatCa().stream()
                                .filter(v -> v.xe().getMaXe() == id)
                                .findFirst()
                                .orElseThrow()
                                .xe();
        var gia =
                new BieuGia(
                        1,
                        x,
                        LocalDateTime.now().minusSeconds(2),
                        null,
                        BigDecimal.valueOf(20),
                        BigDecimal.valueOf(80),
                        BigDecimal.valueOf(20));
        gia.themMucGia(new BieuGia.MucGia(1, 1, null, giaNgay));
        long bg = new BieuGiaService().luuNhap(nv, gia, null, true);
        var saved = new BieuGiaService().tatCa(nv, id).getFirst();
        new BieuGiaService().congBo(nv, id, bg, saved.phienBan(), null);
        return id;
    }

    @Test
    void tongNhieuXeVuotGioiHanKhongLuuDonDoDang() {
        long mot = themXeCoGia(new BigDecimal("2000000000000000"));
        long hai = themXeCoGia(new BigDecimal("2000000000000000"));
        var gia =
                dat.timXe(tu, den, false).stream()
                        .filter(
                                x ->
                                        x.duLieu().xe().getMaXe() == mot
                                                || x.duLieu().xe().getMaXe() == hai)
                        .map(DatThueService.XeHienThi::gia)
                        .toList();
        assertEquals(2, gia.size());
        int truoc = dat.donThue(a).size();
        assertThrows(
                IllegalArgumentException.class,
                () -> dat.gui(nv, a.maHoSo(), gia, tu, den, false, nhanTaiCuaHang(), null));
        assertEquals(truoc, dat.donThue(a).size());
        long dong =
                doc(
                        c ->
                                danhSach(
                                                c,
                                                "SELECT COUNT(*) FROM dbo.BOOKING_DETAIL WHERE"
                                                        + " VehicleID IN (?,?)",
                                                r -> r.getLong(1),
                                                mot,
                                                hai)
                                        .getFirst());
        assertEquals(0, dong);
    }

    private long themTaiXe(String ma) {
        return new HoSoService()
                .luuTaiXe(
                        nv,
                        new TaiXe(
                                0,
                                "Tài xế " + ma,
                                null,
                                "0900000001",
                                null,
                                null,
                                LocalDate.now(),
                                TaiXe.TrangThai.DANG_LAM,
                                ma + suffix,
                                "B",
                                LocalDate.now().plusYears(2),
                                null,
                                null));
    }

    @Test
    void motXeBanRollbackPhanCongCaDonNhieuXe() {
        long xeHai = themXeCoGia();
        var gia =
                dat.timXe(tu, den, true).stream()
                        .filter(
                                x ->
                                        x.duLieu().xe().getMaXe() == vehicle
                                                || x.duLieu().xe().getMaXe() == xeHai)
                        .map(DatThueService.XeHienThi::gia)
                        .toList();
        long nhieuXe = dat.gui(nv, a.maHoSo(), gia, tu, den, true, nhanTaiCuaHang(), null);
        var giaHai =
                dat.timXe(tu, den, false).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == xeHai)
                        .findFirst()
                        .orElseThrow()
                        .gia();
        long donBan =
                dat.gui(nv, a.maHoSo(), List.of(giaHai), tu, den, false, nhanTaiCuaHang(), null);
        dieuKhoan(donBan);
        dat.xacNhan(nv, donBan, don(donBan).phienBan(), Map.of());
        dieuKhoan(nhieuXe);
        var ds = don(nhieuXe).chiTiet();
        var phanCong =
                Map.of(
                        ds.getFirst().ma(),
                                new DatThueService.PhanCong(
                                        themTaiXe("TX1"), true, "Ca phục vụ đã thống nhất"),
                        ds.getLast().ma(),
                                new DatThueService.PhanCong(
                                        themTaiXe("TX2"), true, "Ca phục vụ đã thống nhất"));
        var version = don(nhieuXe).phienBan();
        assertThrows(
                IllegalStateException.class, () -> dat.xacNhan(nv, nhieuXe, version, phanCong));
        assertEquals("CHO_DUYET", don(nhieuXe).trangThai());
        assertArrayEquals(version, don(nhieuXe).phienBan());
        assertTrue(don(nhieuXe).chiTiet().stream().allMatch(d -> d.maTaiXe() == null));
        assertTrue(
                dat.timXe(tu, den, true).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                        .findFirst()
                        .orElseThrow()
                        .khaDung());
    }

    @Test
    void haiXeKhacNhauNhungCungTaiXeChiXacNhanDuocMotDon() throws Exception {
        long xeHai = themXeCoGia();
        long taiXe = themTaiXe("CHUNG");
        long mot = gui(true);
        var giaHai =
                dat.timXe(tu, den, true).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == xeHai)
                        .findFirst()
                        .orElseThrow()
                        .gia();
        long hai = dat.gui(nv, a.maHoSo(), List.of(giaHai), tu, den, true, nhanTaiCuaHang(), null);
        dieuKhoan(mot);
        dieuKhoan(hai);
        var gate = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var jobs = new ArrayList<Future<Boolean>>();
            for (long id : List.of(mot, hai)) {
                var b = don(id);
                jobs.add(
                        pool.submit(
                                () -> {
                                    gate.await();
                                    try {
                                        dat.xacNhan(
                                                nv,
                                                id,
                                                b.phienBan(),
                                                Map.of(
                                                        b.chiTiet().getFirst().ma(),
                                                        new DatThueService.PhanCong(
                                                                taiXe,
                                                                true,
                                                                "Lịch phục vụ đã thống nhất")));
                                        return true;
                                    } catch (IllegalStateException ex) {
                                        return false;
                                    }
                                }));
            }
            gate.countDown();
            int thanhCong = 0;
            for (var job : jobs) {
                if (job.get(30, TimeUnit.SECONDS)) {
                    thanhCong++;
                }
            }
            assertEquals(1, thanhCong);
            assertEquals(1, dat.lichTaiXe(nv, taiXe).size());
        } finally {
            pool.shutdownNow();
        }
    }

    private void dieuKhoan(long id) {
        var d = don(id);
        dat.deXuatDieuKhoan(
                nv, id, d.phienBan(), BigDecimal.valueOf(500000), BigDecimal.valueOf(50000));
        d = don(id);
        dat.dongYDieuKhoan(a, id, d.phienBan(), null, "CUA_HANG");
    }

    private ThanhToanService.YeuCau tienCoc(UUID key, String chieu, String mucDich, long tien) {
        return new ThanhToanService.YeuCau(
                key,
                chieu,
                mucDich,
                "BANK_TRANSFER",
                BigDecimal.valueOf(tien),
                null,
                "HD-" + suffix,
                "Đối soát thực tế trong database kiểm thử",
                null,
                true);
    }

    private long ghiTien(long id, ThanhToanService.YeuCau n) {
        return new ThanhToanService().ghiNhan(nv, id, don(id).phienBan(), n);
    }

    @Test
    void luaChonPhuongThucCocKhongTuTaoGiaoDichVaDieuKhoanMoiXoaLuaChon() {
        long id = gui(false);
        dat.deXuatDieuKhoan(
                nv, id, don(id).phienBan(), BigDecimal.valueOf(500000), BigDecimal.ZERO);
        assertThrows(
                IllegalArgumentException.class,
                () -> dat.dongYDieuKhoan(a, id, don(id).phienBan(), null));
        assertThrows(
                IllegalArgumentException.class,
                () -> dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "CREDIT_CARD"));
        assertThrows(
                SecurityException.class,
                () -> dat.dongYDieuKhoan(b, id, don(id).phienBan(), null, "BANK_TRANSFER"));
        dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "BANK_TRANSFER");
        assertEquals("BANK_TRANSFER", don(id).phuongThucCoc());
        assertTrue(new QuyetToanService().xem(a, id).giaoDich().isEmpty());
        dat.deXuatDieuKhoan(
                nv, id, don(id).phienBan(), BigDecimal.valueOf(400000), BigDecimal.ZERO);
        assertNull(don(id).phuongThucCoc());
        assertNull(don(id).dongYDieuKhoan());
        dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "CUA_HANG");
        assertEquals("CUA_HANG", don(id).phuongThucCoc());
    }

    @Test
    void thuCocChoDuyetKhongGiuLichVaKhoaThongTinKhiDangGiuTien() {
        long id = gui(false);
        var thu = tienCoc(UUID.randomUUID(), "THU", "COC", 500000);
        assertThrows(IllegalStateException.class, () -> ghiTien(id, thu));
        dieuKhoan(id);
        var version = don(id).phienBan();
        long payment = new ThanhToanService().ghiNhan(nv, id, version, thu);
        assertEquals(payment, new ThanhToanService().ghiNhan(nv, id, version, thu));
        var k = new QuyetToanService().xem(a, id);
        assertEquals(1, k.giaoDich().size());
        assertEquals("CHO_DUYET", don(id).trangThai());
        assertTrue(
                dat.timXe(tu, den, false).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                        .findFirst()
                        .orElseThrow()
                        .khaDung());
        assertThrows(
                IllegalArgumentException.class,
                () -> ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "COC", 1)));
        assertThrows(
                IllegalStateException.class,
                () -> ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "THANH_TOAN", 1)));
        assertThrows(
                IllegalStateException.class,
                () ->
                        dat.deXuatDieuKhoan(
                                nv, id, don(id).phienBan(), BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(
                IllegalStateException.class,
                () -> dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "BANK_TRANSFER"));
        assertThrows(IllegalStateException.class, () -> doiCccd(a, cccd()));
        assertThrows(
                SecurityException.class,
                () -> new ThanhToanService().ghiNhan(a, id, don(id).phienBan(), thu));
    }

    @Test
    void thieuCccdKhongChapThuanCocKhongHienQrVaKhongGhiThu() {
        long id = gui(false);
        doiCccd(a, null);
        dat.deXuatDieuKhoan(
                nv, id, don(id).phienBan(), BigDecimal.valueOf(500000), BigDecimal.ZERO);
        assertThrows(
                IllegalStateException.class,
                () -> dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "BANK_TRANSFER"));
        assertNull(don(id).dongYDieuKhoan());
        doiCccd(a, cccd());
        dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "BANK_TRANSFER");
        assertEquals(id, new QuyetToanService().huongDanCoc(a, id).don().ma());
        assertThrows(SecurityException.class, () -> new QuyetToanService().huongDanCoc(b, id));
        doiCccd(a, null);
        assertThrows(IllegalStateException.class, () -> new QuyetToanService().huongDanCoc(a, id));
        assertThrows(
                IllegalStateException.class,
                () -> ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "COC", 200000)));
        assertTrue(new QuyetToanService().xem(a, id).giaoDich().isEmpty());
        doiCccd(a, cccd());
        ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "COC", 200000));
        assertEquals(
                0,
                new QuyetToanService()
                        .xem(a, id)
                        .thucThuRong()
                        .compareTo(BigDecimal.valueOf(200000)));
        assertThrows(IllegalStateException.class, () -> doiCccd(a, null));
    }

    @Test
    void huyVaTuChoiDonChoDuyetDaCocGiuLichSuVaHoanDu() {
        for (boolean tuChoi : List.of(false, true)) {
            long id = gui(false);
            dieuKhoan(id);
            ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "COC", 200000));
            dat.ketThucChoDuyet(
                    tuChoi ? nv : a,
                    id,
                    don(id).phienBan(),
                    tuChoi,
                    "Đổi kế hoạch hoặc xe không còn trống");
            String state = tuChoi ? "TU_CHOI" : "DA_HUY";
            var service = new QuyetToanService();
            assertEquals(state, don(id).trangThai());
            assertEquals(0, service.xem(a, id).phaiTra().signum());
            assertEquals(1, service.xem(a, id).giaoDich().size());
            assertThrows(
                    IllegalStateException.class,
                    () -> ghiTien(id, tienCoc(UUID.randomUUID(), "HOAN", "HOAN_DU", 200000)));
            service.chot(nv, id, don(id).phienBan());
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ghiTien(id, tienCoc(UUID.randomUUID(), "HOAN", "HOAN_DU", 200001)));
            var baoCao = new ThongKeService().xem(nv, tu.toLocalDate(), den.toLocalDate(), state);
            assertTrue(
                    baoCao.congNo().stream()
                            .anyMatch(
                                    d ->
                                            d.don() == id
                                                    && d.conThu()
                                                                    .compareTo(
                                                                            BigDecimal.valueOf(
                                                                                    -200000))
                                                            == 0));
            ghiTien(id, tienCoc(UUID.randomUUID(), "HOAN", "HOAN_DU", 50000));
            assertThrows(IllegalStateException.class, () -> doiCccd(a, cccd()));
            ghiTien(id, tienCoc(UUID.randomUUID(), "HOAN", "HOAN_DU", 150000));
            assertEquals(state, don(id).trangThai());
            assertEquals(0, service.xem(a, id).conPhaiThu().signum());
            doiCccd(a, cccd());
            assertTrue(
                    new ThongKeService()
                            .xem(nv, tu.toLocalDate(), den.toLocalDate(), state).congNo().stream()
                                    .noneMatch(d -> d.don() == id));
        }
    }

    @Test
    void haiDonDaCocTranhXeChiXacNhanMotVaHoanDonBiTuChoi() {
        long mot = gui(false), hai = gui(false);
        for (long id : List.of(mot, hai)) {
            dieuKhoan(id);
            ghiTien(id, tienCoc(UUID.randomUUID(), "THU", "COC", 500000));
        }
        dat.xacNhan(nv, mot, don(mot).phienBan(), Map.of());
        assertThrows(
                IllegalStateException.class,
                () -> dat.xacNhan(nv, hai, don(hai).phienBan(), Map.of()));
        assertEquals("CHO_DUYET", don(hai).trangThai());
        dat.ketThucChoDuyet(nv, hai, don(hai).phienBan(), true, "Xe đã được xác nhận cho đơn khác");
        new QuyetToanService().chot(nv, hai, don(hai).phienBan());
        ghiTien(hai, tienCoc(UUID.randomUUID(), "HOAN", "HOAN_DU", 500000));
        assertEquals("TU_CHOI", don(hai).trangThai());
        assertEquals("DA_XAC_NHAN", don(mot).trangThai());
        assertEquals(
                0,
                new QuyetToanService()
                        .xem(a, mot)
                        .thucThuRong()
                        .compareTo(BigDecimal.valueOf(500000)));
    }

    private void doiCccd(PhienDangNhap actor, String so) {
        var k = new HoSoService().khachHang(actor, a.maHoSo());
        new HoSoService()
                .luuKhach(
                        actor,
                        new KhachHang(
                                k.ma(),
                                k.hoTen(),
                                k.ngaySinh(),
                                k.dienThoai(),
                                k.email(),
                                k.diaChi(),
                                so,
                                k.trangThai(),
                                k.phienBan()));
    }

    @Test
    void khoaCccdSauXacNhanNhungVanSuaDuocLienHe() {
        long id = gui(false);
        doiCccd(a, cccd());
        dieuKhoan(id);
        dat.xacNhan(nv, id, don(id).phienBan(), Map.of());
        var k = new HoSoService().khachHang(a, a.maHoSo());
        assertThrows(IllegalStateException.class, () -> doiCccd(a, cccd()));
        assertThrows(IllegalStateException.class, () -> doiCccd(nv, null));
        assertArrayEquals(k.phienBan(), new HoSoService().khachHang(a, a.maHoSo()).phienBan());
        new HoSoService()
                .luuKhach(
                        a,
                        new KhachHang(
                                k.ma(),
                                k.hoTen(),
                                k.ngaySinh(),
                                "0901234567",
                                "lienhe@example.test",
                                "Địa chỉ liên hệ mới",
                                k.cccd(),
                                k.trangThai(),
                                k.phienBan()));
        assertEquals("0901234567", new HoSoService().khachHang(a, a.maHoSo()).dienThoai());
        new GiaoNhanService()
                .huyChiTiet(
                        nv,
                        id,
                        don(id).phienBan(),
                        don(id).chiTiet().getFirst().ma(),
                        "Khách hủy trước giao");
        assertThrows(IllegalStateException.class, () -> doiCccd(a, cccd()));
        new QuyetToanService().chot(nv, id, don(id).phienBan());
        doiCccd(a, cccd());
    }

    @Test
    void cocVuotTienThueBiChanVaKhongLamMatDongYCu() {
        long id = gui(false);
        dieuKhoan(id);
        var cu = don(id);
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        dat.deXuatDieuKhoan(
                                nv,
                                id,
                                cu.phienBan(),
                                cu.tong().add(BigDecimal.ONE),
                                BigDecimal.ONE));
        var sau = don(id);
        assertArrayEquals(cu.phienBan(), sau.phienBan());
        assertEquals(cu.dongYDieuKhoan(), sau.dongYDieuKhoan());
        assertEquals(cu.coc(), sau.coc());
        dat.deXuatDieuKhoan(nv, id, sau.phienBan(), sau.tong(), BigDecimal.ZERO);
        assertEquals(0, don(id).coc().compareTo(sau.tong()));
        assertNull(don(id).dongYDieuKhoan());
    }

    @Test
    void xeDaGiuLichKhongDoiThongSoVaDongHuyKhongKhoaXe() {
        long id = gui(false);
        dieuKhoan(id);
        dat.xacNhan(nv, id, don(id).phienBan(), Map.of());
        var x =
                new XeService()
                        .tatCa().stream()
                                .filter(v -> v.xe().getMaXe() == vehicle)
                                .findFirst()
                                .orElseThrow();
        var suaXe =
                new OTo(
                        vehicle,
                        x.xe().getBienSo(),
                        "Toyota",
                        "Vios",
                        2022,
                        "Trắng",
                        LoaiNangLuong.XANG,
                        TrangThaiXe.SAN_SANG,
                        7);
        assertThrows(
                IllegalStateException.class,
                () -> new XeService().luu(nv, suaXe, x.phienBan(), false));
        new GiaoNhanService()
                .huyChiTiet(
                        nv,
                        id,
                        don(id).phienBan(),
                        don(id).chiTiet().getFirst().ma(),
                        "Khách hủy trước giao");
        new XeService().luu(nv, suaXe, x.phienBan(), false);
        var sau =
                new XeService()
                        .tatCa().stream()
                                .filter(v -> v.xe().getMaXe() == vehicle)
                                .findFirst()
                                .orElseThrow();
        assertEquals(7, ((OTo) sau.xe()).getSoCho());
    }

    @Test
    void quyenChuHoSoTrangThaiDangXuatVaDangKyKhongNangQuyen() {
        char[] sai = "Mat-khau-sai".toCharArray();
        assertThrows(SecurityException.class, () -> auth.dangNhap("a" + suffix, sai));
        for (char c : sai) {
            assertEquals('\0', c);
        }
        assertEquals(PhienDangNhap.VaiTro.KHACH_HANG, a.vaiTro());
        assertThrows(SecurityException.class, () -> new HoSoService().khachHang(a, b.maHoSo()));
        assertThrows(SecurityException.class, () -> new HoSoService().khachHang(a));
        var before =
                doc(
                        c ->
                                danhSach(c, "SELECT COUNT(*) FROM CUSTOMER", r -> r.getLong(1))
                                        .getFirst());
        assertThrows(
                IllegalStateException.class,
                () ->
                        auth.dangKy(
                                "a" + suffix,
                                "Test-password-2026".toCharArray(),
                                new KhachHang(
                                        0,
                                        "Trùng",
                                        null,
                                        "0900",
                                        null,
                                        null,
                                        null,
                                        KhachHang.TrangThai.HOAT_DONG,
                                        null)));
        long after =
                doc(
                        c ->
                                danhSach(c, "SELECT COUNT(*) FROM CUSTOMER", r -> r.getLong(1))
                                        .getFirst());
        assertEquals(before.longValue(), after);
        var k = new HoSoService().khachHang(nv, b.maHoSo());
        new HoSoService()
                .luuKhach(
                        nv,
                        new KhachHang(
                                k.ma(),
                                k.hoTen(),
                                null,
                                k.dienThoai(),
                                null,
                                null,
                                null,
                                KhachHang.TrangThai.NGUNG_SU_DUNG,
                                k.phienBan()));
        assertThrows(SecurityException.class, () -> new HoSoService().khachHang(b, b.maHoSo()));
        a.dangXuat();
        assertThrows(SecurityException.class, () -> new HoSoService().khachHang(a, a.maHoSo()));
    }

    @Test
    void taiKhoanDatabaseKhongCoQuyenDdlVaPhienBiKhoaKhongDungTiep() {
        assertEquals(
                0,
                doc(c ->
                                danhSach(
                                                c,
                                                "SELECT"
                                                    + " HAS_PERMS_BY_NAME(DB_NAME(),'DATABASE','CREATE"
                                                    + " TABLE')",
                                                r -> r.getInt(1))
                                        .getFirst())
                        .intValue());
        ghi(
                c -> {
                    sua(
                            c,
                            "UPDATE dbo.ACCOUNT SET AccountStatus='KHOA' WHERE AccountID=?",
                            a.maTaiKhoan());
                    return 0;
                });
        assertThrows(SecurityException.class, () -> new HoSoService().khachHang(a, a.maHoSo()));
        assertFalse(a.hoatDong());
        assertThrows(
                SecurityException.class,
                () -> auth.dangNhap("a" + suffix, "Test-password-2026".toCharArray()));
    }

    @Test
    void luuXeNguyenTuTrungBienVaSuaPhienBanCuBiChan() {
        var old =
                new XeService()
                        .tatCa().stream()
                                .filter(x -> x.xe().getMaXe() == vehicle)
                                .findFirst()
                                .orElseThrow();
        assertThrows(
                IllegalStateException.class, () -> new XeService().luu(nv, old.xe(), null, true));
        new XeService().luu(nv, old.xe(), old.phienBan(), false);
        assertThrows(
                IllegalStateException.class,
                () -> new XeService().luu(nv, old.xe(), old.phienBan(), false));
        assertThrows(SecurityException.class, () -> new XeService().luu(a, old.xe(), null, true));
        long count =
                doc(
                        c ->
                                danhSach(
                                                c,
                                                "SELECT COUNT(*) FROM VEHICLE WHERE LicensePlate=?",
                                                r -> r.getLong(1),
                                                old.xe().getBienSo())
                                        .getFirst());
        assertEquals(1L, count);
    }

    @Test
    void guiChuaGiuLichXacNhanGiuLichVaKhoangTiepGiap() {
        long id = gui(false), other = gui(false);
        assertNotEquals(id, other);
        assertThrows(
                IllegalStateException.class,
                () -> dat.xacNhan(nv, id, don(id).phienBan(), Map.of()));
        dieuKhoan(id);
        dat.xacNhan(nv, id, don(id).phienBan(), Map.of());
        assertFalse(
                dat.timXe(tu, den, false).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                        .findFirst()
                        .orElseThrow()
                        .khaDung());
        assertTrue(
                dat.timXe(den, den.plusDays(1), false).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                        .findFirst()
                        .orElseThrow()
                        .khaDung());
        dieuKhoan(other);
        assertThrows(
                IllegalStateException.class,
                () -> dat.xacNhan(nv, other, don(other).phienBan(), Map.of()));
        assertEquals("CHO_DUYET", don(other).trangThai());
        assertTrue(dat.donThue(b).stream().noneMatch(d -> d.ma() == id));
        assertThrows(
                SecurityException.class,
                () -> dat.dongYDieuKhoan(b, other, don(other).phienBan(), null));
    }

    @Test
    void taiXePhuThu20PhanTramVaDieuKhoanDoiCanDongYLai() {
        long driver =
                new HoSoService()
                        .luuTaiXe(
                                nv,
                                new TaiXe(
                                        0,
                                        "Tài xế thử",
                                        null,
                                        "0900",
                                        null,
                                        null,
                                        LocalDate.now(),
                                        TaiXe.TrangThai.DANG_LAM,
                                        "GPLX-" + suffix,
                                        "B",
                                        LocalDate.now().plusYears(2),
                                        null,
                                        null));
        var g = gia(true);
        assertEquals(new BigDecimal("360000.00"), g.tienTaiXe());
        long id = gui(true);
        dieuKhoan(id);
        var d = don(id);
        dat.deXuatDieuKhoan(nv, id, d.phienBan(), BigDecimal.ZERO, BigDecimal.ZERO);
        assertNull(don(id).dongYDieuKhoan());
        assertThrows(
                IllegalStateException.class,
                () -> dat.xacNhan(nv, id, don(id).phienBan(), Map.of()));
        dat.dongYDieuKhoan(a, id, don(id).phienBan(), null, "CUA_HANG");
        d = don(id);
        dat.xacNhan(
                nv,
                id,
                d.phienBan(),
                Map.of(
                        d.chiTiet().getFirst().ma(),
                        new DatThueService.PhanCong(
                                driver,
                                true,
                                "Phục vụ theo giờ đã thỏa thuận, nghỉ đủ giữa các chặng")));
        assertEquals("DA_XAC_NHAN", don(id).trangThai());
        assertEquals(1, dat.lichTaiXe(nv, driver).size());
        var lienHe = dat.taiXePhuTrach(a, id);
        assertEquals(1, lienHe.size());
        assertEquals("Tài xế thử", lienHe.getFirst().hoTen());
        assertEquals("0900", lienHe.getFirst().dienThoai());
        assertThrows(SecurityException.class, () -> dat.taiXePhuTrach(b, id));
        assertThrows(SecurityException.class, () -> dat.taiXePhuTrach(null, id));
        var t =
                new HoSoService()
                        .taiXe(nv).stream().filter(x -> x.ma() == driver).findFirst().orElseThrow();
        assertThrows(IllegalStateException.class, () -> new HoSoService().luuTaiXe(nv, t));
    }

    @Test
    void haiNguoiCungXacNhanChiMotNguoiDuocGiuLich() throws Exception {
        long one = gui(false), two = gui(false);
        dieuKhoan(one);
        dieuKhoan(two);
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> jobs = new ArrayList<>();
            for (long id : List.of(one, two)) {
                jobs.add(
                        pool.submit(
                                () -> {
                                    start.await();
                                    try {
                                        dat.xacNhan(nv, id, don(id).phienBan(), Map.of());
                                        return true;
                                    } catch (IllegalStateException ex) {
                                        return false;
                                    }
                                }));
            }
            start.countDown();
            int count = 0;
            for (var job : jobs) {
                if (job.get(30, TimeUnit.SECONDS)) {
                    count++;
                }
            }
            assertEquals(1, count);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void nguoiLaiPhaiDuocXacMinhVaKhongTrungHaiXe() {
        long first = gui(false);
        dieuKhoan(first);
        dat.xacNhan(nv, first, don(first).phienBan(), Map.of());
        var n =
                new NguoiLaiService.NguoiLai(
                        don(first).chiTiet().getFirst().ma(),
                        "Người lái thử",
                        "CHECK-" + suffix,
                        "GPLX-" + suffix,
                        "B",
                        LocalDate.now().plusYears(2),
                        true);
        assertThrows(SecurityException.class, () -> new NguoiLaiService().xacMinh(a, n));
        new NguoiLaiService().xacMinh(nv, n);
        assertEquals(1, new NguoiLaiService().nguoiLai(nv, first).size());
        long secondVehicle =
                new XeService()
                        .luu(
                                nv,
                                new OTo(
                                        1,
                                        "N-" + suffix,
                                        "Honda",
                                        "City",
                                        2023,
                                        "Đen",
                                        LoaiNangLuong.XANG,
                                        TrangThaiXe.SAN_SANG,
                                        5),
                                null,
                                true);
        var xe =
                new XeService()
                        .tatCa().stream()
                                .filter(x -> x.xe().getMaXe() == secondVehicle)
                                .findFirst()
                                .orElseThrow()
                                .xe();
        var g = new BieuGia(1, xe, LocalDateTime.now().minusSeconds(5), null);
        g.themMucGia(new BieuGia.MucGia(1, 1, null, BigDecimal.valueOf(500000)));
        var id = new BieuGiaService().luuNhap(nv, g, null, true);
        var saved = new BieuGiaService().tatCa(nv, secondVehicle).getFirst();
        new BieuGiaService().congBo(nv, secondVehicle, id, saved.phienBan(), null);
        var price =
                dat.timXe(tu, den, false).stream()
                        .filter(x -> x.duLieu().xe().getMaXe() == secondVehicle)
                        .findFirst()
                        .orElseThrow()
                        .gia();
        long second =
                dat.gui(nv, a.maHoSo(), List.of(price), tu, den, false, nhanTaiCuaHang(), null);
        var next =
                new NguoiLaiService.NguoiLai(
                        don(second).chiTiet().getFirst().ma(),
                        n.hoTen(),
                        n.cccd(),
                        n.soGiayPhep(),
                        "B",
                        n.hanGiayPhep(),
                        true);
        assertThrows(IllegalStateException.class, () -> new NguoiLaiService().xacMinh(nv, next));
    }

    @Test
    void haiBieuGiaCongBoChongChiMotBanDuocVaSnapshotKhongDoi() throws Exception {
        long booking = gui(false);
        var original = don(booking).tong();
        var xe =
                new XeService()
                        .tatCa().stream()
                                .filter(x -> x.xe().getMaXe() == vehicle)
                                .findFirst()
                                .orElseThrow()
                                .xe();
        long old = new BieuGiaService().tatCa(nv, vehicle).getFirst().gia().getMaBieuGia();
        var next = LocalDateTime.now().plusDays(1);
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            var g = new BieuGia(1, xe, next, null);
            g.themMucGia(new BieuGia.MucGia(1, 1, null, BigDecimal.valueOf(600000)));
            ids.add(new BieuGiaService().luuNhap(nv, g, null, true));
        }
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> jobs = new ArrayList<>();
            for (long id : ids) {
                jobs.add(
                        pool.submit(
                                () -> {
                                    var b =
                                            new BieuGiaService()
                                                    .tatCa(nv, vehicle).stream()
                                                            .filter(
                                                                    x ->
                                                                            x.gia().getMaBieuGia()
                                                                                    == id)
                                                            .findFirst()
                                                            .orElseThrow();
                                    start.await();
                                    try {
                                        new BieuGiaService()
                                                .congBo(nv, vehicle, id, b.phienBan(), old);
                                        return true;
                                    } catch (IllegalArgumentException | IllegalStateException ex) {
                                        return false;
                                    }
                                }));
            }
            start.countDown();
            int count = 0;
            for (var job : jobs) {
                if (job.get(30, TimeUnit.SECONDS)) {
                    count++;
                }
            }
            assertEquals(1, count);
        } finally {
            pool.shutdownNow();
        }
        assertEquals(original, don(booking).tong());
    }

    @Test
    void giaoTanNoiCanNhanVienDuyetDiaChiVaKhongBatChonNoiTra() {
        var nhan =
                new ThongTinNhanXe(
                        ThongTinNhanXe.CachNhan.GIAO_TAN_NOI,
                        null,
                        "12 đường Nguyễn Trãi, phường A, TP B",
                        "Người nhận thử",
                        "0900000000",
                        "Gọi trước khi tới");
        long id = dat.gui(nv, a.maHoSo(), List.of(gia(false)), tu, den, false, nhan, null);
        var b = don(id);
        assertEquals(nhan.diaChi(), b.noiNhan());
        assertNull(b.xacNhanDiaChi());
        long returns =
                doc(
                        c ->
                                danhSach(
                                                c,
                                                "SELECT COUNT(*) FROM dbo.BOOKING WHERE BookingID=?"
                                                        + " AND ReturnLocationID IS NOT NULL",
                                                r -> r.getLong(1),
                                                id)
                                        .getFirst());
        assertEquals(0, returns);
        dieuKhoan(id);
        assertThrows(
                IllegalStateException.class,
                () -> dat.xacNhan(nv, id, don(id).phienBan(), Map.of()));
        assertThrows(SecurityException.class, () -> dat.xacNhanDiaChi(a, id, don(id).phienBan()));
        dat.xacNhanDiaChi(nv, id, don(id).phienBan());
        assertNotNull(don(id).xacNhanDiaChi());
        dat.xacNhan(nv, id, don(id).phienBan(), Map.of());
        assertEquals("DA_XAC_NHAN", don(id).trangThai());
    }

    @Test
    void diaChiCuaHangDuocChotVaDiTruGiuDonCu() {
        long id = gui(false);
        var address = don(id).noiNhan();
        dat.luuDiaDiem(
                nv,
                new DatThueService.DiaDiem(
                        location, "CHECK-" + suffix, "Địa chỉ cửa hàng mới", null, "HOAT_DONG"));
        assertEquals(address, don(id).noiNhan());
        assertThrows(
                IllegalArgumentException.class,
                () -> dat.xacNhanDiaChi(nv, id, don(id).phienBan()));
        var old =
                dat.donThue(nv).stream()
                        .filter(d -> "CHECK_LEGACY_PICKUP".equals(d.ghiChu()))
                        .findFirst()
                        .orElseThrow();
        assertEquals("Địa chỉ lịch sử", old.noiNhan());
        assertEquals("0900", old.nhanXe().dienThoai());
        assertEquals(ThongTinNhanXe.CachNhan.CUA_HANG, old.nhanXe().cachNhan());
    }

    @Test
    void nhanVienLapHoGhiDungKhachVaNhanVienTao() {
        long id =
                dat.gui(
                        nv,
                        b.maHoSo(),
                        List.of(gia(false)),
                        tu,
                        den,
                        false,
                        nhanTaiCuaHang(),
                        null);
        var owner =
                doc(
                        c ->
                                danhSach(
                                                c,
                                                "SELECT CustomerID,CreatedByEmployeeID FROM"
                                                        + " dbo.BOOKING WHERE BookingID=?",
                                                r -> new long[] {r.getLong(1), r.getLong(2)},
                                                id)
                                        .getFirst());
        assertEquals(b.maHoSo(), owner[0]);
        assertEquals(nv.maHoSo(), owner[1]);
        assertTrue(dat.donThue(b).stream().anyMatch(d -> d.ma() == id));
        assertTrue(dat.donThue(a).stream().noneMatch(d -> d.ma() == id));
    }

    @Test
    void duLieuMauLapDuocCaTuLaiVaCoTaiXeKhongCanTaiKhoanKhach() {
        var customers =
                new HoSoService()
                        .khachHang(nv).stream()
                                .filter(k -> "000000000001".equals(k.cccd()))
                                .toList();
        assertEquals(1, customers.size());
        var stores =
                dat.diaDiem().stream().filter(l -> l.ten().equals("Cửa hàng kiểm thử")).toList();
        assertEquals(1, stores.size());
        var drivers =
                new HoSoService()
                        .taiXe(nv).stream()
                                .filter(t -> t.soGiayPhep().equals("KT-GPLX-001"))
                                .toList();
        assertEquals(1, drivers.size());
        var customer = customers.getFirst();
        var store = stores.getFirst();
        var driver = drivers.getFirst();
        var pickup =
                new ThongTinNhanXe(
                        ThongTinNhanXe.CachNhan.CUA_HANG,
                        store.ma(),
                        null,
                        customer.hoTen(),
                        customer.dienThoai(),
                        null);
        for (boolean withDriver : List.of(false, true)) {
            var start = withDriver ? den : tu;
            var end = withDriver ? den.plusDays(1) : den;
            var price =
                    dat.timXe(start, end, withDriver).stream()
                            .filter(x -> x.duLieu().xe().getMaXe() == vehicle)
                            .findFirst()
                            .orElseThrow()
                            .gia();
            long id =
                    dat.gui(
                            nv,
                            customer.ma(),
                            List.of(price),
                            start,
                            end,
                            withDriver,
                            pickup,
                            "Kiểm thử dữ liệu mẫu");
            dat.deXuatDieuKhoan(
                    nv, id, don(id).phienBan(), BigDecimal.ZERO, BigDecimal.valueOf(50000));
            dat.dongYDieuKhoan(nv, id, don(id).phienBan(), "Khách thử đã đồng ý tại quầy");
            var detail = don(id).chiTiet().getFirst();
            dat.xacNhan(
                    nv,
                    id,
                    don(id).phienBan(),
                    withDriver
                            ? Map.of(
                                    detail.ma(),
                                    new DatThueService.PhanCong(
                                            driver.ma(),
                                            true,
                                            "Kế hoạch phục vụ thử, có thời gian nghỉ"))
                            : Map.of());
            assertEquals("DA_XAC_NHAN", don(id).trangThai());
            assertEquals(customer.ma(), don(id).maKhach());
            assertEquals(withDriver ? driver.ma() : null, don(id).chiTiet().getFirst().maTaiXe());
        }
        assertEquals(
                0,
                doc(c ->
                                danhSach(
                                                c,
                                                "SELECT COUNT(*) FROM dbo.ACCOUNT WHERE"
                                                        + " CustomerID=?",
                                                r -> r.getInt(1),
                                                customer.ma())
                                        .getFirst())
                        .intValue());
    }
    @Test
    void khachGuiDonChapThuanCocVaKhongTaoGiaoDichTien() {
        assertThrows(IllegalArgumentException.class,
                () -> dat.gui(a, a.maHoSo(), List.of(gia(false)), tu, den,
                        false, nhanTaiCuaHang(), null));
        long id = dat.gui(a, a.maHoSo(), List.of(gia(false)), tu, den,
                false, nhanTaiCuaHang(), null, "BANK_TRANSFER");
        var d = don(id);
        assertEquals("CHO_DUYET", d.trangThai());
        assertEquals("BANK_TRANSFER", d.phuongThucCoc());
        assertNotNull(d.dongYDieuKhoan());
        assertTrue(new QuyetToanService().xem(a, id).giaoDich().isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> dat.gui(a, a.maHoSo(), List.of(gia(false)), tu, den,
                        false, nhanTaiCuaHang(), null, "CREDIT_CARD"));
    }

    @Test
    void sqlKhongNhanTyLeTaiXeKhacChinhSach() {
        assertThrows(IllegalStateException.class,
                () -> ghi(c -> sua(c,
                        "UPDATE dbo.PRICE_SCHEDULE SET DriverSurchargePercent=15 WHERE VehicleID=?",
                        vehicle)));
        assertEquals(0, gia(true).tyLeTaiXe().compareTo(BigDecimal.valueOf(20)));
        assertEquals(0, gia(false).tyLeTaiXe().compareTo(BigDecimal.ZERO));
    }

}
