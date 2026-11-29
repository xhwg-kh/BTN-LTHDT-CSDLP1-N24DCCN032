package vn.quanlyvattu.service;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import vn.quanlyvattu.dao.*;
import vn.quanlyvattu.io.XuatFile;
import vn.quanlyvattu.model.*;

/** Xuất dữ liệu ra CSV. Sáu bảng xuất đúng định dạng tiêu đề mà NhapDuLieuService nhập lại được. */
public final class XuatDuLieuService {
    private final UndoService lichSu;

    public XuatDuLieuService() { this(UndoService.layMacDinh()); }
    public XuatDuLieuService(UndoService lichSu) {
        this.lichSu = Objects.requireNonNull(lichSu, "Thiếu dịch vụ hoàn tác.");
    }

    public int xuatNhanVien(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (NhanVien n : new NhanVienDao(lichSu).layTatCa())
            dong.add(new Object[]{n.getMaNV(), n.getTenNV(), n.getSdt(), n.getChucVu(), n.getMaNQL()});
        XuatFile.ghiCSV(tep, new String[]{"MaNV", "TenNV", "SDT", "ChucVu", "MaNQL"}, dong);
        return dong.size();
    }

    public int xuatKhachHang(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (KhachHang k : new KhachHangDao(lichSu).layTatCa())
            dong.add(new Object[]{k.getMaKH(), k.getTenKH(), k.getDiaChi(), k.getSdt()});
        XuatFile.ghiCSV(tep, new String[]{"MaKH", "TenKH", "DiaChi", "SDT"}, dong);
        return dong.size();
    }

    public int xuatNhaCungCap(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (NhaCungCap n : new NhaCungCapDao(lichSu).layTatCa())
            dong.add(new Object[]{n.getMaNCC(), n.getTenNCC(), n.getDiaChi(), n.getSdt()});
        XuatFile.ghiCSV(tep, new String[]{"MaNCC", "TenNCC", "DiaChi", "SDT"}, dong);
        return dong.size();
    }

    public int xuatVatTu(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (VatTu v : new VatTuDao(lichSu).layTatCa())
            dong.add(new Object[]{v.getMaVT(), v.getTenVT(), v.getDonViTinh(), v.getGiaGoc(), v.getMaNCC()});
        XuatFile.ghiCSV(tep, new String[]{"MaVT", "TenVT", "DonViTinh", "GiaGoc", "MaNCC"}, dong);
        return dong.size();
    }

    public int xuatHoaDon(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (HoaDon h : new HoaDonDao(lichSu).layTatCa())
            dong.add(new Object[]{h.getMaHD(), h.getNgayLap(), h.getTongTien(), h.getMaNV(), h.getMaKH()});
        XuatFile.ghiCSV(tep, new String[]{"MaHD", "NgayLap", "TongTien", "MaNV", "MaKH"}, dong);
        return dong.size();
    }

    public int xuatChiTietHoaDon(Path tep) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (ChiTietHoaDon c : new ChiTietHoaDonDao(lichSu).layTatCa())
            dong.add(new Object[]{c.getMaHD(), c.getMaVT(), c.getSoLuong(), c.getDonGia()});
        XuatFile.ghiCSV(tep, new String[]{"MaHD", "MaVT", "SoLuong", "DonGia"}, dong);
        return dong.size();
    }

    /** tuNgay/denNgay cùng null = toàn bộ thời gian. */
    public int xuatTop10(Path tep, LocalDate tuNgay, LocalDate denNgay) throws IOException, SQLException {
        BaoCaoDao dao = new BaoCaoDao(lichSu);
        List<ThongKeVatTu> ds = tuNgay == null && denNgay == null
                ? dao.layTop10VatTuXuatNhieu() : dao.layTop10VatTuXuatNhieu(tuNgay, denNgay);
        List<Object[]> dong = new ArrayList<>();
        for (int i = 0; i < ds.size(); i++) {
            ThongKeVatTu t = ds.get(i);
            dong.add(new Object[]{i + 1, t.getMaVT(), t.getTenVT(), t.getDonViTinh(), t.getTongSoLuong(), t.getDoanhThu()});
        }
        XuatFile.ghiCSV(tep, new String[]{"Hang", "MaVT", "TenVT", "DonViTinh", "TongSoLuong", "DoanhThu"}, dong);
        return dong.size();
    }

    public int xuatDoanhThuTheoNgay(Path tep, LocalDate tuNgay, LocalDate denNgay) throws IOException, SQLException {
        List<Object[]> dong = new ArrayList<>();
        for (ThongKeDoanhThu t : new BaoCaoDao(lichSu).thongKeDoanhThuTheoNgay(tuNgay, denNgay))
            dong.add(new Object[]{t.getNgayLap(), t.getSoHoaDon(), t.getTongSoLuong(), t.getDoanhThu()});
        XuatFile.ghiCSV(tep, new String[]{"NgayLap", "SoHoaDon", "TongSoLuong", "DoanhThu"}, dong);
        return dong.size();
    }
}
