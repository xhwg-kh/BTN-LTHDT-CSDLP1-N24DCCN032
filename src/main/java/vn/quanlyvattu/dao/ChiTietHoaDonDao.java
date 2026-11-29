package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import vn.quanlyvattu.model.ChiTietHoaDon;
import vn.quanlyvattu.service.UndoService;

/** Thêm, đọc, sửa, xóa chi tiết theo khóa ghép (MaHD, MaVT). Nghiệp vụ được xử lý riêng. */
public final class ChiTietHoaDonDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaHD, MaVT, SoLuong, DonGia FROM dbo.CHI_TIET_HOA_DON";
    public ChiTietHoaDonDao() { }
    public ChiTietHoaDonDao(UndoService lichSu) { super(lichSu); }
    private ChiTietHoaDon taoDoiTuong(ResultSet ketQua) throws SQLException {
        return new ChiTietHoaDon(ketQua.getString("MaHD"), ketQua.getString("MaVT"), ketQua.getInt("SoLuong"), ketQua.getBigDecimal("DonGia"));
    }
    public List<ChiTietHoaDon> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaHD, MaVT", this::taoDoiTuong);
    }
    public List<ChiTietHoaDon> timTheoMaHoaDon(String maHD) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaHD = ? ORDER BY MaVT", this::taoDoiTuong, maHD);
    }
    public Optional<ChiTietHoaDon> timTheoMa(String maHD, String maVT) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaHD = ? AND MaVT = ?", this::taoDoiTuong, maHD, maVT).stream().findFirst();
    }
    public void them(ChiTietHoaDon chiTietHoaDon) throws SQLException {
        thucThiCapNhat("CHI_TIET_HOA_DON", new String[]{"MaHD", "MaVT"}, new Object[]{chiTietHoaDon.getMaHD(), chiTietHoaDon.getMaVT()}, "INSERT INTO dbo.CHI_TIET_HOA_DON (MaHD, MaVT, SoLuong, DonGia) VALUES (?, ?, ?, ?)",
            chiTietHoaDon.getMaHD(), chiTietHoaDon.getMaVT(), chiTietHoaDon.getSoLuong(), chiTietHoaDon.getDonGia());
    }
    public boolean sua(ChiTietHoaDon chiTietHoaDon) throws SQLException {
        return thucThiCapNhat("CHI_TIET_HOA_DON", new String[]{"MaHD", "MaVT"}, new Object[]{chiTietHoaDon.getMaHD(), chiTietHoaDon.getMaVT()}, "UPDATE dbo.CHI_TIET_HOA_DON SET SoLuong = ?, DonGia = ? WHERE MaHD = ? AND MaVT = ?",
            chiTietHoaDon.getSoLuong(), chiTietHoaDon.getDonGia(), chiTietHoaDon.getMaHD(), chiTietHoaDon.getMaVT()) > 0;
    }
    public boolean xoaTheoMa(String maHD, String maVT) throws SQLException {
        return thucThiCapNhat("CHI_TIET_HOA_DON", new String[]{"MaHD", "MaVT"}, new Object[]{maHD, maVT}, "DELETE FROM dbo.CHI_TIET_HOA_DON WHERE MaHD = ? AND MaVT = ?", maHD, maVT) > 0;
    }
}
