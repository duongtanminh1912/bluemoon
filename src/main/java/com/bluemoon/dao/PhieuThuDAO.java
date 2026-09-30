package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.PhieuThu;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang phieu_thu. */
public class PhieuThuDAO {

    private static final String CHON = """
            SELECT p.id, p.ma_phieu, p.phai_thu_id, p.khoan_thu_id, p.ho_khau_id,
                   p.so_tien, p.ngay_nop, p.hinh_thuc, p.nguoi_thu_id,
                   p.ghi_chu, p.da_huy, p.ngay_tao,
                   kt.ten_khoan_thu, kt.ky_thu,
                   hk.ma_ho_khau, ch.so_can_ho,
                   nk.ho_ten AS ten_chu_ho,
                   tk.ho_ten AS ten_nguoi_thu
            FROM phieu_thu p
            JOIN khoan_thu kt ON kt.id = p.khoan_thu_id
            JOIN ho_khau hk   ON hk.id = p.ho_khau_id
            JOIN can_ho ch    ON ch.id = hk.can_ho_id
            JOIN tai_khoan tk ON tk.id = p.nguoi_thu_id
            LEFT JOIN nhan_khau nk ON nk.id = hk.chu_ho_id
            """;

    /** Chen phieu thu. Nam trong cung transaction voi buoc cap nhat phai_thu. */
    public int insert(Connection c, PhieuThu p) throws SQLException {
        String sql = """
                INSERT INTO phieu_thu
                    (ma_phieu, phai_thu_id, khoan_thu_id, ho_khau_id, so_tien,
                     ngay_nop, hinh_thuc, nguoi_thu_id, ghi_chu)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getMaPhieu());
            DaoUtil.setInt(ps, 2, p.getPhaiThuId());
            ps.setInt(3, p.getKhoanThuId());
            ps.setInt(4, p.getHoKhauId());
            ps.setBigDecimal(5, p.getSoTien());
            DaoUtil.setNgay(ps, 6, p.getNgayNop());
            ps.setString(7, p.getHinhThuc());
            ps.setInt(8, p.getNguoiThuId());
            ps.setString(9, p.getGhiChu());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
            return p.getId();
        }
    }

    /**
     * Sinh ma phieu dang PT202609-0043, danh so lai moi thang.
     *
     * Dem trong cung Connection cua transaction dang mo, nho vay hai phieu tao
     * gan nhau khong nhan cung mot ma.
     */
    public String sinhMaPhieu(Connection c, LocalDate ngayNop) throws SQLException {
        String ky = String.format("%04d%02d",
                ngayNop.getYear(), ngayNop.getMonthValue());
        String sql = """
                SELECT COUNT(*) FROM phieu_thu
                WHERE DATE_FORMAT(ngay_nop, '%Y%m') = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ky);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("PT%s-%04d", ky, rs.getInt(1) + 1);
            }
        }
    }

    public PhieuThu findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(CHON + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<PhieuThu> findByHoKhau(int hoKhauId) throws SQLException {
        String sql = CHON + " WHERE p.ho_khau_id = ? ORDER BY p.ngay_nop DESC, p.id DESC";
        List<PhieuThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hoKhauId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    /** Phieu thu trong mot khoang ngay, dung cho so quy va bao cao. */
    public List<PhieuThu> findTheoKhoang(LocalDate tuNgay, LocalDate denNgay)
            throws SQLException {
        String sql = CHON + """
                 WHERE p.ngay_nop BETWEEN ? AND ?
                 ORDER BY p.ngay_nop DESC, p.id DESC
                """;
        List<PhieuThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            DaoUtil.setNgay(ps, 1, tuNgay);
            DaoUtil.setNgay(ps, 2, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    /**
     * Danh dau huy. Khong dung DELETE: ke toan can doi chieu lai khi co khieu
     * nai, nen moi thao tac phai giu duoc vet.
     */
    public void danhDauHuy(Connection c, int phieuThuId, String lyDo)
            throws SQLException {
        String sql = """
                UPDATE phieu_thu
                SET da_huy = 1,
                    ghi_chu = CONCAT(COALESCE(ghi_chu, ''), ' [HUY] ', ?)
                WHERE id = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, lyDo == null ? "" : lyDo);
            ps.setInt(2, phieuThuId);
            ps.executeUpdate();
        }
    }

    private PhieuThu map(ResultSet rs) throws SQLException {
        PhieuThu p = new PhieuThu();
        p.setId(rs.getInt("id"));
        p.setMaPhieu(rs.getString("ma_phieu"));
        p.setPhaiThuId(DaoUtil.getInteger(rs, "phai_thu_id"));
        p.setKhoanThuId(rs.getInt("khoan_thu_id"));
        p.setHoKhauId(rs.getInt("ho_khau_id"));
        p.setSoTien(rs.getBigDecimal("so_tien"));
        p.setNgayNop(DaoUtil.toLocalDate(rs.getDate("ngay_nop")));
        p.setHinhThuc(rs.getString("hinh_thuc"));
        p.setNguoiThuId(rs.getInt("nguoi_thu_id"));
        p.setGhiChu(rs.getString("ghi_chu"));
        p.setDaHuy(rs.getBoolean("da_huy"));
        p.setNgayTao(DaoUtil.toLocalDateTime(rs.getTimestamp("ngay_tao")));
        p.setTenKhoanThu(rs.getString("ten_khoan_thu"));
        p.setKyThu(rs.getString("ky_thu"));
        p.setMaHoKhau(rs.getString("ma_ho_khau"));
        p.setSoCanHo(rs.getString("so_can_ho"));
        p.setTenChuHo(rs.getString("ten_chu_ho"));
        p.setTenNguoiThu(rs.getString("ten_nguoi_thu"));
        return p;
    }
}
