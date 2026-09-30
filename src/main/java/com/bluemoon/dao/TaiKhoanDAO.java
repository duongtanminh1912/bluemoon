package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.TaiKhoan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang tai_khoan. */
public class TaiKhoanDAO {

    private static final String CHON = """
            SELECT id, ten_dang_nhap, mat_khau_hash, ho_ten, so_dien_thoai,
                   email, vai_tro, trang_thai, ngay_tao
            FROM tai_khoan
            """;

    public TaiKhoan findByTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = CHON + " WHERE ten_dang_nhap = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public TaiKhoan findById(int id) throws SQLException {
        String sql = CHON + " WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<TaiKhoan> findAll() throws SQLException {
        String sql = CHON + " ORDER BY vai_tro, ho_ten";
        List<TaiKhoan> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(map(rs));
            }
        }
        return ds;
    }

    public int insert(TaiKhoan tk) throws SQLException {
        String sql = """
                INSERT INTO tai_khoan
                    (ten_dang_nhap, mat_khau_hash, ho_ten, so_dien_thoai,
                     email, vai_tro, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tk.getTenDangNhap());
            ps.setString(2, tk.getMatKhauHash());
            ps.setString(3, tk.getHoTen());
            ps.setString(4, tk.getSoDienThoai());
            ps.setString(5, tk.getEmail());
            ps.setString(6, tk.getVaiTro());
            ps.setBoolean(7, tk.isHoatDong());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tk.setId(rs.getInt(1));
                }
            }
            return tk.getId();
        }
    }

    /** Cap nhat thong tin ca nhan. Khong dung cho mat khau. */
    public void update(TaiKhoan tk) throws SQLException {
        String sql = """
                UPDATE tai_khoan
                SET ho_ten = ?, so_dien_thoai = ?, email = ?,
                    vai_tro = ?, trang_thai = ?
                WHERE id = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen());
            ps.setString(2, tk.getSoDienThoai());
            ps.setString(3, tk.getEmail());
            ps.setString(4, tk.getVaiTro());
            ps.setBoolean(5, tk.isHoatDong());
            ps.setInt(6, tk.getId());
            ps.executeUpdate();
        }
    }

    public void updateMatKhau(int id, String matKhauHash) throws SQLException {
        String sql = "UPDATE tai_khoan SET mat_khau_hash = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, matKhauHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Dem so truong ban dang hoat dong, de khong khoa mat nguoi cuoi cung. */
    public int demTruongBanHoatDong() throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM tai_khoan
                WHERE vai_tro = 'TRUONG_BAN' AND trang_thai = 1
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private TaiKhoan map(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setId(rs.getInt("id"));
        tk.setTenDangNhap(rs.getString("ten_dang_nhap"));
        tk.setMatKhauHash(rs.getString("mat_khau_hash"));
        tk.setHoTen(rs.getString("ho_ten"));
        tk.setSoDienThoai(rs.getString("so_dien_thoai"));
        tk.setEmail(rs.getString("email"));
        tk.setVaiTro(rs.getString("vai_tro"));
        tk.setHoatDong(rs.getBoolean("trang_thai"));
        tk.setNgayTao(DaoUtil.toLocalDateTime(rs.getTimestamp("ngay_tao")));
        return tk;
    }
}
