package com.bluemoon.service;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.dao.*;
import com.bluemoon.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Nghiep vu quan ly ho khau, nhan khau, bien dong, tam tru va tam vang. */
public class HoKhauService {

    private final HoKhauDAO   hoKhauDAO   = new HoKhauDAO();
    private final NhanKhauDAO nhanKhauDAO = new NhanKhauDAO();
    private final BienDongDAO bienDongDAO = new BienDongDAO();
    private final CanHoDAO    canHoDAO    = new CanHoDAO();
    private final TamTruTamVangDAO tamDAO = new TamTruTamVangDAO();

    // ----------------------------- HO KHAU -----------------------------

    public List<HoKhau> layDanhSachHo() throws SQLException {
        return hoKhauDAO.findAll();
    }

    public List<HoKhau> layHoDangO() throws SQLException {
        return hoKhauDAO.findDangO();
    }

    public HoKhau layHo(int id) throws SQLException {
        return hoKhauDAO.findById(id);
    }

    public List<HoKhau> timHo(String tuKhoa) throws SQLException {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return hoKhauDAO.findAll();
        }
        return hoKhauDAO.timKiem(tuKhoa.trim());
    }

    public void themHo(HoKhau h) throws SQLException {
        kiemTraHo(h);
        kiemTraChuHo(h);
        if (hoKhauDAO.trungMaHoKhau(h.getMaHoKhau(), 0)) {
            throw new IllegalArgumentException(
                    "Mã hộ khẩu đã tồn tại");
        }
        hoKhauDAO.insert(h);
    }

    public void capNhatHo(HoKhau h) throws SQLException {
        kiemTraHo(h);
        kiemTraChuHo(h);
        if (hoKhauDAO.trungMaHoKhau(h.getMaHoKhau(), h.getId())) {
            throw new IllegalArgumentException(
                    "Mã hộ khẩu đã tồn tại");
        }
        hoKhauDAO.update(h);
    }

    /**
     * Xoa ho gia dinh.
     *
     * Ho da tung nop tien thi khong duoc xoa - xoa di la mat lich su thu chi.
     * Truong hop chuyen di, hay doi trang thai thanh DA_CHUYEN_DI thay vi xoa.
     */
    public void xoaHo(int hoKhauId) throws SQLException {
        if (hoKhauDAO.coGiaoDich(hoKhauId)) {
            throw new IllegalArgumentException(
                    "Hộ này đã có khoản phải thu hoặc lịch sử nộp tiền nên không thể xoá. "
                  + "Nếu hộ chuyển đi, hãy đổi trạng thái thành Đã chuyển đi.");
        }
        List<NhanKhau> dsNhanKhau = nhanKhauDAO.findByHoKhau(hoKhauId);
        if (!dsNhanKhau.isEmpty()) {
            throw new IllegalArgumentException(
                    "Hộ này còn " + dsNhanKhau.size()
                  + " nhân khẩu, hãy chuyển hoặc xoá hết trước");
        }
        hoKhauDAO.delete(hoKhauId);
    }

    // ---------------------------- NHAN KHAU ----------------------------

    public List<NhanKhau> layDanhSachNhanKhau() throws SQLException {
        return nhanKhauDAO.findAll();
    }

    public List<NhanKhau> layNhanKhauCuaHo(int hoKhauId) throws SQLException {
        return nhanKhauDAO.findByHoKhau(hoKhauId);
    }

    public List<NhanKhau> timNhanKhau(String tuKhoa) throws SQLException {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return nhanKhauDAO.findAll();
        }
        return nhanKhauDAO.timKiem(tuKhoa.trim());
    }

    public void themNhanKhau(NhanKhau nk) throws SQLException {
        kiemTraNhanKhau(nk);
        if (nhanKhauDAO.trungCccd(nk.getCccd(), 0)) {
            throw new IllegalArgumentException("Số CCCD đã tồn tại");
        }
        nhanKhauDAO.insert(nk);
    }

    public void capNhatNhanKhau(NhanKhau nk) throws SQLException {
        kiemTraNhanKhau(nk);
        if (nhanKhauDAO.trungCccd(nk.getCccd(), nk.getId())) {
            throw new IllegalArgumentException("Số CCCD đã tồn tại");
        }
        nhanKhauDAO.update(nk);
    }

    public void xoaNhanKhau(int nhanKhauId) throws SQLException {
        if (nhanKhauDAO.dangLaChuHo(nhanKhauId)) {
            throw new IllegalArgumentException(
                    "Người này đang là chủ hộ. "
                  + "Hãy đổi chủ hộ sang người khác trước khi xoá.");
        }
        nhanKhauDAO.delete(nhanKhauId);
    }

    // --------------------------- BIEN DONG -----------------------------

    /**
     * Ghi nhan mot bien dong nhan khau va cap nhat trang thai nguoi do.
     *
     * Bien dong va trang thai luon di cung nhau: ghi nhan "chuyen di" ma van de
     * trang thai THUONG_TRU thi bao cao nhan khau se sai.
     */
    public void ghiNhanBienDong(BienDongNhanKhau bd) throws SQLException {
        if (bd.getNgayBienDong() == null) {
            throw new IllegalArgumentException(
                    "Chưa chọn ngày biến động");
        }
        if (bd.getNgayBienDong().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ngày biến động không được ở tương lai");
        }

        // Tach ho va chuyen den phai chuyen nguoi sang ho moi. Truoc day chi
        // ghi lai bien dong ma nhan_khau.ho_khau_id khong doi (BUG-11), va
        // ho_khau_moi_id tro toi ho khong ton tai van duoc luu (BUG-12).
        boolean doiHo = BienDongNhanKhau.TACH_HO.equals(bd.getLoaiBienDong())
                     || BienDongNhanKhau.CHUYEN_DEN.equals(bd.getLoaiBienDong());
        if (doiHo) {
            if (bd.getHoKhauMoiId() == null) {
                throw new IllegalArgumentException(
                        "Tách hộ hoặc chuyển đến phải chọn hộ mới");
            }
            HoKhau hoMoi = hoKhauDAO.findById(bd.getHoKhauMoiId());
            if (hoMoi == null || !HoKhau.DANG_O.equals(hoMoi.getTrangThai())) {
                throw new IllegalArgumentException(
                        "Hộ mới không tồn tại hoặc đã chuyển đi");
            }
            NhanKhau nk = nhanKhauDAO.findById(bd.getNhanKhauId());
            if (nk == null) {
                throw new IllegalArgumentException("Không tìm thấy nhân khẩu");
            }
            // Chuyen den lai dung ho cu (vi du di hoc ve) la hop le; tach ho thi
            // ho moi phai khac ho dang o.
            if (BienDongNhanKhau.TACH_HO.equals(bd.getLoaiBienDong())
                    && bd.getHoKhauMoiId().equals(nk.getHoKhauId())) {
                throw new IllegalArgumentException(
                        "Hộ mới trùng với hộ hiện tại của người này");
            }
            if (nhanKhauDAO.dangLaChuHo(bd.getNhanKhauId())) {
                throw new IllegalArgumentException(
                        "Người này đang là chủ hộ. Hãy đổi chủ hộ trước khi chuyển sang hộ khác.");
            }
        } else if (bd.getHoKhauMoiId() != null
                && hoKhauDAO.findById(bd.getHoKhauMoiId()) == null) {
            throw new IllegalArgumentException("Hộ mới không tồn tại");
        }

        // Bien dong, trang thai va ho khau luon di cung nhau trong MOT
        // transaction (BUG-13): ghi nhan "chuyen di" ma van de trang thai
        // THUONG_TRU thi bao cao nhan khau se sai.
        DatabaseConnection.giaoDich(c -> {
            bienDongDAO.insert(c, bd);
            switch (bd.getLoaiBienDong()) {
                case BienDongNhanKhau.CHUYEN_DI ->
                        nhanKhauDAO.capNhatTrangThai(c, bd.getNhanKhauId(),
                                NhanKhau.DA_CHUYEN_DI);
                case BienDongNhanKhau.TU ->
                        nhanKhauDAO.capNhatTrangThai(c, bd.getNhanKhauId(),
                                NhanKhau.DA_MAT);
                case BienDongNhanKhau.CHUYEN_DEN, BienDongNhanKhau.SINH ->
                        nhanKhauDAO.capNhatTrangThai(c, bd.getNhanKhauId(),
                                NhanKhau.THUONG_TRU);
                default -> {
                    // TACH_HO: nguoi do van thuong tru, chi doi ho khau
                }
            }
            if (doiHo) {
                nhanKhauDAO.capNhatHoKhau(c, bd.getNhanKhauId(), bd.getHoKhauMoiId());
            }
        });
    }

    public List<BienDongNhanKhau> layDanhSachBienDong() throws SQLException {
        return bienDongDAO.findAll();
    }

    public List<BienDongNhanKhau> layBienDongCuaNguoi(int nhanKhauId)
            throws SQLException {
        return bienDongDAO.findByNhanKhau(nhanKhauId);
    }

    // ----------------------- TAM TRU / TAM VANG ------------------------

    public List<TamTru> layDanhSachTamTru() throws SQLException {
        return tamDAO.findAllTamTru();
    }

    public void themTamTru(TamTru tt) throws SQLException {
        if (tt.getHoTen() == null || tt.getHoTen().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập họ tên");
        }
        kiemTraKhoangNgay(tt.getTuNgay(), tt.getDenNgay());
        tamDAO.insertTamTru(tt);
    }

    public void xoaTamTru(int id) throws SQLException {
        tamDAO.deleteTamTru(id);
    }

    public List<TamVang> layDanhSachTamVang() throws SQLException {
        return tamDAO.findAllTamVang();
    }

    /** Dang ky tam vang, dong thoi doi trang thai nhan khau sang TAM_VANG. */
    public void themTamVang(TamVang tv) throws SQLException {
        if (tv.getNhanKhauId() <= 0) {
            throw new IllegalArgumentException("Chưa chọn nhân khẩu");
        }
        kiemTraKhoangNgay(tv.getTuNgay(), tv.getDenNgay());
        NhanKhau nk = nhanKhauDAO.findById(tv.getNhanKhauId());
        if (nk == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân khẩu");
        }
        if (!NhanKhau.THUONG_TRU.equals(nk.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ đăng ký tạm vắng cho người đang thường trú");
        }
        DatabaseConnection.giaoDich(c -> {
            tamDAO.insertTamVang(c, tv);
            nhanKhauDAO.capNhatTrangThai(c, tv.getNhanKhauId(), NhanKhau.TAM_VANG);
        });
    }

    /**
     * Xoa (ket thuc) mot dang ky tam vang.
     *
     * Neu nguoi do dang o trang thai TAM_VANG thi tra ve THUONG_TRU. Khong lam
     * vay thi nguoi da ve van bi tinh la vang mat mai mai. Nguoi da chuyen di
     * hoac da mat thi giu nguyen trang thai.
     */
    public void xoaTamVang(int id) throws SQLException {
        DatabaseConnection.giaoDich(c -> {
            Integer nhanKhauId = tamDAO.findNhanKhauIdCuaTamVang(c, id);
            tamDAO.deleteTamVang(c, id);
            if (nhanKhauId != null) {
                nhanKhauDAO.capNhatTrangThaiNeu(c, nhanKhauId,
                        NhanKhau.TAM_VANG, NhanKhau.THUONG_TRU);
            }
        });
    }

    // ------------------------------ CAN HO -----------------------------

    public List<CanHo> layDanhSachCanHo() throws SQLException {
        return canHoDAO.findAll();
    }

    public List<CanHo> layCanHoTrong() throws SQLException {
        return canHoDAO.findTrong();
    }

    public void themCanHo(CanHo ch) throws SQLException {
        if (ch.getSoCanHo() == null || ch.getSoCanHo().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập số căn hộ");
        }
        if (ch.getDienTich() == null || ch.getDienTich().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Diện tích phải lớn hơn 0");
        }
        if (ch.getTang() < 1 || ch.getTang() > 30) {
            throw new IllegalArgumentException("Tầng phải từ 1 đến 30");
        }
        ch.setSoCanHo(ch.getSoCanHo().trim());
        if (canHoDAO.trungSoCanHo(ch.getSoCanHo())) {
            throw new IllegalArgumentException(
                    "Căn hộ " + ch.getSoCanHo() + " đã tồn tại");
        }
        canHoDAO.insert(ch);
    }

    // ------------------------- Kiem tra hop le -------------------------

    private void kiemTraHo(HoKhau h) {
        if (h.getMaHoKhau() == null || h.getMaHoKhau().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập mã hộ khẩu");
        }
        if (h.getCanHoId() <= 0) {
            throw new IllegalArgumentException("Chưa chọn căn hộ");
        }
        if (h.getNgayLap() == null) {
            throw new IllegalArgumentException("Chưa chọn ngày lập");
        }
        if (h.getNgayLap().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ngày lập không được ở tương lai");
        }
    }

    /** Mot nguoi chi lam chu mot ho (BUG-10). */
    private void kiemTraChuHo(HoKhau h) throws SQLException {
        if (h.getChuHoId() != null
                && hoKhauDAO.laChuHoNoiKhac(h.getChuHoId(), h.getId())) {
            throw new IllegalArgumentException(
                    "Người này đang là chủ hộ của một hộ khác");
        }
    }

    private void kiemTraNhanKhau(NhanKhau nk) {
        if (nk.getHoTen() == null || nk.getHoTen().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập họ tên");
        }
        if (nk.getNgaySinh() != null && nk.getNgaySinh().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ngày sinh không được ở tương lai");
        }
        if (nk.getCccd() != null && !nk.getCccd().isBlank()
                && !nk.getCccd().matches("^\\d{12}$")) {
            throw new IllegalArgumentException("CCCD phải gồm đúng 12 chữ số");
        }
        if (nk.getNgayThem() == null) {
            nk.setNgayThem(LocalDate.now());
        }
    }

    private void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException(
                    "Chưa nhập đủ ngày bắt đầu và kết thúc");
        }
        if (denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException(
                    "Ngày kết thúc không được trước ngày bắt đầu");
        }
    }
}
