package com.bluemoon;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.dao.ThongKeDAO;
import com.bluemoon.model.*;
import com.bluemoon.service.*;
import com.bluemoon.util.Session;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Bo kiem thu TICH HOP: goi truc tiep tang service, chay tren MySQL that.
 *
 * KHAC voi KiemThuNghiepVu (khong can CSDL), lop nay XOA VA TAO LAI CSDL
 * "bluemoon" truoc moi nhom kiem thu bang cach chay lai database/01_schema.sql
 * va database/02_du_lieu_mau.sql. Vi vay TUYET DOI KHONG tro no vao CSDL that.
 * Chuong trinh tu choi chay neu khong co -Dbluemoon.tichhop.choPhepReset=true.
 *
 * ---------------------------------------------------------------------------
 * CACH CHAY VOI MYSQL TRONG DOCKER (khong sua src/main/resources/db.properties)
 * ---------------------------------------------------------------------------
 * 1. Khoi dong MySQL 8.4 thu nghiem (cong 3307, mat khau root "test"):
 *      docker run -d --name bluemoon-mysql-test -e MYSQL_ROOT_PASSWORD=test \
 *          -p 3307:3306 mysql:8.4 \
 *          --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
 *      # doi den khi lenh sau tra ve "mysqld is alive"
 *      docker exec bluemoon-mysql-test mysqladmin -uroot -ptest ping
 *
 * 2. Tao mot file db.properties RIENG cho kiem thu, dat trong thu muc tam,
 *    vi du /tmp/bluemoon-test-cfg/db.properties:
 *      db.url=jdbc:mysql://localhost:3307/bluemoon?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
 *      db.user=root
 *      db.password=test
 *
 *    DatabaseConnection doc "./db.properties" o thu muc hien hanh truoc, roi
 *    moi den db.properties trong classpath. Lenh javac khong chep thu muc
 *    resources, nen dat thu muc cau hinh tam LEN DAU classpath la du.
 *
 * 3. Bien dich va chay (tu thu muc goc du an):
 *      javac -encoding UTF-8 -d /tmp/bm-classes $(find src -name "*.java")
 *      java -Dbluemoon.tichhop.choPhepReset=true \
 *           -cp /tmp/bluemoon-test-cfg:/tmp/bm-classes:$HOME/.m2/repository/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar \
 *           com.bluemoon.KiemThuTichHop
 *
 *    Tuy chon: -Dbluemoon.sqlDir=duong/dan/den/database (mac dinh "database").
 *
 * Ket qua in ra dang "=== KET QUA: X dat, Y truot ===". Ca TRUOT nghia la
 * hanh vi thuc te khac hanh vi mong doi; xem docs/test/BUG_REPORT.md.
 */
public class KiemThuTichHop {

    private static int soDat = 0;
    private static int soTruot = 0;
    private static final List<String> dsTruot = new ArrayList<>();

    private static final LocalDate HOM_NAY = LocalDate.now();

    private static final AuthService     auth    = new AuthService();
    private static final HoKhauService   hoKhau  = new HoKhauService();
    private static final KhoanThuService khoanThu = new KhoanThuService();
    private static final ThuPhiService   thuPhi  = new ThuPhiService();
    private static final ThongKeService  thongKe = new ThongKeService();

    @FunctionalInterface
    interface Viec {
        void chay() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== KIEM THU TICH HOP BLUEMOON (MySQL that) ===");
        System.out.println("CSDL: " + DatabaseConnection.getUrl());

        if (!"true".equals(System.getProperty("bluemoon.tichhop.choPhepReset"))) {
            System.out.println("\nTU CHOI CHAY: bo kiem thu nay xoa va tao lai CSDL bluemoon.");
            System.out.println("Them -Dbluemoon.tichhop.choPhepReset=true neu chac chan dang tro"
                    + " vao CSDL thu nghiem.");
            System.exit(2);
        }

        kiemThuXacThuc();
        kiemThuTaiKhoan();
        kiemThuHoKhau();
        kiemThuNhanKhau();
        kiemThuBienDong();
        kiemThuTamTruTamVang();
        kiemThuKhoanThu();
        kiemThuThuPhi();
        kiemThuDongThoi();
        kiemThuThongKe();
        kiemThuPhuongTien();
        kiemThuHoaDon();
        kiemThuBoSung();

        // Tra CSDL ve dung du lieu mau de nguoi dung mo ung dung van thay du lieu demo
        datLaiCsdl();

        System.out.println("\n=== KET QUA: " + soDat + " dat, " + soTruot + " truot ===");
        if (!dsTruot.isEmpty()) {
            System.out.println("Cac ca truot:");
            dsTruot.forEach(s -> System.out.println("  - " + s));
        }
        System.exit(soTruot == 0 ? 0 : 1);
    }

    // =====================================================================
    // AUTH
    // =====================================================================
    private static void kiemThuXacThuc() throws Exception {
        nhom("AUTH - Dang nhap, doi mat khau");
        datLaiCsdl();
        Session.dangXuat();

        TaiKhoan tk = auth.dangNhap("admin", "admin123");
        dung("IT-AUTH-01 dang nhap admin/admin123 thanh cong", tk != null && Session.daDangNhap());
        bang("IT-AUTH-01 vai tro la TRUONG_BAN", TaiKhoan.TRUONG_BAN, tk.getVaiTro());

        Session.dangXuat();
        nemLoi("IT-AUTH-02 sai mat khau bi tu choi, thong bao gop chung",
                "Tên đăng nhập hoặc mật khẩu không đúng",
                () -> auth.dangNhap("admin", "saimatkhau"));
        nemLoi("IT-AUTH-03 ten dang nhap khong ton tai -> cung thong bao gop chung",
                "Tên đăng nhập hoặc mật khẩu không đúng",
                () -> auth.dangNhap("khongtontai", "admin123"));
        nemLoi("IT-AUTH-04 de trong ten dang nhap", "Chưa nhập tên đăng nhập",
                () -> auth.dangNhap("  ", "x"));
        nemLoi("IT-AUTH-05 de trong mat khau", "Chưa nhập mật khẩu",
                () -> auth.dangNhap("admin", ""));
        dung("IT-AUTH-05 sau cac lan that bai chua co phien dang nhap", !Session.daDangNhap());

        khongLoi("IT-AUTH-06 dang nhap co khoang trang dau/cuoi ten van duoc",
                () -> auth.dangNhap("  ketoan ", "ketoan123"));

        // Tai khoan bi khoa
        sql("UPDATE tai_khoan SET trang_thai = 0 WHERE ten_dang_nhap = 'ketoan'");
        Session.dangXuat();
        nemLoi("IT-AUTH-07 tai khoan bi khoa khong dang nhap duoc", "bị khoá",
                () -> auth.dangNhap("ketoan", "ketoan123"));
        sql("UPDATE tai_khoan SET trang_thai = 1 WHERE ten_dang_nhap = 'ketoan'");

        // Doi mat khau
        Session.dangXuat();
        nemLoi("IT-AUTH-08 doi mat khau khi chua dang nhap bi chan", "Chưa đăng nhập",
                () -> auth.doiMatKhau("ketoan123", "matkhaumoi1", "matkhaumoi1"));
        auth.dangNhap("ketoan", "ketoan123");
        nemLoi("IT-AUTH-09 mat khau cu sai", "Mật khẩu cũ không đúng",
                () -> auth.doiMatKhau("sai", "matkhaumoi1", "matkhaumoi1"));
        nemLoi("IT-AUTH-10 mat khau moi < 8 ky tu", "8 ký tự",
                () -> auth.doiMatKhau("ketoan123", "ngan", "ngan"));
        nemLoi("IT-AUTH-11 nhap lai khong khop", "không khớp",
                () -> auth.doiMatKhau("ketoan123", "matkhaumoi1", "matkhaumoi2"));
        nemLoi("IT-AUTH-12 mat khau moi trung mat khau cu", "phải khác",
                () -> auth.doiMatKhau("ketoan123", "ketoan123", "ketoan123"));
        khongLoi("IT-AUTH-13 doi mat khau hop le",
                () -> auth.doiMatKhau("ketoan123", "matkhaumoi1", "matkhaumoi1"));
        Session.dangXuat();
        nemLoi("IT-AUTH-13 mat khau cu khong con dung", "không đúng",
                () -> auth.dangNhap("ketoan", "ketoan123"));
        khongLoi("IT-AUTH-13 dang nhap bang mat khau moi",
                () -> auth.dangNhap("ketoan", "matkhaumoi1"));
        String hash = chuoi("SELECT mat_khau_hash FROM tai_khoan WHERE ten_dang_nhap='ketoan'");
        dung("IT-AUTH-14 mat khau luu dang bam PBKDF2, khong phai chu thuong",
                hash.startsWith("pbkdf2$") && !hash.contains("matkhaumoi1"));
        Session.dangXuat();
    }

    // =====================================================================
    // TAI KHOAN (TK)
    // =====================================================================
    private static void kiemThuTaiKhoan() throws Exception {
        nhom("TK - Quan ly tai khoan");
        datLaiCsdl();
        auth.dangNhap("admin", "admin123");

        TaiKhoan moi = taiKhoan("thuquy", "Phạm Thu Quỹ", "0901234567", "quy@bluemoon.vn");
        khongLoi("IT-TK-01 dang ky tai khoan moi", () -> auth.dangKy(moi, "thuquy123", "thuquy123"));
        bang("IT-TK-01 co 3 tai khoan", 3, auth.layDanhSach().size());
        nemLoi("IT-TK-02 trung ten dang nhap", "đã tồn tại",
                () -> auth.dangKy(taiKhoan("admin", "X", null, null), "abcdefgh", "abcdefgh"));
        nemLoi("IT-TK-03 ten dang nhap < 3 ky tu", "từ 3 ký tự",
                () -> auth.dangKy(taiKhoan("ab", "X", null, null), "abcdefgh", "abcdefgh"));
        nemLoi("IT-TK-04 email sai dinh dang", "Email",
                () -> auth.dangKy(taiKhoan("abcd", "X", null, "khong-phai-email"), "abcdefgh", "abcdefgh"));
        nemLoi("IT-TK-05 so dien thoai sai", "Số điện thoại",
                () -> auth.dangKy(taiKhoan("abcd", "X", "12345", null), "abcdefgh", "abcdefgh"));
        Session.dangXuat();
        khongLoi("IT-TK-06 tai khoan moi dang nhap duoc", () -> auth.dangNhap("thuquy", "thuquy123"));
        Session.dangXuat();

        // Khong khoa duoc Truong ban duy nhat
        auth.dangNhap("admin", "admin123");
        TaiKhoan admin = auth.layDanhSach().stream()
                .filter(t -> t.getTenDangNhap().equals("admin")).findFirst().orElseThrow();
        admin.setHoatDong(false);
        nemLoi("IT-TK-07 khong khoa duoc Truong ban duy nhat", "Trưởng ban duy nhất",
                () -> auth.capNhat(admin));
        admin.setHoatDong(true);
        admin.setVaiTro(TaiKhoan.KE_TOAN);
        nemLoi("IT-TK-08 khong ha cap duoc Truong ban duy nhat", "Trưởng ban duy nhất",
                () -> auth.capNhat(admin));

        // Khoa tai khoan ke toan qua service
        TaiKhoan kt = auth.layDanhSach().stream()
                .filter(t -> t.getTenDangNhap().equals("ketoan")).findFirst().orElseThrow();
        kt.setHoatDong(false);
        khongLoi("IT-TK-09 Truong ban khoa tai khoan ke toan", () -> auth.capNhat(kt));
        Session.dangXuat();
        nemLoi("IT-TK-09 tai khoan vua khoa khong dang nhap duoc", "bị khoá",
                () -> auth.dangNhap("ketoan", "ketoan123"));

        // Dat lai mat khau
        auth.dangNhap("thuquy", "thuquy123");
        nemLoi("IT-TK-10 Ke toan khong duoc dat lai mat khau", "Chỉ Trưởng ban",
                () -> auth.datLaiMatKhau(kt.getId(), "matkhau999"));
        TaiKhoan tuTao = taiKhoan("hacker1", "Tự Cấp Quyền", null, null);
        tuTao.setVaiTro(TaiKhoan.TRUONG_BAN);
        nemLoi("IT-TK-12 Ke toan goi dangKy (tao Truong ban) o tang service bi chan", "",
                () -> auth.dangKy(tuTao, "abcdefgh1", "abcdefgh1"));
        TaiKhoan chinhMinh = auth.layDanhSach().stream()
                .filter(t -> t.getTenDangNhap().equals("thuquy")).findFirst().orElseThrow();
        chinhMinh.setVaiTro(TaiKhoan.TRUONG_BAN);
        nemLoi("IT-TK-13 Ke toan goi capNhat tu nang vai tro len Truong ban bi chan", "",
                () -> auth.capNhat(chinhMinh));
        Session.dangXuat();
        auth.dangNhap("admin", "admin123");
        khongLoi("IT-TK-11 Truong ban dat lai mat khau",
                () -> auth.datLaiMatKhau(moi.getId(), "datlai1234"));
        Session.dangXuat();
        khongLoi("IT-TK-11 dang nhap bang mat khau vua dat lai",
                () -> auth.dangNhap("thuquy", "datlai1234"));
        Session.dangXuat();
    }

    // =====================================================================
    // HO KHAU (HK)
    // =====================================================================
    private static void kiemThuHoKhau() throws Exception {
        nhom("HK - Ho khau");
        datLaiCsdl();

        bang("IT-HK-01 du lieu mau co 9 ho", 9, hoKhau.layDanhSachHo().size());
        bang("IT-HK-02 tim theo so can ho '1201'", 1, hoKhau.timHo("1201").size());
        bang("IT-HK-02 tim theo ten chu ho 'Trịnh'", 1, hoKhau.timHo("Trịnh").size());
        bang("IT-HK-02 tim theo ma ho 'HK00'", 9, hoKhau.timHo("HK00").size());

        nemLoi("IT-HK-03 thieu ma ho", "mã hộ khẩu", () -> hoKhau.themHo(ho("", 9, HOM_NAY)));
        nemLoi("IT-HK-04 chua chon can ho", "căn hộ", () -> hoKhau.themHo(ho("HK100", 0, HOM_NAY)));
        nemLoi("IT-HK-05 ngay lap o tuong lai", "tương lai",
                () -> hoKhau.themHo(ho("HK100", 9, HOM_NAY.plusDays(1))));
        nemLoi("IT-HK-06 trung ma ho", "đã tồn tại", () -> hoKhau.themHo(ho("HK001", 9, HOM_NAY)));

        HoKhau moi = ho("HK010", 9, HOM_NAY);   // can ho 1802 dang TRONG
        khongLoi("IT-HK-07 them ho hop le vao can ho trong", () -> hoKhau.themHo(moi));
        dung("IT-HK-07 ho moi co id", moi.getId() > 0);
        bang("IT-HK-07 can ho 1802 chuyen sang DANG_O", "DANG_O",
                chuoi("SELECT trang_thai FROM can_ho WHERE id = 9"));
        bang("IT-HK-07 khong con can ho trong", 0, hoKhau.layCanHoTrong().size());

        moi.setMaHoKhau("HK002");
        nemLoi("IT-HK-08 sua thanh ma da ton tai", "đã tồn tại", () -> hoKhau.capNhatHo(moi));
        moi.setMaHoKhau("HK010A");
        khongLoi("IT-HK-09 sua ma ho hop le", () -> hoKhau.capNhatHo(moi));
        bang("IT-HK-09 ma ho da luu", "HK010A", hoKhau.layHo(moi.getId()).getMaHoKhau());

        nemLoi("IT-HK-10 xoa ho da co lich su nop tien bi chan", "lịch sử nộp tiền",
                () -> hoKhau.xoaHo(2));
        // Moi ho trong du lieu mau deu da nop phi thang 8, nen tao ho moi co nhan khau
        HoKhau coNguoi = ho("HK012", 9, HOM_NAY);
        hoKhau.themHo(coNguoi);
        hoKhau.themNhanKhau(nhanKhau("Tạ Văn Mới", "001200000099", coNguoi.getId()));
        nemLoi("IT-HK-11 xoa ho con nhan khau (chua co giao dich) bi chan", "nhân khẩu",
                () -> hoKhau.xoaHo(coNguoi.getId()));
        sql("DELETE FROM nhan_khau WHERE cccd = '001200000099'");
        hoKhau.xoaHo(coNguoi.getId());
        khongLoi("IT-HK-12 xoa ho moi (khong nhan khau, khong cong no)", () -> hoKhau.xoaHo(moi.getId()));
        dung("IT-HK-12 ho da bi xoa", hoKhau.layHo(moi.getId()) == null);
        bang("IT-HK-12 can ho 1802 tro ve TRONG sau khi xoa ho", "TRONG",
                chuoi("SELECT trang_thai FROM can_ho WHERE id = 9"));

        // Danh muc can ho
        nemLoi("IT-HK-14 them can ho tang 31 bi chan", "Tầng",
                () -> hoKhau.themCanHo(canHo("3101", 31, "80")));
        nemLoi("IT-HK-14 them can ho dien tich 0 bi chan", "Diện tích",
                () -> hoKhau.themCanHo(canHo("2001", 20, "0")));
        nemLoi("IT-HK-15 them can ho trung so (0601) -> loi nghiep vu, khong loi SQL", "đã tồn tại",
                () -> hoKhau.themCanHo(canHo("0601", 6, "75.5")));
        khongLoi("IT-HK-16 them can ho hop le", () -> hoKhau.themCanHo(canHo("2001", 20, "88.8")));
        bang("IT-HK-16 can ho moi o trang thai TRONG, xuat hien trong danh sach can ho trong", true,
                hoKhau.layCanHoTrong().stream().anyMatch(ch -> "2001".equals(ch.getSoCanHo())));

        // Ho moi chua nop tien nhung da duoc phat sinh phai_thu
        HoKhau moi2 = ho("HK011", 9, HOM_NAY);
        hoKhau.themHo(moi2);
        khoanThu.taoKhoanThu(khoanThu("Phí vệ sinh", KhoanThu.BAT_BUOC,
                KhoanThu.SO_TIEN_CO_DINH, null, 30000, "2026-12"));
        nemLoi("IT-HK-13 xoa ho chua nop tien nhung da co dong phai thu -> loi nghiep vu ro rang "
                        + "(khong lo loi SQL khoa ngoai)", "khoản phải thu",
                () -> hoKhau.xoaHo(moi2.getId()));
        dung("IT-HK-13 ho van con trong CSDL", hoKhau.layHo(moi2.getId()) != null);

        // Chu ho: mot nguoi khong the dong thoi la chu ho cua hai ho
        HoKhau hk2 = hoKhau.layHo(2);
        hk2.setChuHoId(1);          // id 1 dang la chu ho HK001
        nemLoi("IT-HK-17 gan nguoi dang la chu ho HK001 lam chu ho HK002 bi chan", "",
                () -> hoKhau.capNhatHo(hk2));
    }

    // =====================================================================
    // NHAN KHAU (NK)
    // =====================================================================
    private static void kiemThuNhanKhau() throws Exception {
        nhom("NK - Nhan khau");
        datLaiCsdl();

        bang("IT-NK-01 du lieu mau co 15 nhan khau", 15, hoKhau.layDanhSachNhanKhau().size());
        bang("IT-NK-02 tim theo CCCD", 1, hoKhau.timNhanKhau("001085002345").size());
        bang("IT-NK-03 nhan khau cua HK002", 3, hoKhau.layNhanKhauCuaHo(2).size());

        nemLoi("IT-NK-04 thieu ho ten", "họ tên",
                () -> hoKhau.themNhanKhau(nhanKhau("", "001200000001", 7)));
        nemLoi("IT-NK-05 CCCD 11 so", "12 chữ số",
                () -> hoKhau.themNhanKhau(nhanKhau("Nguyễn A", "00120000000", 7)));
        nemLoi("IT-NK-05 CCCD co chu", "12 chữ số",
                () -> hoKhau.themNhanKhau(nhanKhau("Nguyễn A", "00120000000A", 7)));
        nemLoi("IT-NK-06 CCCD trung", "đã tồn tại",
                () -> hoKhau.themNhanKhau(nhanKhau("Nguyễn A", "001078001234", 7)));
        NhanKhau tuongLai = nhanKhau("Nguyễn A", "001200000001", 7);
        tuongLai.setNgaySinh(HOM_NAY.plusDays(3));
        nemLoi("IT-NK-07 ngay sinh tuong lai", "tương lai", () -> hoKhau.themNhanKhau(tuongLai));

        NhanKhau nk = nhanKhau("Đặng Thị Hoa", "001200000001", 7);
        khongLoi("IT-NK-08 them nhan khau hop le", () -> hoKhau.themNhanKhau(nk));
        bang("IT-NK-08 HK007 co 2 nhan khau", 2, hoKhau.layNhanKhauCuaHo(7).size());
        bang("IT-NK-08 ho ten tieng Viet luu dung", "Đặng Thị Hoa",
                chuoi("SELECT ho_ten FROM nhan_khau WHERE id = " + nk.getId()));

        NhanKhau khongCccd = nhanKhau("Bé Na", null, 7);
        NhanKhau khongCccd2 = nhanKhau("Bé Bi", "", 7);
        khongLoi("IT-NK-09 tre em khong CCCD (null)", () -> hoKhau.themNhanKhau(khongCccd));
        NhanKhau khongCccd3 = nhanKhau("Bé Bo", "", 7);
        khongLoi("IT-NK-09 tre em khong CCCD (chuoi rong tu form)",
                () -> hoKhau.themNhanKhau(khongCccd2));
        khongLoi("IT-NK-09 nguoi thu hai cung CCCD rong (luu NULL, khong trung UNIQUE)",
                () -> hoKhau.themNhanKhau(khongCccd3));

        nk.setSoDienThoai("0988000111");
        khongLoi("IT-NK-10 sua nhan khau giu nguyen CCCD cua chinh minh", () -> hoKhau.capNhatNhanKhau(nk));
        nk.setCccd("001078001234");
        nemLoi("IT-NK-11 sua CCCD thanh CCCD nguoi khac", "đã tồn tại", () -> hoKhau.capNhatNhanKhau(nk));

        nemLoi("IT-NK-12 xoa chu ho bi chan", "chủ hộ", () -> hoKhau.xoaNhanKhau(12));
        khongLoi("IT-NK-13 xoa nhan khau khong phai chu ho", () -> hoKhau.xoaNhanKhau(nk.getId()));
        bang("IT-NK-13 da xoa khoi CSDL", 0,
                so("SELECT COUNT(*) FROM nhan_khau WHERE id = " + nk.getId()));
    }

    // =====================================================================
    // BIEN DONG (BD)
    // =====================================================================
    private static void kiemThuBienDong() throws Exception {
        nhom("BD - Bien dong nhan khau");
        datLaiCsdl();

        bang("IT-BD-01 du lieu mau co 3 bien dong", 3, hoKhau.layDanhSachBienDong().size());

        nemLoi("IT-BD-02 thieu ngay bien dong", "ngày",
                () -> hoKhau.ghiNhanBienDong(bienDong(3, BienDongNhanKhau.CHUYEN_DI, null)));
        nemLoi("IT-BD-03 ngay bien dong tuong lai", "tương lai",
                () -> hoKhau.ghiNhanBienDong(bienDong(3, BienDongNhanKhau.CHUYEN_DI, HOM_NAY.plusDays(1))));
        bang("IT-BD-03 bien dong khong hop le khong duoc luu", 3, hoKhau.layDanhSachBienDong().size());

        hoKhau.ghiNhanBienDong(bienDong(3, BienDongNhanKhau.CHUYEN_DI, HOM_NAY));
        bang("IT-BD-04 CHUYEN_DI -> DA_CHUYEN_DI", NhanKhau.DA_CHUYEN_DI, trangThaiNk(3));
        bang("IT-BD-04 so nhan khau HK002 giam con 2", 2, hoKhau.layHo(2).getSoNhanKhau());

        hoKhau.ghiNhanBienDong(bienDong(15, BienDongNhanKhau.TU, HOM_NAY));
        bang("IT-BD-05 TU -> DA_MAT", NhanKhau.DA_MAT, trangThaiNk(15));

        nemLoi("IT-BD-06 CHUYEN_DEN khong chon ho moi bi chan", "hộ mới",
                () -> hoKhau.ghiNhanBienDong(bienDong(3, BienDongNhanKhau.CHUYEN_DEN, HOM_NAY)));
        BienDongNhanKhau ve = bienDong(3, BienDongNhanKhau.CHUYEN_DEN, HOM_NAY);
        ve.setHoKhauMoiId(2);   // di roi quay ve dung ho cu: hop le
        hoKhau.ghiNhanBienDong(ve);
        bang("IT-BD-06 CHUYEN_DEN -> THUONG_TRU", NhanKhau.THUONG_TRU, trangThaiNk(3));

        nemLoi("IT-BD-07 TACH_HO khong chon ho moi bi chan", "hộ mới",
                () -> hoKhau.ghiNhanBienDong(bienDong(4, BienDongNhanKhau.TACH_HO, HOM_NAY)));
        BienDongNhanKhau tachCungHo = bienDong(4, BienDongNhanKhau.TACH_HO, HOM_NAY);
        tachCungHo.setHoKhauMoiId(2);
        nemLoi("IT-BD-07 TACH_HO sang chinh ho dang o bi chan", "trùng",
                () -> hoKhau.ghiNhanBienDong(tachCungHo));
        BienDongNhanKhau tachChuHo = bienDong(2, BienDongNhanKhau.TACH_HO, HOM_NAY);
        tachChuHo.setHoKhauMoiId(5);
        nemLoi("IT-BD-07 chu ho khong duoc tach sang ho khac", "chủ hộ",
                () -> hoKhau.ghiNhanBienDong(tachChuHo));
        bang("IT-BD-07 nguoi tach ho van THUONG_TRU", NhanKhau.THUONG_TRU, trangThaiNk(4));

        bang("IT-BD-08 lich su bien dong cua nhan khau 3", 2, hoKhau.layBienDongCuaNguoi(3).size());
        bang("IT-BD-08 tong so bien dong", 6, hoKhau.layDanhSachBienDong().size());

        BienDongNhanKhau tach = bienDong(4, BienDongNhanKhau.TACH_HO, HOM_NAY);
        tach.setHoKhauCuId(2);
        tach.setHoKhauMoiId(5);
        hoKhau.ghiNhanBienDong(tach);
        bang("IT-BD-09 TACH_HO sang HK005: nhan_khau.ho_khau_id doi thanh 5", 5,
                so("SELECT ho_khau_id FROM nhan_khau WHERE id = 4"));
        BienDongNhanKhau sai = bienDong(5, BienDongNhanKhau.CHUYEN_DEN, HOM_NAY);
        sai.setHoKhauMoiId(99999);
        nemLoi("IT-BD-10 bien dong tro toi ho khong ton tai (ho_khau_moi_id = 99999) bi chan", "",
                () -> hoKhau.ghiNhanBienDong(sai));
    }

    // =====================================================================
    // TAM TRU / TAM VANG (TTV)
    // =====================================================================
    private static void kiemThuTamTruTamVang() throws Exception {
        nhom("TTV - Tam tru, tam vang");
        datLaiCsdl();

        bang("IT-TTV-01 du lieu mau co 2 tam tru", 2, hoKhau.layDanhSachTamTru().size());
        bang("IT-TTV-01 du lieu mau co 1 tam vang", 1, hoKhau.layDanhSachTamVang().size());

        TamTru tt = new TamTru();
        tt.setHoTen("Hồ Văn Khách");
        tt.setCccd("001099099999");
        tt.setHoKhauId(3);
        tt.setTuNgay(HOM_NAY);
        tt.setDenNgay(HOM_NAY.plusMonths(3));
        tt.setLyDo("Ở nhờ");
        khongLoi("IT-TTV-02 them tam tru hop le", () -> hoKhau.themTamTru(tt));
        bang("IT-TTV-02 danh sach tam tru tang len 3", 3, hoKhau.layDanhSachTamTru().size());

        TamTru ttSai = new TamTru();
        ttSai.setHoTen("A");
        ttSai.setHoKhauId(3);
        ttSai.setTuNgay(HOM_NAY);
        ttSai.setDenNgay(HOM_NAY.minusDays(1));
        nemLoi("IT-TTV-03 den ngay truoc tu ngay", "trước ngày bắt đầu", () -> hoKhau.themTamTru(ttSai));
        ttSai.setHoTen(" ");
        ttSai.setDenNgay(HOM_NAY);
        nemLoi("IT-TTV-04 tam tru thieu ho ten", "họ tên", () -> hoKhau.themTamTru(ttSai));

        int idTt = so("SELECT MAX(id) FROM tam_tru");
        khongLoi("IT-TTV-05 xoa tam tru", () -> hoKhau.xoaTamTru(idTt));
        bang("IT-TTV-05 con 2 tam tru", 2, hoKhau.layDanhSachTamTru().size());

        TamVang tv = new TamVang();
        tv.setNhanKhauId(6);            // Do Thi Hanh, HK003
        tv.setTuNgay(HOM_NAY);
        tv.setDenNgay(HOM_NAY.plusMonths(6));
        tv.setNoiDen("Đà Nẵng");
        tv.setLyDo("Công tác");
        khongLoi("IT-TTV-06 dang ky tam vang", () -> hoKhau.themTamVang(tv));
        bang("IT-TTV-06 trang thai nhan khau -> TAM_VANG", NhanKhau.TAM_VANG, trangThaiNk(6));
        bang("IT-TTV-06 nhan khau tam vang van tinh vao so nhan khau cua ho", 2,
                hoKhau.layHo(3).getSoNhanKhau());

        TamVang tvSai = new TamVang();
        nemLoi("IT-TTV-07 tam vang chua chon nhan khau", "nhân khẩu", () -> hoKhau.themTamVang(tvSai));
        tvSai.setNhanKhauId(5);
        tvSai.setTuNgay(HOM_NAY);
        tvSai.setDenNgay(HOM_NAY.minusDays(2));
        nemLoi("IT-TTV-08 tam vang khoang ngay sai", "trước ngày bắt đầu", () -> hoKhau.themTamVang(tvSai));
        bang("IT-TTV-08 nhan khau 5 khong bi doi trang thai", NhanKhau.THUONG_TRU, trangThaiNk(5));

        int idTv = so("SELECT MAX(id) FROM tam_vang");
        khongLoi("IT-TTV-09 xoa tam vang", () -> hoKhau.xoaTamVang(idTv));
        bang("IT-TTV-09 con 1 tam vang", 1, hoKhau.layDanhSachTamVang().size());
        bang("IT-TTV-10 xoa tam vang (nguoi khong con ban ghi tam vang nao) -> trang thai tro ve THUONG_TRU",
                NhanKhau.THUONG_TRU, trangThaiNk(6));
    }

    // =====================================================================
    // KHOAN THU (KT)
    // =====================================================================
    private static void kiemThuKhoanThu() throws Exception {
        nhom("KT - Tao khoan thu va phat sinh phai thu");
        datLaiCsdl();
        auth.dangNhap("admin", "admin123");

        // THEO_DIEN_TICH
        KhoanThuService.KetQuaTao kq = khoanThu.taoKhoanThu(
                khoanThu("Phí dịch vụ", KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, null, 10000, "2026-12"));
        bang("IT-KT-01 THEO_DIEN_TICH sinh 9 dong (9 ho dang o)", 9, kq.soHoPhatSinh());
        bang("IT-KT-01 so dong phai_thu trong CSDL", 9, so("SELECT COUNT(*) FROM phai_thu WHERE khoan_thu_id=" + kq.khoanThuId()));
        bang("IT-KT-01 can ho 1203 (68,33 m2) = 683.300", new BigDecimal("683300"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kq.khoanThuId() + " AND ho_khau_id=7"));
        bang("IT-KT-01 penthouse 3001 (180 m2) = 1.800.000", new BigDecimal("1800000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kq.khoanThuId() + " AND ho_khau_id=9"));
        // tong dien tich cac can ho dang o: 45+75.5+92+68+75.5+92+68.33+110+180 = 806.33
        bang("IT-KT-01 tong du kien = 806,33 x 10.000", new BigDecimal("8063300"), kq.tongDuKien());
        bang("IT-KT-01 tong trong CSDL khop tong du kien", kq.tongDuKien(),
                tien("SELECT SUM(so_tien_phai_nop) FROM phai_thu WHERE khoan_thu_id=" + kq.khoanThuId()));
        bang("IT-KT-01 moi dong o trang thai CHUA_NOP", 9,
                so("SELECT COUNT(*) FROM phai_thu WHERE trang_thai='CHUA_NOP' AND khoan_thu_id=" + kq.khoanThuId()));

        // Lam tron: 68.33 x 1234.5 = 84353.385 -> 84353
        KhoanThuService.KetQuaTao kqLe = khoanThu.taoKhoanThu(
                khoanThu("Phí lẻ", KhoanThu.BAT_BUOC, KhoanThu.THEO_DIEN_TICH, null, 1234.5, "2026-12"));
        bang("IT-KT-02 lam tron ve dong (68,33 x 1.234,5 = 84.353,385 -> 84.353)", new BigDecimal("84353"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kqLe.khoanThuId() + " AND ho_khau_id=7"));

        // SO_TIEN_CO_DINH
        KhoanThuService.KetQuaTao kqCd = khoanThu.taoKhoanThu(
                khoanThu("Phí thang máy", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH, null, 50000, "2026-12"));
        bang("IT-KT-03 SO_TIEN_CO_DINH sinh 9 dong", 9, kqCd.soHoPhatSinh());
        bang("IT-KT-03 moi ho 50.000", 9,
                so("SELECT COUNT(*) FROM phai_thu WHERE so_tien_phai_nop=50000 AND khoan_thu_id=" + kqCd.khoanThuId()));
        bang("IT-KT-03 tong 450.000", new BigDecimal("450000"), kqCd.tongDuKien());

        // THEO_SO_LUONG - xe may: HK002 2 xe, HK003 1, HK005 1, HK009 1
        // Them mot xe may da ngung cho HK001 -> khong duoc tinh
        sql("INSERT INTO phuong_tien (ho_khau_id, bien_so, loai_xe, ngay_dang_ky, ngay_ngung) "
          + "VALUES (1, '29Z9-00000', 'XE_MAY', '2024-01-01', '2026-01-01')");
        KhoanThuService.KetQuaTao kqXm = khoanThu.taoKhoanThu(
                khoanThu("Phí gửi xe máy", KhoanThu.BAT_BUOC, KhoanThu.THEO_SO_LUONG, KhoanThu.XE_MAY, 70000, "2026-12"));
        int idXm = kqXm.khoanThuId();
        bang("IT-KT-04 THEO_SO_LUONG xe may: HK002 (2 xe) = 140.000", new BigDecimal("140000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + idXm + " AND ho_khau_id=2"));
        bang("IT-KT-04 HK003 (1 xe) = 70.000", new BigDecimal("70000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + idXm + " AND ho_khau_id=3"));
        bang("IT-KT-05 xe da ngung (ngay_ngung) khong duoc tinh: HK001 = 0", new BigDecimal("0"),
                tien("SELECT COALESCE(SUM(so_tien_phai_nop),0) FROM phai_thu WHERE khoan_thu_id=" + idXm + " AND ho_khau_id=1"));
        bang("IT-KT-04 tong du kien xe may = 5 xe x 70.000", new BigDecimal("350000"), kqXm.tongDuKien());

        KhoanThuService.KetQuaTao kqOto = khoanThu.taoKhoanThu(
                khoanThu("Phí gửi ô tô", KhoanThu.BAT_BUOC, KhoanThu.THEO_SO_LUONG, KhoanThu.O_TO, 1200000, "2026-12"));
        bang("IT-KT-06 THEO_SO_LUONG o to: tong = 2 xe x 1.200.000", new BigDecimal("2400000"), kqOto.tongDuKien());
        bang("IT-KT-06 HK009 co 1 o to = 1.200.000", new BigDecimal("1200000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kqOto.khoanThuId() + " AND ho_khau_id=9"));

        // Ho khong co xe: khong nen xuat hien la "chua nop" trong danh sach di nhac
        long hoKhongXeBiNhac = thongKe.hoChuaNop(idXm).stream()
                .filter(p -> p.getSoTienPhaiNop().signum() == 0).count();
        bang("IT-KT-07 ho khong co xe (phai nop 0 d) khong bi liet ke la 'chua nop'", 0L, hoKhongXeBiNhac);

        // TU_NGUYEN
        KhoanThuService.KetQuaTao kqTn = khoanThu.taoKhoanThu(
                khoanThu("Quỹ khuyến học", KhoanThu.TU_NGUYEN, KhoanThu.SO_TIEN_CO_DINH, null, 0, "2026-12"));
        bang("IT-KT-08 khoan tu nguyen khong sinh dong phai_thu", 0, kqTn.soHoPhatSinh());
        bang("IT-KT-08 CSDL: 0 dong phai_thu", 0,
                so("SELECT COUNT(*) FROM phai_thu WHERE khoan_thu_id=" + kqTn.khoanThuId()));

        // Trung ten + ky
        int soKtTruoc = so("SELECT COUNT(*) FROM khoan_thu");
        nemLoi("IT-KT-09 trung ten + ky bi chan", "đã có khoản thu",
                () -> khoanThu.taoKhoanThu(khoanThu("Phí dịch vụ", KhoanThu.BAT_BUOC,
                        KhoanThu.THEO_DIEN_TICH, null, 8500, "2026-09")));
        bang("IT-KT-09 khong chen them khoan thu nao", soKtTruoc, so("SELECT COUNT(*) FROM khoan_thu"));
        khongLoi("IT-KT-10 cung ten nhung khac ky duoc phep",
                () -> khoanThu.taoKhoanThu(khoanThu("Phí dịch vụ", KhoanThu.BAT_BUOC,
                        KhoanThu.THEO_DIEN_TICH, null, 8500, "2026-10")));

        // Kiem tra hop le
        KhoanThu sai = khoanThu("Phí X", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH, null, 0, "2026-12");
        nemLoi("IT-KT-11 khoan bat buoc don gia 0", "lớn hơn 0", () -> khoanThu.taoKhoanThu(sai));
        KhoanThu sai2 = khoanThu("Phí Y", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH, null, 1000, "2026-12");
        sai2.setHanNop(sai2.getNgayBatDau().minusDays(1));
        nemLoi("IT-KT-12 han nop truoc ngay bat dau", "Hạn nộp", () -> khoanThu.taoKhoanThu(sai2));
        KhoanThu sai3 = khoanThu("Phí Z", KhoanThu.BAT_BUOC, KhoanThu.THEO_SO_LUONG, null, 1000, "2026-12");
        nemLoi("IT-KT-13 theo so luong chua chon loai xe", "loại xe", () -> khoanThu.taoKhoanThu(sai3));

        // Ho da chuyen di khong bi phat sinh
        HoKhau hk8 = hoKhau.layHo(8);
        hk8.setTrangThai(HoKhau.DA_CHUYEN_DI);
        hoKhau.capNhatHo(hk8);
        KhoanThuService.KetQuaTao kq8 = khoanThu.taoKhoanThu(
                khoanThu("Phí bảo trì", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH, null, 10000, "2026-12"));
        bang("IT-KT-14 ho DA_CHUYEN_DI khong bi phat sinh (8 dong)", 8, kq8.soHoPhatSinh());
        bang("IT-KT-14 demHoPhatSinh", 8, khoanThu.demHoPhatSinh(kq8.khoanThuId()));

        // Sua / xoa
        KhoanThu kt1 = timKhoanThu(1);
        nemLoi("IT-KT-15 sua khoan thu da co phieu thu bi chan", "không thể sửa", () -> khoanThu.capNhat(kt1));
        nemLoi("IT-KT-16 xoa khoan thu da co phieu thu bi chan", "không thể xoá", () -> khoanThu.xoa(1));

        KhoanThu ktCd = timKhoanThu(kqCd.khoanThuId());
        ktCd.setDonGia(new BigDecimal("60000"));
        khongLoi("IT-KT-17 sua don gia khoan chua co phieu thu", () -> khoanThu.capNhat(ktCd));
        bang("IT-KT-18 sau khi sua don gia, so phai nop cua cac ho cap nhat theo (60.000)",
                new BigDecimal("60000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kqCd.khoanThuId() + " AND ho_khau_id=1"));

        khongLoi("IT-KT-19 xoa khoan thu chua co phieu thu", () -> khoanThu.xoa(kqLe.khoanThuId()));
        bang("IT-KT-19 phai_thu cua khoan bi xoa theo (ON DELETE CASCADE)", 0,
                so("SELECT COUNT(*) FROM phai_thu WHERE khoan_thu_id=" + kqLe.khoanThuId()));

        bang("IT-KT-20 danh sach ky co 2026-12", true, khoanThu.layDanhSachKy().contains("2026-12"));
        Session.dangXuat();
    }

    // =====================================================================
    // THU PHI (TP)
    // =====================================================================
    private static void kiemThuThuPhi() throws Exception {
        nhom("TP - Ghi nhan nop tien, dong gop, huy phieu");
        datLaiCsdl();
        auth.dangNhap("ketoan", "ketoan123");
        String ky = String.format("PT%04d%02d-", HOM_NAY.getYear(), HOM_NAY.getMonthValue());

        // phai_thu id 1: Phi dich vu 2026-09, HK001, 382.500, chua nop
        nemLoi("IT-TP-01 so tien 0 bi chan", "lớn hơn 0",
                () -> thuPhi.ghiNhanNop(1, BigDecimal.ZERO, HOM_NAY, "TIEN_MAT", null));
        nemLoi("IT-TP-01 so tien am bi chan", "lớn hơn 0",
                () -> thuPhi.ghiNhanNop(1, new BigDecimal("-1"), HOM_NAY, "TIEN_MAT", null));
        nemLoi("IT-TP-02 ngay nop tuong lai bi chan", "tương lai",
                () -> thuPhi.ghiNhanNop(1, new BigDecimal("1000"), HOM_NAY.plusDays(1), "TIEN_MAT", null));
        nemLoi("IT-TP-03 phai thu khong ton tai", "Không tìm thấy",
                () -> thuPhi.ghiNhanNop(99999, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", null));

        String ma1 = thuPhi.ghiNhanNop(1, new BigDecimal("100000"), HOM_NAY, "TIEN_MAT", "Lần 1");
        bang("IT-TP-04 ma phieu dau tien trong thang", ky + "0001", ma1);
        bang("IT-TP-04 nop mot phan -> NOP_MOT_PHAN", PhaiThu.NOP_MOT_PHAN, trangThaiPt(1));
        bang("IT-TP-04 so da nop = 100.000", new BigDecimal("100000"), daNop(1));
        bang("IT-TP-04 nguoi thu la ke toan dang dang nhap (id 2)", 2,
                so("SELECT nguoi_thu_id FROM phieu_thu WHERE ma_phieu='" + ma1 + "'"));

        int soPhieuTruoc = so("SELECT COUNT(*) FROM phieu_thu");
        nemLoi("IT-TP-05 nop vuot so con no bi chan", "vượt quá",
                () -> thuPhi.ghiNhanNop(1, new BigDecimal("282501"), HOM_NAY, "TIEN_MAT", null));
        bang("IT-TP-05 khong sinh phieu khi bi chan", soPhieuTruoc, so("SELECT COUNT(*) FROM phieu_thu"));
        bang("IT-TP-05 so da nop khong doi", new BigDecimal("100000"), daNop(1));

        String ma2 = thuPhi.ghiNhanNop(1, new BigDecimal("282500"), HOM_NAY, "CHUYEN_KHOAN", "Lần 2");
        bang("IT-TP-06 ma phieu tang dan", ky + "0002", ma2);
        bang("IT-TP-06 nop du -> DA_NOP_DU", PhaiThu.DA_NOP_DU, trangThaiPt(1));
        bang("IT-TP-06 so da nop = 382.500", new BigDecimal("382500"), daNop(1));
        nemLoi("IT-TP-07 nop tiep khi da du bi chan", "đã nộp đủ",
                () -> thuPhi.ghiNhanNop(1, new BigDecimal("1"), HOM_NAY, "TIEN_MAT", null));

        // Ngay nop o thang khac -> danh so theo thang do (du lieu mau co 10 phieu thang 9)
        String maT9 = thuPhi.ghiNhanNop(5, new BigDecimal("1000"), LocalDate.of(2026, 9, 25), "TIEN_MAT", null);
        bang("IT-TP-08 ma phieu theo thang cua ngay nop", "PT202609-0011", maT9);

        bang("IT-TP-09 cong no con lai cua HK001 chi con Phi quan ly", 1, thuPhi.layCongNoConLai(1).size());
        bang("IT-TP-09 lich su nop cua HK001 (1 phieu thang 8 + 2 phieu moi)", 3, thuPhi.layLichSuNop(1).size());

        // Huy phieu
        int idPhieu2 = so("SELECT id FROM phieu_thu WHERE ma_phieu='" + ma2 + "'");
        nemLoi("IT-TP-10 huy phieu khong nhap ly do", "lý do", () -> thuPhi.huyPhieu(idPhieu2, " "));
        khongLoi("IT-TP-11 huy phieu hop le", () -> thuPhi.huyPhieu(idPhieu2, "Nhập nhầm số tiền"));
        bang("IT-TP-11 phieu danh dau da_huy = 1", 1, so("SELECT da_huy FROM phieu_thu WHERE id=" + idPhieu2));
        bang("IT-TP-11 ly do huy luu o cot rieng ly_do_huy", "Nhập nhầm số tiền",
                chuoi("SELECT ly_do_huy FROM phieu_thu WHERE id=" + idPhieu2));
        dung("IT-TP-11 ghi nhan nguoi huy va thoi diem huy",
                so("SELECT COUNT(*) FROM phieu_thu WHERE id=" + idPhieu2
                 + " AND nguoi_huy_id IS NOT NULL AND ngay_huy IS NOT NULL") == 1);
        bang("IT-TP-11 so da nop tru lai con 100.000", new BigDecimal("100000"), daNop(1));
        bang("IT-TP-11 trang thai tinh lai -> NOP_MOT_PHAN", PhaiThu.NOP_MOT_PHAN, trangThaiPt(1));
        nemLoi("IT-TP-12 huy lai phieu da huy bi chan", "đã bị huỷ",
                () -> thuPhi.huyPhieu(idPhieu2, "Lần nữa"));
        nemLoi("IT-TP-13 huy phieu khong ton tai", "Không tìm thấy", () -> thuPhi.huyPhieu(99999, "x"));

        int idPhieu1 = so("SELECT id FROM phieu_thu WHERE ma_phieu='" + ma1 + "'");
        thuPhi.huyPhieu(idPhieu1, "Khách đổi ý");
        bang("IT-TP-14 huy het phieu -> CHUA_NOP", PhaiThu.CHUA_NOP, trangThaiPt(1));
        bang("IT-TP-14 so da nop = 0", new BigDecimal("0"), daNop(1));

        // Dong gop tu nguyen (khoan 3)
        String maDg = thuPhi.ghiNhanDongGop(3, 1, new BigDecimal("150000"), HOM_NAY, "TIEN_MAT", null);
        dung("IT-TP-15 ghi nhan dong gop tu nguyen", maDg.startsWith(ky));
        dung("IT-TP-15 phieu dong gop khong gan phai_thu",
                chuoi("SELECT COALESCE(phai_thu_id,'NULL') FROM phieu_thu WHERE ma_phieu='" + maDg + "'").equals("NULL"));
        nemLoi("IT-TP-16 dong gop so tien 0", "lớn hơn 0",
                () -> thuPhi.ghiNhanDongGop(3, 1, BigDecimal.ZERO, HOM_NAY, "TIEN_MAT", null));
        int idDg = so("SELECT id FROM phieu_thu WHERE ma_phieu='" + maDg + "'");
        khongLoi("IT-TP-17 huy phieu dong gop tu nguyen", () -> thuPhi.huyPhieu(idDg, "Nhầm hộ"));

        bang("IT-TP-18 so quy thang hien tai (3 phieu tao trong thang, ke ca da huy)", 3,
                thuPhi.laySoQuy(HOM_NAY.withDayOfMonth(1), HOM_NAY).size());

        Session.dangXuat();
        nemLoi("IT-TP-19 ghi nhan nop khi chua dang nhap bi chan", "",
                () -> thuPhi.ghiNhanNop(2 + 3, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", null));
    }

    // =====================================================================
    // DONG THOI (SELECT ... FOR UPDATE)
    // =====================================================================
    private static void kiemThuDongThoi() throws Exception {
        nhom("TP - Thu phi dong thoi (2 luong)");
        datLaiCsdl();
        auth.dangNhap("ketoan", "ketoan123");

        // 1. Hai may cung nop 100.000 cho cung mot khoan (phai_thu 5: 641.750)
        List<Object> kq = chayDongThoi(
                () -> thuPhi.ghiNhanNop(5, new BigDecimal("100000"), HOM_NAY, "TIEN_MAT", "May A"),
                () -> thuPhi.ghiNhanNop(5, new BigDecimal("100000"), HOM_NAY, "TIEN_MAT", "May B"));
        dung("IT-TP-20 hai lan nop dong thoi cung mot khoan deu thanh cong: " + kq,
                kq.get(0) instanceof String && kq.get(1) instanceof String);
        bang("IT-TP-20 so da nop cong du 200.000 (khong mat cap nhat)", new BigDecimal("200000"), daNop(5));
        dung("IT-TP-20 hai ma phieu khac nhau", !kq.get(0).equals(kq.get(1)));

        // 2. Hai may cung nop 300.000 cho khoan con no 476.000 -> chi mot lan duoc nhan
        List<Object> kq2 = chayDongThoi(
                () -> thuPhi.ghiNhanNop(13, new BigDecimal("300000"), HOM_NAY, "TIEN_MAT", "May A"),
                () -> thuPhi.ghiNhanNop(13, new BigDecimal("300000"), HOM_NAY, "TIEN_MAT", "May B"));
        long thanhCong = kq2.stream().filter(o -> o instanceof String).count();
        long viPhamVuot = kq2.stream().filter(o -> o instanceof IllegalArgumentException e
                && e.getMessage().contains("vượt quá")).count();
        dung("IT-TP-21 nop dong thoi vuot tong no: dung 1 lan thanh cong, 1 lan bi chan 'vượt quá': " + kq2,
                thanhCong == 1 && viPhamVuot == 1);
        bang("IT-TP-21 so da nop = 300.000, khong vuot so phai nop", new BigDecimal("300000"), daNop(13));

        // 3. Hai may thu tien cua HAI HO KHAC NHAU cung luc (ma phieu dem theo COUNT)
        int loi = 0;
        String chiTiet = "";
        int[] dsA = {1, 5, 6, 7, 8};        // khoan 1 (Phi dich vu 09), cac dong con no
        for (int vong = 0; vong < 5; vong++) {
            int a = dsA[vong];
            int b = 14 + vong;    // phai_thu 14..18 (khoan 2, HK005..HK009, chua nop)
            List<Object> r = chayDongThoi(
                    () -> thuPhi.ghiNhanNop(a, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", "May A"),
                    () -> thuPhi.ghiNhanNop(b, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", "May B"));
            for (Object o : r) {
                if (o instanceof Exception e) {
                    loi++;
                    chiTiet = e.getClass().getSimpleName() + ": " + e.getMessage();
                }
            }
        }
        bang("IT-TP-22 thu tien dong thoi cho 2 ho khac nhau (5 vong x 2 luong) khong loi"
                + (chiTiet.isEmpty() ? "" : " [" + chiTiet + "]"), 0, loi);
        bang("IT-TP-22 khong co ma phieu trung", 0,
                so("SELECT COUNT(*) - COUNT(DISTINCT ma_phieu) FROM phieu_thu"));

        // 4. Hai may cung huy MOT phieu (phai_thu 10: Phi quan ly 09, HK001, 315.000)
        thuPhi.ghiNhanNop(10, new BigDecimal("200000"), HOM_NAY, "TIEN_MAT", "Lần 1");
        String maHuy = thuPhi.ghiNhanNop(10, new BigDecimal("50000"), HOM_NAY, "TIEN_MAT", "Lần 2");
        int idHuy = so("SELECT id FROM phieu_thu WHERE ma_phieu='" + maHuy + "'");
        List<Object> kq4 = chayDongThoi(
                () -> { thuPhi.huyPhieu(idHuy, "Máy A huỷ"); return "OK"; },
                () -> { thuPhi.huyPhieu(idHuy, "Máy B huỷ"); return "OK"; });
        long huyOk = kq4.stream().filter("OK"::equals).count();
        dung("IT-TP-23 hai may cung huy mot phieu: chi 1 lan thanh cong: " + kq4, huyOk == 1);
        bang("IT-TP-23 so da nop chi bi tru mot lan (250.000 - 50.000 = 200.000)",
                new BigDecimal("200000"), daNop(10));
        Session.dangXuat();
    }

    // =====================================================================
    // THONG KE (TKE)
    // =====================================================================
    private static void kiemThuThongKe() throws Exception {
        nhom("TKE - Thong ke");
        datLaiCsdl();

        ThongKeDAO.TongQuan tq = thongKe.tongQuan("2026-09");
        bang("IT-TKE-01 tong phai thu ky 2026-09", new BigDecimal("12498115"), tq.tongPhaiThu());
        bang("IT-TKE-01 tong da thu ky 2026-09", new BigDecimal("4426250"), tq.tongDaThu());
        bang("IT-TKE-01 tong con no ky 2026-09", new BigDecimal("8071865"), tq.tongConNo());
        bang("IT-TKE-01 ty le hoan thanh 35,4%", new BigDecimal("35.4"), tq.tyLe());
        bang("IT-TKE-02 phai thu - da thu = con no",
                tq.tongPhaiThu().subtract(tq.tongDaThu()), tq.tongConNo());

        List<ThongKeRow> rows = thongKe.chiTietTheoKhoanThu("2026-09");
        bang("IT-TKE-03 ky 2026-09 co 3 khoan (ke ca tu nguyen)", 3, rows.size());
        kiemTraNhatQuan("IT-TKE-04 (du lieu mau)", "2026-09");

        ThongKeDAO.TongQuan rong = thongKe.tongQuan("2030-01");
        bang("IT-TKE-05 ky trong: tong = 0", new BigDecimal("0"), rong.tongPhaiThu());
        bang("IT-TKE-05 ky trong: ty le = 0 (khong chia cho 0)", BigDecimal.ZERO, rong.tyLe());

        List<ThongKeDAO.DongGop> dg = thongKe.thongKeDongGop("2026-09");
        bang("IT-TKE-06 1 khoan tu nguyen", 1, dg.size());
        bang("IT-TKE-06 4 ho dong gop", 4, dg.get(0).soHoDongGop());
        bang("IT-TKE-06 tong 3.000.000", new BigDecimal("3000000"), dg.get(0).tongThu());
        bang("IT-TKE-06 muc trung binh 750.000", new BigDecimal("750000"), dg.get(0).mucTrungBinh());
        bang("IT-TKE-07 ty le tham gia", "4 / 9 hộ (44%)", thongKe.tyLeThamGia(4));

        Map<String, BigDecimal> thang = thongKe.soThuTheoThang(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 30));
        bang("IT-TKE-08 thu thang 08", new BigDecimal("6853805"), thang.get("2026-08"));
        bang("IT-TKE-08 thu thang 09 (bat buoc + tu nguyen)", new BigDecimal("7426250"), thang.get("2026-09"));

        bang("IT-TKE-09 phi dich vu thang 9: 6 ho chua nop du", 6, thongKe.hoChuaNop(1).size());

        // Sau mot chuoi nop + huy, so lieu van nhat quan
        auth.dangNhap("ketoan", "ketoan123");
        thuPhi.ghiNhanNop(1, new BigDecimal("382500"), HOM_NAY, "TIEN_MAT", null);
        String ma = thuPhi.ghiNhanNop(10, new BigDecimal("100000"), HOM_NAY, "TIEN_MAT", null);
        thuPhi.ghiNhanNop(4, new BigDecimal("278000"), HOM_NAY, "TIEN_MAT", null);
        thuPhi.ghiNhanDongGop(3, 5, new BigDecimal("100000"), HOM_NAY, "TIEN_MAT", null);
        thuPhi.huyPhieu(so("SELECT id FROM phieu_thu WHERE ma_phieu='" + ma + "'"), "Thử huỷ");
        Session.dangXuat();

        ThongKeDAO.TongQuan tq2 = thongKe.tongQuan("2026-09");
        bang("IT-TKE-10 sau nop/huy: tong da thu = 4.426.250 + 382.500 + 278.000",
                new BigDecimal("5086750"), tq2.tongDaThu());
        bang("IT-TKE-10 tong phai thu khong doi", new BigDecimal("12498115"), tq2.tongPhaiThu());
        kiemTraNhatQuan("IT-TKE-11 (sau nop/huy)", "2026-09");
        bang("IT-TKE-12 hoChuaNop giam con 4 (HK001, HK004 da du)", 4, thongKe.hoChuaNop(1).size());

        File csv = File.createTempFile("bluemoon-thongke", ".csv");
        csv.deleteOnExit();
        thongKe.xuatThongKe(csv, "2026-09", thongKe.chiTietTheoKhoanThu("2026-09"));
        String noiDung = Files.readString(csv.toPath(), StandardCharsets.UTF_8);
        dung("IT-TKE-13 xuat CSV co dong TONG CONG va tieng Viet",
                noiDung.contains("TỔNG CỘNG") && noiDung.contains("Phí dịch vụ"));
    }

    // =====================================================================
    // PHUONG TIEN (PT)
    // =====================================================================
    private static void kiemThuPhuongTien() throws Exception {
        nhom("PT - Phuong tien");
        datLaiCsdl();
        DichVuService dv = new DichVuService();

        bang("IT-PT-01 du lieu mau co 7 xe", 7, dv.layDanhSachPhuongTien().size());
        bang("IT-PT-01 tim theo bien so '30G'", 1, dv.timPhuongTien("30G").size());

        PhuongTien xe = xe(4, " 29e5 - 56789 ", PhuongTien.XE_MAY, HOM_NAY.minusDays(10));
        khongLoi("IT-PT-02 them xe hop le (bien so nhap thuong, co dau cach)", () -> dv.themPhuongTien(xe));
        bang("IT-PT-02 bien so duoc chuan hoa", "29E5-56789",
                chuoi("SELECT bien_so FROM phuong_tien WHERE id = " + xe.getId()));
        nemLoi("IT-PT-03 trung bien so (khac hoa/thuong, co dau cach) bi chan", "đã được đăng ký",
                () -> dv.themPhuongTien(xe(5, "29a1-12345 ", PhuongTien.XE_MAY, HOM_NAY)));
        nemLoi("IT-PT-04 bien so sai dang", "không đúng dạng",
                () -> dv.themPhuongTien(xe(5, "ABC-123", PhuongTien.XE_MAY, HOM_NAY)));
        nemLoi("IT-PT-05 chua chon ho", "hộ gia đình",
                () -> dv.themPhuongTien(xe(0, "29E5-11111", PhuongTien.XE_MAY, HOM_NAY)));
        nemLoi("IT-PT-06 ngay dang ky tuong lai", "tương lai",
                () -> dv.themPhuongTien(xe(5, "29E5-11111", PhuongTien.XE_MAY, HOM_NAY.plusDays(1))));
        bang("IT-PT-06 cac lan bi chan khong luu xe nao", 8, dv.layDanhSachPhuongTien().size());

        xe.setLoaiXe(PhuongTien.O_TO);
        xe.setBienSo("30E-555.55");
        khongLoi("IT-PT-07 cap nhat xe (doi loai, bien so)", () -> dv.capNhatPhuongTien(xe));
        bang("IT-PT-07 loai xe da luu", "O_TO", chuoi("SELECT loai_xe FROM phuong_tien WHERE id = " + xe.getId()));
        PhuongTien trung = timXe(dv, "30E-555.55");
        trung.setBienSo("30G-88888");
        nemLoi("IT-PT-08 cap nhat thanh bien so cua xe khac bi chan", "đã được đăng ký",
                () -> dv.capNhatPhuongTien(trung));

        // Ngung gui: HK002 co 2 xe may -> sau khi ngung 1 xe chi con 1
        bang("IT-PT-09 truoc khi ngung: HK002 dem duoc 2 xe may", 2, demXe(2, "XE_MAY"));
        PhuongTien xm = timXe(dv, "29A1-12346");
        nemLoi("IT-PT-10 ngay ngung truoc ngay dang ky bi chan", "trước ngày đăng ký",
                () -> dv.ngungGuiXe(timXe(dv, "29A1-12346"), LocalDate.of(2020, 1, 1)));
        khongLoi("IT-PT-11 ngung gui xe", () -> dv.ngungGuiXe(xm, HOM_NAY));
        bang("IT-PT-11 ngay_ngung da luu", HOM_NAY.toString(),
                chuoi("SELECT ngay_ngung FROM phuong_tien WHERE bien_so = '29A1-12346'"));
        bang("IT-PT-12 sau khi ngung: findDangO(XE_MAY) dem HK002 con 1 xe", 1, demXe(2, "XE_MAY"));
        nemLoi("IT-PT-13 ngung gui xe da ngung bi chan", "đã ngừng gửi",
                () -> dv.ngungGuiXe(timXe(dv, "29A1-12346"), HOM_NAY));
        KhoanThuService.KetQuaTao kq = khoanThu.taoKhoanThu(
                khoanThu("Phí gửi xe máy", KhoanThu.BAT_BUOC, KhoanThu.THEO_SO_LUONG, KhoanThu.XE_MAY, 70000, "2026-12"));
        bang("IT-PT-14 khoan thu gui xe may sau khi ngung: HK002 = 1 x 70.000", new BigDecimal("70000"),
                tien("SELECT so_tien_phai_nop FROM phai_thu WHERE khoan_thu_id=" + kq.khoanThuId() + " AND ho_khau_id=2"));
        bang("IT-PT-14 tong du kien = 4 xe may dang gui x 70.000", new BigDecimal("280000"), kq.tongDuKien());

        khongLoi("IT-PT-15 xoa xe", () -> dv.xoaPhuongTien(xe.getId()));
        bang("IT-PT-15 xe da bi xoa", 0, so("SELECT COUNT(*) FROM phuong_tien WHERE id = " + xe.getId()));
    }

    // =====================================================================
    // HOA DON DIEN NUOC (HD)
    // =====================================================================
    private static void kiemThuHoaDon() throws Exception {
        nhom("HD - Hoa don dien, nuoc, internet");
        datLaiCsdl();
        DichVuService dv = new DichVuService();

        bang("IT-HD-01 du lieu mau co 16 hoa don", 16, dv.layHoaDon(null).size());
        bang("IT-HD-01 ky 2026-10 co 9 hoa don", 9, dv.layHoaDon("2026-10").size());
        bang("IT-HD-02 danh sach ky (moi nhat truoc)", List.of("2026-11", "2026-10"), dv.layDanhSachKyHoaDon());
        Map<String, BigDecimal> t10 = dv.tongHoaDonTheoLoai("2026-10");
        bang("IT-HD-03 tong dien 2026-10", new BigDecimal("4537500"), t10.get("DIEN"));
        bang("IT-HD-03 tong nuoc 2026-10", new BigDecimal("441000"), t10.get("NUOC"));
        bang("IT-HD-03 tong internet 2026-10", new BigDecimal("550000"), t10.get("INTERNET"));
        Map<String, BigDecimal> t11 = dv.tongHoaDonTheoLoai("2026-11");
        bang("IT-HD-03 tong dien 2026-11", new BigDecimal("4720000"), t11.get("DIEN"));
        bang("IT-HD-03 tong nuoc 2026-11", new BigDecimal("149000"), t11.get("NUOC"));
        bang("IT-HD-03 tong internet 2026-11", new BigDecimal("220000"), t11.get("INTERNET"));
        Map<String, BigDecimal> tRong = dv.tongHoaDonTheoLoai("2030-01");
        dung("IT-HD-04 ky chua co hoa don: du 3 loai, moi loai 0",
                tRong.size() == 3 && tRong.values().stream().allMatch(v -> v.signum() == 0));

        HoaDonDichVu hd = hoaDon(4, HoaDonDichVu.DIEN, " 2026-12 ", "450000", HOM_NAY);
        khongLoi("IT-HD-05 them hoa don hop le", () -> dv.themHoaDon(hd));
        bang("IT-HD-05 ky duoc cat khoang trang", "2026-12", chuoi("SELECT ky FROM hoa_don_dich_vu WHERE id = " + hd.getId()));
        bang("IT-HD-05 danh sach ky co 2026-12 dung dau", "2026-12", dv.layDanhSachKyHoaDon().get(0));
        nemLoi("IT-HD-06 trung (ho, loai, ky) bi chan", "đã có hóa đơn",
                () -> dv.themHoaDon(hoaDon(4, HoaDonDichVu.DIEN, "2026-12", "1000", HOM_NAY)));
        khongLoi("IT-HD-07 cung ho, cung ky, khac loai duoc phep",
                () -> dv.themHoaDon(hoaDon(4, HoaDonDichVu.NUOC, "2026-12", "90000", HOM_NAY)));
        nemLoi("IT-HD-08 ky sai dinh dang", "năm-tháng",
                () -> dv.themHoaDon(hoaDon(4, HoaDonDichVu.INTERNET, "2026-13", "1000", HOM_NAY)));
        nemLoi("IT-HD-09 so tien 0", "lớn hơn 0",
                () -> dv.themHoaDon(hoaDon(4, HoaDonDichVu.INTERNET, "2026-12", "0", HOM_NAY)));
        nemLoi("IT-HD-10 ngay thong bao tuong lai", "tương lai",
                () -> dv.themHoaDon(hoaDon(4, HoaDonDichVu.INTERNET, "2026-12", "1000", HOM_NAY.plusDays(1))));

        hd.setSoTien(new BigDecimal("480000"));
        khongLoi("IT-HD-11 cap nhat so tien", () -> dv.capNhatHoaDon(hd));
        bang("IT-HD-11 so tien da luu", new BigDecimal("480000"),
                tien("SELECT so_tien FROM hoa_don_dich_vu WHERE id = " + hd.getId()));
        hd.setLoai(HoaDonDichVu.NUOC);
        nemLoi("IT-HD-12 cap nhat thanh (ho, loai, ky) da co bi chan", "đã có hóa đơn",
                () -> dv.capNhatHoaDon(hd));
        bang("IT-HD-13 tong dien 2026-12 = 480.000", new BigDecimal("480000"),
                dv.tongHoaDonTheoLoai("2026-12").get("DIEN"));
        khongLoi("IT-HD-14 xoa hoa don", () -> dv.xoaHoaDon(hd.getId()));
        bang("IT-HD-14 con 17 hoa don", 17, dv.layHoaDon(null).size());
    }

    private static int demXe(int hoKhauId, String loai) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            return new com.bluemoon.dao.HoKhauDAO().findDangO(c, loai).stream()
                    .filter(h -> h.getId() == hoKhauId).findFirst().orElseThrow().getSoLuongTinhPhi();
        }
    }

    private static PhuongTien timXe(DichVuService dv, String bienSo) throws SQLException {
        return dv.layDanhSachPhuongTien().stream()
                .filter(p -> p.getBienSo().equals(bienSo)).findFirst().orElseThrow();
    }

    private static PhuongTien xe(int hoKhauId, String bienSo, String loai, LocalDate ngayDangKy) {
        PhuongTien p = new PhuongTien();
        p.setHoKhauId(hoKhauId);
        p.setBienSo(bienSo);
        p.setLoaiXe(loai);
        p.setNgayDangKy(ngayDangKy);
        return p;
    }

    private static HoaDonDichVu hoaDon(int hoKhauId, String loai, String ky, String soTien, LocalDate ngay) {
        HoaDonDichVu h = new HoaDonDichVu();
        h.setHoKhauId(hoKhauId);
        h.setLoai(loai);
        h.setKy(ky);
        h.setSoTien(new BigDecimal(soTien));
        h.setNgayThongBao(ngay);
        return h;
    }

    /** Doi chieu ba nguon so lieu: tong quan, bang chi tiet, va phieu thu goc. */
    private static void kiemTraNhatQuan(String tien, String ky) throws Exception {
        ThongKeDAO.TongQuan tq = thongKe.tongQuan(ky);
        BigDecimal phaiThu = BigDecimal.ZERO, daThuBb = BigDecimal.ZERO;
        for (ThongKeRow r : thongKe.chiTietTheoKhoanThu(ky)) {
            if (!r.laTuNguyen()) {
                phaiThu = phaiThu.add(r.getPhaiThu());
                daThuBb = daThuBb.add(r.getDaThu());
            }
        }
        bang(tien + " tong phai thu bang chi tiet = tong quan", tq.tongPhaiThu(), phaiThu);
        bang(tien + " tong da thu (phieu chua huy) = tong so_tien_da_nop", tq.tongDaThu(), daThuBb);
        bang(tien + " so_tien_da_nop khop tong phieu thu chua huy theo tung dong phai_thu", 0,
                so("SELECT COUNT(*) FROM phai_thu pt WHERE pt.so_tien_da_nop <> "
                 + "(SELECT COALESCE(SUM(p.so_tien),0) FROM phieu_thu p "
                 + " WHERE p.phai_thu_id = pt.id AND p.da_huy = 0)"));
    }

    // =====================================================================
    // Tien ich: dat lai CSDL
    // =====================================================================

    /** Chay lai 01_schema.sql va 02_du_lieu_mau.sql de moi nhom bat dau tu cung mot trang thai. */
    private static void datLaiCsdl() throws Exception {
        Path thuMuc = Path.of(System.getProperty("bluemoon.sqlDir", "database"));
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement()) {
            for (String ten : new String[]{"01_schema.sql", "02_du_lieu_mau.sql"}) {
                for (String lenh : tachLenh(Files.readString(thuMuc.resolve(ten), StandardCharsets.UTF_8))) {
                    st.execute(lenh);
                }
            }
        }
    }

    /** Bo chu thich "-- ..." roi tach theo dau ';'. Script cua du an khong co ';' trong chuoi. */
    static List<String> tachLenh(String script) {
        StringBuilder sb = new StringBuilder();
        for (String dong : script.split("\n")) {
            boolean trongChuoi = false;
            int cat = -1;
            for (int i = 0; i < dong.length(); i++) {
                char ch = dong.charAt(i);
                if (ch == '\'') {
                    trongChuoi = !trongChuoi;
                } else if (!trongChuoi && ch == '-' && i + 1 < dong.length() && dong.charAt(i + 1) == '-') {
                    cat = i;
                    break;
                }
            }
            sb.append(cat >= 0 ? dong.substring(0, cat) : dong).append('\n');
        }
        List<String> ds = new ArrayList<>();
        for (String lenh : sb.toString().split(";")) {
            if (!lenh.isBlank()) {
                ds.add(lenh.trim());
            }
        }
        return ds;
    }

    /** Chay hai viec cung luc, bat dau dong thoi nho CyclicBarrier. Tra ve ket qua hoac ngoai le. */
    private static List<Object> chayDongThoi(Callable<Object> a, Callable<Object> b) throws Exception {
        CyclicBarrier vach = new CyclicBarrier(2);
        ExecutorService ex = Executors.newFixedThreadPool(2);
        try {
            List<Future<Object>> fs = new ArrayList<>();
            for (Callable<Object> viec : List.of(a, b)) {
                fs.add(ex.submit(() -> {
                    vach.await();
                    try {
                        return viec.call();
                    } catch (Exception e) {
                        return e;
                    }
                }));
            }
            List<Object> kq = new ArrayList<>();
            for (Future<Object> f : fs) {
                kq.add(f.get(60, TimeUnit.SECONDS));
            }
            return kq;
        } finally {
            ex.shutdownNow();
        }
    }

    // =====================================================================
    // Tien ich: truy van nhanh de doi chieu
    // =====================================================================

    private static void sql(String lenh) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement()) {
            st.executeUpdate(lenh);
        }
    }

    private static Object motGiaTri(String truyVan) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(truyVan);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getObject(1) : null;
        }
    }

    private static int so(String truyVan) throws SQLException {
        Object o = motGiaTri(truyVan);
        if (o instanceof Boolean b) {
            return b ? 1 : 0;      // cot TINYINT(1) nhu da_huy
        }
        return o == null ? 0 : ((Number) o).intValue();
    }

    private static String chuoi(String truyVan) throws SQLException {
        Object o = motGiaTri(truyVan);
        return o == null ? null : o.toString();
    }

    private static BigDecimal tien(String truyVan) throws SQLException {
        Object o = motGiaTri(truyVan);
        return o == null ? null : new BigDecimal(o.toString());
    }

    private static String trangThaiNk(int id) throws SQLException {
        return chuoi("SELECT trang_thai FROM nhan_khau WHERE id = " + id);
    }

    private static String trangThaiPt(int id) throws SQLException {
        return chuoi("SELECT trang_thai FROM phai_thu WHERE id = " + id);
    }

    private static BigDecimal daNop(int id) throws SQLException {
        return tien("SELECT so_tien_da_nop FROM phai_thu WHERE id = " + id);
    }

    private static KhoanThu timKhoanThu(int id) throws SQLException {
        return khoanThu.layDanhSach().stream().filter(k -> k.getId() == id).findFirst().orElseThrow();
    }

    // =====================================================================
    // Tien ich: tao doi tuong
    // =====================================================================

    private static TaiKhoan taiKhoan(String ten, String hoTen, String sdt, String email) {
        TaiKhoan t = new TaiKhoan();
        t.setTenDangNhap(ten);
        t.setHoTen(hoTen);
        t.setSoDienThoai(sdt);
        t.setEmail(email);
        t.setVaiTro(TaiKhoan.KE_TOAN);
        return t;
    }

    private static HoKhau ho(String ma, int canHoId, LocalDate ngayLap) {
        HoKhau h = new HoKhau();
        h.setMaHoKhau(ma);
        h.setCanHoId(canHoId);
        h.setNgayLap(ngayLap);
        return h;
    }

    private static CanHo canHo(String so, int tang, String dienTich) {
        CanHo ch = new CanHo();
        ch.setSoCanHo(so);
        ch.setTang(tang);
        ch.setDienTich(new BigDecimal(dienTich));
        ch.setLoai(CanHo.CAN_HO);
        return ch;
    }

    private static NhanKhau nhanKhau(String hoTen, String cccd, int hoKhauId) {
        NhanKhau n = new NhanKhau();
        n.setHoTen(hoTen);
        n.setCccd(cccd);
        n.setHoKhauId(hoKhauId);
        n.setGioiTinh("NU");
        n.setNgaySinh(LocalDate.of(1995, 5, 5));
        n.setQuanHeChuHo("Vợ");
        return n;
    }

    private static BienDongNhanKhau bienDong(int nhanKhauId, String loai, LocalDate ngay) {
        BienDongNhanKhau b = new BienDongNhanKhau();
        b.setNhanKhauId(nhanKhauId);
        b.setLoaiBienDong(loai);
        b.setNgayBienDong(ngay);
        b.setGhiChu("Kiểm thử tích hợp");
        return b;
    }

    // =====================================================================
    // BO SUNG sau dot sua loi: dong khoan thu, dieu kien tam vang, trung ten
    // =====================================================================
    private static void kiemThuBoSung() throws Exception {
        nhom("BS - Kiem thu bo sung sau dot sua loi");
        datLaiCsdl();
        auth.dangNhap("admin", "admin123");

        int ptId = so("SELECT id FROM phai_thu WHERE khoan_thu_id = 1"
                    + " AND trang_thai <> 'DA_NOP_DU' ORDER BY id LIMIT 1");
        khoanThu.dongKhoanThu(1);
        bang("IT-BS-01 dong khoan thu -> DA_DONG", KhoanThu.DA_DONG,
                chuoi("SELECT trang_thai FROM khoan_thu WHERE id = 1"));
        nemLoi("IT-BS-02 khoan da dong khong nhan nop tien", "đã đóng",
                () -> thuPhi.ghiNhanNop(ptId, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", null));
        khoanThu.dongKhoanThu(3);
        nemLoi("IT-BS-03 khoan tu nguyen da dong khong nhan dong gop", "đã đóng",
                () -> thuPhi.ghiNhanDongGop(3, 2, new BigDecimal("50000"), HOM_NAY, "TIEN_MAT", null));
        khoanThu.moLaiKhoanThu(1);
        khongLoi("IT-BS-04 mo lai khoan thu thi nop duoc",
                () -> thuPhi.ghiNhanNop(ptId, new BigDecimal("1000"), HOM_NAY, "TIEN_MAT", null));

        khoanThu.taoKhoanThu(khoanThu("Phí thử A", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH,
                null, 10000, "2026-12"));
        KhoanThu b = khoanThu("Phí thử B", KhoanThu.BAT_BUOC, KhoanThu.SO_TIEN_CO_DINH,
                null, 10000, "2026-12");
        b.setId(khoanThu.taoKhoanThu(b).khoanThuId());
        b.setTenKhoanThu("Phí thử A");
        nemLoi("IT-BS-05 sua khoan thu trung ten trong ky bi chan", "đã có khoản thu",
                () -> khoanThu.capNhat(b));

        TamVang tv = new TamVang();
        tv.setNhanKhauId(8);            // dang TAM_VANG trong du lieu mau
        tv.setTuNgay(HOM_NAY);
        tv.setDenNgay(HOM_NAY.plusMonths(1));
        nemLoi("IT-BS-06 dang ky tam vang cho nguoi khong thuong tru bi chan", "thường trú",
                () -> hoKhau.themTamVang(tv));
    }

    private static KhoanThu khoanThu(String ten, String loai, String cachTinh, String doiTuong,
                                     double donGia, String ky) {
        KhoanThu k = new KhoanThu();
        k.setTenKhoanThu(ten);
        k.setLoai(loai);
        k.setCachTinh(cachTinh);
        k.setDoiTuong(doiTuong);
        k.setDonGia(BigDecimal.valueOf(donGia));
        k.setKyThu(ky);
        k.setNgayBatDau(LocalDate.of(2026, 12, 1));
        k.setHanNop(LocalDate.of(2026, 12, 20));
        k.setNguoiTaoId(1);
        return k;
    }

    // =====================================================================
    // Tien ich: ghi nhan ket qua
    // =====================================================================

    private static void nhom(String ten) {
        System.out.println("\n--- " + ten + " ---");
    }

    private static void dung(String moTa, boolean dieuKien) {
        ghiNhan(moTa, dieuKien, "mong doi dung nhung nhan duoc sai");
    }

    private static void bang(String moTa, Object mongDoi, Object thucTe) {
        boolean khop = (mongDoi instanceof BigDecimal a && thucTe instanceof BigDecimal b)
                ? a.compareTo(b) == 0
                : java.util.Objects.equals(mongDoi, thucTe);
        ghiNhan(moTa, khop, "mong doi [" + mongDoi + "] nhung nhan duoc [" + thucTe + "]");
    }

    /** Mong doi loi NGHIEP VU (IllegalArgument/IllegalState) co chua doan thong bao. */
    private static void nemLoi(String moTa, String chuaChuoi, Viec viec) {
        try {
            viec.chay();
            ghiNhan(moTa, false, "khong nem ngoai le nao");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            boolean khop = ex.getMessage() != null && ex.getMessage().contains(chuaChuoi);
            ghiNhan(moTa, khop, "thong bao [" + ex.getMessage() + "] khong chua [" + chuaChuoi + "]");
        } catch (Exception ex) {
            ghiNhan(moTa, false, "loi he thong thay vi loi nghiep vu: "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private static void khongLoi(String moTa, Viec viec) {
        try {
            viec.chay();
            ghiNhan(moTa, true, "");
        } catch (Exception ex) {
            ghiNhan(moTa, false, "nem ngoai le: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    /** Chap nhan thanh cong hoac loi nghiep vu ro rang; chi truot khi lo loi SQL/he thong. */
    private static void khongLoiHeThong(String moTa, Viec viec) {
        try {
            viec.chay();
            ghiNhan(moTa, true, "");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            ghiNhan(moTa, true, "");
            System.out.println("         (loi nghiep vu: " + ex.getMessage() + ")");
        } catch (Exception ex) {
            ghiNhan(moTa, false, "loi he thong: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private static void ghiNhan(String moTa, boolean dat, String chiTietLoi) {
        if (dat) {
            soDat++;
            System.out.println("  [DAT ] " + moTa);
        } else {
            soTruot++;
            dsTruot.add(moTa + " -- " + chiTietLoi);
            System.out.println("  [TRUOT] " + moTa + " -- " + chiTietLoi);
        }
    }
}
