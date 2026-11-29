package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import vn.quanlyvattu.model.VatTu;
import vn.quanlyvattu.service.UndoService;

/** Truy cập dữ liệu của đối tượng vatTu trong SQL Server. */
public final class VatTuDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaVT, TenVT, DonViTinh, GiaGoc, MaNCC FROM dbo.VAT_TU";
    public VatTuDao() { }
    public VatTuDao(UndoService lichSu) { super(lichSu); }

    private VatTu taoDoiTuong(ResultSet ketQua) throws SQLException { return new VatTu(ketQua.getString("MaVT"), ketQua.getString("TenVT"), ketQua.getString("DonViTinh"), ketQua.getBigDecimal("GiaGoc"), ketQua.getString("MaNCC")); }

    public List<VatTu> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaVT", this::taoDoiTuong);
    }
    public Optional<VatTu> timTheoMa(String ma) throws SQLException {
        List<VatTu> danhSach = truyVan(CAU_LENH_CHON + " WHERE MaVT = ?", this::taoDoiTuong, ma);
        return danhSach.stream().findFirst();
    }
    public List<VatTu> timKiem(String tuKhoa) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaVT LIKE ? ESCAPE '!' OR TenVT LIKE ? ESCAPE '!' ORDER BY MaVT",
            this::taoDoiTuong, taoMauTimKiem(tuKhoa), taoMauTimKiem(tuKhoa));
    }
    public void them(VatTu vatTu) throws SQLException {
        thucThiCapNhat("VAT_TU", new String[]{"MaVT"}, new Object[]{vatTu.getMaVT()}, "INSERT INTO dbo.VAT_TU (MaVT, TenVT, DonViTinh, GiaGoc, MaNCC) VALUES (?, ?, ?, ?, ?)", vatTu.getMaVT(), vatTu.getTenVT(), vatTu.getDonViTinh(), vatTu.getGiaGoc(), vatTu.getMaNCC());
    }
    public boolean sua(VatTu vatTu) throws SQLException {
        return thucThiCapNhat("VAT_TU", new String[]{"MaVT"}, new Object[]{vatTu.getMaVT()}, "UPDATE dbo.VAT_TU SET TenVT = ?, DonViTinh = ?, GiaGoc = ?, MaNCC = ? WHERE MaVT = ?", vatTu.getTenVT(), vatTu.getDonViTinh(), vatTu.getGiaGoc(), vatTu.getMaNCC(), vatTu.getMaVT()) > 0;
    }
    public boolean xoaTheoMa(String ma) throws SQLException {
        return thucThiCapNhat("VAT_TU", new String[]{"MaVT"}, new Object[]{ma}, "DELETE FROM dbo.VAT_TU WHERE MaVT = ?", ma) > 0;
    }
}