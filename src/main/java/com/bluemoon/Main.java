package com.bluemoon;

import com.bluemoon.view.LoginFrame;

import javax.swing.*;
import java.awt.*;

/** Diem khoi dong cua ung dung. */
public class Main {

    public static void main(String[] args) {
        datGiaoDienHeDieuHanh();
        datFontHoTroTiengViet();

        // Moi thao tac len giao dien Swing phai chay tren Event Dispatch Thread.
        // Tao cua so o luong main co the gay treo hoac ve sai trong mot so truong hop.
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /** Dung giao dien cua he dieu hanh thay vi giao dien mac dinh cua Java. */
    private static void datGiaoDienHeDieuHanh() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Khong dat duoc thi dung giao dien mac dinh, khong phai loi nghiem trong
            System.err.println("Không đặt được giao diện hệ điều hành: "
                    + ex.getMessage());
        }
    }

    /**
     * Dat font cho toan bo ung dung.
     *
     * Font mac dinh cua Java tren mot so may khong co day du dau tieng Viet,
     * khien chu bi vo thanh o vuong. Chon font he thong co san va dat mot lan
     * cho moi thanh phan.
     */
    private static void datFontHoTroTiengViet() {
        Font font = timFontCoSan("Segoe UI", "Tahoma", "Arial", "SansSerif");

        for (Object khoa : UIManager.getLookAndFeelDefaults().keySet()) {
            if (khoa instanceof String ten && ten.endsWith(".font")) {
                UIManager.put(khoa, font);
            }
        }
    }

    private static Font timFontCoSan(String... tenUuTien) {
        String[] coSan = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                            .getAvailableFontFamilyNames();
        for (String ten : tenUuTien) {
            for (String coSanTen : coSan) {
                if (coSanTen.equalsIgnoreCase(ten)) {
                    return new Font(ten, Font.PLAIN, 13);
                }
            }
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }
}
