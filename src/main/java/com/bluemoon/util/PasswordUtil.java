package com.bluemoon.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Bam va kiem tra mat khau bang PBKDF2-HMAC-SHA256.
 *
 * Vi sao khong luu mat khau dang chu thuong: neu co so du lieu bi lo, ke xau
 * doc duoc mat khau cua toan bo Ban quan tri. Bam mot chieu thi khong the
 * doc nguoc lai duoc.
 *
 * Vi sao PBKDF2 ma khong phai MD5 hay SHA-256 tran: PBKDF2 co "salt" rieng cho
 * tung mat khau (hai nguoi dat cung mat khau van ra hai chuoi khac nhau) va lap
 * lai ham bam 120.000 lan de mot lan thu mat khau ton thoi gian dang ke, khien
 * viec do mat khau hang loat tro nen khong kha thi.
 *
 * PBKDF2 nam san trong JDK nen du an khong can them thu vien. Neu muon dung
 * BCrypt, xem muc "Nang cap" trong README.
 *
 * Dinh dang chuoi luu vao cot mat_khau_hash:
 *     pbkdf2$&lt;so vong lap&gt;$&lt;salt base64&gt;$&lt;hash base64&gt;
 */
public final class PasswordUtil {

    private static final String THUAT_TOAN = "PBKDF2WithHmacSHA256";
    private static final int SO_VONG_LAP   = 120_000;
    private static final int DO_DAI_SALT   = 16;   // byte
    private static final int DO_DAI_HASH   = 256;  // bit

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Bam mat khau moi. Moi lan goi ra mot chuoi khac nhau vi salt ngau nhien. */
    public static String hash(String matKhauThuong) {
        byte[] salt = new byte[DO_DAI_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(matKhauThuong.toCharArray(), salt, SO_VONG_LAP);

        return "pbkdf2$" + SO_VONG_LAP
             + "$" + Base64.getEncoder().encodeToString(salt)
             + "$" + Base64.getEncoder().encodeToString(hash);
    }

    /** Kiem tra mat khau nguoi dung go co khop voi chuoi hash da luu khong. */
    public static boolean check(String matKhauThuong, String chuoiDaLuu) {
        if (matKhauThuong == null || chuoiDaLuu == null) {
            return false;
        }
        String[] phan = chuoiDaLuu.split("\\$");
        if (phan.length != 4 || !"pbkdf2".equals(phan[0])) {
            return false;
        }
        try {
            int soVongLap  = Integer.parseInt(phan[1]);
            byte[] salt    = Base64.getDecoder().decode(phan[2]);
            byte[] hashCu  = Base64.getDecoder().decode(phan[3]);
            byte[] hashMoi = pbkdf2(matKhauThuong.toCharArray(), salt, soVongLap);
            return soSanhAnToan(hashCu, hashMoi);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] matKhau, byte[] salt, int soVongLap) {
        try {
            PBEKeySpec spec = new PBEKeySpec(matKhau, salt, soVongLap, DO_DAI_HASH);
            return SecretKeyFactory.getInstance(THUAT_TOAN)
                                   .generateSecret(spec)
                                   .getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Khong bam duoc mat khau", ex);
        }
    }

    /**
     * So sanh hai mang byte trong thoi gian co dinh.
     * Neu dung equals thong thuong, thoi gian tra ve phu thuoc vao so ky tu
     * dau trung nhau, tu do co the doan dan ra hash. Day goi la timing attack.
     */
    private static boolean soSanhAnToan(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int khac = 0;
        for (int i = 0; i < a.length; i++) {
            khac |= a[i] ^ b[i];
        }
        return khac == 0;
    }

    /**
     * Sinh nhanh mot chuoi hash de dan vao script SQL du lieu mau.
     * Cach chay:  java com.bluemoon.util.PasswordUtil admin123
     */
    public static void main(String[] args) {
        String matKhau = args.length > 0 ? args[0] : "admin123";
        System.out.println(hash(matKhau));
    }
}
