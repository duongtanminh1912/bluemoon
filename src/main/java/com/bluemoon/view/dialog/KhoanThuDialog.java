package com.bluemoon.view.dialog;

import com.bluemoon.model.KhoanThu;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.util.Session;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/**
 * Hop thoai tao hoac sua khoan thu.
 *
 * Form doi hinh theo lua chon: chon "Tu nguyen" thi o don gia tat di, vi ho tu
 * quyet muc dong. Chon "Theo so luong" thi hien them o chon loai xe.
 */
public class KhoanThuDialog extends JDialog {

    private final JTextField txtTen      = new JTextField(24);
    private final JComboBox<String> cbLoai =
            new JComboBox<>(new String[]{"Bắt buộc", "Tự nguyện"});
    private final JComboBox<String> cbCachTinh = new JComboBox<>(
            new String[]{"Theo diện tích", "Theo số lượng", "Số tiền cố định"});
    private final JComboBox<String> cbLoaiXe =
            new JComboBox<>(new String[]{"Xe máy", "Ô tô"});
    private final JTextField txtDonGia   = new JTextField(14);
    private final JTextField txtKyThu    = new JTextField(12);
    private final JTextField txtNgayBatDau = new JTextField(12);
    private final JTextField txtHanNop   = new JTextField(12);
    private final JTextField txtGhiChu   = new JTextField(24);

    private final JLabel lblDonVi = new JLabel();

    private final KhoanThu khoanThu;
    private boolean daLuu = false;

    /** @param sanCo null khi tao moi, khac null khi sua */
    public KhoanThuDialog(Window cha, KhoanThu sanCo) {
        super(cha, sanCo == null ? "Tạo khoản thu mới" : "Sửa khoản thu",
              ModalityType.APPLICATION_MODAL);

        this.khoanThu = (sanCo == null) ? new KhoanThu() : sanCo;

        Form form = new Form();
        form.them("Tên khoản thu:", txtTen);
        form.them("Loại:", cbLoai);
        form.them("Cách tính:", cbCachTinh);
        form.them("Loại xe:", cbLoaiXe);

        JPanel oDonGia = new JPanel(new BorderLayout(6, 0));
        oDonGia.add(txtDonGia, BorderLayout.CENTER);
        oDonGia.add(lblDonVi, BorderLayout.EAST);
        form.them("Đơn giá:", oDonGia);

        form.them("Kỳ thu:", txtKyThu);
        form.themGoiY("Tháng ghi dạng 2026-09, đợt quyên góp ghi dạng DOT-2026-01");
        form.them("Ngày bắt đầu:", txtNgayBatDau);
        form.them("Hạn nộp:", txtHanNop);
        form.themGoiY("Ngày ghi dạng dd/MM/yyyy");
        form.them("Ghi chú:", txtGhiChu);

        JButton btnLuu = UiUtil.nutChinh("Lưu");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnLuu, btnHuy), BorderLayout.SOUTH);

        cbLoai.addActionListener(e -> capNhatHienThi());
        cbCachTinh.addActionListener(e -> capNhatHienThi());

        napDuLieu(sanCo);
        capNhatHienThi();

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnLuu);
    }

    private void napDuLieu(KhoanThu kt) {
        if (kt == null) {
            txtKyThu.setText(KhoanThuService.kyThuHienTai());
            txtNgayBatDau.setText(CurrencyUtil.ngay(LocalDate.now()));
            txtHanNop.setText(CurrencyUtil.ngay(
                    LocalDate.now().plusDays(20)));
            return;
        }
        txtTen.setText(kt.getTenKhoanThu());
        cbLoai.setSelectedIndex(kt.laBatBuoc() ? 0 : 1);
        cbCachTinh.setSelectedIndex(switch (kt.getCachTinh()) {
            case KhoanThu.THEO_DIEN_TICH  -> 0;
            case KhoanThu.THEO_SO_LUONG   -> 1;
            default                       -> 2;
        });
        if (KhoanThu.O_TO.equals(kt.getDoiTuong())) {
            cbLoaiXe.setSelectedIndex(1);
        }
        txtDonGia.setText(CurrencyUtil.so(kt.getDonGia()));
        txtKyThu.setText(kt.getKyThu());
        txtNgayBatDau.setText(CurrencyUtil.ngay(kt.getNgayBatDau()));
        txtHanNop.setText(CurrencyUtil.ngay(kt.getHanNop()));
        txtGhiChu.setText(kt.getGhiChu());
    }

    /** Bat tat cac o theo lua chon hien tai, de nguoi dung khong nhap thua. */
    private void capNhatHienThi() {
        boolean batBuoc  = cbLoai.getSelectedIndex() == 0;
        int cachTinh     = cbCachTinh.getSelectedIndex();
        boolean theoSoLuong = cachTinh == 1;

        cbCachTinh.setEnabled(batBuoc);
        cbLoaiXe.setEnabled(batBuoc && theoSoLuong);
        txtDonGia.setEnabled(batBuoc);

        if (!batBuoc) {
            txtDonGia.setText("");
            lblDonVi.setText("(hộ tự quyết mức đóng)");
        } else {
            lblDonVi.setText(switch (cachTinh) {
                case 0  -> "đ / m²";
                case 1  -> "đ / xe / tháng";
                default -> "đ / hộ";
            });
        }
    }

    private void luu() {
        try {
            boolean batBuoc = cbLoai.getSelectedIndex() == 0;

            khoanThu.setTenKhoanThu(txtTen.getText().trim());
            khoanThu.setLoai(batBuoc ? KhoanThu.BAT_BUOC : KhoanThu.TU_NGUYEN);
            khoanThu.setKyThu(txtKyThu.getText().trim());
            khoanThu.setNgayBatDau(CurrencyUtil.docNgay(txtNgayBatDau.getText()));
            khoanThu.setHanNop(CurrencyUtil.docNgay(txtHanNop.getText()));
            khoanThu.setGhiChu(txtGhiChu.getText().trim());
            khoanThu.setNguoiTaoId(Session.getIdNguoiDung());

            if (batBuoc) {
                khoanThu.setCachTinh(switch (cbCachTinh.getSelectedIndex()) {
                    case 0  -> KhoanThu.THEO_DIEN_TICH;
                    case 1  -> KhoanThu.THEO_SO_LUONG;
                    default -> KhoanThu.SO_TIEN_CO_DINH;
                });
                khoanThu.setDoiTuong(
                        cbCachTinh.getSelectedIndex() == 1
                        ? (cbLoaiXe.getSelectedIndex() == 0
                           ? KhoanThu.XE_MAY : KhoanThu.O_TO)
                        : null);
                khoanThu.setDonGia(CurrencyUtil.docTien(txtDonGia.getText()));
            } else {
                khoanThu.setCachTinh(KhoanThu.SO_TIEN_CO_DINH);
                khoanThu.setDoiTuong(null);
                khoanThu.setDonGia(java.math.BigDecimal.ZERO);
            }

            // Kiem tra truoc khi dong hop thoai, de nguoi dung sua tai cho
            KhoanThuService.kiemTraHopLe(khoanThu);

            daLuu = true;
            dispose();

        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public KhoanThu getKhoanThu() {
        return khoanThu;
    }
}
