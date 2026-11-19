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
            doi(()->((TabPane)stage.getScene().getRoot().lookup(".tab-pane")).getTabs().size()==4);
            fx(()->{var tabs=(TabPane)stage.getScene().getRoot().lookup(".tab-pane");tabs.getSelectionModel().select(2);return 0;});
            doi(()->!((TabPane)stage.getScene().getRoot().lookup(".tab-pane")).getTabs().get(2).getContent().isDisabled());
            fx(()->{anh(stage.getScene(),"main-nhan-vien.png");button(stage.getScene().getRoot(),"Thêm xe").fire();return 0;});
            fx(()->{
                var dialog=Window.getWindows().stream().filter(w->w!=stage&&w.isShowing()).findFirst().orElseThrow();
                button(dialog.getScene().getRoot(),"Lưu xe").fire();
                assertTrue(dialog.getScene().getRoot().lookupAll(".label").stream().anyMatch(n->n instanceof Label l&&l.getText().contains("không được trống")));
                anh(dialog.getScene(),"form-xe.png");dialog.hide();button(stage.getScene().getRoot(),"Đăng xuất").fire();
                assertEquals(1,((TabPane)stage.getScene().getRoot().lookup(".tab-pane")).getTabs().size());return 0;
            });
        }finally{fx(()->{stage.close();return 0;});Platform.exit();}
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
