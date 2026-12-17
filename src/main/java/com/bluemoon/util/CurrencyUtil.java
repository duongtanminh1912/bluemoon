package com.bluemoon.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Dinh dang tien te va ngay thang theo kieu Viet Nam. Dung chung toan he thong. */
public final class CurrencyUtil {

    private static final Locale VN = Locale.forLanguageTag("vi-VN");

    /**
     * Dinh dang ngay dd/MM/uuuu, bat buoc dung ngay co that.
     *
     * Hai chi tiet de bo sot:
     *
     *  - ResolverStyle.STRICT: che do mac dinh (SMART) am tham sua ngay khong
     *    ton tai thanh ngay gan nhat, 31/02/2026 tro thanh 28/02/2026. Nguoi
     *    dung go nham se khong duoc bao gi va ngay nop tien luu vao sai.
     *  - uuuu thay vi yyyy: o che do STRICT, yyyy la "nam trong ky nguyen" nen
     *    doi phai co them ky nguyen di kem, khong thi nem loi. uuuu la nam theo
     *    lich thong thuong.
     */
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                             .withResolverStyle(ResolverStyle.STRICT);

    private CurrencyUtil() {
    }

    /** 641750 -> "641.750 d" */
    public static String tien(BigDecimal soTien) {
        if (soTien == null) {
            return "";
        }
        return NumberFormat.getInstance(VN).format(soTien) + " đ";
    }

    /** 641750 -> "641.750" (khong co don vi, dung cho o nhap lieu) */
    public static String so(BigDecimal soTien) {
        if (soTien == null) {
            return "";
        }
        return NumberFormat.getInstance(VN).format(soTien);
    }

    /**
     * Doc so tien nguoi dung go vao. Chap nhan ca "641.750", "641750" va
     * "641 750" de nguoi dung khong phai nho dinh dang.
     */
    public static BigDecimal docTien(String nhapVao) {
        if (nhapVao == null || nhapVao.isBlank()) {
            throw new IllegalArgumentException("Chua nhap so tien");
        }
        String sach = nhapVao.replace(".", "")
                             .replace(",", "")
                             .replace(" ", "")
                             .replace("đ", "")
                             .trim();
        try {
            return new BigDecimal(sach);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("So tien khong hop le: " + nhapVao);
        }
    }

    /**
     * Doc dien tich nguoi dung go vao: "75,5" hoac "75.5" -> 75.50.
     * Khac docTien: o day dau phay/cham la phan thap phan, khong phai ngan cach
     * hang nghin, vi dien tich can ho khong bao gio toi 1.000 m2.
     */
    public static BigDecimal docDienTich(String nhapVao) {
        if (nhapVao == null || nhapVao.isBlank()) {
            throw new IllegalArgumentException("Chưa nhập diện tích");
        }
        try {
            BigDecimal v = new BigDecimal(nhapVao.trim().replace(",", "."));
            if (v.signum() <= 0) {
                throw new IllegalArgumentException("Diện tích phải lớn hơn 0");
            }
            return v.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Diện tích không hợp lệ: " + nhapVao);
        }
    }

    /** LocalDate -> "30/09/2026" */
    public static String ngay(LocalDate ngay) {
        return ngay == null ? "" : ngay.format(NGAY);
    }

    /** "30/09/2026" -> LocalDate */
    public static LocalDate docNgay(String nhapVao) {
        if (nhapVao == null || nhapVao.isBlank()) {
            throw new IllegalArgumentException("Chua nhap ngay");
        }
        try {
            return LocalDate.parse(nhapVao.trim(), NGAY);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(
                    "Ngay khong hop le, can dang dd/MM/yyyy: " + nhapVao);
        }
    }
}
