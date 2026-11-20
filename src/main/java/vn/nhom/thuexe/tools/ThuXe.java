package vn.nhom.thuexe.tools;

import vn.nhom.thuexe.model.*;
import vn.nhom.thuexe.model.enums.LoaiNangLuong;
import vn.nhom.thuexe.model.enums.TrangThaiXe;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ThuXe {
    public static void main(String[] args) {
        OTo oTo =
                new OTo(
                        1,
                        "51A12345",
                        "Toyota",
                        "Vios",
                        2022,
                        "Trắng",
                        LoaiNangLuong.XANG,
                        TrangThaiXe.SAN_SANG,
                        5);
        oTo.setCongSuatDongCo(79.0);
        XeMay xeMay =
                new XeMay(
                        2,
                        "59B112345",
                        "Honda",
                        "Wave",
                        2021,
                        "Đỏ",
                        LoaiNangLuong.XANG,
                        TrangThaiXe.SAN_SANG,
                        "Xe số",
                        110.0);
        XeMay xeMayDien =
                new XeMay(
                        3,
                        "59C112345",
                        "Xe mẫu",
                        "Dòng điện",
                        2024,
                        "Xanh",
                        LoaiNangLuong.DIEN,
                        TrangThaiXe.BAO_TRI,
                        "Xe tay ga",
                        null);
        xeMayDien.setCongSuatDongCo(3.0);

        Xe[] danhSach = {oTo, xeMay, xeMayDien};
        var output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        for (Xe xe : danhSach) {
            output.println(xe);
        }
    }
}
