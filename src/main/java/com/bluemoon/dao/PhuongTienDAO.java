package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.PhuongTien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang phuong_tien. */
public class PhuongTienDAO {

    private static final String CHON = """
            SELECT pt.id, pt.ho_khau_id, pt.bien_so, pt.loai_xe,
                   pt.ngay_dang_ky, pt.ngay_ngung,
                   hk.ma_ho_khau, ch.so_can_ho
            FROM phuong_tien pt
            JOIN ho_khau hk ON hk.id = pt.ho_khau_id
            JOIN can_ho ch  ON ch.id = hk.can_ho_id
            """;

    /** Xe dang gui len truoc, roi theo can ho. */
    private static final String SAP_XEP =
            " ORDER BY (pt.ngay_ngung IS NOT NULL), ch.tang, ch.so_can_ho, pt.bien_so";

    public List<PhuongTien> findAll() throws SQLException {
        return truyVan(CHON + SAP_XEP);
    }

    /** Tim theo bien so, so can ho hoac ma ho khau. */
    public List<PhuongTien> timKiem(String tuKhoa) throws SQLException {
        String sql = CHON + """
                 WHERE pt.bien_so LIKE ? OR ch.so_can_ho LIKE ?
                    OR hk.ma_ho_khau LIKE ?
                """ + SAP_XEP;
        String mau = "%" + tuKhoa + "%";
        return truyVan(sql, mau, mau, mau);
    }

    public List<PhuongTien> findByHoKhau(int hoKhauId) throws SQLException {
        String sql = CHON + " WHERE pt.ho_khau_id = ?" + SAP_XEP;
        return truyVan(sql, hoKhauId);
    }

    public int insert(PhuongTien pt) throws SQLException {
        String sql = """
                INSERT INTO phuong_tien (ho_khau_id, bien_so, loai_xe,
                                         ngay_dang_ky, ngay_ngung)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pt.getHoKhauId());
            ps.setString(2, pt.getBienSo());
            ps.setString(3, pt.getLoaiXe());
            DaoUtil.setNgay(ps, 4, pt.getNgayDangKy());
            DaoUtil.setNgay(ps, 5, pt.getNgayNgung());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    pt.setId(rs.getInt(1));
                }
            }
            return pt.getId();
        }
    }

    public void update(PhuongTien pt) throws SQLException {
        String sql = """
                UPDATE phuong_tien
                SET ho_khau_id = ?, bien_so = ?, loai_xe = ?,
                    ngay_dang_ky = ?, ngay_ngung = ?
                WHERE id = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pt.getHoKhauId());
            ps.setString(2, pt.getBienSo());
            ps.setString(3, pt.getLoaiXe());
            DaoUtil.setNgay(ps, 4, pt.getNgayDangKy());
            DaoUtil.setNgay(ps, 5, pt.getNgayNgung());
            ps.setInt(6, pt.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement("DELETE FROM phuong_tien WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Bien so da thuoc ve xe khac chua. boQuaId = id xe dang sua, 0 khi them moi. */
    public boolean trungBienSo(String bienSo, int boQuaId) throws SQLException {
        String sql = "SELECT 1 FROM phuong_tien WHERE bien_so = ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bienSo);
            ps.setInt(2, boQuaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ----------------------------- Noi bo ------------------------------

    private List<PhuongTien> truyVan(String sql, Object... thamSo)
            throws SQLException {
        List<PhuongTien> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    private PhuongTien map(ResultSet rs) throws SQLException {
        PhuongTien pt = new PhuongTien();
        pt.setId(rs.getInt("id"));
        pt.setHoKhauId(rs.getInt("ho_khau_id"));
        pt.setBienSo(rs.getString("bien_so"));
        pt.setLoaiXe(rs.getString("loai_xe"));
        pt.setNgayDangKy(DaoUtil.toLocalDate(rs.getDate("ngay_dang_ky")));
        pt.setNgayNgung(DaoUtil.toLocalDate(rs.getDate("ngay_ngung")));
        pt.setMaHoKhau(rs.getString("ma_ho_khau"));
        pt.setSoCanHo(rs.getString("so_can_ho"));
        return pt;
    }
}
