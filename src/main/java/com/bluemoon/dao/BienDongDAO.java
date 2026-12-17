package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.BienDongNhanKhau;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang bien_dong_nhan_khau. */
public class BienDongDAO {

    private static final String CHON = """
            SELECT bd.id, bd.nhan_khau_id, bd.loai_bien_dong, bd.ngay_bien_dong,
                   bd.ho_khau_cu_id, bd.ho_khau_moi_id, bd.ghi_chu,
                   nk.ho_ten AS ten_nhan_khau
            FROM bien_dong_nhan_khau bd
            JOIN nhan_khau nk ON nk.id = bd.nhan_khau_id
            """;

    public List<BienDongNhanKhau> findAll() throws SQLException {
        return truyVan(CHON + " ORDER BY bd.ngay_bien_dong DESC, bd.id DESC", null);
    }

    public List<BienDongNhanKhau> findByNhanKhau(int nhanKhauId) throws SQLException {
        return truyVan(CHON + " WHERE bd.nhan_khau_id = ?"
                            + " ORDER BY bd.ngay_bien_dong DESC", nhanKhauId);
    }

    public int insert(BienDongNhanKhau bd) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return insert(c, bd);
        }
    }

    /** Chen trong transaction cua nguoi goi. */
    public int insert(Connection c, BienDongNhanKhau bd) throws SQLException {
        String sql = """
                INSERT INTO bien_dong_nhan_khau
                    (nhan_khau_id, loai_bien_dong, ngay_bien_dong,
                     ho_khau_cu_id, ho_khau_moi_id, ghi_chu)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bd.getNhanKhauId());
            ps.setString(2, bd.getLoaiBienDong());
            DaoUtil.setNgay(ps, 3, bd.getNgayBienDong());
            DaoUtil.setInt(ps, 4, bd.getHoKhauCuId());
            DaoUtil.setInt(ps, 5, bd.getHoKhauMoiId());
            ps.setString(6, bd.getGhiChu());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    bd.setId(rs.getInt(1));
                }
            }
            return bd.getId();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM bien_dong_nhan_khau WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private List<BienDongNhanKhau> truyVan(String sql, Integer thamSo)
            throws SQLException {
        List<BienDongNhanKhau> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (thamSo != null) {
                ps.setInt(1, thamSo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    private BienDongNhanKhau map(ResultSet rs) throws SQLException {
        BienDongNhanKhau bd = new BienDongNhanKhau();
        bd.setId(rs.getInt("id"));
        bd.setNhanKhauId(rs.getInt("nhan_khau_id"));
        bd.setLoaiBienDong(rs.getString("loai_bien_dong"));
        bd.setNgayBienDong(DaoUtil.toLocalDate(rs.getDate("ngay_bien_dong")));
        bd.setHoKhauCuId(DaoUtil.getInteger(rs, "ho_khau_cu_id"));
        bd.setHoKhauMoiId(DaoUtil.getInteger(rs, "ho_khau_moi_id"));
        bd.setGhiChu(rs.getString("ghi_chu"));
        bd.setTenNhanKhau(rs.getString("ten_nhan_khau"));
        return bd;
    }
}
