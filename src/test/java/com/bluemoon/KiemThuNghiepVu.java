package com.bluemoon;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.KhoanThu;
import com.bluemoon.model.PhaiThu;
import com.bluemoon.model.ThongKeRow;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.util.CsvExporter;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.util.DocSoUtil;
import com.bluemoon.util.PasswordUtil;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

/**
 * Bo kiem thu logic nghiep vu, chay duoc ma khong can co so du lieu.
 *
 * Tat ca nhung cho de sai nhat cua du an deu la ham tinh thuan tuy: cong thuc
 * tinh phi, quy tac chuyen trang thai, doc so tien nguoi dung go vao. Tach
 * chung ra khoi tang DAO nen kiem thu duoc truc tiep nhu the nay.
 *
 * Cach chay:
 *     javac -encoding UTF-8 -d target/classes  (toan bo ma nguon)
 *     java  -cp target/classes com.bluemoon.KiemThuNghiepVu
 */
public class KiemThuNghiepVu {

    private static int soDat = 0;
    private static int soTruot = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== KIEM THU LOGIC NGHIEP VU BLUEMOON ===\n");

        kiemThuBamMatKhau();
        kiemThuCongThucTinhPhi();
        kiemThuChuyenTrangThai();
        kiemThuDocTienVaNgay();
        kiemThuKiemTraKhoanThu();
        kiemThuTyLeHoanThanh();
        kiemThuDocSoThanhChu();
        kiemThuXuatCsv();

        System.out.println("\n=== KET QUA: " + soDat + " dat, " + soTruot + " truot ===");
        if (soTruot > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    //  1. Bam mat khau
    // ------------------------------------------------------------------
    private static void kiemThuBamMatKhau() {
        nhom("Bam mat khau");

        String hash = PasswordUtil.hash("admin123");

        dung("Mat khau dung thi kiem tra thanh cong",
                PasswordUtil.check("admin123", hash));
        sai("Mat khau sai thi kiem tra that bai",
                PasswordUtil.check("admin124", hash));
        sai("Mat khau rong thi kiem tra that bai",
                PasswordUtil.check("", hash));
        sai("Chuoi hash hong thi tra ve false chu khong nem ngoai le",
                PasswordUtil.check("admin123", "khong-phai-hash"));
        sai("Mat khau null thi tra ve false",
                PasswordUtil.check(null, hash));

        // Salt ngau nhien: cung mot mat khau nhung hai lan bam ra hai chuoi khac
        String hash2 = PasswordUtil.hash("admin123");
        sai("Hai lan bam cung mat khau cho ra hai chuoi khac nhau (co salt)",
                hash.equals(hash2));
        dung("Nhung ca hai chuoi deu kiem tra dung",
                PasswordUtil.check("admin123", hash2));

        sai("Chuoi hash khong chua mat khau goc",
                hash.contains("admin123"));
    }

    // ------------------------------------------------------------------
    //  2. Cong thuc tinh phi - trai tim cua nghiep vu thu phi
    // ------------------------------------------------------------------
    private static void kiemThuCongThucTinhPhi() {
        nhom("Cong thuc tinh so tien phai nop");

        HoKhau ho = new HoKhau();
        ho.setSoCanHo("0601");
        ho.setDienTich(new BigDecimal("75.50"));
        ho.setSoLuongTinhPhi(2);

        // Theo dien tich: 75,50 m2 x 8.500 d/m2 = 641.750 d
        KhoanThu phiDichVu = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, "8500");
        bang("Phi dich vu theo dien tich 75,50 x 8.500",
                new BigDecimal("641750"),
                KhoanThuService.tinhSoTien(phiDichVu, ho));

        // Theo so luong: 2 xe may x 70.000 = 140.000 d
        KhoanThu phiXeMay = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.THEO_SO_LUONG, "70000");
        bang("Phi gui xe 2 xe x 70.000",
                new BigDecimal("140000"),
                KhoanThuService.tinhSoTien(phiXeMay, ho));

        // So tien co dinh: moi ho nhu nhau, khong phu thuoc dien tich
        KhoanThu phiCoDinh = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH, "50000");
        bang("Phi co dinh khong phu thuoc dien tich",
                new BigDecimal("50000"),
                KhoanThuService.tinhSoTien(phiCoDinh, ho));

        // Ho khong co xe thi khong phai nop phi gui xe
        HoKhau hoKhongXe = new HoKhau();
        hoKhongXe.setSoCanHo("0602");
        hoKhongXe.setDienTich(new BigDecimal("92.00"));
        hoKhongXe.setSoLuongTinhPhi(0);
        bang("Ho khong co xe thi phi gui xe bang 0",
                BigDecimal.ZERO,
                KhoanThuService.tinhSoTien(phiXeMay, hoKhongXe));

        // Lam tron ve don vi dong: 68,33 x 7.000 = 478.310 chan
        HoKhau hoLe = new HoKhau();
        hoLe.setSoCanHo("1203");
        hoLe.setDienTich(new BigDecimal("68.33"));
        KhoanThu phiQuanLy = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, "7000");
        bang("Dien tich le van ra so nguyen dong",
                new BigDecimal("478310"),
                KhoanThuService.tinhSoTien(phiQuanLy, hoLe));

        // Truong hop sinh so le: 75,55 x 8.550 = 645.952,50 -> lam tron len 645.953
        HoKhau hoLe2 = new HoKhau();
        hoLe2.setSoCanHo("1204");
        hoLe2.setDienTich(new BigDecimal("75.55"));
        KhoanThu donGiaLe = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, "8550");
        BigDecimal ketQua = KhoanThuService.tinhSoTien(donGiaLe, hoLe2);
        bang("Nua dong duoc lam tron len (645.952,50 -> 645.953)",
                new BigDecimal("645953"), ketQua);
        bang("Ket qua luon co scale 0, khong con phan thap phan",
                0, ketQua.scale());

        // Can ho chua khai dien tich thi phai dung lai, khong duoc tinh ra 0
        HoKhau hoThieuDuLieu = new HoKhau();
        hoThieuDuLieu.setSoCanHo("9999");
        hoThieuDuLieu.setDienTich(null);
        nemLoi("Can ho chua khai dien tich thi nem ngoai le",
                () -> KhoanThuService.tinhSoTien(phiDichVu, hoThieuDuLieu));
    }

    // ------------------------------------------------------------------
    //  3. Quy tac chuyen trang thai phai thu
    // ------------------------------------------------------------------
    private static void kiemThuChuyenTrangThai() {
        nhom("Chuyen trang thai khoan phai nop");

        BigDecimal phaiNop = new BigDecimal("641750");

        bang("Chua nop dong nao",
                PhaiThu.CHUA_NOP,
                PhaiThu.tinhTrangThai(BigDecimal.ZERO, phaiNop));

        bang("Nop mot phan",
                PhaiThu.NOP_MOT_PHAN,
                PhaiThu.tinhTrangThai(new BigDecimal("300000"), phaiNop));

        bang("Nop dung du",
                PhaiThu.DA_NOP_DU,
                PhaiThu.tinhTrangThai(phaiNop, phaiNop));

        bang("Nop thua van tinh la da nop du",
                PhaiThu.DA_NOP_DU,
                PhaiThu.tinhTrangThai(new BigDecimal("700000"), phaiNop));

        bang("Thieu dung 1 dong van la nop mot phan",
                PhaiThu.NOP_MOT_PHAN,
                PhaiThu.tinhTrangThai(new BigDecimal("641749"), phaiNop));

        // So con no khong bao gio am, du da nop thua
        PhaiThu pt = new PhaiThu();
        pt.setSoTienPhaiNop(phaiNop);
        pt.setSoTienDaNop(new BigDecimal("700000"));
        bang("Nop thua thi con no bang 0, khong am",
                BigDecimal.ZERO, pt.getConNo());

        // Cong don nhieu lan nop
        PhaiThu pt2 = new PhaiThu();
        pt2.setSoTienPhaiNop(new BigDecimal("1000000"));
        pt2.setSoTienDaNop(new BigDecimal("400000"));
        bang("Nop 400.000 tren 1.000.000 thi con no 600.000",
                new BigDecimal("600000"), pt2.getConNo());
        bang("... va trang thai la nop mot phan",
                PhaiThu.NOP_MOT_PHAN,
                PhaiThu.tinhTrangThai(pt2.getSoTienDaNop(),
                                      pt2.getSoTienPhaiNop()));
    }

    // ------------------------------------------------------------------
    //  4. Doc so tien va ngay nguoi dung go vao
    // ------------------------------------------------------------------
    private static void kiemThuDocTienVaNgay() {
        nhom("Doc so tien va ngay nguoi dung nhap");

        bang("Go so tran", new BigDecimal("641750"),
                CurrencyUtil.docTien("641750"));
        bang("Go co dau cham ngan cach", new BigDecimal("641750"),
                CurrencyUtil.docTien("641.750"));
        bang("Go co dau cach", new BigDecimal("641750"),
                CurrencyUtil.docTien("641 750"));
        bang("Go kem don vi", new BigDecimal("641750"),
                CurrencyUtil.docTien("641.750 đ"));

        nemLoi("Go chu thi bao loi",
                () -> CurrencyUtil.docTien("mot trieu"));
        nemLoi("Bo trong thi bao loi",
                () -> CurrencyUtil.docTien("  "));

        LocalDate ngay = LocalDate.of(2026, 9, 30);
        bang("Hien thi ngay dang dd/MM/yyyy", "30/09/2026",
                CurrencyUtil.ngay(ngay));
        bang("Doc nguoc lai dung ngay", ngay,
                CurrencyUtil.docNgay("30/09/2026"));
        nemLoi("Ngay sai dinh dang thi bao loi",
                () -> CurrencyUtil.docNgay("2026-09-30"));
        nemLoi("Ngay khong ton tai thi bao loi",
                () -> CurrencyUtil.docNgay("31/02/2026"));

        // Dinh dang tien cho giao dien
        dung("Tien hien thi co dau ngan cach hang nghin",
                CurrencyUtil.tien(new BigDecimal("641750")).contains("."));
    }

    // ------------------------------------------------------------------
    //  5. Kiem tra hop le khi tao khoan thu
    // ------------------------------------------------------------------
    private static void kiemThuKiemTraKhoanThu() {
        nhom("Kiem tra hop le khi tao khoan thu");

        KhoanThu hopLe = taoKhoanThuDayDu();
        khongNemLoi("Khoan thu day du thong tin thi qua duoc",
                () -> KhoanThuService.kiemTraHopLe(hopLe));

        KhoanThu thieuTen = taoKhoanThuDayDu();
        thieuTen.setTenKhoanThu("   ");
        nemLoi("Thieu ten khoan thu thi bao loi",
                () -> KhoanThuService.kiemTraHopLe(thieuTen));

        KhoanThu donGiaKhong = taoKhoanThuDayDu();
        donGiaKhong.setDonGia(BigDecimal.ZERO);
        nemLoi("Khoan bat buoc ma don gia bang 0 thi bao loi",
                () -> KhoanThuService.kiemTraHopLe(donGiaKhong));

        KhoanThu donGiaAm = taoKhoanThuDayDu();
        donGiaAm.setDonGia(new BigDecimal("-100"));
        nemLoi("Don gia am thi bao loi",
                () -> KhoanThuService.kiemTraHopLe(donGiaAm));

        // Khoan tu nguyen khong can don gia
        KhoanThu tuNguyen = taoKhoanThuDayDu();
        tuNguyen.setLoai(KhoanThu.TU_NGUYEN);
        tuNguyen.setDonGia(BigDecimal.ZERO);
        khongNemLoi("Khoan tu nguyen khong can don gia",
                () -> KhoanThuService.kiemTraHopLe(tuNguyen));

        KhoanThu hanTruoc = taoKhoanThuDayDu();
        hanTruoc.setNgayBatDau(LocalDate.of(2026, 9, 20));
        hanTruoc.setHanNop(LocalDate.of(2026, 9, 1));
        nemLoi("Han nop truoc ngay bat dau thi bao loi",
                () -> KhoanThuService.kiemTraHopLe(hanTruoc));

        KhoanThu thieuLoaiXe = taoKhoanThuDayDu();
        thieuLoaiXe.setCachTinh(KhoanThu.THEO_SO_LUONG);
        thieuLoaiXe.setDoiTuong(null);
        nemLoi("Tinh theo so luong ma chua chon loai xe thi bao loi",
                () -> KhoanThuService.kiemTraHopLe(thieuLoaiXe));
    }

    // ------------------------------------------------------------------
    //  6. Ty le hoan thanh trong thong ke
    // ------------------------------------------------------------------
    private static void kiemThuTyLeHoanThanh() {
        nhom("Ty le hoan thanh trong thong ke");

        ThongKeRow batBuoc = new ThongKeRow();
        batBuoc.setLoai(KhoanThu.BAT_BUOC);
        batBuoc.setPhaiThu(new BigDecimal("1000000"));
        batBuoc.setDaThu(new BigDecimal("750000"));
        bang("Thu 750.000 tren 1.000.000 thi ty le 75,0%",
                new BigDecimal("75.0"), batBuoc.getTyLe());
        bang("... va con no 250.000",
                new BigDecimal("250000"), batBuoc.getConNo());

        // Khoan tu nguyen khong co ty le, phai tra ve null de bang hien dau gach
        ThongKeRow tuNguyen = new ThongKeRow();
        tuNguyen.setLoai(KhoanThu.TU_NGUYEN);
        tuNguyen.setPhaiThu(BigDecimal.ZERO);
        tuNguyen.setDaThu(new BigDecimal("5000000"));
        dung("Khoan tu nguyen khong co ty le (tra ve null, khong phai 0%)",
                tuNguyen.getTyLe() == null);

        // Ky chua co du lieu: khong duoc chia cho 0
        ThongKeRow rong = new ThongKeRow();
        rong.setLoai(KhoanThu.BAT_BUOC);
        rong.setPhaiThu(BigDecimal.ZERO);
        rong.setDaThu(BigDecimal.ZERO);
        khongNemLoi("Ky chua co du lieu thi khong nem loi chia cho 0",
                rong::getTyLe);
        dung("... va tra ve null",
                rong.getTyLe() == null);
    }

    // ------------------------------------------------------------------
    //  7. Doc so tien thanh chu tren bien lai
    // ------------------------------------------------------------------
    private static void kiemThuDocSoThanhChu() {
        nhom("Doc so tien thanh chu");

        bang("641.750", "Sáu trăm bốn mươi mốt nghìn bảy trăm năm mươi đồng",
                DocSoUtil.docTien(641750));
        bang("Khong dong", "Không đồng", DocSoUtil.docTien(0));
        bang("1.000.000", "Một triệu đồng", DocSoUtil.docTien(1_000_000));

        // Cac quy tac chinh ta so dem tieng Viet
        bang("21 doc la hai muoi mot (mot -> mot)",
                "hai mươi mốt", DocSoUtil.docBaSo(21));
        bang("25 doc la hai muoi lam (nam -> lam)",
                "hai mươi lăm", DocSoUtil.docBaSo(25));
        bang("15 doc la muoi lam",
                "mười lăm", DocSoUtil.docBaSo(15));
        bang("105 doc la mot tram le nam",
                "một trăm lẻ năm", DocSoUtil.docBaSo(105));
        bang("110 doc la mot tram muoi",
                "một trăm mười", DocSoUtil.docBaSo(110));
        bang("100 doc la mot tram",
                "một trăm", DocSoUtil.docBaSo(100));

        dung("So hang ty doc duoc",
                DocSoUtil.docTien(2_500_000_000L).startsWith("Hai tỷ"));
    }

    // ------------------------------------------------------------------
    //  8. Xuat file CSV
    // ------------------------------------------------------------------
    private static void kiemThuXuatCsv() throws Exception {
        nhom("Xuat bao cao ra CSV");

        File file = File.createTempFile("kiemthu", ".csv");
        file.deleteOnExit();

        CsvExporter.xuat(file,
                List.of("Khoản thu", "Số tiền", "Ghi chú"),
                List.of(
                        new String[]{"Phí dịch vụ", "641750", "bình thường"},
                        new String[]{"Quỹ từ thiện", "200000", "có; dấu chấm phẩy"},
                        new String[]{"Phí khác", "50000", "có \"dấu nháy\""}
                ));

        byte[] byteThô = Files.readAllBytes(file.toPath());
        String noiDung = new String(byteThô, StandardCharsets.UTF_8);

        dung("File bat dau bang BOM UTF-8 de Excel doc dung tieng Viet",
                byteThô.length > 3
                && (byteThô[0] & 0xFF) == 0xEF
                && (byteThô[1] & 0xFF) == 0xBB
                && (byteThô[2] & 0xFF) == 0xBF);

        dung("Giu nguyen dau tieng Viet", noiDung.contains("Phí dịch vụ"));
        dung("Dung dau cham phay de ngan cot",
                noiDung.contains("Khoản thu;Số tiền;Ghi chú"));
        dung("O chua dau cham phay duoc boc trong dau nhay kep",
                noiDung.contains("\"có; dấu chấm phẩy\""));
        dung("Dau nhay kep ben trong o duoc nhan doi",
                noiDung.contains("\"có \"\"dấu nháy\"\"\""));

        long soDong = noiDung.lines().count();
        bang("File co 1 dong tieu de va 3 dong du lieu", 4L, soDong);
    }

    // ------------------------------------------------------------------
    //  Ham dung chung cho bo kiem thu
    // ------------------------------------------------------------------

    private static KhoanThu taoKhoanThu(String loai, String cachTinh, String donGia) {
        KhoanThu kt = new KhoanThu();
        kt.setLoai(loai);
        kt.setCachTinh(cachTinh);
        kt.setDonGia(new BigDecimal(donGia));
        return kt;
    }

    private static KhoanThu taoKhoanThuDayDu() {
        KhoanThu kt = taoKhoanThu(
                KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, "8500");
        kt.setTenKhoanThu("Phí dịch vụ");
        kt.setKyThu("2026-09");
        kt.setNgayBatDau(LocalDate.of(2026, 9, 1));
        kt.setHanNop(LocalDate.of(2026, 9, 20));
        return kt;
    }

    private static void nhom(String ten) {
        System.out.println("\n--- " + ten + " ---");
    }

    private static void dung(String moTa, boolean dieuKien) {
        ghiNhan(moTa, dieuKien, "mong doi dung nhung nhan duoc sai");
    }

    private static void sai(String moTa, boolean dieuKien) {
        ghiNhan(moTa, !dieuKien, "mong doi sai nhung nhan duoc dung");
    }

    private static void bang(String moTa, Object mongDoi, Object thucTe) {
        boolean khop = (mongDoi instanceof BigDecimal a
                     && thucTe instanceof BigDecimal b)
                ? a.compareTo(b) == 0          // so sanh gia tri, bo qua scale
                : java.util.Objects.equals(mongDoi, thucTe);

        ghiNhan(moTa, khop, "mong doi [" + mongDoi + "] nhung nhan duoc [" + thucTe + "]");
    }

    private static void nemLoi(String moTa, Runnable viec) {
        try {
            viec.run();
            ghiNhan(moTa, false, "khong nem ngoai le nao");
        } catch (RuntimeException ex) {
            ghiNhan(moTa, true, "");
        }
    }

    private static void khongNemLoi(String moTa, Runnable viec) {
        try {
            viec.run();
            ghiNhan(moTa, true, "");
        } catch (RuntimeException ex) {
            ghiNhan(moTa, false, "nem ngoai le: " + ex.getMessage());
        }
    }

    private static void ghiNhan(String moTa, boolean dat, String chiTietLoi) {
        if (dat) {
            soDat++;
            System.out.println("  [DAT ] " + moTa);
        } else {
            soTruot++;
            System.out.println("  [TRUOT] " + moTa + " -- " + chiTietLoi);
        }
    }
}
