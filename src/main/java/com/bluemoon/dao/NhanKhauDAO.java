package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.NhanKhau;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang nhan_khau. */
public class NhanKhauDAO {

    private static final String CHON = """
            SELECT nk.id, nk.ho_ten, nk.ngay_sinh, nk.gioi_tinh, nk.cccd,
                   nk.so_dien_thoai, nk.ho_khau_id, nk.quan_he_chu_ho,
                   nk.ngay_them, nk.trang_thai,
                   hk.ma_ho_khau, ch.so_can_ho
            FROM nhan_khau nk
            LEFT JOIN ho_khau hk ON hk.id = nk.ho_khau_id
            LEFT JOIN can_ho ch  ON ch.id = hk.can_ho_id
            """;

    public List<NhanKhau> findAll() throws SQLException {
        return truyVan(CHON + " ORDER BY ch.so_can_ho, nk.ho_ten");
    }

    public List<NhanKhau> findByHoKhau(int hoKhauId) throws SQLException {
        String sql = CHON + " WHERE nk.ho_khau_id = ? ORDER BY nk.ngay_sinh";
        List<NhanKhau> ds = new ArrayList<>();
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

    public NhanKhau findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(CHON + " WHERE nk.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Tim theo ho ten, CCCD hoac so can ho. */
    public List<NhanKhau> timKiem(String tuKhoa) throws SQLException {
        String sql = CHON + """
                 WHERE nk.ho_ten LIKE ?
                    OR nk.cccd LIKE ?
                    OR ch.so_can_ho LIKE ?
                 ORDER BY ch.so_can_ho, nk.ho_ten
                """;
        String mau = "%" + tuKhoa + "%";
        List<NhanKhau> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mau);
            ps.setString(2, mau);
            ps.setString(3, mau);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    public int insert(NhanKhau nk) throws SQLException {
        String sql = """
                INSERT INTO nhan_khau
                    (ho_ten, ngay_sinh, gioi_tinh, cccd, so_dien_thoai,
                     ho_khau_id, quan_he_chu_ho, ngay_them, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ganThamSo(ps, nk);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    nk.setId(rs.getInt(1));
                }
            }
            return nk.getId();
        }
    }

    public void update(NhanKhau nk) throws SQLException {
        String sql = """
                UPDATE nhan_khau
                SET ho_ten = ?, ngay_sinh = ?, gioi_tinh = ?, cccd = ?,
                    so_dien_thoai = ?, ho_khau_id = ?, quan_he_chu_ho = ?,
                    ngay_them = ?, trang_thai = ?
                WHERE id = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, nk);
            ps.setInt(10, nk.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement("DELETE FROM nhan_khau WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Doi trang thai trong transaction cua nguoi goi. */
    public void capNhatTrangThai(Connection c, int id, String trangThai)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE nhan_khau SET trang_thai = ? WHERE id = ?")) {
            ps.setString(1, trangThai);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Doi trang thai chi khi nguoi do dang o trang thai tuTrangThai. Mot lenh
     * UPDATE duy nhat nen khong can doc truoc roi ghi sau.
     */
    public void capNhatTrangThaiNeu(Connection c, int id, String tuTrangThai,
                                    String sangTrangThai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE nhan_khau SET trang_thai = ? WHERE id = ? AND trang_thai = ?")) {
            ps.setString(1, sangTrangThai);
            ps.setInt(2, id);
            ps.setString(3, tuTrangThai);
            ps.executeUpdate();
        }
    }

    /** Chuyen nguoi sang ho khac (tach ho, chuyen den). */
    public void capNhatHoKhau(Connection c, int id, int hoKhauId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE nhan_khau SET ho_khau_id = ? WHERE id = ?")) {
            ps.setInt(1, hoKhauId);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Doi trang thai, dung khi ghi nhan bien dong chuyen di hoac tu. */
    public void capNhatTrangThai(int id, String trangThai) throws SQLException {
        String sql = "UPDATE nhan_khau SET trang_thai = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Nguoi nay co dang la chu ho o dau khong. */
    public boolean dangLaChuHo(int nhanKhauId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ho_khau WHERE chu_ho_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean trungCccd(String cccd, int boQuaId) throws SQLException {
        if (cccd == null || cccd.isBlank()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM nhan_khau WHERE cccd = ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cccd);
            ps.setInt(2, boQuaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void ganThamSo(PreparedStatement ps, NhanKhau nk) throws SQLException {
        ps.setString(1, nk.getHoTen());
        DaoUtil.setNgay(ps, 2, nk.getNgaySinh());
        ps.setString(3, nk.getGioiTinh());
        ps.setString(4, (nk.getCccd() == null || nk.getCccd().isBlank())
                        ? null : nk.getCccd());
        ps.setString(5, nk.getSoDienThoai());
        DaoUtil.setInt(ps, 6, nk.getHoKhauId());
        ps.setString(7, nk.getQuanHeChuHo());
        DaoUtil.setNgay(ps, 8, nk.getNgayThem());
        ps.setString(9, nk.getTrangThai());
    }

    private List<NhanKhau> truyVan(String sql) throws SQLException {
        List<NhanKhau> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(map(rs));
            }
        }
        return ds;
    }

    private NhanKhau map(ResultSet rs) throws SQLException {
        NhanKhau nk = new NhanKhau();
        nk.setId(rs.getInt("id"));
        nk.setHoTen(rs.getString("ho_ten"));
        nk.setNgaySinh(DaoUtil.toLocalDate(rs.getDate("ngay_sinh")));
        nk.setGioiTinh(rs.getString("gioi_tinh"));
        nk.setCccd(rs.getString("cccd"));
        nk.setSoDienThoai(rs.getString("so_dien_thoai"));
        nk.setHoKhauId(DaoUtil.getInteger(rs, "ho_khau_id"));
        nk.setQuanHeChuHo(rs.getString("quan_he_chu_ho"));
        nk.setNgayThem(DaoUtil.toLocalDate(rs.getDate("ngay_them")));
        nk.setTrangThai(rs.getString("trang_thai"));
        nk.setMaHoKhau(rs.getString("ma_ho_khau"));
        nk.setSoCanHo(rs.getString("so_can_ho"));
        return nk;
    }
}
