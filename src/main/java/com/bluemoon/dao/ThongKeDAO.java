package com.bluemoon.dao;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.model.ThongKeRow;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cac cau truy van thong ke.
 *
 * Nguyen tac: de MySQL cong va dem. Keo het ban ghi ve Java roi cong trong vong
 * lap vua cham vua lam tang bo nho, va la loi thiet ke hay bi tru diem.
 */
public class ThongKeDAO {

    /** Bon con so tong quan cua mot ky thu. */
    public record TongQuan(BigDecimal tongPhaiThu,
                           BigDecimal tongDaThu,
                           BigDecimal tongConNo,
                           BigDecimal tyLe) {
    }

    /**
     * Tong quan mot ky.
     *
     * NULLIF o mau so tranh loi chia cho 0 khi ky chua co khoan thu nao. Thieu
     * no, ung dung se nem ngoai le ngay lan dau nguoi cham mo mot ky trong.
     */
    public TongQuan tongQuan(String kyThu) throws SQLException {
        String sql = """
                SELECT
                  COALESCE(SUM(pt.so_tien_phai_nop), 0)  AS tong_phai_thu,
                  COALESCE(SUM(pt.so_tien_da_nop), 0)    AS tong_da_thu,
                  COALESCE(SUM(pt.so_tien_phai_nop
                             - pt.so_tien_da_nop), 0)    AS tong_con_no,
                  ROUND(100 * COALESCE(SUM(pt.so_tien_da_nop), 0)
                            / NULLIF(SUM(pt.so_tien_phai_nop), 0), 1) AS ty_le
                FROM phai_thu pt
                JOIN khoan_thu kt ON kt.id = pt.khoan_thu_id
                WHERE kt.ky_thu = ?
                """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kyThu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                BigDecimal tyLe = rs.getBigDecimal("ty_le");
                return new TongQuan(
                        rs.getBigDecimal("tong_phai_thu"),
                        rs.getBigDecimal("tong_da_thu"),
                        rs.getBigDecimal("tong_con_no"),
                        tyLe == null ? BigDecimal.ZERO : tyLe);
            }
        }
    }

    /**
     * Chi tiet theo tung khoan thu trong mot ky.
     *
     * Dung LEFT JOIN chu khong phai JOIN: khoan thu tu nguyen khong co dong
     * phai_thu nao, neu dung JOIN no se bien mat khoi bang thong ke.
     *
     * So tien da thu lay tu phieu_thu (khong phai tu phai_thu.so_tien_da_nop),
     * vi khoan tu nguyen chi co phieu thu. Dem qua cau con de hai phep JOIN
     * khong nhan chap so lieu voi nhau.
     */
    public List<ThongKeRow> theoKhoanThu(String kyThu) throws SQLException {
        String sql = """
                SELECT kt.ten_khoan_thu, kt.loai, kt.ky_thu,
                       COUNT(pt.id)                                AS so_ho,
                       COALESCE(SUM(pt.trang_thai = 'DA_NOP_DU'), 0) AS so_ho_da_nop,
                       COALESCE(SUM(pt.so_tien_phai_nop), 0)       AS phai_thu,
                       (SELECT COALESCE(SUM(p.so_tien), 0)
                          FROM phieu_thu p
                         WHERE p.khoan_thu_id = kt.id
                           AND p.da_huy = 0)                       AS da_thu
                FROM khoan_thu kt
                LEFT JOIN phai_thu pt ON pt.khoan_thu_id = kt.id
                WHERE kt.ky_thu = ?
                GROUP BY kt.id, kt.ten_khoan_thu, kt.loai, kt.ky_thu
                ORDER BY kt.loai, kt.ten_khoan_thu
                """;
        List<ThongKeRow> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kyThu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThongKeRow r = new ThongKeRow();
                    r.setTenKhoanThu(rs.getString("ten_khoan_thu"));
                    r.setLoai(rs.getString("loai"));
                    r.setKyThu(rs.getString("ky_thu"));
                    r.setSoHo(rs.getInt("so_ho"));
                    r.setSoHoDaNop(rs.getInt("so_ho_da_nop"));
                    r.setPhaiThu(rs.getBigDecimal("phai_thu"));
                    r.setDaThu(rs.getBigDecimal("da_thu"));
                    ds.add(r);
                }
            }
        }
        return ds;
    }

    /** So tien thu duoc theo tung thang, dung ve bieu do duong. */
    public Map<String, BigDecimal> theoThang(LocalDate tuNgay, LocalDate denNgay)
            throws SQLException {
        String sql = """
                SELECT DATE_FORMAT(ngay_nop, '%Y-%m') AS thang,
                       SUM(so_tien)                   AS tong_thu
                FROM phieu_thu
                WHERE da_huy = 0
                  AND ngay_nop BETWEEN ? AND ?
                GROUP BY thang
                ORDER BY thang
                """;
        Map<String, BigDecimal> ketQua = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            DaoUtil.setNgay(ps, 1, tuNgay);
            DaoUtil.setNgay(ps, 2, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.put(rs.getString("thang"), rs.getBigDecimal("tong_thu"));
                }
            }
        }
        return ketQua;
    }

    /** Mot dong thong ke khoan dong gop tu nguyen. */
    public record DongGop(String tenKhoanThu,
                          int soHoDongGop,
                          BigDecimal tongThu,
                          BigDecimal mucTrungBinh) {
    }

    /**
     * Thong ke rieng cac khoan dong gop tu nguyen.
     *
     * Khoan tu nguyen khong co so phai thu nen khong co ty le hoan thanh. Thay
     * vao do quan tam ba con so: bao nhieu ho da dong, tong duoc bao nhieu, va
     * muc dong trung binh.
     */
    public List<DongGop> thongKeDongGop(String kyThu) throws SQLException {
        String sql = """
                SELECT kt.ten_khoan_thu,
                       COUNT(DISTINCT p.ho_khau_id) AS so_ho_dong_gop,
                       COALESCE(SUM(p.so_tien), 0)  AS tong_thu,
                       COALESCE(ROUND(AVG(p.so_tien)), 0) AS muc_trung_binh
                FROM khoan_thu kt
                LEFT JOIN phieu_thu p
                       ON p.khoan_thu_id = kt.id AND p.da_huy = 0
                WHERE kt.loai = 'TU_NGUYEN'
                  AND kt.ky_thu = ?
                GROUP BY kt.id, kt.ten_khoan_thu
                ORDER BY tong_thu DESC
                """;
        List<DongGop> ds = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kyThu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new DongGop(
                            rs.getString("ten_khoan_thu"),
                            rs.getInt("so_ho_dong_gop"),
                            rs.getBigDecimal("tong_thu"),
                            rs.getBigDecimal("muc_trung_binh")));
                }
            }
        }
        return ds;
    }

    /** Tong so ho dang o, de tinh ty le tham gia dong gop. */
    public int demHoDangO() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ho_khau WHERE trang_thai = 'DANG_O'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
