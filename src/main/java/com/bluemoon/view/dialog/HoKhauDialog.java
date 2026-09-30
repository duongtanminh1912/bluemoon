package com.bluemoon.view.dialog;

import com.bluemoon.model.CanHo;
import com.bluemoon.model.HoKhau;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai them hoac sua ho gia dinh. */
public class HoKhauDialog extends JDialog {

    private final JTextField txtMaHoKhau = new JTextField(16);
    private final JComboBox<CanHo> cbCanHo = new JComboBox<>();
    private final JComboBox<NhanKhau> cbChuHo = new JComboBox<>();
    private final JTextField txtNgayLap = new JTextField(12);
    private final JComboBox<String> cbTrangThai =
            new JComboBox<>(new String[]{"Đang ở", "Đã chuyển đi"});

    private final HoKhau hoKhau;
    private boolean daLuu = false;

    /**
     * @param dsCanHo     can ho co the chon. Khi tao moi chi nen truyen can ho
     *                    con trong; khi sua phai them ca can ho hien tai cua ho.
     * @param dsNhanKhau  nhan khau co the lam chu ho (thuong la nguoi trong ho)
     */
    public HoKhauDialog(Window cha, HoKhau sanCo,
                        List<CanHo> dsCanHo, List<NhanKhau> dsNhanKhau) {
        super(cha, sanCo == null ? "Thêm hộ gia đình" : "Sửa hộ gia đình",
              ModalityType.APPLICATION_MODAL);

        this.hoKhau = (sanCo == null) ? new HoKhau() : sanCo;

        for (CanHo ch : dsCanHo) {
            cbCanHo.addItem(ch);
        }
        cbChuHo.addItem(null);          // cho phep chua co chu ho
        for (NhanKhau nk : dsNhanKhau) {
            cbChuHo.addItem(nk);
        }
        cbChuHo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> ds, Object giaTri, int chiSo,
                    boolean daChon, boolean coTieuDiem) {
                Object hienThi = (giaTri == null) ? "(chưa chọn)" : giaTri;
                return super.getListCellRendererComponent(
                        ds, hienThi, chiSo, daChon, coTieuDiem);
            }
        });

        Form form = new Form();
        form.them("Mã hộ khẩu:", txtMaHoKhau);
        form.them("Căn hộ:", cbCanHo);
        form.them("Chủ hộ:", cbChuHo);
        form.themGoiY("Chủ hộ chọn trong số nhân khẩu đã có. Thêm hộ trước, gán chủ hộ sau.");
        form.them("Ngày lập:", txtNgayLap);
        form.them("Trạng thái:", cbTrangThai);

        JButton btnLuu = UiUtil.nutChinh("Lưu");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnLuu, btnHuy), BorderLayout.SOUTH);

        napDuLieu(sanCo, dsCanHo, dsNhanKhau);

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnLuu);
    }

    private void napDuLieu(HoKhau h, List<CanHo> dsCanHo, List<NhanKhau> dsNhanKhau) {
        if (h == null) {
            txtNgayLap.setText(CurrencyUtil.ngay(LocalDate.now()));
            return;
        }
        txtMaHoKhau.setText(h.getMaHoKhau());
        txtNgayLap.setText(CurrencyUtil.ngay(h.getNgayLap()));
        cbTrangThai.setSelectedIndex(HoKhau.DANG_O.equals(h.getTrangThai()) ? 0 : 1);

        for (int i = 0; i < dsCanHo.size(); i++) {
            if (dsCanHo.get(i).getId() == h.getCanHoId()) {
                cbCanHo.setSelectedIndex(i);
                break;
            }
        }
        if (h.getChuHoId() != null) {
            for (int i = 0; i < dsNhanKhau.size(); i++) {
                if (dsNhanKhau.get(i).getId() == h.getChuHoId()) {
                    cbChuHo.setSelectedIndex(i + 1);   // +1 vi co muc "(chưa chọn)"
                    break;
                }
            }
        }
    }

    private void luu() {
        try {
            CanHo canHo = (CanHo) cbCanHo.getSelectedItem();
            if (canHo == null) {
                throw new IllegalArgumentException("Chưa chọn căn hộ");
            }
            NhanKhau chuHo = (NhanKhau) cbChuHo.getSelectedItem();

            hoKhau.setMaHoKhau(txtMaHoKhau.getText().trim());
            hoKhau.setCanHoId(canHo.getId());
            hoKhau.setChuHoId(chuHo == null ? null : chuHo.getId());
            hoKhau.setNgayLap(CurrencyUtil.docNgay(txtNgayLap.getText()));
            hoKhau.setTrangThai(cbTrangThai.getSelectedIndex() == 0
                                ? HoKhau.DANG_O : HoKhau.DA_CHUYEN_DI);

            daLuu = true;
            dispose();

        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public HoKhau getHoKhau() {
        return hoKhau;
    }
}
