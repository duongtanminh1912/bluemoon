package com.bluemoon.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Cung cap ket noi toi MySQL.
 *
 * Cau hinh doc theo thu tu uu tien:
 *   1. File db.properties dat canh file .jar  (de doi khi chay tren may khac)
 *   2. File db.properties nam trong classpath (src/main/resources)
 *
 * Nho vay khi nop bai ban khong phai sua code, chi sua file cau hinh.
 */
public final class DatabaseConnection {

    private static final String TEN_FILE = "db.properties";

    private static String url;
    private static String user;
    private static String password;

    static {
        napCauHinh();
    }

    private DatabaseConnection() {
    }

    private static void napCauHinh() {
        Properties p = new Properties();
        boolean daNap = false;

        // 1. File canh file .jar
        Path ngoai = Path.of(TEN_FILE);
        if (Files.exists(ngoai)) {
            try (InputStream in = Files.newInputStream(ngoai)) {
                p.load(in);
                daNap = true;
            } catch (IOException ignored) {
                // Roi xuong buoc 2
            }
        }

        // 2. File trong classpath
        if (!daNap) {
            try (InputStream in = DatabaseConnection.class
                    .getClassLoader().getResourceAsStream(TEN_FILE)) {
                if (in != null) {
                    p.load(in);
                    daNap = true;
                }
            } catch (IOException ignored) {
                // Dung gia tri mac dinh ben duoi
            }
        }

        url = p.getProperty("db.url",
                "jdbc:mysql://localhost:3306/bluemoon"
              + "?useUnicode=true"
              + "&characterEncoding=UTF-8"
              + "&serverTimezone=Asia/Ho_Chi_Minh");
        user     = p.getProperty("db.user", "root");
        password = p.getProperty("db.password", "");
    }

    /**
     * Moi lan goi tra ve mot ket noi moi. Nguoi goi phai dong lai, tot nhat
     * bang try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Thu ket noi mot lan, dung o man hinh dang nhap de bao loi som va ro. */
    public static void kiemTraKetNoi() throws SQLException {
        try (Connection c = getConnection()) {
            if (!c.isValid(3)) {
                throw new SQLException("Ket noi khong hop le");
            }
        }
    }

    public static String getUrl() {
        return url;
    }

    /** Mot viec chay trong transaction, nhan ket noi dung chung. */
    @FunctionalInterface
    public interface ViecGiaoDich {
        void chay(Connection c) throws SQLException;
    }

    /**
     * Chay mot nhom lenh trong MOT transaction: tat ca thanh cong thi commit,
     * co loi o bat ky buoc nao thi rollback toan bo.
     */
    public static void giaoDich(ViecGiaoDich viec) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                viec.chay(c);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
