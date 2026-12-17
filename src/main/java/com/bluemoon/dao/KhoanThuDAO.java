package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.KhoanThu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang khoan_thu. */
public class KhoanThuDAO {

    private static final String CHON = """
            SELECT id, ten_khoan_thu, loai, cach_tinh, doi_tuong, don_gia,
                   ky_thu, ngay_bat_dau, han_nop, trang_thai, ghi_chu,
                   nguoi_tao_id, ngay_tao
            FROM khoan_thu
            """;

    public List<KhoanThu> findAll() throws SQLException {
        return truyVan(CHON + " ORDER BY ky_thu DESC, ten_khoan_thu", null);
    }

    public List<KhoanThu> findByKy(String kyThu) throws SQLException {
        return truyVan(CHON + " WHERE ky_thu = ? ORDER BY ten_khoan_thu", kyThu);
    }

    public KhoanThu findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(CHON + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Danh sach ky thu da co, dung do vao o chon tren man hinh thong ke. */
    public List<String> layDanhSachKy() throws SQLException {
        String sql = "SELECT DISTINCT ky_thu FROM khoan_thu ORDER BY ky_thu DESC";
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
     * Chen khoan thu moi.
     *
     * Nhan Connection tu ben ngoai vi thao tac nay nam trong cung transaction
     * voi buoc phat sinh danh sach phai thu.
     */
    public int insert(Connection c, KhoanThu kt) throws SQLException {
        String sql = """
                INSERT INTO khoan_thu
                    (ten_khoan_thu, loai, cach_tinh, doi_tuong, don_gia, ky_thu,
                     ngay_bat_dau, han_nop, trang_thai, ghi_chu, nguoi_tao_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps =
                     c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kt.getTenKhoanThu());
            ps.setString(2, kt.getLoai());
            ps.setString(3, kt.getCachTinh());
            ps.setString(4, kt.getDoiTuong());
            ps.setBigDecimal(5, kt.getDonGia());
            ps.setString(6, kt.getKyThu());
            DaoUtil.setNgay(ps, 7, kt.getNgayBatDau());
            DaoUtil.setNgay(ps, 8, kt.getHanNop());
            ps.setString(9, kt.getTrangThai());
            ps.setString(10, kt.getGhiChu());
            ps.setInt(11, kt.getNguoiTaoId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    kt.setId(rs.getInt(1));
                }
            }
            return kt.getId();
        }
    }

    public void update(KhoanThu kt) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            update(c, kt);
        }
    }

    /** Trang thai DANG_THU / DA_DONG cua mot khoan thu, null neu khong co. */
    public String layTrangThai(Connection c, int khoanThuId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT trang_thai FROM khoan_thu WHERE id = ?")) {
            ps.setInt(1, khoanThuId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public void capNhatTrangThai(int khoanThuId, String trangThai) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE khoan_thu SET trang_thai = ? WHERE id = ?")) {
            ps.setString(1, trangThai);
            ps.setInt(2, khoanThuId);
            ps.executeUpdate();
        }
    }

    /** Cap nhat trong transaction cua nguoi goi. */
    public void update(Connection c, KhoanThu kt) throws SQLException {
        String sql = """
                UPDATE khoan_thu
                SET ten_khoan_thu = ?, loai = ?, cach_tinh = ?, doi_tuong = ?,
                    don_gia = ?, ky_thu = ?, ngay_bat_dau = ?, han_nop = ?,
                    trang_thai = ?, ghi_chu = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kt.getTenKhoanThu());
            ps.setString(2, kt.getLoai());
            ps.setString(3, kt.getCachTinh());
            ps.setString(4, kt.getDoiTuong());
            ps.setBigDecimal(5, kt.getDonGia());
            ps.setString(6, kt.getKyThu());
            DaoUtil.setNgay(ps, 7, kt.getNgayBatDau());
            DaoUtil.setNgay(ps, 8, kt.getHanNop());
            ps.setString(9, kt.getTrangThai());
            ps.setString(10, kt.getGhiChu());
            ps.setInt(11, kt.getId());
            ps.executeUpdate();
        }
    }

    /** Xoa khoan thu. Cac dong phai_thu di kem bi xoa theo (ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     c.prepareStatement("DELETE FROM khoan_thu WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Dem so phieu thu con hieu luc cua mot khoan thu.
     *
     * Lon hon 0 nghia la khoan thu da phat sinh giao dich, khong duoc sua hay
     * xoa nua - sua se lam sai lech so sach da thu.
     */
    public int demPhieuThu(int khoanThuId) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM phieu_thu
                WHERE khoan_thu_id = ? AND da_huy = 0
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, khoanThuId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Kiem tra trung ten trong cung ky thu. */
    public boolean trungTenTrongKy(Connection c, String ten, String ky, int boQuaId)
            throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM khoan_thu
                WHERE ten_khoan_thu = ? AND ky_thu = ? AND id <> ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, ky);
            ps.setInt(3, boQuaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<KhoanThu> truyVan(String sql, String thamSo) throws SQLException {
        List<KhoanThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (thamSo != null) {
                ps.setString(1, thamSo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    private KhoanThu map(ResultSet rs) throws SQLException {
        KhoanThu kt = new KhoanThu();
        kt.setId(rs.getInt("id"));
        kt.setTenKhoanThu(rs.getString("ten_khoan_thu"));
        kt.setLoai(rs.getString("loai"));
        kt.setCachTinh(rs.getString("cach_tinh"));
        kt.setDoiTuong(rs.getString("doi_tuong"));
        kt.setDonGia(rs.getBigDecimal("don_gia"));
        kt.setKyThu(rs.getString("ky_thu"));
        kt.setNgayBatDau(DaoUtil.toLocalDate(rs.getDate("ngay_bat_dau")));
        kt.setHanNop(DaoUtil.toLocalDate(rs.getDate("han_nop")));
        kt.setTrangThai(rs.getString("trang_thai"));
        kt.setGhiChu(rs.getString("ghi_chu"));
        kt.setNguoiTaoId(rs.getInt("nguoi_tao_id"));
        kt.setNgayTao(DaoUtil.toLocalDateTime(rs.getTimestamp("ngay_tao")));
        return kt;
    }
}
