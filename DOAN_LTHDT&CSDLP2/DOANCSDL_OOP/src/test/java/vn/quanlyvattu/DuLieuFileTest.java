package vn.quanlyvattu;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import vn.quanlyvattu.io.DuLieuFile;
import vn.quanlyvattu.model.*;

public class DuLieuFileTest {
    @Rule public TemporaryFolder thuMuc = new TemporaryFolder();

    private Path tep(String noiDung) throws IOException {
        Path p = thuMuc.newFile().toPath();
        Files.write(p, noiDung.getBytes(StandardCharsets.UTF_8));
        return p;
    }

    @Test public void docUtf8BomNgoacKepDauPhayVaXuongDong() throws Exception {
        Path p = tep("\uFEFFMaKH,TenKH,DiaChi,SDT\r\n"
                + "KH01,\"Công ty \"\"An, Phát\"\"\",\"Tầng 1\r\nĐồng Nai\",0901234567\r\n");
        KhachHang kh = DuLieuFile.docKhachHang(p).get(0);
        assertEquals("Công ty \"An, Phát\"", kh.getTenKH());
        assertEquals("Tầng 1\nĐồng Nai", kh.getDiaChi());
        assertEquals("0901234567", kh.getSdt());
    }

    @Test public void chapNhanDoiThuTuTieuDeVaGiaTriTuyChonRong() throws Exception {
        List<NhanVien> ds = DuLieuFile.docNhanVien(tep(
                "tennv,manql,sdT,manv,chucvu\nNguyễn Văn A,,,NV01,\n\n"));
        assertEquals(1, ds.size());
        assertEquals("NV01", ds.get(0).getMaNV());
        assertNull(ds.get(0).getMaNQL());
        assertNull(ds.get(0).getSdt());
        assertNull(ds.get(0).getChucVu());
    }

    @Test public void docNgayVaTienChinhXac() throws Exception {
        HoaDon hd = DuLieuFile.docHoaDon(tep(
                "MaHD,NgayLap,TongTien,MaNV,MaKH\nHD01,2026-11-07,123456.70,NV01,KH01")).get(0);
        assertEquals(LocalDate.of(2026, 11, 7), hd.getNgayLap());
        assertEquals(new BigDecimal("123456.70"), hd.getTongTien());
    }

    @Test public void docDuSauTepMau() throws Exception {
        Path goc = java.nio.file.Paths.get("examples", "csv");
        assertEquals(1, DuLieuFile.docNhanVien(goc.resolve("nhan_vien.csv")).size());
        assertEquals(1, DuLieuFile.docKhachHang(goc.resolve("khach_hang.csv")).size());
        assertEquals(1, DuLieuFile.docNhaCungCap(goc.resolve("nha_cung_cap.csv")).size());
        assertEquals(1, DuLieuFile.docVatTu(goc.resolve("vat_tu.csv")).size());
        assertEquals(1, DuLieuFile.docHoaDon(goc.resolve("hoa_don.csv")).size());
        assertEquals(1, DuLieuFile.docChiTietHoaDon(goc.resolve("chi_tiet_hoa_don.csv")).size());
    }

    @Test public void tuChoiTieuDeTrungVaThieu() throws Exception {
        Path trung = tep("MaKH,TenKH,SDT,SDT\nKH01,A,,\n");
        Path thieu = tep("MaKH,TenKH\nKH01,A\n");
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(trung));
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(thieu));
    }

    @Test public void baoDungDongKhiSaiSoTruong() throws Exception {
        Path p = tep("MaKH,TenKH,DiaChi,SDT\nKH01,A,\n");
        IOException loi = assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(p));
        assertTrue(loi.getMessage().contains("Dòng 2"));
    }

    @Test public void tuChoiCsvSaiNgoacKep() throws Exception {
        Path chuaDong = tep("MaKH,TenKH,DiaChi,SDT\nKH01,\"A,,\n");
        Path sauDong = tep("MaKH,TenKH,DiaChi,SDT\nKH01,\"A\"x,,\n");
        Path giuaTruong = tep("MaKH,TenKH,DiaChi,SDT\nKH01,A\"B,,\n");
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(chuaDong));
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(sauDong));
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(giuaTruong));
    }

    @Test public void tuChoiGiaAmVaTienVuotDoChinhXac() throws Exception {
        for (String gia : new String[]{"-1", "1.001", "10000000000000000", "1E2147483647"}) {
            Path p = tep("MaVT,TenVT,DonViTinh,GiaGoc,MaNCC\nVT01,A,Bao," + gia + ",NCC01\n");
            assertThrows(IOException.class, () -> DuLieuFile.docVatTu(p));
        }
    }

    @Test public void tuChoiNgaySaiSoLuongSaiVaTuQuanLy() throws Exception {
        Path ngay = tep("MaHD,NgayLap,TongTien,MaNV,MaKH\nHD01,2026-02-30,0,NV01,KH01\n");
        assertThrows(IOException.class, () -> DuLieuFile.docHoaDon(ngay));
        for (String sl : new String[]{"0", "-1", "1.5", "2147483648"}) {
            Path p = tep("MaHD,MaVT,SoLuong,DonGia\nHD01,VT01," + sl + ",100\n");
            assertThrows(IOException.class, () -> DuLieuFile.docChiTietHoaDon(p));
        }
        Path nv = tep("MaNV,TenNV,SDT,ChucVu,MaNQL\nNV01,A,,,nv01\n");
        assertThrows(IOException.class, () -> DuLieuFile.docNhanVien(nv));
    }

    @Test public void tuChoiTenRongDienThoaiSaiVaTepKhongTieuDe() throws Exception {
        for (String dong : new String[]{"KH01,   ,,", "KH01,A,,123", "KH01,A,,+84901234567"}) {
            Path p = tep("MaKH,TenKH,DiaChi,SDT\n" + dong + "\n");
            assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(p));
        }
        Path rong = tep("\uFEFF\n");
        assertThrows(IOException.class, () -> DuLieuFile.docKhachHang(rong));
        assertTrue(DuLieuFile.docKhachHang(tep("MaKH,TenKH,DiaChi,SDT\n")).isEmpty());
    }
}
