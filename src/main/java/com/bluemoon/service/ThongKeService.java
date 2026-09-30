package com.bluemoon.service;

import com.bluemoon.dao.PhaiThuDAO;
import com.bluemoon.dao.ThongKeDAO;
import com.bluemoon.model.PhaiThu;
import com.bluemoon.model.ThongKeRow;
import com.bluemoon.util.CsvExporter;
import com.bluemoon.util.CurrencyUtil;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Luong 4: thong ke va ket xuat bao cao. */
public class ThongKeService {

    private final ThongKeDAO thongKeDAO = new ThongKeDAO();
    private final PhaiThuDAO phaiThuDAO = new PhaiThuDAO();

    public ThongKeDAO.TongQuan tongQuan(String kyThu) throws SQLException {
        return thongKeDAO.tongQuan(kyThu);
    }

    public List<ThongKeRow> chiTietTheoKhoanThu(String kyThu) throws SQLException {
        return thongKeDAO.theoKhoanThu(kyThu);
    }

    public List<PhaiThu> hoChuaNop(int khoanThuId) throws SQLException {
        return phaiThuDAO.findHoChuaNop(khoanThuId);
    }

    public Map<String, BigDecimal> soThuTheoThang(LocalDate tuNgay, LocalDate denNgay)
            throws SQLException {
        return thongKeDAO.theoThang(tuNgay, denNgay);
    }

    public List<ThongKeDAO.DongGop> thongKeDongGop(String kyThu) throws SQLException {
        return thongKeDAO.thongKeDongGop(kyThu);
    }

    /**
     * Ty le ho tham gia dong gop, tinh tren tong so ho dang o.
     *
     * Day la con so Ban quan tri thuc su quan tam khi bao cao voi to dan pho:
     * "ca chung cu co 124 ho thi 87 ho da dong gop".
     */
    public String tyLeThamGia(int soHoDongGop) throws SQLException {
        int tongSoHo = thongKeDAO.demHoDangO();
        if (tongSoHo == 0) {
            return "0 / 0";
        }
        int phanTram = Math.round(100f * soHoDongGop / tongSoHo);
        return soHoDongGop + " / " + tongSoHo + " hộ (" + phanTram + "%)";
    }

    // ---------------------------- Ket xuat -----------------------------

    /** Xuat bang thong ke theo khoan thu ra file CSV. */
    public void xuatThongKe(File file, String kyThu, List<ThongKeRow> dsDong)
            throws IOException {
        List<String> tieuDe = List.of(
                "Khoản thu", "Loại", "Kỳ thu", "Số hộ",
                "Số hộ đã nộp", "Phải thu", "Đã thu",
                "Còn nợ", "Tỷ lệ (%)");

        List<String[]> dong = new ArrayList<>();
        BigDecimal tongPhaiThu = BigDecimal.ZERO;
        BigDecimal tongDaThu   = BigDecimal.ZERO;

        for (ThongKeRow r : dsDong) {
            BigDecimal tyLe = r.getTyLe();
            dong.add(new String[]{
                    r.getTenKhoanThu(),
                    r.laTuNguyen() ? "Tự nguyện" : "Bắt buộc",
                    r.getKyThu(),
                    r.laTuNguyen() ? "" : String.valueOf(r.getSoHo()),
                    r.laTuNguyen() ? "" : String.valueOf(r.getSoHoDaNop()),
                    r.laTuNguyen() ? "" : CurrencyUtil.so(r.getPhaiThu()),
                    CurrencyUtil.so(r.getDaThu()),
                    r.laTuNguyen() ? "" : CurrencyUtil.so(r.getConNo()),
                    tyLe == null ? "" : tyLe.toPlainString()
            });
            tongPhaiThu = tongPhaiThu.add(r.getPhaiThu());
            tongDaThu   = tongDaThu.add(r.getDaThu());
        }

        dong.add(new String[]{
                "TỔNG CỘNG", "", kyThu, "", "",
                CurrencyUtil.so(tongPhaiThu),
                CurrencyUtil.so(tongDaThu),
                CurrencyUtil.so(tongPhaiThu.subtract(tongDaThu)),
                ""
        });

        CsvExporter.xuat(file, tieuDe, dong);
    }

    /** Xuat danh sach ho chua nop ra file CSV de di nhac. */
    public void xuatHoChuaNop(File file, List<PhaiThu> dsHo) throws IOException {
        List<String> tieuDe = List.of(
                "Căn hộ", "Chủ hộ", "Điện thoại",
                "Khoản thu", "Kỳ", "Phải nộp", "Đã nộp",
                "Còn nợ", "Hạn nộp", "Quá hạn");

        List<String[]> dong = new ArrayList<>();
        for (PhaiThu p : dsHo) {
            dong.add(new String[]{
                    p.getSoCanHo(),
                    p.getTenChuHo() == null ? "" : p.getTenChuHo(),
                    p.getSoDienThoaiChuHo() == null ? "" : p.getSoDienThoaiChuHo(),
                    p.getTenKhoanThu(),
                    p.getKyThu(),
                    CurrencyUtil.so(p.getSoTienPhaiNop()),
                    CurrencyUtil.so(p.getSoTienDaNop()),
                    CurrencyUtil.so(p.getConNo()),
                    CurrencyUtil.ngay(p.getHanNop()),
                    p.quaHan() ? "x" : ""
            });
        }
        CsvExporter.xuat(file, tieuDe, dong);
    }
}
