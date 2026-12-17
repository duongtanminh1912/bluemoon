package com.bluemoon.service;

import com.bluemoon.dao.HoaDonDichVuDAO;
import com.bluemoon.dao.PhuongTienDAO;
import com.bluemoon.model.HoaDonDichVu;
import com.bluemoon.model.PhuongTien;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Nghiep vu v2.0: quan ly phuong tien (de tinh phi gui xe) va hoa don dien,
 * nuoc, internet thu ho.
 *
 * Cac ham kiem tra hop le de static va khong cham CSDL, nen KiemThuNghiepVu
 * goi truc tiep duoc.
 */
public class DichVuService {

    /**
     * Bien so Viet Nam: 2 so tinh, 1-2 chu seri, co the them 1 so, gach noi,
     * roi 4-5 so hoac dang 123.45. Vi du: 29A1-12345, 30G-888.88, 30LD-1234.
     */
    private static final Pattern BIEN_SO =
            Pattern.compile("^\\d{2}[A-Z]{1,2}\\d?-(\\d{4,5}|\\d{3}\\.\\d{2})$");

    /** Ky thu dang 2026-09, giong cot ky_thu cua khoan thu. */
    private static final Pattern KY = Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])$");

    private final PhuongTienDAO phuongTienDAO = new PhuongTienDAO();
    private final HoaDonDichVuDAO hoaDonDAO = new HoaDonDichVuDAO();

    // ---------------------------- PHUONG TIEN --------------------------

    public List<PhuongTien> layDanhSachPhuongTien() throws SQLException {
        return phuongTienDAO.findAll();
    }

    public List<PhuongTien> timPhuongTien(String tuKhoa) throws SQLException {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return phuongTienDAO.findAll();
        }
        return phuongTienDAO.timKiem(tuKhoa.trim());
    }

    public void themPhuongTien(PhuongTien pt) throws SQLException {
        kiemTraPhuongTien(pt, LocalDate.now());
        if (phuongTienDAO.trungBienSo(pt.getBienSo(), 0)) {
            throw new IllegalArgumentException(
                    "Biển số " + pt.getBienSo() + " đã được đăng ký");
        }
        phuongTienDAO.insert(pt);
    }

    public void capNhatPhuongTien(PhuongTien pt) throws SQLException {
        kiemTraPhuongTien(pt, LocalDate.now());
        if (phuongTienDAO.trungBienSo(pt.getBienSo(), pt.getId())) {
            throw new IllegalArgumentException(
                    "Biển số " + pt.getBienSo() + " đã được đăng ký");
        }
        phuongTienDAO.update(pt);
    }

    /**
     * Ngung gui xe tu mot ngay. Xe khong bi xoa de giu lich su; tu ky thu sau,
     * xe nay khong con duoc dem vao phi gui xe.
     */
    public void ngungGuiXe(PhuongTien pt, LocalDate ngayNgung) throws SQLException {
        if (!pt.dangGui()) {
            throw new IllegalArgumentException("Xe này đã ngừng gửi từ trước");
        }
        pt.setNgayNgung(ngayNgung);
        capNhatPhuongTien(pt);
    }

    public void xoaPhuongTien(int id) throws SQLException {
        phuongTienDAO.delete(id);
    }

    /**
     * Chuan hoa va kiem tra mot xe truoc khi luu. Sua bien so tai cho thanh
     * dang chuan (viet hoa, bo khoang trang).
     */
    public static void kiemTraPhuongTien(PhuongTien pt, LocalDate homNay) {
        if (pt.getHoKhauId() <= 0) {
            throw new IllegalArgumentException("Chưa chọn hộ gia đình");
        }
        String bienSo = chuanHoaBienSo(pt.getBienSo());
        if (bienSo.isEmpty()) {
            throw new IllegalArgumentException("Chưa nhập biển số");
        }
        if (!hopLeBienSo(bienSo)) {
            throw new IllegalArgumentException(
                    "Biển số không đúng dạng, ví dụ 29A1-12345 hoặc 30G-888.88");
        }
        pt.setBienSo(bienSo);

        if (!PhuongTien.XE_MAY.equals(pt.getLoaiXe())
                && !PhuongTien.O_TO.equals(pt.getLoaiXe())) {
            throw new IllegalArgumentException("Loại xe không hợp lệ");
        }
        if (pt.getNgayDangKy() == null) {
            throw new IllegalArgumentException("Chưa nhập ngày đăng ký");
        }
        if (pt.getNgayDangKy().isAfter(homNay)) {
            throw new IllegalArgumentException(
                    "Ngày đăng ký không được ở tương lai");
        }
        if (pt.getNgayNgung() != null
                && pt.getNgayNgung().isBefore(pt.getNgayDangKy())) {
            throw new IllegalArgumentException(
                    "Ngày ngừng gửi không được trước ngày đăng ký");
        }
    }

    /** " 29a1 - 12345 " -> "29A1-12345" */
    public static String chuanHoaBienSo(String bienSo) {
        if (bienSo == null) {
            return "";
        }
        return bienSo.replaceAll("\\s+", "").toUpperCase();
    }

    public static boolean hopLeBienSo(String bienSo) {
        return bienSo != null && BIEN_SO.matcher(bienSo).matches();
    }

    // ------------------------- HOA DON DICH VU -------------------------

    public List<HoaDonDichVu> layHoaDon(String ky) throws SQLException {
        if (ky == null || ky.isBlank()) {
            return hoaDonDAO.findAll();
        }
        return hoaDonDAO.findByKy(ky);
    }

    public List<String> layDanhSachKyHoaDon() throws SQLException {
        return hoaDonDAO.findDanhSachKy();
    }

    public Map<String, BigDecimal> tongHoaDonTheoLoai(String ky) throws SQLException {
        return hoaDonDAO.tongTheoLoai(ky);
    }

    public void themHoaDon(HoaDonDichVu hd) throws SQLException {
        kiemTraHoaDon(hd, LocalDate.now());
        if (hoaDonDAO.trung(hd.getHoKhauId(), hd.getLoai(), hd.getKy(), 0)) {
            throw new IllegalArgumentException(
                    "Hộ này đã có hóa đơn " + hd.getTenLoai().toLowerCase()
                  + " kỳ " + hd.getKy() + ". Hãy sửa hóa đơn cũ thay vì thêm mới.");
        }
        hoaDonDAO.insert(hd);
    }

    public void capNhatHoaDon(HoaDonDichVu hd) throws SQLException {
        kiemTraHoaDon(hd, LocalDate.now());
        if (hoaDonDAO.trung(hd.getHoKhauId(), hd.getLoai(), hd.getKy(), hd.getId())) {
            throw new IllegalArgumentException(
                    "Hộ này đã có hóa đơn " + hd.getTenLoai().toLowerCase()
                  + " kỳ " + hd.getKy());
        }
        hoaDonDAO.update(hd);
    }

    public void xoaHoaDon(int id) throws SQLException {
        hoaDonDAO.delete(id);
    }

    public static void kiemTraHoaDon(HoaDonDichVu hd, LocalDate homNay) {
        if (hd.getHoKhauId() <= 0) {
            throw new IllegalArgumentException("Chưa chọn hộ gia đình");
        }
        if (!HoaDonDichVu.DIEN.equals(hd.getLoai())
                && !HoaDonDichVu.NUOC.equals(hd.getLoai())
                && !HoaDonDichVu.INTERNET.equals(hd.getLoai())) {
            throw new IllegalArgumentException("Loại hóa đơn không hợp lệ");
        }
        String ky = hd.getKy() == null ? "" : hd.getKy().trim();
        if (!hopLeKy(ky)) {
            throw new IllegalArgumentException(
                    "Kỳ phải có dạng năm-tháng, ví dụ 2026-09");
        }
        hd.setKy(ky);
        if (hd.getSoTien() == null || hd.getSoTien().signum() <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        }
        if (hd.getNgayThongBao() == null) {
            throw new IllegalArgumentException("Chưa nhập ngày thông báo");
        }
        if (hd.getNgayThongBao().isAfter(homNay)) {
            throw new IllegalArgumentException(
                    "Ngày thông báo không được ở tương lai");
        }
    }

    public static boolean hopLeKy(String ky) {
        return ky != null && KY.matcher(ky).matches();
    }
}
