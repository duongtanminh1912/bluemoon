package com.bluemoon.view.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Lop nen cho moi bang trong ung dung.
 *
 * Diem quan trong nhat la ham getAt: no tra ve DOI TUONG cua dong, khong phai
 * noi dung o bang. Nho vay doan xu ly nut Sua chi can:
 *
 *     int dong = UiUtil.dongDangChon(bang);
 *     HoKhau ho = model.getAt(dong);
 *
 * thay vi doc nguoc tung o rooi ghep lai thanh doi tuong - cach do vua dai vua
 * de sai khi doi thu tu cot.
 *
 * @param <T> kieu doi tuong cua mot dong
 */
public abstract class BangModel<T> extends AbstractTableModel {

    private final String[] tenCot;
    private List<T> duLieu = new ArrayList<>();

    protected BangModel(String... tenCot) {
        this.tenCot = tenCot;
    }

    /** Thay toan bo du lieu va ve lai bang. */
    public void setDuLieu(List<T> ds) {
        this.duLieu = (ds == null) ? new ArrayList<>() : ds;
        fireTableDataChanged();
    }

    public List<T> getDuLieu() {
        return duLieu;
    }

    /** Doi tuong o dong thu row. Tra ve null neu chi so khong hop le. */
    public T getAt(int row) {
        if (row < 0 || row >= duLieu.size()) {
            return null;
        }
        return duLieu.get(row);
    }

    @Override
    public int getRowCount() {
        return duLieu.size();
    }

    @Override
    public int getColumnCount() {
        return tenCot.length;
    }

    @Override
    public String getColumnName(int cot) {
        return tenCot[cot];
    }

    /** Bang chi de xem, moi thay doi deu qua form rieng. */
    @Override
    public boolean isCellEditable(int dong, int cot) {
        return false;
    }

    @Override
    public Object getValueAt(int dong, int cot) {
        T doiTuong = getAt(dong);
        return doiTuong == null ? "" : layGiaTri(doiTuong, cot);
    }

    /** Lop con chi can khai bao lay gia tri nao cho cot nao. */
    protected abstract Object layGiaTri(T doiTuong, int cot);
}
