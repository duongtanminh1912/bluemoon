package com.bluemoon.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Bieu do cot so sanh hai gia tri tren moi muc: phai thu va da thu.
 *
 * Tu ve bang Java2D thay vi dung JFreeChart, de du an chi phu thuoc vao dung
 * mot thu vien ngoai la driver MySQL. Voi mot bieu do cot don gian thi luong
 * ma nguon can viet khong nhieu hon la cau hinh cho mot thu vien.
 */
public class BieuDoCot extends JPanel {

    /** Mot muc tren truc ngang: ten va hai gia tri de so sanh. */
    public record Muc(String ten, BigDecimal phaiThu, BigDecimal daThu) {
    }

    private static final Color MAU_PHAI_THU = new Color(0xB8C7D6);
    private static final Color MAU_DA_THU   = new Color(0x2E6DA4);
    private static final int LE_TRAI   = 70;
    private static final int LE_PHAI   = 16;
    private static final int LE_TREN   = 34;
    private static final int LE_DUOI   = 54;

    private List<Muc> dsMuc = new ArrayList<>();
    private String tieuDe = "";

    public BieuDoCot() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 230));
        setBorder(BorderFactory.createLineBorder(UiUtil.XAM_VIEN));
    }

    public void setDuLieu(String tieuDe, List<Muc> dsMuc) {
        this.tieuDe = tieuDe;
        this.dsMuc = (dsMuc == null) ? new ArrayList<>() : dsMuc;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(new Color(0x243746));
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g2.drawString(tieuDe, LE_TRAI, 20);

        if (dsMuc.isEmpty()) {
            g2.setColor(new Color(0x8A97A3));
            g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            g2.drawString("Kỳ này chưa có dữ liệu để vẽ biểu đồ",
                          LE_TRAI, getHeight() / 2);
            g2.dispose();
            return;
        }

        int rongVe = getWidth() - LE_TRAI - LE_PHAI;
        int caoVe  = getHeight() - LE_TREN - LE_DUOI;

        double lonNhat = 0;
        for (Muc m : dsMuc) {
            lonNhat = Math.max(lonNhat, m.phaiThu().doubleValue());
            lonNhat = Math.max(lonNhat, m.daThu().doubleValue());
        }
        if (lonNhat <= 0) {
            lonNhat = 1;
        }

        veLuoiVaTrucDoc(g2, lonNhat, rongVe, caoVe);

        // Moi muc chiem mot o, trong do hai cot dat canh nhau
        int rongMoiMuc = rongVe / dsMuc.size();
        int rongCot    = Math.max(8, Math.min(34, (rongMoiMuc - 16) / 2));

        for (int i = 0; i < dsMuc.size(); i++) {
            Muc m = dsMuc.get(i);
            int giuaMuc = LE_TRAI + i * rongMoiMuc + rongMoiMuc / 2;

            veCot(g2, giuaMuc - rongCot - 2, m.phaiThu().doubleValue(),
                  lonNhat, caoVe, rongCot, MAU_PHAI_THU);
            veCot(g2, giuaMuc + 2, m.daThu().doubleValue(),
                  lonNhat, caoVe, rongCot, MAU_DA_THU);

            veTenMuc(g2, m.ten(), giuaMuc, rongMoiMuc);
        }

        veChuThich(g2);
        g2.dispose();
    }

    private void veLuoiVaTrucDoc(Graphics2D g2, double lonNhat,
                                 int rongVe, int caoVe) {
        g2.setFont(getFont().deriveFont(Font.PLAIN, 10.5f));

        for (int i = 0; i <= 4; i++) {
            int y = LE_TREN + caoVe - (caoVe * i / 4);

            g2.setColor(new Color(0xEDF0F3));
            g2.drawLine(LE_TRAI, y, LE_TRAI + rongVe, y);

            g2.setColor(new Color(0x7C8A97));
            String nhan = rutGon(lonNhat * i / 4);
            int rongChu = g2.getFontMetrics().stringWidth(nhan);
            g2.drawString(nhan, LE_TRAI - rongChu - 8, y + 4);
        }

        g2.setColor(new Color(0xC8D0D8));
        g2.drawLine(LE_TRAI, LE_TREN, LE_TRAI, LE_TREN + caoVe);
    }

    private void veCot(Graphics2D g2, int x, double giaTri, double lonNhat,
                       int caoVe, int rongCot, Color mau) {
        int caoCot = (int) Math.round(caoVe * giaTri / lonNhat);
        if (caoCot < 1 && giaTri > 0) {
            caoCot = 1;                     // van thay duoc khi gia tri rat nho
        }
        int y = LE_TREN + caoVe - caoCot;

        g2.setColor(mau);
        g2.fill(new Rectangle2D.Double(x, y, rongCot, caoCot));
    }

    private void veTenMuc(Graphics2D g2, String ten, int giuaMuc, int rongMoiMuc) {
        g2.setColor(new Color(0x51606E));
        g2.setFont(getFont().deriveFont(Font.PLAIN, 10.5f));

        String hienThi = catBot(g2, ten, rongMoiMuc - 6);
        int rongChu = g2.getFontMetrics().stringWidth(hienThi);
        g2.drawString(hienThi, giuaMuc - rongChu / 2, getHeight() - LE_DUOI + 18);
    }

    private void veChuThich(Graphics2D g2) {
        int y = getHeight() - 16;

        g2.setColor(MAU_PHAI_THU);
        g2.fillRect(LE_TRAI, y - 9, 12, 11);
        g2.setColor(new Color(0x51606E));
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11.5f));
        g2.drawString("Phải thu", LE_TRAI + 18, y);

        g2.setColor(MAU_DA_THU);
        g2.fillRect(LE_TRAI + 90, y - 9, 12, 11);
        g2.setColor(new Color(0x51606E));
        g2.drawString("Đã thu", LE_TRAI + 108, y);
    }

    /** 12500000 -> "12,5 tr" de nhan truc doc khong bi dai loe loet. */
    private String rutGon(double giaTri) {
        if (giaTri >= 1_000_000_000) {
            return String.format("%.1f tỷ", giaTri / 1_000_000_000);
        }
        if (giaTri >= 1_000_000) {
            return String.format("%.1f tr", giaTri / 1_000_000);
        }
        if (giaTri >= 1_000) {
            return String.format("%.0f ng", giaTri / 1_000);
        }
        return String.format("%.0f", giaTri);
    }

    private String catBot(Graphics2D g2, String chu, int rongToiDa) {
        if (g2.getFontMetrics().stringWidth(chu) <= rongToiDa) {
            return chu;
        }
        String ketQua = chu;
        while (ketQua.length() > 1
                && g2.getFontMetrics().stringWidth(ketQua + "…") > rongToiDa) {
            ketQua = ketQua.substring(0, ketQua.length() - 1);
        }
        return ketQua + "…";
    }
}
