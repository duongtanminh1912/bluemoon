package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.CanHo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang can_ho. */
public class CanHoDAO {

    private static final String CHON = """
            SELECT id, so_can_ho, tang, dien_tich, loai, trang_thai
            FROM can_ho
            """;

    public List<CanHo> findAll() throws SQLException {
        return truyVan(CHON + " ORDER BY tang, so_can_ho");
    }

    /** Can ho chua co ho nao o, dung khi them ho khau moi. */
    public List<CanHo> findTrong() throws SQLException {
        return truyVan(CHON + " WHERE trang_thai = 'TRONG' ORDER BY tang, so_can_ho");
    }

    public CanHo findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(CHON + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(CanHo ch) throws SQLException {
        String sql = """
                INSERT INTO can_ho (so_can_ho, tang, dien_tich, loai, trang_thai)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ch.getSoCanHo());
            ps.setInt(2, ch.getTang());
            ps.setBigDecimal(3, ch.getDienTich());
            ps.setString(4, ch.getLoai());
            ps.setString(5, ch.getTrangThai());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ch.setId(rs.getInt(1));
                }
            }
            return ch.getId();
        }
    }

    public void update(CanHo ch) throws SQLException {
        String sql = """
                UPDATE can_ho
                SET so_can_ho = ?, tang = ?, dien_tich = ?, loai = ?, trang_thai = ?
                WHERE id = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ch.getSoCanHo());
            ps.setInt(2, ch.getTang());
            ps.setBigDecimal(3, ch.getDienTich());
            ps.setString(4, ch.getLoai());
            ps.setString(5, ch.getTrangThai());
            ps.setInt(6, ch.getId());
            ps.executeUpdate();
        }
    }

    /** Doi trang thai can ho khi ho khau chuyen den hoac chuyen di. */
    static void capNhatTrangThai(Connection c, int canHoId, String trangThai)
            throws SQLException {
        String sql = "UPDATE can_ho SET trang_thai = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, canHoId);
            ps.executeUpdate();
        }
    }

    private List<CanHo> truyVan(String sql) throws SQLException {
        List<CanHo> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(map(rs));
            }
        }
        return ds;
    }

    private CanHo map(ResultSet rs) throws SQLException {
        CanHo ch = new CanHo();
        ch.setId(rs.getInt("id"));
        ch.setSoCanHo(rs.getString("so_can_ho"));
        ch.setTang(rs.getInt("tang"));
        ch.setDienTich(rs.getBigDecimal("dien_tich"));
        ch.setLoai(rs.getString("loai"));
        ch.setTrangThai(rs.getString("trang_thai"));
        return ch;
    }

    /** So can ho da ton tai chua. */
    public boolean trungSoCanHo(String soCanHo) throws SQLException {
        String sql = "SELECT 1 FROM can_ho WHERE so_can_ho = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, soCanHo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
