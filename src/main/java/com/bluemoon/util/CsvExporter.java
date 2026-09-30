package com.bluemoon.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Xuat bang du lieu ra file CSV mo duoc bang Excel.
 *
 * Hai chi tiet khien file mo dung trong Excel ban tieng Viet:
 *
 *  - BOM UTF-8 o dau file. Khong co no, Excel doan nhan sai bang ma va chu co
 *    dau bien thanh ky tu la.
 *  - Dau phan cach la dau cham phay. Excel tren may cai vung Viet Nam dung dau
 *    phay lam dau thap phan, nen neu dung dau phay de ngan cot thi so tien se
 *    bi tach doi sang hai o.
 */
public final class CsvExporter {

    private static final char NGAN_COT = ';';
    private static final byte[] BOM_UTF8 = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private CsvExporter() {
    }

    /**
     * Ghi mot bang ra file CSV.
     *
     * @param tieuDe ten cac cot
     * @param dsDong du lieu, moi phan tu la mot dong voi so o bang so cot
     */
    public static void xuat(File file, List<String> tieuDe, List<String[]> dsDong)
            throws IOException {
        try (OutputStream out = Files.newOutputStream(file.toPath())) {
            out.write(BOM_UTF8);
            try (Writer w = new BufferedWriter(
                    new OutputStreamWriter(out, StandardCharsets.UTF_8))) {

                ghiDong(w, tieuDe.toArray(new String[0]));
                for (String[] dong : dsDong) {
                    ghiDong(w, dong);
                }
            }
        }
    }

    private static void ghiDong(Writer w, String[] o) throws IOException {
        for (int i = 0; i < o.length; i++) {
            if (i > 0) {
                w.write(NGAN_COT);
            }
            w.write(boc(o[i]));
        }
        w.write("\r\n");
    }

    /**
     * Boc mot o trong dau nhay kep neu no chua ky tu dac biet.
     *
     * Dau nhay kep ben trong duoc nhan doi, dung theo chuan RFC 4180. Thieu buoc
     * nay, mot ghi chu co dau chan phay se lam vo toan bo cau truc cot.
     */
    private static String boc(String giaTri) {
        if (giaTri == null) {
            return "";
        }
        boolean canBoc = giaTri.indexOf(NGAN_COT) >= 0
                      || giaTri.indexOf('"') >= 0
                      || giaTri.indexOf('\n') >= 0
                      || giaTri.indexOf('\r') >= 0;

        if (!canBoc) {
            return giaTri;
        }
        return '"' + giaTri.replace("\"", "\"\"") + '"';
    }
}
