package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.HoaDonDichVu;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Truy cap bang hoa_don_dich_vu (dien, nuoc, internet thu ho). */
public class HoaDonDichVuDAO {

    private static final String CHON = """
            SELECT hd.id, hd.ho_khau_id, hd.loai, hd.ky, hd.so_tien,
                   hd.ngay_thong_bao, hk.ma_ho_khau, ch.so_can_ho
            FROM hoa_don_dich_vu hd
            JOIN ho_khau hk ON hk.id = hd.ho_khau_id
            JOIN can_ho ch  ON ch.id = hk.can_ho_id
            """;

    private static final String SAP_XEP =
            " ORDER BY hd.ky DESC, ch.tang, ch.so_can_ho, hd.loai";

    public List<HoaDonDichVu> findAll() throws SQLException {
        return truyVan(CHON + SAP_XEP);
    }

    public List<HoaDonDichVu> findByKy(String ky) throws SQLException {
        return truyVan(CHON + " WHERE hd.ky = ?" + SAP_XEP, ky);
    }

    /** Cac ky da co hoa don, moi nhat truoc. Dung cho o chon ky. */
    public List<String> findDanhSachKy() throws SQLException {
        String sql = "SELECT DISTINCT ky FROM hoa_don_dich_vu ORDER BY ky DESC";
        List<String> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(rs.getString(1));
            }
        }
        return ds;
    }

    /**
     * Tong tien theo tung loai trong mot ky, giu thu tu Dien, Nuoc, Internet.
     * Loai chua co hoa don nao van co mat voi gia tri 0.
     */
    public Map<String, BigDecimal> tongTheoLoai(String ky) throws SQLException {
        Map<String, BigDecimal> tong = new LinkedHashMap<>();
        tong.put(HoaDonDichVu.DIEN, BigDecimal.ZERO);
        tong.put(HoaDonDichVu.NUOC, BigDecimal.ZERO);
        tong.put(HoaDonDichVu.INTERNET, BigDecimal.ZERO);

        String sql = """
                SELECT loai, SUM(so_tien) AS tong
                FROM hoa_don_dich_vu WHERE ky = ?
                GROUP BY loai
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ky);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tong.put(rs.getString("loai"), rs.getBigDecimal("tong"));
                }
            }
        }
        return tong;
    }

    public int insert(HoaDonDichVu hd) throws SQLException {
        String sql = """
                INSERT INTO hoa_don_dich_vu (ho_khau_id, loai, ky, so_tien,
                                             ngay_thong_bao)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hd.getHoKhauId());
            ps.setString(2, hd.getLoai());
            ps.setString(3, hd.getKy());
            ps.setBigDecimal(4, hd.getSoTien());
            DaoUtil.setNgay(ps, 5, hd.getNgayThongBao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    hd.setId(rs.getInt(1));
                }
            }
            return hd.getId();
        }
    }

    public void update(HoaDonDichVu hd) throws SQLException {
        String sql = """
                UPDATE hoa_don_dich_vu
                SET ho_khau_id = ?, loai = ?, ky = ?, so_tien = ?,
                    ngay_thong_bao = ?
                WHERE id = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hd.getHoKhauId());
            ps.setString(2, hd.getLoai());
            ps.setString(3, hd.getKy());
            ps.setBigDecimal(4, hd.getSoTien());
            DaoUtil.setNgay(ps, 5, hd.getNgayThongBao());
            ps.setInt(6, hd.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement("DELETE FROM hoa_don_dich_vu WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Ho nay da co hoa don cung loai trong ky chua. boQuaId = id dang sua. */
    public boolean trung(int hoKhauId, String loai, String ky, int boQuaId)
            throws SQLException {
        String sql = """
                SELECT 1 FROM hoa_don_dich_vu
                WHERE ho_khau_id = ? AND loai = ? AND ky = ? AND id <> ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hoKhauId);
            ps.setString(2, loai);
            ps.setString(3, ky);
            ps.setInt(4, boQuaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ----------------------------- Noi bo ------------------------------

    private List<HoaDonDichVu> truyVan(String sql, Object... thamSo)
            throws SQLException {
        List<HoaDonDichVu> ds = new ArrayList<>();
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

    private HoaDonDichVu map(ResultSet rs) throws SQLException {
        HoaDonDichVu hd = new HoaDonDichVu();
        hd.setId(rs.getInt("id"));
        hd.setHoKhauId(rs.getInt("ho_khau_id"));
        hd.setLoai(rs.getString("loai"));
        hd.setKy(rs.getString("ky"));
        hd.setSoTien(rs.getBigDecimal("so_tien"));
        hd.setNgayThongBao(DaoUtil.toLocalDate(rs.getDate("ngay_thong_bao")));
        hd.setMaHoKhau(rs.getString("ma_ho_khau"));
        hd.setSoCanHo(rs.getString("so_can_ho"));
        return hd;
    }
}
