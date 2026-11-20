package vn.nhom.thuexe;

import java.nio.file.*;
import java.util.concurrent.*;
import java.util.function.*;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="app.ui",matches="true")
class GiaoDienTest {
    private static <T> T fx(Callable<T> job) throws Exception {var f=new FutureTask<>(job);Platform.runLater(f);return f.get(10,TimeUnit.SECONDS);}
    private static void doi(Callable<Boolean> condition) throws Exception {
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(40);
        while(System.nanoTime()<end){if(fx(condition))return;Thread.sleep(75);}fail("Giao diện chưa xử lý xong trong thời gian chờ");
    }
    private static Button button(Parent root,String text){return root.lookupAll(".button").stream().filter(n->n instanceof Button b&&b.getText().equals(text)).map(n->(Button)n).findFirst().orElseThrow();}
    private static void anh(Scene scene,String file) throws Exception {
        var image=scene.snapshot(null);var reader=image.getPixelReader();var out=new java.awt.image.BufferedImage((int)image.getWidth(),(int)image.getHeight(),java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,reader.getArgb(x,y));
        javax.imageio.ImageIO.write(out,"png",Path.of("target",file).toFile());
    }
    @Test void moDanhMucDangNhapNhanVienVaMoForm() throws Exception {
        vn.nhom.thuexe.repository.Database.doc(c->{if(!c.getCatalog().equals("QUAN_LY_THUE_XE_VERIFY_HOANG"))throw new IllegalStateException("Chỉ kiểm thử giao diện trên database thử");return 0;});
        new vn.nhom.thuexe.service.DangNhapService().dangKy("verify_ui_customer","Only-for-verification-2026".toCharArray(),
            new vn.nhom.thuexe.model.KhachHang(0,"Khách kiểm thử giao diện",null,"0900000000",null,null,null,vn.nhom.thuexe.model.KhachHang.TrangThai.HOAT_DONG,null));
        var ready=new CountDownLatch(1);Platform.startup(ready::countDown);assertTrue(ready.await(10,TimeUnit.SECONDS));Platform.setImplicitExit(false);
        Stage stage=fx(()->{var s=new Stage();new MainApp.GiaoDien().start(s);return s;});
        try {
            doi(()->!stage.getScene().getRoot().lookup(".tab-pane").isDisabled() && !((TabPane)stage.getScene().getRoot().lookup(".tab-pane")).getTabs().getFirst().getContent().isDisabled());
            fx(()->{kiemTraFormNhanXe(stage);return 0;});
            fx(()->{assertEquals(1,((TabPane)stage.getScene().getRoot().lookup(".tab-pane")).getTabs().size());assertTrue(stage.getScene().getRoot().lookupAll(".error").isEmpty());anh(stage.getScene(),"main-khach.png");button(stage.getScene().getRoot(),"Đăng nhập").fire();return 0;});
            fx(()->{
                var dialog=Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).findFirst().orElseThrow();
                for(var n:dialog.getScene().getRoot().lookupAll(".text-field"))if(n instanceof TextField text){if("Tên đăng nhập".equals(n.getAccessibleText()))text.setText("verify_staff");if("Mật khẩu".equals(n.getAccessibleText()))text.setText("Only-for-verification-2026");}
                button(dialog.getScene().getRoot(),"Đăng nhập").fire();return 0;
            });
            doi(()->tabs(stage).getTabs().stream().map(Tab::getText).toList().equals(java.util.List.of("Quản lý xe / giá","Quản lý đơn thuê","Khách hàng / tài xế")));
            doi(()->!tabs(stage).getTabs().getFirst().getContent().isDisabled());
            kiemTraChonKhach(stage);
            fx(()->{anh(stage.getScene(),"main-nhan-vien.png");button(stage.getScene().getRoot(),"Thêm xe").fire();return 0;});
            fx(()->{
                var dialog=Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).findFirst().orElseThrow();
                button(dialog.getScene().getRoot(),"Lưu xe").fire();
                assertTrue(dialog.getScene().getRoot().lookupAll(".label").stream().anyMatch(n->n instanceof Label l&&l.getText().contains("không được trống")));
                anh(dialog.getScene(),"form-xe.png");dialog.hide();
                tabs(stage).getSelectionModel().select(1);return 0;
            });
            doi(()->!tabs(stage).getTabs().get(1).getContent().isDisabled());
            fx(()->{button(stage.getScene().getRoot(),"Lập đơn hộ khách").fire();return 0;});
            doi(()->Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).anyMatch(w->w.getScene().getRoot().lookupAll(".button").stream().anyMatch(n->n instanceof Button b&&b.getText().equals("Tiếp tục lập đơn hộ khách")&&!b.isDisabled())));
            fx(()->{
                var dialog=Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).findFirst().orElseThrow();
                assertNotNull(button(dialog.getScene().getRoot(),"Tiếp tục lập đơn hộ khách"));
                assertTrue(dialog.getScene().getRoot().lookupAll(".button").stream().noneMatch(n->n instanceof Button b&&b.getText().equals("Gửi yêu cầu thuê")));
                anh(dialog.getScene(),"lap-don-ho-khach.png");dialog.hide();button(stage.getScene().getRoot(),"Đăng xuất").fire();
                assertEquals(1,tabs(stage).getTabs().size());button(stage.getScene().getRoot(),"Đăng nhập").fire();return 0;
            });
            fx(()->{
                var dialog=Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).findFirst().orElseThrow();
                for(var n:dialog.getScene().getRoot().lookupAll(".text-field"))if(n instanceof TextField text){if("Tên đăng nhập".equals(n.getAccessibleText()))text.setText("verify_ui_customer");if("Mật khẩu".equals(n.getAccessibleText()))text.setText("Only-for-verification-2026");}
                button(dialog.getScene().getRoot(),"Đăng nhập").fire();return 0;
            });
            doi(()->tabs(stage).getTabs().stream().map(Tab::getText).toList().equals(java.util.List.of("Danh sách xe","Đơn thuê của tôi","Hồ sơ của tôi")));
            doi(()->!tabs(stage).getTabs().getFirst().getContent().isDisabled());
            fx(()->{
                assertTrue(stage.getScene().getRoot().lookupAll(".button").stream().noneMatch(n->n instanceof Button b&&b.getText().equals("Lập đơn hộ khách")));
                anh(stage.getScene(),"main-khach-dang-nhap.png");return 0;
            });
        }finally{fx(()->{stage.close();return 0;});Platform.exit();}
    }
    private TabPane tabs(Stage stage){return (TabPane)stage.getScene().getRoot().lookup(".tab-pane");}
    private void kiemTraChonKhach(Stage stage) throws Exception {
        var service=new vn.nhom.thuexe.service.HoSoService();
        var nv=new vn.nhom.thuexe.service.DangNhapService().dangNhap("verify_staff","Only-for-verification-2026".toCharArray());
        for(int i=1;i<=3;i++)service.luuKhach(nv,new vn.nhom.thuexe.model.KhachHang(0,"Nguyễn Khách Trùng",null,"0900111222",null,null,"00000000001"+i,
            i==3?vn.nhom.thuexe.model.KhachHang.TrangThai.NGUNG_SU_DUNG:vn.nhom.thuexe.model.KhachHang.TrangThai.HOAT_DONG,null));
        var khach=service.khachHang(nv);
        var picker=fx(()->new vn.nhom.thuexe.ui.ChonKhachForm(nv,khach));
        var dialog=fx(()->{var d=vn.nhom.thuexe.ui.Ui.hopThoai(stage,"Chọn khách kiểm thử",picker);d.show();return d;});
        fx(()->{
            var text=(TextField)picker.lookupAll(".text-field").stream().filter(n->"Tìm khách hàng".equals(n.getAccessibleText())).findFirst().orElseThrow();
            @SuppressWarnings("unchecked") var list=(ListView<vn.nhom.thuexe.model.KhachHang>)picker.lookup(".list-view");
            assertNull(picker.daChon());text.setText("nguyen khach trung");assertEquals(2,list.getItems().size());
            list.getSelectionModel().selectFirst();assertNotNull(picker.daChon());
            text.setText("0900111222");assertNull(picker.daChon());assertEquals(2,list.getItems().size());
            text.setText("000000000012");assertEquals(1,list.getItems().size());list.getSelectionModel().selectFirst();assertEquals("000000000012",picker.daChon().cccd());
            text.setText("khong ton tai");assertNull(picker.daChon());assertTrue(list.getItems().isEmpty());
            button(picker,"Thêm khách mới").fire();return 0;
        });
        fx(()->{
            var form=Window.getWindows().stream().filter(w->w.isShowing()&&w instanceof Stage s&&s.getTitle().equals("Hồ sơ khách hàng")).findFirst().orElseThrow();
            for(var n:form.getScene().getRoot().lookupAll(".text-field"))if(n instanceof TextField t) {
                if("Họ tên".equals(t.getAccessibleText()))t.setText("Khách thêm ngay khi lập đơn");
                if("Điện thoại".equals(t.getAccessibleText()))t.setText("0900333444");
                if("CCCD".equals(t.getAccessibleText()))t.setText("000000000014");
            }
            button(form.getScene().getRoot(),"Lưu hồ sơ").fire();return 0;
        });
        doi(()->picker.daChon()!=null&&picker.daChon().hoTen().equals("Khách thêm ngay khi lập đơn"));
        long id=fx(()->picker.daChon().ma());
        assertEquals(0,vn.nhom.thuexe.repository.Database.doc(c->vn.nhom.thuexe.repository.Database.danhSach(c,"SELECT COUNT(*) FROM dbo.ACCOUNT WHERE CustomerID=?",r->r.getInt(1),id).getFirst()).intValue());
        fx(()->{anh(dialog.getDialogPane().getScene(),"chon-khach-lap-don.png");dialog.close();return 0;});
    }
    private void kiemTraFormNhanXe(Stage stage) throws Exception {
        var form=new vn.nhom.thuexe.ui.NhanXeForm(java.util.List.of(new vn.nhom.thuexe.service.DatThueService.DiaDiem(1,"Cửa hàng kiểm thử","12 đường A, phường B, thành phố C",null,"HOAT_DONG")),"Người nhận kiểm thử","0900000000");
        var d=vn.nhom.thuexe.ui.Ui.hopThoai(stage,"Thông tin nhận xe",form);d.show();
        assertEquals(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.CUA_HANG,form.doc().cachNhan());
        var address=(TextArea)form.lookupAll(".text-area").stream().findFirst().orElseThrow();assertFalse(address.isEditable());
        anh(d.getDialogPane().getScene(),"nhan-xe-cua-hang.png");
        @SuppressWarnings("unchecked") var cach=(ComboBox<vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan>)form.lookupAll(".combo-box").stream().filter(n->"Cách nhận xe".equals(n.getAccessibleText())).findFirst().orElseThrow();
        cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.GIAO_TAN_NOI);assertTrue(address.isEditable());
        assertThrows(IllegalArgumentException.class,form::doc);address.setText("34 đường D, phường E, thành phố F");assertNull(form.doc().maCuaHang());
        assertTrue(form.lookupAll(".label").stream().noneMatch(n->n instanceof Label l&&l.getText().equals("Nơi trả")));
        anh(d.getDialogPane().getScene(),"nhan-xe-tan-noi.png");
        cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.CUA_HANG);cach.setValue(vn.nhom.thuexe.model.ThongTinNhanXe.CachNhan.GIAO_TAN_NOI);
        assertEquals("34 đường D, phường E, thành phố F",form.doc().diaChi());d.close();
    }
}
