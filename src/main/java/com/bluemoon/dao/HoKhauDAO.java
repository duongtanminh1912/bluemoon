package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.HoKhau;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Truy cap bang ho_khau. */
public class HoKhauDAO {

    /**
     * Cau SELECT dung chung.
     *
     * Dem nhan khau bang cau con thay vi JOIN + GROUP BY: mot ho co the chua co
     * nhan khau nao, va cach nay giu nguyen so dong tra ve dung bang so ho.
     */
    private static final String CHON = """
            SELECT hk.id, hk.ma_ho_khau, hk.can_ho_id, hk.chu_ho_id,
                   hk.ngay_lap, hk.trang_thai,
                   ch.so_can_ho, ch.tang, ch.dien_tich,
                   nk.ho_ten AS ten_chu_ho,
                   (SELECT COUNT(*) FROM nhan_khau n
                     WHERE n.ho_khau_id = hk.id
                       AND n.trang_thai IN ('THUONG_TRU','TAM_VANG')) AS so_nhan_khau
            FROM ho_khau hk
            JOIN can_ho ch ON ch.id = hk.can_ho_id
            LEFT JOIN nhan_khau nk ON nk.id = hk.chu_ho_id
            """;

    public List<HoKhau> findAll() throws SQLException {
        String sql = CHON + " ORDER BY ch.tang, ch.so_can_ho";
        try (Connection c = DatabaseConnection.getConnection()) {
            return truyVan(c, sql);
        }
    }

    public List<HoKhau> findDangO() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return findDangO(c, null);
        }
    }

    /**
     * Danh sach ho dang o, dung khi phat sinh dot thu.
     *
     * Nhan Connection tu ben ngoai de tham gia cung transaction voi cac thao tac
     * khac. Neu DAO tu mo ket noi rieng, no se nam o transaction khac va lenh
     * rollback se khong con tac dung.
     *
     * @param loaiXe XE_MAY hoac O_TO khi khoan thu tinh theo so luong xe;
     *               de null cho cac cach tinh khac.
     */
    public List<HoKhau> findDangO(Connection c, String loaiXe) throws SQLException {
        // Cot dem xe chi can khi khoan thu tinh theo so luong phuong tien.
        // Cac truong hop khac tra ve 0 de cau lenh khong phai JOIN them bang.
        String demXe = (loaiXe == null)
                ? "0"
                : """
                  (SELECT COUNT(*) FROM phuong_tien pt
                    WHERE pt.ho_khau_id = hk.id
                      AND pt.loai_xe = ?
                      AND pt.ngay_ngung IS NULL)
                  """;

        String sql = """
                SELECT hk.id, hk.ma_ho_khau, hk.can_ho_id, hk.chu_ho_id,
                       hk.ngay_lap, hk.trang_thai,
                       ch.so_can_ho, ch.tang, ch.dien_tich,
                       nk.ho_ten AS ten_chu_ho,
                       (SELECT COUNT(*) FROM nhan_khau n
                         WHERE n.ho_khau_id = hk.id
                           AND n.trang_thai IN ('THUONG_TRU','TAM_VANG'))
                           AS so_nhan_khau,
                """ + demXe + """
                       AS so_luong_tinh_phi
                FROM ho_khau hk
                JOIN can_ho ch ON ch.id = hk.can_ho_id
                LEFT JOIN nhan_khau nk ON nk.id = hk.chu_ho_id
                WHERE hk.trang_thai = 'DANG_O'
                ORDER BY ch.tang, ch.so_can_ho
                """;

        List<HoKhau> ds = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (loaiXe != null) {
                ps.setString(1, loaiXe);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HoKhau h = map(rs);
                    h.setSoLuongTinhPhi(rs.getInt("so_luong_tinh_phi"));
                    ds.add(h);
                }
            }
        }
        return ds;
    }

    public HoKhau findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(CHON + " WHERE hk.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Tim theo so can ho, ma ho khau hoac ten chu ho. */
    public List<HoKhau> timKiem(String tuKhoa) throws SQLException {
        String sql = CHON + """
                 WHERE ch.so_can_ho LIKE ?
                    OR hk.ma_ho_khau LIKE ?
                    OR nk.ho_ten LIKE ?
                 ORDER BY ch.tang, ch.so_can_ho
                """;
        String mau = "%" + tuKhoa + "%";
        List<HoKhau> ds = new ArrayList<>();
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

    public int insert(HoKhau h) throws SQLException {
        String sql = """
                INSERT INTO ho_khau (ma_ho_khau, can_ho_id, chu_ho_id,
                                     ngay_lap, trang_thai)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps =
                         c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, h.getMaHoKhau());
                ps.setInt(2, h.getCanHoId());
                DaoUtil.setInt(ps, 3, h.getChuHoId());
                DaoUtil.setNgay(ps, 4, h.getNgayLap());
                ps.setString(5, h.getTrangThai());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        h.setId(rs.getInt(1));
                    }
                }
            }
            // Can ho da co nguoi o
            CanHoDAO.capNhatTrangThai(c, h.getCanHoId(), "DANG_O");
            c.commit();
            c.setAutoCommit(true);
            return h.getId();
        }
    }

    public void update(HoKhau h) throws SQLException {
        String sql = """
                UPDATE ho_khau
                SET ma_ho_khau = ?, can_ho_id = ?, chu_ho_id = ?,
                    ngay_lap = ?, trang_thai = ?
                WHERE id = ?
                """;
        // Doi can ho hoac chuyen di thi trang thai can ho cu va moi phai doi
        // theo, trong cung transaction (BUG-06 mo rong).
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Integer canHoCu = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT can_ho_id FROM ho_khau WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, h.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            canHoCu = rs.getInt(1);
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, h.getMaHoKhau());
                    ps.setInt(2, h.getCanHoId());
                    DaoUtil.setInt(ps, 3, h.getChuHoId());
                    DaoUtil.setNgay(ps, 4, h.getNgayLap());
                    ps.setString(5, h.getTrangThai());
                    ps.setInt(6, h.getId());
                    ps.executeUpdate();
                }
                if (canHoCu != null && canHoCu != h.getCanHoId()) {
                    CanHoDAO.capNhatTrangThai(c, canHoCu, "TRONG");
                }
                CanHoDAO.capNhatTrangThai(c, h.getCanHoId(),
                        HoKhau.DANG_O.equals(h.getTrangThai()) ? "DANG_O" : "TRONG");
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /**
     * Xoa ho va tra can ho ve trang thai TRONG, trong mot transaction. Truoc
     * day can ho van la DANG_O nen khong chon lai duoc khi them ho moi (BUG-06).
     */
    public void delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Integer canHoId = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT can_ho_id FROM ho_khau WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            canHoId = rs.getInt(1);
                        }
                    }
                }
                try (PreparedStatement ps =
                             c.prepareStatement("DELETE FROM ho_khau WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                if (canHoId != null) {
                    CanHoDAO.capNhatTrangThai(c, canHoId, "TRONG");
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /**
     * Nguoi nay da la chu ho cua mot ho khac (khac boQuaHoId) chua.
     * Mot nguoi chi duoc lam chu mot ho (BUG-10).
     */
    public boolean laChuHoNoiKhac(int nhanKhauId, int boQuaHoId) throws SQLException {
        String sql = "SELECT 1 FROM ho_khau WHERE chu_ho_id = ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nhanKhauId);
            ps.setInt(2, boQuaHoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Ho da co phieu thu hoac nghia vu phai thu nao chua.
     *
     * Phai dem ca phai_thu: khoa ngoai phai_thu.ho_khau_id khong co ON DELETE,
     * nen ho da duoc phat sinh khoan thu (du chua nop dong nao) ma xoa thi
     * MySQL bao loi rang buoc thay vi thong bao de hieu.
     */
    public boolean coGiaoDich(int hoKhauId) throws SQLException {
        String sql = """
                SELECT (SELECT COUNT(*) FROM phieu_thu WHERE ho_khau_id = ?)
                     + (SELECT COUNT(*) FROM phai_thu  WHERE ho_khau_id = ?)
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hoKhauId);
            ps.setInt(2, hoKhauId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean trungMaHoKhau(String ma, int boQuaId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ho_khau WHERE ma_ho_khau = ? AND id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ma);
            ps.setInt(2, boQuaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<HoKhau> truyVan(Connection c, String sql) throws SQLException {
        List<HoKhau> ds = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(map(rs));
            }
        }
        return ds;
    }

    private HoKhau map(ResultSet rs) throws SQLException {
        HoKhau h = new HoKhau();
        h.setId(rs.getInt("id"));
        h.setMaHoKhau(rs.getString("ma_ho_khau"));
        h.setCanHoId(rs.getInt("can_ho_id"));
        h.setChuHoId(DaoUtil.getInteger(rs, "chu_ho_id"));
        h.setNgayLap(DaoUtil.toLocalDate(rs.getDate("ngay_lap")));
        h.setTrangThai(rs.getString("trang_thai"));
        h.setSoCanHo(rs.getString("so_can_ho"));
        h.setTang(rs.getInt("tang"));
        h.setDienTich(rs.getBigDecimal("dien_tich"));
        h.setTenChuHo(rs.getString("ten_chu_ho"));
        h.setSoNhanKhau(rs.getInt("so_nhan_khau"));
        return h;
    }
}
