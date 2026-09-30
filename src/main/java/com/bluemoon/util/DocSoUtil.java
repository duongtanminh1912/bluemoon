package com.bluemoon.util;

import java.math.BigDecimal;

/**
 * Doc so tien thanh chu tieng Viet.
 *
 * Bien lai giay o Viet Nam bat buoc co dong "bang chu" de chong sua so tren
 * phieu da phat.
 *
 * Cac quy tac chinh ta so dem tieng Viet duoc xu ly rieng vi khong suy ra duoc
 * tu chu so:
 *   21  -> "hai mươi mốt"   (khong phai "hai mươi một")
 *   25  -> "hai mươi lăm"   (khong phai "hai mươi năm")
 *   15  -> "mười lăm"
 *   105 -> "một trăm lẻ năm"
 */
public final class DocSoUtil {

    private static final String[] CHU_SO = {
            "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
    private static final String[] DON_VI_NHOM = {"", " nghìn", " triệu", " tỷ"};

    private DocSoUtil() {
    }

    public static String docTien(BigDecimal soTien) {
        if (soTien == null) {
            return "";
        }
        return docTien(soTien.longValue());
    }

    public static String docTien(long soTien) {
        if (soTien == 0) {
            return "Không đồng";
        }
        String dau = "";
        long n = soTien;
        if (n < 0) {
            dau = "Âm ";
            n = -n;
        }

        StringBuilder ketQua = new StringBuilder();
        int nhom = 0;

        // Tach so thanh tung nhom ba chu so tu phai sang trai: don vi, nghin,
        // trieu, ty. Nhom nao bang 0 thi bo qua han.
        while (n > 0 && nhom < DON_VI_NHOM.length) {
            int baSo = (int) (n % 1000);
            if (baSo > 0) {
                ketQua.insert(0, docBaSo(baSo) + DON_VI_NHOM[nhom] + " ");
            }
            n /= 1000;
            nhom++;
        }

        String chu = dau + ketQua.toString().trim() + " đồng";
        return Character.toUpperCase(chu.charAt(0)) + chu.substring(1);
    }

    /** Doc mot nhom ba chu so, tu 1 den 999. */
    public static String docBaSo(int so) {
        int tram  = so / 100;
        int chuc  = (so / 10) % 10;
        int donVi = so % 10;

        StringBuilder s = new StringBuilder();

        if (tram > 0) {
            s.append(CHU_SO[tram]).append(" trăm");
        }

        if (chuc > 1) {
            s.append(' ').append(CHU_SO[chuc]).append(" mươi");
            if (donVi == 1) {
                s.append(" mốt");            // 21 doc la "hai mươi mốt"
            } else if (donVi == 5) {
                s.append(" lăm");            // 25 doc la "hai mươi lăm"
            } else if (donVi > 0) {
                s.append(' ').append(CHU_SO[donVi]);
            }
        } else if (chuc == 1) {
            s.append(" mười");
            if (donVi == 5) {
                s.append(" lăm");            // 15 doc la "mười lăm"
            } else if (donVi > 0) {
                s.append(' ').append(CHU_SO[donVi]);
            }
        } else if (donVi > 0) {
            if (tram > 0) {
                s.append(" lẻ");             // 105 doc la "một trăm lẻ năm"
            }
            s.append(' ').append(CHU_SO[donVi]);
        }

        return s.toString().trim();
    }
}
