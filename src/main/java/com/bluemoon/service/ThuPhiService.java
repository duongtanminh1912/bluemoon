package com.bluemoon.service;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.dao.KhoanThuDAO;
import com.bluemoon.dao.PhaiThuDAO;
import com.bluemoon.dao.PhieuThuDAO;
import com.bluemoon.model.KhoanThu;
import com.bluemoon.model.PhaiThu;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.util.Session;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Luong 3: ghi nhan nop tien.
 *
 * Mot lan nop cham vao hai bang: chen phieu_thu va cap nhat phai_thu. Hai viec
 * nay luon nam trong mot transaction, khong co ngoai le. Neu tach roi, chi can
 * loi giua chung la so sach lech va khong ai biet lech o dau.
 */
public class ThuPhiService {

    private final PhaiThuDAO  phaiThuDAO  = new PhaiThuDAO();
    private final PhieuThuDAO phieuThuDAO = new PhieuThuDAO();
    private final KhoanThuDAO khoanThuDAO = new KhoanThuDAO();

    /**
     * Ghi nhan mot lan nop cho khoan BAT BUOC.
     *
     * Cho phep nop thieu: he thong cong don so da nop va tu tinh lai trang thai,
     * dung voi thuc te thu quy o chung cu.
     *
     * @return ma phieu thu vua sinh
     */
    public String ghiNhanNop(int phaiThuId, BigDecimal soTien, LocalDate ngayNop,
                             String hinhThuc, String ghiChu) throws SQLException {
        kiemTraSoTien(soTien);
        kiemTraNgayNop(ngayNop);

        Connection c = null;
        try {
            c = DatabaseConnection.getConnection();
            c.setAutoCommit(false);

            // Gianh quyen sinh ma phieu TRUOC khi khoa bat ky dong nao, xem
            // PhieuThuDAO.khoaSinhMa.
            phieuThuDAO.khoaSinhMa(c);

            // Khoa dong phai thu den het transaction. Xem chu thich trong
            // PhaiThuDAO.findByIdForUpdate ve ly do.
            PhaiThu pt = phaiThuDAO.findByIdForUpdate(c, phaiThuId);
            if (pt == null) {
                throw new IllegalArgumentException(
                        "Không tìm thấy khoản phải nộp");
            }
            kiemTraDangThu(c, pt.getKhoanThuId());

            BigDecimal conNo = pt.getConNo();
            if (conNo.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Khoản này đã nộp đủ");
            }
            if (soTien.compareTo(conNo) > 0) {
                throw new IllegalArgumentException(
                        "Số tiền vượt quá số còn nợ ("
                      + CurrencyUtil.tien(conNo) + ")");
            }

            PhieuThu p = new PhieuThu();
            p.setMaPhieu(phieuThuDAO.sinhMaPhieu(c, ngayNop));
            p.setPhaiThuId(pt.getId());
            p.setKhoanThuId(pt.getKhoanThuId());
            p.setHoKhauId(pt.getHoKhauId());
            p.setSoTien(soTien);
            p.setNgayNop(ngayNop);
            p.setHinhThuc(hinhThuc);
            p.setNguoiThuId(Session.getIdNguoiDung());
            p.setGhiChu(ghiChu);
            phieuThuDAO.insert(c, p);

            phaiThuDAO.capNhatDaNop(c, pt.getId(),
                    pt.getSoTienDaNop().add(soTien), pt.getSoTienPhaiNop());

            c.commit();
            return p.getMaPhieu();

        } catch (SQLException | RuntimeException ex) {
            if (c != null) {
                c.rollback();
            }
            throw ex;
        } finally {
            if (c != null) {
                phieuThuDAO.moKhoaSinhMa(c);
                c.setAutoCommit(true);
                c.close();
            }
        }
    }

    /**
     * Ghi nhan mot khoan dong gop TU NGUYEN.
     *
     * Khong co dong phai_thu nao de doi chieu, nen bo qua buoc kiem tra so con
     * no: ho dong bao nhieu ghi bay nhieu.
     */
    public String ghiNhanDongGop(int khoanThuId, int hoKhauId, BigDecimal soTien,
                                 LocalDate ngayNop, String hinhThuc, String ghiChu)
            throws SQLException {
        kiemTraSoTien(soTien);
        kiemTraNgayNop(ngayNop);

        Connection c = null;
        try {
            c = DatabaseConnection.getConnection();
            c.setAutoCommit(false);
            phieuThuDAO.khoaSinhMa(c);
            kiemTraDangThu(c, khoanThuId);

            PhieuThu p = new PhieuThu();
            p.setMaPhieu(phieuThuDAO.sinhMaPhieu(c, ngayNop));
            p.setPhaiThuId(null);          // khoan tu nguyen khong co nghia vu
            p.setKhoanThuId(khoanThuId);
            p.setHoKhauId(hoKhauId);
            p.setSoTien(soTien);
            p.setNgayNop(ngayNop);
            p.setHinhThuc(hinhThuc);
            p.setNguoiThuId(Session.getIdNguoiDung());
            p.setGhiChu(ghiChu);
            phieuThuDAO.insert(c, p);

            c.commit();
            return p.getMaPhieu();

        } catch (SQLException | RuntimeException ex) {
            if (c != null) {
                c.rollback();
            }
            throw ex;
        } finally {
            if (c != null) {
                phieuThuDAO.moKhoaSinhMa(c);
                c.setAutoCommit(true);
                c.close();
            }
        }
    }

    /**
     * Huy mot phieu thu.
     *
     * Khong xoa cung: danh dau da_huy roi tru so tien do khoi so da nop va tinh
     * lai trang thai, van trong mot transaction. Nho vay so sach giu du vet cho
     * moi thao tac, dung yeu cau phi chuc nang cua de bai.
     */
    public void huyPhieu(int phieuThuId, String lyDo) throws SQLException {
        if (lyDo == null || lyDo.isBlank()) {
            throw new IllegalArgumentException("Phải nhập lý do huỷ");
        }

        Connection c = null;
        try {
            c = DatabaseConnection.getConnection();
            c.setAutoCommit(false);

            // Doc va khoa phieu TRONG transaction: hai nguoi huy cung luc thi
            // nguoi thu hai doi, roi thay da_huy = 1 va dung lai (BUG-02).
            PhieuThu p = phieuThuDAO.findByIdForUpdate(c, phieuThuId);
            if (p == null) {
                throw new IllegalArgumentException("Không tìm thấy phiếu thu");
            }
            if (p.isDaHuy()) {
                throw new IllegalArgumentException("Phiếu thu này đã bị huỷ");
            }

            phieuThuDAO.danhDauHuy(c, phieuThuId, lyDo.trim(),
                    Session.getIdNguoiDung());

            // Khoan tu nguyen khong co dong phai thu nen khong phai tru gi
            if (p.getPhaiThuId() != null) {
                PhaiThu pt = phaiThuDAO.findByIdForUpdate(c, p.getPhaiThuId());
                if (pt != null) {
                    BigDecimal conLai = pt.getSoTienDaNop().subtract(p.getSoTien());
                    if (conLai.signum() < 0) {
                        conLai = BigDecimal.ZERO;
                    }
                    phaiThuDAO.capNhatDaNop(c, pt.getId(), conLai,
                            pt.getSoTienPhaiNop());
                }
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

    /** Khoan thu da dong thi khong nhan them tien. */
    private void kiemTraDangThu(Connection c, int khoanThuId) throws SQLException {
        String trangThai = khoanThuDAO.layTrangThai(c, khoanThuId);
        if (trangThai == null) {
            throw new IllegalArgumentException("Không tìm thấy khoản thu");
        }
        if (KhoanThu.DA_DONG.equals(trangThai)) {
            throw new IllegalArgumentException(
                    "Khoản thu này đã đóng, không nhận thêm tiền. "
                  + "Mở lại khoản thu ở tab Khoản thu nếu cần.");
        }
    }

    public List<PhaiThu> layCongNoConLai(int hoKhauId) throws SQLException {
        return phaiThuDAO.findConNoTheoHo(hoKhauId);
    }

    public List<PhaiThu> layToanBoCongNo(int hoKhauId) throws SQLException {
        return phaiThuDAO.findTatCaTheoHo(hoKhauId);
    }

    public List<PhieuThu> layLichSuNop(int hoKhauId) throws SQLException {
        return phieuThuDAO.findByHoKhau(hoKhauId);
    }

    public List<PhieuThu> laySoQuy(LocalDate tuNgay, LocalDate denNgay)
            throws SQLException {
        return phieuThuDAO.findTheoKhoang(tuNgay, denNgay);
    }

    public PhieuThu layPhieu(int phieuThuId) throws SQLException {
        return phieuThuDAO.findById(phieuThuId);
    }

    // ------------------------- Kiem tra hop le -------------------------

    private void kiemTraSoTien(BigDecimal soTien) {
        if (soTien == null || soTien.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Số tiền phải lớn hơn 0");
        }
    }

    private void kiemTraNgayNop(LocalDate ngayNop) {
        if (ngayNop == null) {
            throw new IllegalArgumentException("Chưa chọn ngày nộp");
        }
        if (ngayNop.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ngày nộp không được ở tương lai");
        }
    }
}
