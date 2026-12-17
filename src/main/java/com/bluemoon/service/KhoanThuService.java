package com.bluemoon.service;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.dao.HoKhauDAO;
import com.bluemoon.dao.KhoanThuDAO;
import com.bluemoon.dao.PhaiThuDAO;
import com.bluemoon.model.HoKhau;
import com.bluemoon.model.KhoanThu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Luong 2: tao khoan thu va phat sinh danh sach phai nop.
 *
 * Day la luong kho nhat ve nghiep vu: mot thao tac cua nguoi dung sinh ra hang
 * tram ban ghi, va tat ca phai thanh cong hoac khong gi ca.
 */
public class KhoanThuService {

    private final KhoanThuDAO khoanThuDAO = new KhoanThuDAO();
    private final PhaiThuDAO phaiThuDAO   = new PhaiThuDAO();
    private final HoKhauDAO  hoKhauDAO    = new HoKhauDAO();

    /** Ket qua cua mot lan tao khoan thu, de man hinh bao lai cho nguoi dung. */
    public record KetQuaTao(int khoanThuId, int soHoPhatSinh, BigDecimal tongDuKien) {
    }

    /**
     * Tao khoan thu, dong thoi phat sinh danh sach phai nop cho tung ho.
     *
     * Toan bo nam trong mot transaction. Neu chen duoc khoan thu roi chet giua
     * chung luc sinh dong phai thu, se co mot khoan thu khong ai no - du lieu
     * hong va rat kho phat hien ve sau.
     */
    public KetQuaTao taoKhoanThu(KhoanThu kt) throws SQLException {
        kiemTraHopLe(kt);

        Connection c = null;
        try {
            c = DatabaseConnection.getConnection();
            c.setAutoCommit(false);

            if (khoanThuDAO.trungTenTrongKy(c, kt.getTenKhoanThu(), kt.getKyThu(), 0)) {
                throw new IllegalArgumentException(
                        "Kỳ " + kt.getKyThu() + " đã có khoản thu tên \""
                      + kt.getTenKhoanThu() + "\"");
            }

            int khoanThuId = khoanThuDAO.insert(c, kt);

            int soHo = 0;
            BigDecimal tongDuKien = BigDecimal.ZERO;

            // Chi khoan bat buoc moi sinh nghia vu nop. Khoan tu nguyen de ho tu
            // quyet muc dong, he thong khong biet truoc con so nen khong sinh dong
            // nao; tien chi xuat hien khi ho thuc su nop.
            if (kt.laBatBuoc()) {
                List<HoKhau> dsHo = hoCanPhatSinh(c, kt);
                soHo = phaiThuDAO.phatSinhHangLoat(c, khoanThuId, dsHo,
                        ho -> tinhSoTien(kt, ho));
                for (HoKhau ho : dsHo) {
                    tongDuKien = tongDuKien.add(tinhSoTien(kt, ho));
                }
            }

            c.commit();
            return new KetQuaTao(khoanThuId, soHo, tongDuKien);

        } catch (SQLException | RuntimeException ex) {
            if (c != null) {
                c.rollback();
            }
            throw ex;
        } finally {
            if (c != null) {
                c.setAutoCommit(true);
                c.close();
            }
        }
    }

    /**
     * Cong thuc tinh so tien mot ho phai nop cho mot khoan thu.
     *
     * Day la trai tim cua nghiep vu thu phi. Tach thanh ham tinh (static, khong
     * cham CSDL) de kiem thu duoc truc tiep va de doc khi bao ve.
     *
     * Lam tron ve don vi dong: tien Viet Nam khong dung phan le, va cot trong
     * CSDL chi giu 2 chu so thap phan nen phai chot lam tron o day thay vi de
     * MySQL tu cat.
     */
    public static BigDecimal tinhSoTien(KhoanThu kt, HoKhau ho) {
        BigDecimal donGia = kt.getDonGia() == null ? BigDecimal.ZERO : kt.getDonGia();

        BigDecimal ketQua = switch (kt.getCachTinh()) {
            case KhoanThu.THEO_DIEN_TICH -> {
                if (ho.getDienTich() == null) {
                    throw new IllegalStateException(
                            "Căn hộ " + ho.getSoCanHo() + " chưa khai diện tích");
                }
                yield ho.getDienTich().multiply(donGia);
            }
            case KhoanThu.THEO_SO_LUONG ->
                    donGia.multiply(BigDecimal.valueOf(ho.getSoLuongTinhPhi()));
            case KhoanThu.SO_TIEN_CO_DINH ->
                    donGia;
            default -> throw new IllegalStateException(
                    "Cách tính không hợp lệ: " + kt.getCachTinh());
        };

        return ketQua.setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Sua khoan thu.
     *
     * Chi cho sua khi chua co ho nao nop. Da phat sinh giao dich ma sua don gia
     * thi so sach da thu se sai lech, va khong con doi chieu duoc voi bien lai
     * da phat cho cu dan.
     */
    public void capNhat(KhoanThu kt) throws SQLException {
        kiemTraHopLe(kt);

        int soPhieu = khoanThuDAO.demPhieuThu(kt.getId());
        if (soPhieu > 0) {
            throw new IllegalArgumentException(
                    "Khoản thu đã có " + soPhieu
                  + " phiếu thu, không thể sửa. "
                  + "Nếu cần điều chỉnh, hãy tạo khoản thu bổ sung ở kỳ sau.");
        }

        // Chua ai nop nen phat sinh lai toan bo phai thu theo don gia, cach
        // tinh va loai moi. Truoc day chi sua dong khoan_thu, so phai nop cua
        // tung ho van giu gia cu (BUG-03).
        Connection c = null;
        try {
            c = DatabaseConnection.getConnection();
            c.setAutoCommit(false);

            if (khoanThuDAO.trungTenTrongKy(c, kt.getTenKhoanThu(), kt.getKyThu(), kt.getId())) {
                throw new IllegalArgumentException(
                        "Kỳ " + kt.getKyThu() + " đã có khoản thu tên \""
                      + kt.getTenKhoanThu() + "\"");
            }
            khoanThuDAO.update(c, kt);
            phaiThuDAO.xoaTheoKhoanThu(c, kt.getId());
            if (kt.laBatBuoc()) {
                List<HoKhau> dsHo = hoCanPhatSinh(c, kt);
                phaiThuDAO.phatSinhHangLoat(c, kt.getId(), dsHo,
                        ho -> tinhSoTien(kt, ho));
            }
            c.commit();
        } catch (SQLException | RuntimeException ex) {
            if (c != null) {
                c.rollback();
            }
            throw ex;
        } finally {
            if (c != null) {
                c.setAutoCommit(true);
                c.close();
            }
        }
    }

    /** Dong khoan thu: khong nhan them tien nua, van giu nguyen so lieu. */
    public void dongKhoanThu(int khoanThuId) throws SQLException {
        khoanThuDAO.capNhatTrangThai(khoanThuId, KhoanThu.DA_DONG);
    }

    /** Mo lai khoan thu da dong de tiep tuc thu. */
    public void moLaiKhoanThu(int khoanThuId) throws SQLException {
        khoanThuDAO.capNhatTrangThai(khoanThuId, KhoanThu.DANG_THU);
    }

    /**
     * Danh sach ho can sinh dong phai thu cho mot khoan bat buoc.
     *
     * Bo qua ho co so tien bang 0 (vi du ho khong co xe voi phi gui xe theo so
     * luong). Truoc day cac ho nay van co dong 0 d o trang thai CHUA_NOP va
     * hien trong danh sach "ho chua nop" (BUG-05).
     */
    private List<HoKhau> hoCanPhatSinh(Connection c, KhoanThu kt) throws SQLException {
        List<HoKhau> dsHo = hoKhauDAO.findDangO(c, kt.getDoiTuong());
        kiemTraDuLieuHo(kt, dsHo);
        List<HoKhau> canNop = new ArrayList<>();
        for (HoKhau ho : dsHo) {
            if (tinhSoTien(kt, ho).signum() > 0) {
                canNop.add(ho);
            }
        }
        if (canNop.isEmpty()) {
            throw new IllegalStateException(
                    "Không hộ nào phải nộp khoản này (ví dụ chưa hộ nào đăng ký loại xe đã chọn)");
        }
        return canNop;
    }

    public void xoa(int khoanThuId) throws SQLException {
        int soPhieu = khoanThuDAO.demPhieuThu(khoanThuId);
        if (soPhieu > 0) {
            throw new IllegalArgumentException(
                    "Khoản thu đã có " + soPhieu
                  + " phiếu thu, không thể xoá");
        }
        khoanThuDAO.delete(khoanThuId);
    }

    public List<KhoanThu> layDanhSach() throws SQLException {
        return khoanThuDAO.findAll();
    }

    public List<KhoanThu> layTheoKy(String kyThu) throws SQLException {
        return khoanThuDAO.findByKy(kyThu);
    }

    public List<String> layDanhSachKy() throws SQLException {
        return khoanThuDAO.layDanhSachKy();
    }

    /** So ho da phat sinh nghia vu cho khoan thu nay. */
    public int demHoPhatSinh(int khoanThuId) throws SQLException {
        return phaiThuDAO.demTheoKhoanThu(khoanThuId);
    }

    // ------------------------- Kiem tra hop le -------------------------

    /**
     * Kiem tra du lieu nhap. Tach rieng va dung static de viet duoc bo kiem thu
     * khong can co so du lieu.
     */
    public static void kiemTraHopLe(KhoanThu kt) {
        if (kt.getTenKhoanThu() == null || kt.getTenKhoanThu().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập tên khoản thu");
        }
        if (kt.getKyThu() == null || kt.getKyThu().isBlank()) {
            throw new IllegalArgumentException(
                    "Chưa nhập kỳ thu, ví dụ 2026-09");
        }
        if (kt.getNgayBatDau() == null || kt.getHanNop() == null) {
            throw new IllegalArgumentException(
                    "Chưa nhập ngày bắt đầu hoặc hạn nộp");
        }
        if (kt.getHanNop().isBefore(kt.getNgayBatDau())) {
            throw new IllegalArgumentException(
                    "Hạn nộp không được trước ngày bắt đầu");
        }
        if (kt.getDonGia() == null || kt.getDonGia().signum() < 0) {
            throw new IllegalArgumentException("Đơn giá không được âm");
        }
        if (kt.laBatBuoc() && kt.getDonGia().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Khoản bắt buộc phải có đơn giá lớn hơn 0");
        }
        if (KhoanThu.THEO_SO_LUONG.equals(kt.getCachTinh())
                && (kt.getDoiTuong() == null || kt.getDoiTuong().isBlank())) {
            throw new IllegalArgumentException(
                    "Cách tính theo số lượng phải chọn loại xe");
        }
    }

    /** Dung lai va bao ro neu co ho thieu du lieu de tinh phi. */
    private void kiemTraDuLieuHo(KhoanThu kt, List<HoKhau> dsHo) {
        if (dsHo.isEmpty()) {
            throw new IllegalStateException(
                    "Chưa có hộ gia đình nào đang ở, không phát sinh được");
        }
        if (!KhoanThu.THEO_DIEN_TICH.equals(kt.getCachTinh())) {
            return;
        }
        List<String> thieu = new ArrayList<>();
        for (HoKhau ho : dsHo) {
            if (ho.getDienTich() == null || ho.getDienTich().signum() <= 0) {
                thieu.add(ho.getSoCanHo());
            }
        }
        if (!thieu.isEmpty()) {
            throw new IllegalStateException(
                    "Các căn hộ sau chưa khai diện tích: "
                  + String.join(", ", thieu));
        }
    }

    /** Ky thu cua thang hien tai, dang 2026-09. Dung dien san vao form. */
    public static String kyThuHienTai() {
        LocalDate homNay = LocalDate.now();
        return String.format("%04d-%02d", homNay.getYear(), homNay.getMonthValue());
    }
}
