package vn.quanlyvattu;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Properties;
import javax.swing.SwingUtilities;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import static org.junit.Assume.*;
import vn.quanlyvattu.config.DBConnection;
import vn.quanlyvattu.controller.ChiTietHoaDonController;
import vn.quanlyvattu.controller.HoaDonController;
import vn.quanlyvattu.dao.*;
import vn.quanlyvattu.model.*;
import vn.quanlyvattu.service.NhapDuLieuService;
import vn.quanlyvattu.service.UndoService;

/** Chỉ chạy ghi dữ liệu trên database tạm có tiền tố QuanLyVatTu_Test_. */
public class DataLayerIntegrationTest {
    private static DBConnection cauHinh;
    private UndoService undo;
    @Rule public TemporaryFolder thuMuc = new TemporaryFolder();

    @BeforeClass public static void ketNoiDatabaseTam() throws Exception {
        String url = System.getenv("QLVT_TEST_DB_URL");
        assumeTrue("Chưa cấu hình QLVT_TEST_DB_URL cho SQL Server kiểm thử.", url != null);
        if (!url.matches("(?is).*databaseName=QuanLyVatTu_Test_[A-Za-z0-9_]+(?:;.*)?"))
            throw new IllegalStateException("Chỉ được kiểm thử ghi trên database QuanLyVatTu_Test_ riêng.");
        Properties p = new Properties();
        try (InputStream macDinh = DataLayerIntegrationTest.class.getResourceAsStream("/database.properties")) {
            if (macDinh != null) p.load(macDinh);
        }
        Path cucBo = Paths.get("config", "database.properties");
        if (Files.exists(cucBo)) try (InputStream doc = Files.newInputStream(cucBo)) { p.load(doc); }
        String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : p.getProperty("db.user");
        String pass = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : p.getProperty("db.password");
        cauHinh = new DBConnection(url, user, pass);
        try (Connection c = cauHinh.moKetNoi()) { kiemTraDatabaseTam(c); }
    }

    private static void kiemTraDatabaseTam(Connection c) throws SQLException {
        if (c.getCatalog() == null || !c.getCatalog().startsWith("QuanLyVatTu_Test_"))
            throw new IllegalStateException("Từ chối thay đổi database không phải kiểm thử.");
    }

    @Before public void khoiTaoDuLieuMau() throws Exception {
        try (Connection c = cauHinh.moKetNoi(); Statement s = c.createStatement()) {
            kiemTraDatabaseTam(c);
            c.setAutoCommit(false);
            try {
                for (String bang : new String[]{"CHI_TIET_HOA_DON", "HOA_DON", "VAT_TU", "NHA_CUNG_CAP", "KHACH_HANG"})
                    s.executeUpdate("DELETE FROM dbo." + bang);
                s.executeUpdate("UPDATE dbo.NHAN_VIEN SET MaNQL = NULL");
                s.executeUpdate("DELETE FROM dbo.NHAN_VIEN");
                String seed = new String(Files.readAllBytes(Paths.get("database", "02_seed.sql")), StandardCharsets.UTF_8)
                        .replaceAll("(?i)USE\\s+QuanLyVatTu\\s*;", "");
                for (String batch : seed.split("(?im)^\\s*GO\\s*$")) {
                    if (!batch.trim().isEmpty()) s.execute(batch);
                }
                c.commit();
            } catch (Exception loi) { c.rollback(); throw loi; }
        }
        undo = new UndoService(cauHinh);
    }

    private BigDecimal tien(String s) { return new BigDecimal(s); }
    private KhachHang khach(String ma, String ten) { return new KhachHang(ma, ten, null, "0901112233"); }
    private Path tep(String text) throws Exception {
        Path p = thuMuc.newFile().toPath();
        Files.write(p, text.getBytes(StandardCharsets.UTF_8));
        return p;
    }

    private void sql(String sql, Object... giaTri) throws Exception {
        try (Connection c = cauHinh.moKetNoi(); PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < giaTri.length; i++) s.setObject(i + 1, giaTri[i]);
            s.executeUpdate();
        }
    }

    @Test public void daoKhongDuocLamTronTienKhiThemVaSua() throws Exception {
        VatTuDao vatTuDao = new VatTuDao(undo);
        HoaDonDao hoaDonDao = new HoaDonDao(undo);
        ChiTietHoaDonDao chiTietDao = new ChiTietHoaDonDao(undo);
        BigDecimal giaGocCu = vatTuDao.timTheoMa("VT001").get().getGiaGoc();
        BigDecimal tongTienCu = hoaDonDao.timTheoMa("HD001").get().getTongTien();
        BigDecimal donGiaCu = chiTietDao.timTheoMa("HD001", "VT001").get().getDonGia();
        for (String gia : new String[]{"1.001", "-1", "10000000000000000", "1E2147483647", "1E-2147483647"}) {
            assertThrows(IllegalArgumentException.class, () -> vatTuDao.them(
                    new VatTu("VT005", "Vật tư thử", "Cái", tien(gia), "NCC001")));
            assertThrows(IllegalArgumentException.class, () -> vatTuDao.sua(
                    new VatTu("VT001", "Vật tư thử", "Cái", tien(gia), "NCC001")));
            assertThrows(IllegalArgumentException.class, () -> hoaDonDao.them(
                    new HoaDon("HD003", LocalDate.of(2026, 11, 8), tien(gia), "NV001", "KH001")));
            assertThrows(IllegalArgumentException.class, () -> hoaDonDao.sua(
                    new HoaDon("HD001", LocalDate.of(2026, 10, 1), tien(gia), "NV001", "KH001")));
            assertThrows(IllegalArgumentException.class, () -> chiTietDao.them(
                    new ChiTietHoaDon("HD001", "VT004", 1, tien(gia))));
            assertThrows(IllegalArgumentException.class, () -> chiTietDao.sua(
                    new ChiTietHoaDon("HD001", "VT001", 1, tien(gia))));
        }
        assertFalse(vatTuDao.timTheoMa("VT005").isPresent());
        assertFalse(hoaDonDao.timTheoMa("HD003").isPresent());
        assertFalse(chiTietDao.timTheoMa("HD001", "VT004").isPresent());
        assertEquals(giaGocCu, vatTuDao.timTheoMa("VT001").get().getGiaGoc());
        assertEquals(tongTienCu, hoaDonDao.timTheoMa("HD001").get().getTongTien());
        assertEquals(donGiaCu, chiTietDao.timTheoMa("HD001", "VT001").get().getDonGia());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void tienHopLeKhongMatDoChinhXacVaUndoDuoc() throws Exception {
        VatTuDao dao = new VatTuDao(undo);
        VatTu vt = new VatTu("VT005", "Vật tư thử", "Cái", tien("9999999999999999.9900"), "NCC001");
        dao.them(vt);
        assertEquals(tien("9999999999999999.99"), dao.timTheoMa("VT005").get().getGiaGoc());
        vt.setGiaGoc(tien("1.2300000000000000000000000000000000000000000000"));
        assertTrue(dao.sua(vt));
        assertEquals(tien("1.23"), dao.timTheoMa("VT005").get().getGiaGoc());
        vt.setGiaGoc(tien("0E-2147483647"));
        assertTrue(dao.sua(vt));
        assertEquals(tien("0.00"), dao.timTheoMa("VT005").get().getGiaGoc());
        assertTrue(undo.hoanTac());
        assertEquals(tien("1.23"), dao.timTheoMa("VT005").get().getGiaGoc());
        assertTrue(undo.hoanTac());
        assertEquals(tien("9999999999999999.99"), dao.timTheoMa("VT005").get().getGiaGoc());
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("VT005").isPresent());
    }

    @Test public void hoaDonTuChoiNgayNgoaiPhamViSql() throws Exception {
        HoaDonDao dao = new HoaDonDao(undo);
        for (LocalDate ngay : new LocalDate[]{LocalDate.of(0, 1, 1), LocalDate.of(10000, 1, 1), LocalDate.MAX}) {
            assertThrows(IllegalArgumentException.class, () -> dao.them(
                    new HoaDon("HD003", ngay, tien("0"), "NV001", "KH001")));
            assertThrows(IllegalArgumentException.class, () -> dao.sua(
                    new HoaDon("HD001", ngay, tien("0"), "NV001", "KH001")));
        }
        assertFalse(dao.timTheoMa("HD003").isPresent());
        assertEquals(LocalDate.of(2026, 10, 1), dao.timTheoMa("HD001").get().getNgayLap());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void tienSaiBiBatLoiVanHuyCaNhom() throws Exception {
        KhachHangDao khachHangDao = new KhachHangDao(undo);
        VatTuDao vatTuDao = new VatTuDao(undo);
        assertThrows(SQLException.class, () -> undo.trongGiaoDich("Nhóm có tiền lỗi", c -> {
            khachHangDao.them(khach("KH004", "Khách thử"));
            try {
                vatTuDao.them(new VatTu("VT005", "Vật tư thử", "Cái", tien("1.001"), "NCC001"));
            } catch (IllegalArgumentException duKien) { }
            return null;
        }));
        assertFalse(khachHangDao.timTheoMa("KH004").isPresent());
        assertFalse(vatTuDao.timTheoMa("VT005").isPresent());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void csvSaiDongCuoiKhongGhiBatKyDongNao() throws Exception {
        Path p = tep("MaKH,TenKH,DiaChi,SDT\nKH004,Khách A,,\nKH005,Khách B,,abc\n");
        IOException loi = assertThrows(IOException.class, () -> new NhapDuLieuService(undo).nhapKhachHang(p));
        assertTrue(loi.getMessage().contains("Dòng 3"));
        assertEquals(3, new KhachHangDao(undo).layTatCa().size());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void csvLoiKhoaNgoaiBaoBanGhiVaHuyToanTep() throws Exception {
        Path p = tep("MaVT,TenVT,DonViTinh,GiaGoc,MaNCC\n"
                + "VT005,Vật tư A,Cái,100,NCC001\nVT006,Vật tư B,Cái,200,NCC_KHONG_CO\n");
        SQLException loi = assertThrows(SQLException.class, () -> new NhapDuLieuService(undo).nhapVatTu(p));
        assertTrue(loi.getMessage().contains("bản ghi 2"));
        assertTrue(loi.getCause() instanceof SQLException);
        assertEquals(4, new VatTuDao(undo).layTatCa().size());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void baoCaoHoaDonKhongChiTietCoDoanhThuBangKhong() throws Exception {
        LocalDate ngay = LocalDate.of(2026, 11, 8);
        new HoaDonDao(undo).them(new HoaDon("HD003", ngay, tien("999"), "NV001", "KH001"));
        BaoCaoDao dao = new BaoCaoDao(undo);
        List<ThongKeDoanhThu> ds = dao.thongKeDoanhThuTheoNgay(ngay, ngay);
        assertEquals(1, ds.size());
        assertEquals(1L, ds.get(0).getSoHoaDon());
        assertEquals(0L, ds.get(0).getTongSoLuong());
        assertEquals(0, ds.get(0).getDoanhThu().signum());
        assertTrue(dao.layTop10VatTuXuatNhieu(ngay, ngay).isEmpty());
        assertEquals(1, undo.soThaoTac());
        assertTrue(undo.hoanTac());
        assertTrue(dao.thongKeDoanhThuTheoNgay(ngay, ngay).isEmpty());
    }

    @Test public void khachHangThemSuaXoaVaUndo() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        KhachHang kh = khach("KH004", "Tên trước");
        dao.them(kh);
        kh.setTenKH("Tên sau");
        assertTrue(dao.sua(kh));
        kh.setTenKH("Đổi đối tượng trong bộ nhớ sau khi lưu");
        assertTrue(undo.hoanTac());
        assertEquals("Tên trước", dao.timTheoMa("KH004").get().getTenKH());
        assertTrue(dao.xoaTheoMa("KH004"));
        assertFalse(dao.timTheoMa("KH004").isPresent());
        assertTrue(undo.hoanTac());
        assertEquals("Tên trước", dao.timTheoMa("KH004").get().getTenKH());
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("KH004").isPresent());
        assertFalse(undo.coTheHoanTac());
    }

    @Test public void nhanVienThemSuaUndo() throws Exception {
        NhanVienDao dao = new NhanVienDao(undo);
        NhanVien nv = new NhanVien("NV004", "Tên đầu", null, null, "NV001");
        dao.them(nv);
        nv.setTenNV("Tên đổi"); nv.setSdt("0901112233");
        assertTrue(dao.sua(nv));
        assertEquals("Tên đổi", dao.timTheoMa("NV004").get().getTenNV());
        assertTrue(undo.hoanTac());
        assertNull(dao.timTheoMa("NV004").get().getSdt());
        assertEquals("Tên đầu", dao.timTheoMa("NV004").get().getTenNV());
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("NV004").isPresent());
    }

    @Test public void nhaCungCapThemSuaUndo() throws Exception {
        NhaCungCapDao dao = new NhaCungCapDao(undo);
        NhaCungCap ncc = new NhaCungCap("NCC003", "Tên đầu", null, null);
        dao.them(ncc);
        ncc.setTenNCC("Tên đổi"); ncc.setDiaChi("Đồng Nai");
        assertTrue(dao.sua(ncc));
        assertEquals("Đồng Nai", dao.timTheoMa("NCC003").get().getDiaChi());
        assertTrue(undo.hoanTac());
        assertEquals("Tên đầu", dao.timTheoMa("NCC003").get().getTenNCC());
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("NCC003").isPresent());
    }

    @Test public void vatTuThemSuaUndo() throws Exception {
        VatTuDao dao = new VatTuDao(undo);
        VatTu vt = new VatTu("VT005", "Tên đầu", "Bao", tien("10.25"), "NCC001");
        dao.them(vt);
        vt.setGiaGoc(tien("20.50")); vt.setMaNCC("NCC002");
        assertTrue(dao.sua(vt));
        assertEquals(0, tien("20.50").compareTo(dao.timTheoMa("VT005").get().getGiaGoc()));
        assertTrue(undo.hoanTac());
        assertEquals("NCC001", dao.timTheoMa("VT005").get().getMaNCC());
        assertEquals(0, tien("10.25").compareTo(dao.timTheoMa("VT005").get().getGiaGoc()));
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("VT005").isPresent());
    }

    @Test public void hoaDonThemSuaUndo() throws Exception {
        HoaDonDao dao = new HoaDonDao(undo);
        LocalDate ngay = LocalDate.of(2026, 11, 7);
        HoaDon hd = new HoaDon("HD003", ngay, tien("0"), "NV002", "KH001");
        dao.them(hd);
        hd.setNgayLap(ngay.plusDays(1)); hd.setTongTien(tien("123.45"));
        assertTrue(dao.sua(hd));
        assertEquals(ngay.plusDays(1), dao.timTheoMa("HD003").get().getNgayLap());
        assertTrue(undo.hoanTac());
        assertEquals(ngay, dao.timTheoMa("HD003").get().getNgayLap());
        assertEquals(0, tien("0").compareTo(dao.timTheoMa("HD003").get().getTongTien()));
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("HD003").isPresent());
    }

    @Test public void chiTietKhoaGhepThemSuaXoaUndo() throws Exception {
        ChiTietHoaDonDao dao = new ChiTietHoaDonDao(undo);
        ChiTietHoaDon ct = new ChiTietHoaDon("HD001", "VT004", 2, tien("12.50"));
        dao.them(ct);
        ct.setSoLuong(7); ct.setDonGia(tien("25.00"));
        assertTrue(dao.sua(ct));
        assertEquals(7, dao.timTheoMa("HD001", "VT004").get().getSoLuong());
        assertTrue(undo.hoanTac());
        assertEquals(2, dao.timTheoMa("HD001", "VT004").get().getSoLuong());
        assertTrue(dao.xoaTheoMa("HD001", "VT004"));
        assertTrue(undo.hoanTac());
        assertEquals(0, tien("12.50").compareTo(dao.timTheoMa("HD001", "VT004").get().getDonGia()));
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("HD001", "VT004").isPresent());
    }

    @Test public void ghiLoiVaKhongTimThayKhongThemLichSu() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        assertThrows(SQLException.class, () -> dao.them(khach("KH001", "Trùng mã")));
        assertFalse(dao.sua(khach("KH_KHONG_CO", "Không có")));
        assertFalse(dao.xoaTheoMa("KH_KHONG_CO"));
        assertEquals(0, undo.soThaoTac());
        assertEquals(3, dao.layTatCa().size());
    }

    @Test public void suaKhongDoiDuLieuKhongChenBuocUndo() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        KhachHang kh = khach("KH004", "Tên đầu");
        dao.them(kh);
        assertTrue(dao.sua(kh));
        assertEquals(1, undo.soThaoTac());
        assertTrue(undo.hoanTac());
        assertFalse(dao.timTheoMa("KH004").isPresent());
    }

    @Test public void undoTuChoiGhiDeThayDoiBenNgoai() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        dao.them(khach("KH004", "Tên đầu"));
        sql("UPDATE dbo.KHACH_HANG SET TenKH = ? WHERE MaKH = ?", "Thay đổi bên ngoài", "KH004");
        SQLException loi = assertThrows(SQLException.class, () -> undo.hoanTac());
        assertEquals("40001", loi.getSQLState());
        assertEquals(1, undo.soThaoTac());
        assertEquals("Thay đổi bên ngoài", dao.timTheoMa("KH004").get().getTenKH());
    }

    @Test public void nhomThaoTacLaMotBuocUndo() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        undo.trongGiaoDich("Thêm hai khách hàng", c -> {
            dao.them(khach("KH004", "A"));
            dao.them(khach("KH005", "B"));
            assertEquals(5, dao.layTatCa().size());
            return null;
        });
        assertEquals(1, undo.soThaoTac());
        assertEquals("Thêm hai khách hàng", undo.layMoTaThaoTacCuoi().get());
        assertTrue(undo.hoanTac());
        assertEquals(3, dao.layTatCa().size());
    }

    @Test public void undoNhomBiLoiFkPhaiRollbackCaNhom() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        undo.trongGiaoDich("Nhóm", c -> {
            dao.them(khach("KH004", "A")); dao.them(khach("KH005", "B")); return null;
        });
        sql("INSERT dbo.HOA_DON (MaHD,NgayLap,TongTien,MaNV,MaKH) VALUES ('HD003','20261107',0,'NV001','KH004')");
        assertThrows(SQLException.class, () -> undo.hoanTac());
        assertTrue(dao.timTheoMa("KH004").isPresent());
        assertTrue(dao.timTheoMa("KH005").isPresent());
        assertEquals(1, undo.soThaoTac());
    }

    @Test public void loiGiaoDichLongNhauKhongDuocCommitMotPhan() throws Exception {
        KhachHangDao dao = new KhachHangDao(undo);
        assertThrows(SQLException.class, () -> undo.trongGiaoDich("Nhóm lỗi", c -> {
            dao.them(khach("KH004", "A"));
            try { dao.them(khach("KH001", "Trùng")); } catch (SQLException duKien) { }
            return null;
        }));
        assertFalse(dao.timTheoMa("KH004").isPresent());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void nhapCsvThanhCongUndoToanTep() throws Exception {
        Path p = tep("MaKH,TenKH,DiaChi,SDT\nKH004,Khách A,,\nKH005,\"Khách, B\",,\n");
        assertEquals(2, new NhapDuLieuService(undo).nhapKhachHang(p));
        assertEquals(5, new KhachHangDao(undo).layTatCa().size());
        assertEquals(1, undo.soThaoTac());
        assertTrue(undo.hoanTac());
        assertEquals(3, new KhachHangDao(undo).layTatCa().size());
    }

    @Test public void nhapCsvTrungKhoaRollbackToanTep() throws Exception {
        Path p = tep("MaKH,TenKH,DiaChi,SDT\nKH004,Khách A,,\nKH004,Khách B,,\n");
        assertThrows(SQLException.class, () -> new NhapDuLieuService(undo).nhapKhachHang(p));
        assertFalse(new KhachHangDao(undo).timTheoMa("KH004").isPresent());
        assertEquals(0, undo.soThaoTac());
    }

    @Test public void nhapSauTepMauVaHoanTacNguocThuTu() throws Exception {
        NhapDuLieuService nhap = new NhapDuLieuService(undo);
        Path goc = Paths.get("examples", "csv");
        assertEquals(1, nhap.nhapNhanVien(goc.resolve("nhan_vien.csv")));
        assertEquals(1, nhap.nhapKhachHang(goc.resolve("khach_hang.csv")));
        assertEquals(1, nhap.nhapNhaCungCap(goc.resolve("nha_cung_cap.csv")));
        assertEquals(1, nhap.nhapVatTu(goc.resolve("vat_tu.csv")));
        assertEquals(1, nhap.nhapHoaDon(goc.resolve("hoa_don.csv")));
        assertEquals(1, nhap.nhapChiTietHoaDon(goc.resolve("chi_tiet_hoa_don.csv")));
        assertEquals(6, undo.soThaoTac());
        assertEquals(1, new ChiTietHoaDonDao(undo).timTheoMaHoaDon("HD_CSV01").size());
        for (int i = 0; i < 6; i++) assertTrue(undo.hoanTac());
        assertEquals(3, new NhanVienDao(undo).layTatCa().size());
        assertEquals(3, new KhachHangDao(undo).layTatCa().size());
        assertEquals(2, new NhaCungCapDao(undo).layTatCa().size());
        assertEquals(4, new VatTuDao(undo).layTatCa().size());
        assertEquals(2, new HoaDonDao(undo).layTatCa().size());
        assertEquals(4, new ChiTietHoaDonDao(undo).layTatCa().size());
    }

    @Test public void locNgayLayCaHaiBien() throws Exception {
        HoaDonDao dao = new HoaDonDao(undo);
        LocalDate dau = LocalDate.of(2026, 10, 1), cuoi = LocalDate.of(2026, 10, 2);
        assertEquals(2, dao.locTheoKhoangNgay(dau, cuoi).size());
        assertEquals("HD001", dao.locTheoKhoangNgay(dau, dau).get(0).getMaHD());
        assertEquals("HD002", dao.locTheoKhoangNgay(cuoi, cuoi).get(0).getMaHD());
        assertTrue(dao.locTheoKhoangNgay(cuoi.plusDays(1), cuoi.plusDays(1)).isEmpty());
        assertFalse(undo.coTheHoanTac());
    }

    @Test public void top10TinhTongSoLuongVaLocNgay() throws Exception {
        BaoCaoDao dao = new BaoCaoDao(undo);
        List<ThongKeVatTu> ds = dao.layTop10VatTuXuatNhieu();
        assertEquals(4, ds.size());
        assertEquals("VT002", ds.get(0).getMaVT());
        assertEquals(1000L, ds.get(0).getTongSoLuong());
        assertEquals(0, tien("1500000").compareTo(ds.get(0).getDoanhThu()));
        List<ThongKeVatTu> ngayHai = dao.layTop10VatTuXuatNhieu(LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 2));
        assertEquals(2, ngayHai.size());
        assertEquals("VT003", ngayHai.get(0).getMaVT());
        assertFalse(undo.coTheHoanTac());
    }

    @Test public void top10GioiHanMuoiVaXepMaKhiBangSoLuong() throws Exception {
        VatTuDao vt = new VatTuDao(undo);
        ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
        for (int i = 0; i < 12; i++) {
            String ma = String.format("VTX%02d", i);
            vt.them(new VatTu(ma, "Vật tư thử", "Cái", tien("0"), "NCC001"));
            ct.them(new ChiTietHoaDon("HD001", ma, 1, tien("1")));
        }
        List<ThongKeVatTu> ds = new BaoCaoDao(undo).layTop10VatTuXuatNhieu();
        assertEquals(10, ds.size());
        assertEquals("VTX00", ds.get(4).getMaVT());
        assertEquals("VTX05", ds.get(9).getMaVT());
    }

    @Test public void doanhThuTheoNgayKhongDemLapHoaDon() throws Exception {
        LocalDate ngay = LocalDate.of(2026, 10, 1);
        HoaDonDao hd = new HoaDonDao(undo);
        ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
        hd.them(new HoaDon("HD003", ngay, tien("999"), "NV002", "KH001"));
        ct.them(new ChiTietHoaDon("HD003", "VT003", 2, tien("100")));
        ct.them(new ChiTietHoaDon("HD003", "VT004", 3, tien("100")));
        ThongKeDoanhThu kq = new BaoCaoDao(undo).thongKeDoanhThuTheoNgay(ngay, ngay).get(0);
        assertEquals(2L, kq.getSoHoaDon());
        assertEquals(1015L, kq.getTongSoLuong());
        assertEquals(0, tien("2450500").compareTo(kq.getDoanhThu()));
    }

    private static final class DieuKhienChiTietThu extends ChiTietHoaDonController {
        DieuKhienChiTietThu(UndoService undo) { super(ma -> { }, undo); }
        void themThu(ChiTietHoaDon ct) throws SQLException { ghiThem(ct); }
        void suaThu(ChiTietHoaDon ct) throws SQLException { ghiSua(ct); }
        void xoaThu(String maVT) throws SQLException { view.datGiaTri(1, maVT); ghiXoa(); }
    }

    private static final class DieuKhienHoaDonThu extends HoaDonController {
        DieuKhienHoaDonThu(UndoService undo) { super(undo); }
        void xoaThu(String maHD) throws SQLException { view.datGiaTri(0, maHD); ghiXoa(); }
    }

    @FunctionalInterface
    private interface ViecGiaoDien { void chay() throws Exception; }

    private void trenGiaoDien(ViecGiaoDien viec) throws Exception {
        Throwable[] loi = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            try { viec.chay(); }
            catch (Throwable e) { loi[0] = e; }
        });
        if (loi[0] instanceof Exception) throw (Exception) loi[0];
        if (loi[0] instanceof Error) throw (Error) loi[0];
    }

    @Test public void controllerChiTietUndoCaDongVaTongTien() throws Exception {
        trenGiaoDien(() -> {
            DieuKhienChiTietThu controller = new DieuKhienChiTietThu(undo);
            controller.hienTheoHoaDon("HD001");
            HoaDonDao hd = new HoaDonDao(undo);
            ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
            BigDecimal tongCu = hd.timTheoMa("HD001").get().getTongTien();
            ChiTietHoaDon dongCu = ct.timTheoMa("HD001", "VT001").get();

            controller.themThu(new ChiTietHoaDon("HD001", "VT003", 2, tien("10")));
            assertEquals(0, tongCu.add(tien("20")).compareTo(hd.timTheoMa("HD001").get().getTongTien()));
            assertEquals(1, undo.soThaoTac());
            assertTrue(undo.hoanTac());
            assertFalse(ct.timTheoMa("HD001", "VT003").isPresent());
            assertEquals(0, tongCu.compareTo(hd.timTheoMa("HD001").get().getTongTien()));

            controller.suaThu(new ChiTietHoaDon("HD001", "VT001", dongCu.getSoLuong() + 1, dongCu.getDonGia()));
            assertEquals(0, tongCu.add(dongCu.getDonGia()).compareTo(hd.timTheoMa("HD001").get().getTongTien()));
            assertEquals(1, undo.soThaoTac());
            assertTrue(undo.hoanTac());
            assertEquals(dongCu.getSoLuong(), ct.timTheoMa("HD001", "VT001").get().getSoLuong());
            assertEquals(0, tongCu.compareTo(hd.timTheoMa("HD001").get().getTongTien()));

            controller.xoaThu("VT001");
            assertFalse(ct.timTheoMa("HD001", "VT001").isPresent());
            BigDecimal tienDongCu = dongCu.getDonGia().multiply(BigDecimal.valueOf(dongCu.getSoLuong()));
            assertEquals(0, tongCu.subtract(tienDongCu).compareTo(hd.timTheoMa("HD001").get().getTongTien()));
            assertEquals(1, undo.soThaoTac());
            assertTrue(undo.hoanTac());
            assertTrue(ct.timTheoMa("HD001", "VT001").isPresent());
            assertEquals(0, tongCu.compareTo(hd.timTheoMa("HD001").get().getTongTien()));
        });
    }

    @Test public void controllerXoaHoaDonUndoCaChiTiet() throws Exception {
        trenGiaoDien(() -> {
            DieuKhienHoaDonThu controller = new DieuKhienHoaDonThu(undo);
            HoaDonDao hd = new HoaDonDao(undo);
            ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
            BigDecimal tongCu = hd.timTheoMa("HD001").get().getTongTien();
            List<ChiTietHoaDon> cacDongCu = ct.timTheoMaHoaDon("HD001");
            controller.xoaThu("HD001");
            assertFalse(hd.timTheoMa("HD001").isPresent());
            assertTrue(ct.timTheoMaHoaDon("HD001").isEmpty());
            assertEquals(1, undo.soThaoTac());
            assertTrue(undo.hoanTac());
            assertEquals(0, tongCu.compareTo(hd.timTheoMa("HD001").get().getTongTien()));
            assertEquals(cacDongCu.size(), ct.timTheoMaHoaDon("HD001").size());
            for (ChiTietHoaDon dongCu : cacDongCu) {
                ChiTietHoaDon dongMoi = ct.timTheoMa("HD001", dongCu.getMaVT()).get();
                assertEquals(dongCu.getSoLuong(), dongMoi.getSoLuong());
                assertEquals(0, dongCu.getDonGia().compareTo(dongMoi.getDonGia()));
            }
        });
    }

    @Test public void controllerLoiTongTienPhaiRollbackCaChiTiet() throws Exception {
        trenGiaoDien(() -> {
            DieuKhienChiTietThu controller = new DieuKhienChiTietThu(undo);
            controller.hienTheoHoaDon("HD001");
            HoaDonDao hd = new HoaDonDao(undo);
            ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
            BigDecimal tongCu = hd.timTheoMa("HD001").get().getTongTien();
            ChiTietHoaDon dongCu = ct.timTheoMa("HD001", "VT001").get();
            assertThrows(IllegalArgumentException.class, () -> controller.suaThu(
                    new ChiTietHoaDon("HD001", "VT001", 2, tien("9999999999999999.99"))));
            ChiTietHoaDon dongSauLoi = ct.timTheoMa("HD001", "VT001").get();
            assertEquals(dongCu.getSoLuong(), dongSauLoi.getSoLuong());
            assertEquals(0, dongCu.getDonGia().compareTo(dongSauLoi.getDonGia()));
            assertEquals(0, tongCu.compareTo(hd.timTheoMa("HD001").get().getTongTien()));
            assertFalse(undo.coTheHoanTac());
        });
    }

    @Test public void thongKeKhongTranTongSoLuongInt() throws Exception {
        LocalDate ngay = LocalDate.of(2026, 11, 1);
        HoaDonDao hd = new HoaDonDao(undo);
        ChiTietHoaDonDao ct = new ChiTietHoaDonDao(undo);
        for (String ma : new String[]{"HD003", "HD004"}) {
            hd.them(new HoaDon(ma, ngay, tien("0"), "NV002", "KH001"));
            ct.them(new ChiTietHoaDon(ma, "VT001", Integer.MAX_VALUE, tien("0")));
        }
        BaoCaoDao dao = new BaoCaoDao(undo);
        assertEquals(4294967294L, dao.layTop10VatTuXuatNhieu(ngay, ngay).get(0).getTongSoLuong());
        assertEquals(4294967294L, dao.thongKeDoanhThuTheoNgay(ngay, ngay).get(0).getTongSoLuong());
    }
}
