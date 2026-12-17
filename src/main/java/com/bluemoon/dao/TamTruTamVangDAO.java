package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.TamTru;
import com.bluemoon.model.TamVang;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy cap hai bang tam_tru va tam_vang.
 *
 * Gop chung mot lop vi hai bang nay nho, luon dung canh nhau tren cung mot man
 * hinh va khong co nghiep vu rieng.
 */
public class TamTruTamVangDAO {

    // ----------------------------- TAM TRU -----------------------------

    private static final String CHON_TAM_TRU = """
            SELECT tt.id, tt.ho_ten, tt.cccd, tt.ho_khau_id,
                   tt.tu_ngay, tt.den_ngay, tt.ly_do,
                   hk.ma_ho_khau, ch.so_can_ho
            FROM tam_tru tt
            JOIN ho_khau hk ON hk.id = tt.ho_khau_id
            JOIN can_ho ch  ON ch.id = hk.can_ho_id
            """;

    public List<TamTru> findAllTamTru() throws SQLException {
        String sql = CHON_TAM_TRU + " ORDER BY tt.den_ngay DESC";
        List<TamTru> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapTamTru(rs));
            }
        }
        return ds;
    }

    public int insertTamTru(TamTru tt) throws SQLException {
        String sql = """
                INSERT INTO tam_tru (ho_ten, cccd, ho_khau_id,
                                     tu_ngay, den_ngay, ly_do)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tt.getHoTen());
            ps.setString(2, tt.getCccd());
            ps.setInt(3, tt.getHoKhauId());
            DaoUtil.setNgay(ps, 4, tt.getTuNgay());
            DaoUtil.setNgay(ps, 5, tt.getDenNgay());
            ps.setString(6, tt.getLyDo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tt.setId(rs.getInt(1));
                }
            }
            return tt.getId();
        }
    }

    public void deleteTamTru(int id) throws SQLException {
        xoa("DELETE FROM tam_tru WHERE id = ?", id);
    }

    // ---------------------------- TAM VANG -----------------------------

    private static final String CHON_TAM_VANG = """
            SELECT tv.id, tv.nhan_khau_id, tv.tu_ngay, tv.den_ngay,
                   tv.noi_den, tv.ly_do,
                   nk.ho_ten AS ten_nhan_khau, ch.so_can_ho
            FROM tam_vang tv
            JOIN nhan_khau nk ON nk.id = tv.nhan_khau_id
            LEFT JOIN ho_khau hk ON hk.id = nk.ho_khau_id
            LEFT JOIN can_ho ch  ON ch.id = hk.can_ho_id
            """;

    public List<TamVang> findAllTamVang() throws SQLException {
        String sql = CHON_TAM_VANG + " ORDER BY tv.den_ngay DESC";
        List<TamVang> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapTamVang(rs));
            }
        }
        return ds;
    }

    public int insertTamVang(TamVang tv) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return insertTamVang(c, tv);
        }
    }

    /** Chen trong transaction cua nguoi goi. */
    public int insertTamVang(Connection c, TamVang tv) throws SQLException {
        String sql = """
                INSERT INTO tam_vang (nhan_khau_id, tu_ngay, den_ngay,
                                      noi_den, ly_do)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tv.getNhanKhauId());
            DaoUtil.setNgay(ps, 2, tv.getTuNgay());
            DaoUtil.setNgay(ps, 3, tv.getDenNgay());
            ps.setString(4, tv.getNoiDen());
            ps.setString(5, tv.getLyDo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tv.setId(rs.getInt(1));
                }
            }
            return tv.getId();
        }
    }

    /** nhan_khau_id cua mot ban ghi tam vang, null neu khong ton tai. */
    public Integer findNhanKhauIdCuaTamVang(Connection c, int id) throws SQLException {
        String sql = "SELECT nhan_khau_id FROM tam_vang WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public void deleteTamVang(int id) throws SQLException {
        xoa("DELETE FROM tam_vang WHERE id = ?", id);
    }

    public void deleteTamVang(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM tam_vang WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ----------------------------- CHUNG -------------------------------

    private void xoa(String sql, int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private TamTru mapTamTru(ResultSet rs) throws SQLException {
        TamTru tt = new TamTru();
        tt.setId(rs.getInt("id"));
        tt.setHoTen(rs.getString("ho_ten"));
        tt.setCccd(rs.getString("cccd"));
        tt.setHoKhauId(rs.getInt("ho_khau_id"));
        tt.setTuNgay(DaoUtil.toLocalDate(rs.getDate("tu_ngay")));
        tt.setDenNgay(DaoUtil.toLocalDate(rs.getDate("den_ngay")));
        tt.setLyDo(rs.getString("ly_do"));
        tt.setMaHoKhau(rs.getString("ma_ho_khau"));
        tt.setSoCanHo(rs.getString("so_can_ho"));
        return tt;
    }

    private TamVang mapTamVang(ResultSet rs) throws SQLException {
        TamVang tv = new TamVang();
        tv.setId(rs.getInt("id"));
        tv.setNhanKhauId(rs.getInt("nhan_khau_id"));
        tv.setTuNgay(DaoUtil.toLocalDate(rs.getDate("tu_ngay")));
        tv.setDenNgay(DaoUtil.toLocalDate(rs.getDate("den_ngay")));
        tv.setNoiDen(rs.getString("noi_den"));
        tv.setLyDo(rs.getString("ly_do"));
        tv.setTenNhanKhau(rs.getString("ten_nhan_khau"));
        tv.setSoCanHo(rs.getString("so_can_ho"));
        return tv;
    }
}
