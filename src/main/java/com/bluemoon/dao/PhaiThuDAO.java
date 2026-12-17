package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.HoKhau;
import com.bluemoon.model.PhaiThu;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Truy cap bang phai_thu. */
public class PhaiThuDAO {

    private static final String CHON = """
            SELECT pt.id, pt.khoan_thu_id, pt.ho_khau_id,
                   pt.so_tien_phai_nop, pt.so_tien_da_nop, pt.trang_thai,
                   kt.ten_khoan_thu, kt.ky_thu, kt.han_nop, kt.loai AS loai_khoan_thu,
                   hk.ma_ho_khau, ch.so_can_ho,
                   nk.ho_ten AS ten_chu_ho, nk.so_dien_thoai AS sdt_chu_ho
            FROM phai_thu pt
            JOIN khoan_thu kt ON kt.id = pt.khoan_thu_id
            JOIN ho_khau hk   ON hk.id = pt.ho_khau_id
            JOIN can_ho ch    ON ch.id = hk.can_ho_id
            LEFT JOIN nhan_khau nk ON nk.id = hk.chu_ho_id
            """;

    /**
     * Sinh danh sach phai thu cho toan bo ho, moi ho mot dong.
     *
     * Dung addBatch/executeBatch thay vi chen tung dong: voi 500 ho, chen tung
     * dong mat vai giay vi moi lenh la mot lan di ve voi may chu, con batch gui
     * tat ca trong mot lan.
     *
     * @param tinhTien ham tinh so tien phai nop cua tung ho, do tang nghiep vu
     *                 truyen vao. DAO khong chua cong thuc tinh phi.
     * @return so ho da phat sinh
     */
    public int phatSinhHangLoat(Connection c, int khoanThuId, List<HoKhau> dsHo,
                                Function<HoKhau, BigDecimal> tinhTien)
            throws SQLException {
        String sql = """
                INSERT INTO phai_thu (khoan_thu_id, ho_khau_id, so_tien_phai_nop)
                VALUES (?, ?, ?)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (HoKhau ho : dsHo) {
                ps.setInt(1, khoanThuId);
                ps.setInt(2, ho.getId());
                ps.setBigDecimal(3, tinhTien.apply(ho));
                ps.addBatch();
            }
            ps.executeBatch();
        }
        return dsHo.size();
    }

    /** Xoa moi dong phai thu cua mot khoan, de phat sinh lai khi sua don gia. */
    public void xoaTheoKhoanThu(Connection c, int khoanThuId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM phai_thu WHERE khoan_thu_id = ?")) {
            ps.setInt(1, khoanThuId);
            ps.executeUpdate();
        }
    }

    /**
     * Doc mot dong phai thu va khoa no den het transaction.
     *
     * FOR UPDATE la diem mau chot: neu hai may cung ghi nhan nop tien cho mot
     * khoan trong cung khoanh khac, nguoi thu hai phai doi va doc duoc so da
     * cap nhat. Khong co no, hai lan nop 100.000 d co the chi duoc ghi 100.000 d.
     */
    public PhaiThu findByIdForUpdate(Connection c, int id) throws SQLException {
        try (PreparedStatement ps =
                     c.prepareStatement(CHON + " WHERE pt.id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Cac khoan mot ho con phai nop. */
    public List<PhaiThu> findConNoTheoHo(int hoKhauId) throws SQLException {
        String sql = CHON + """
                 WHERE pt.ho_khau_id = ?
                   AND pt.trang_thai <> 'DA_NOP_DU'
                 ORDER BY kt.han_nop
                """;
        return truyVanMotThamSo(sql, hoKhauId);
    }

    /** Toan bo cong no cua mot ho, ke ca khoan da nop du. */
    public List<PhaiThu> findTatCaTheoHo(int hoKhauId) throws SQLException {
        String sql = CHON + " WHERE pt.ho_khau_id = ? ORDER BY kt.han_nop DESC";
        return truyVanMotThamSo(sql, hoKhauId);
    }

    /** Danh sach ho chua nop du mot khoan thu, de Ban quan tri di nhac. */
    public List<PhaiThu> findHoChuaNop(int khoanThuId) throws SQLException {
        String sql = CHON + """
                 WHERE pt.khoan_thu_id = ?
                   AND pt.trang_thai <> 'DA_NOP_DU'
                 ORDER BY ch.tang, ch.so_can_ho
                """;
        return truyVanMotThamSo(sql, khoanThuId);
    }

    /**
     * Cap nhat so da nop va trang thai.
     *
     * Trang thai luon duoc tinh lai tu hai con so bang PhaiThu.tinhTrangThai,
     * khong bao gio gan tay, de moi noi trong chuong trinh cho cung ket qua.
     */
    public void capNhatDaNop(Connection c, int phaiThuId, BigDecimal daNopMoi,
                             BigDecimal phaiNop) throws SQLException {
        String sql = """
                UPDATE phai_thu
                SET so_tien_da_nop = ?, trang_thai = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, daNopMoi);
            ps.setString(2, PhaiThu.tinhTrangThai(daNopMoi, phaiNop));
            ps.setInt(3, phaiThuId);
            ps.executeUpdate();
        }
    }

    public int demTheoKhoanThu(int khoanThuId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM phai_thu WHERE khoan_thu_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, khoanThuId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private List<PhaiThu> truyVanMotThamSo(String sql, int thamSo)
            throws SQLException {
        List<PhaiThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(map(rs));
                }
            }
        }
        return ds;
    }

    private PhaiThu map(ResultSet rs) throws SQLException {
        PhaiThu pt = new PhaiThu();
        pt.setId(rs.getInt("id"));
        pt.setKhoanThuId(rs.getInt("khoan_thu_id"));
        pt.setHoKhauId(rs.getInt("ho_khau_id"));
        pt.setSoTienPhaiNop(rs.getBigDecimal("so_tien_phai_nop"));
        pt.setSoTienDaNop(rs.getBigDecimal("so_tien_da_nop"));
        pt.setTrangThai(rs.getString("trang_thai"));
        pt.setTenKhoanThu(rs.getString("ten_khoan_thu"));
        pt.setKyThu(rs.getString("ky_thu"));
        pt.setHanNop(DaoUtil.toLocalDate(rs.getDate("han_nop")));
        pt.setLoaiKhoanThu(rs.getString("loai_khoan_thu"));
        pt.setMaHoKhau(rs.getString("ma_ho_khau"));
        pt.setSoCanHo(rs.getString("so_can_ho"));
        pt.setTenChuHo(rs.getString("ten_chu_ho"));
        pt.setSoDienThoaiChuHo(rs.getString("sdt_chu_ho"));
        return pt;
    }
}
