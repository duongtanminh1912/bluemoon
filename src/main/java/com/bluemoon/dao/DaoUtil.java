package com.bluemoon.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Cac ham doi kieu giua java.time va java.sql.
 *
 * ResultSet.getDate tra ve null khi o du lieu la NULL, va LocalDate.toSqlDate
 * nem NullPointerException khi dau vao null. Goi qua day de khong phai kiem tra
 * null o tung cho.
 */
final class DaoUtil {

    private DaoUtil() {
    }

    static LocalDate toLocalDate(Date ngay) {
        return ngay == null ? null : ngay.toLocalDate();
    }

    static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    static Date toSqlDate(LocalDate ngay) {
        return ngay == null ? null : Date.valueOf(ngay);
    }

    /** Dat tham so kieu ngay, chap nhan null. */
    static void setNgay(PreparedStatement ps, int viTri, LocalDate ngay)
            throws SQLException {
        if (ngay == null) {
            ps.setNull(viTri, java.sql.Types.DATE);
        } else {
            ps.setDate(viTri, Date.valueOf(ngay));
        }
    }

    /** Dat tham so kieu so nguyen, chap nhan null. */
    static void setInt(PreparedStatement ps, int viTri, Integer gia)
            throws SQLException {
        if (gia == null) {
            ps.setNull(viTri, java.sql.Types.INTEGER);
        } else {
            ps.setInt(viTri, gia);
        }
    }

    /** Doc mot cot so nguyen co the NULL. */
    static Integer getInteger(java.sql.ResultSet rs, String cot)
            throws SQLException {
        int gia = rs.getInt(cot);
        return rs.wasNull() ? null : gia;
    }
}
