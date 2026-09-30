package com.bluemoon.view;

import javax.swing.*;
import java.awt.*;

/**
 * Bang xep cac o nhap lieu theo hai cot: nhan ben trai, o nhap ben phai.
 *
 * Dung GridBagLayout chu khong dat toa do tuyet doi (setLayout(null)). Toa do
 * tuyet doi trong nhu y luc thiet ke nhung vo ngay khi nguoi dung doi co cua so
 * hoac may co do phan giai khac.
 */
public class Form extends JPanel {

    private int dongHienTai = 0;

    public Form() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
    }

    /** Them mot dong: nhan va o nhap. Tra lai chinh o nhap de gan bien. */
    public <T extends JComponent> T them(String nhan, T o) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 4, 5, 4);
        gc.gridy = dongHienTai;

        gc.gridx = 0;
        gc.anchor = GridBagConstraints.LINE_END;
        gc.fill = GridBagConstraints.NONE;
        gc.weightx = 0;
        add(new JLabel(nhan), gc);

        gc.gridx = 1;
        gc.anchor = GridBagConstraints.LINE_START;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        add(o, gc);

        dongHienTai++;
        return o;
    }

    /** Them mot thanh phan chiem ca hai cot, vi du dong ghi chu hoac duong ke. */
    public <T extends JComponent> T themCaDong(T o) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 4, 5, 4);
        gc.gridy = dongHienTai;
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        add(o, gc);

        dongHienTai++;
        return o;
    }

    /** Dong chu nho mau xam, dung de giai thich dinh dang can nhap. */
    public void themGoiY(String chu) {
        JLabel l = new JLabel(chu);
        l.setFont(l.getFont().deriveFont(Font.ITALIC, 11.5f));
        l.setForeground(new Color(0x6B7785));
        themCaDong(l);
    }

    /** Thanh nut OK / Huy o cuoi hop thoai. */
    public static JPanel thanhNut(JButton... nut) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(0xE0E4E8)));
        for (JButton b : nut) {
            p.add(b);
        }
        return p;
    }
}
