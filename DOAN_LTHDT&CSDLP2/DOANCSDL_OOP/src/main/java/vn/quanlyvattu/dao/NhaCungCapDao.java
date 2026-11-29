package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import vn.quanlyvattu.model.NhaCungCap;
import vn.quanlyvattu.service.UndoService;

/** Truy cập dữ liệu của đối tượng nhaCungCap trong SQL Server. */
public final class NhaCungCapDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaNCC, TenNCC, DiaChi, SDT FROM dbo.NHA_CUNG_CAP";
    public NhaCungCapDao() { }
    public NhaCungCapDao(UndoService lichSu) { super(lichSu); }

    private NhaCungCap taoDoiTuong(ResultSet ketQua) throws SQLException { return new NhaCungCap(ketQua.getString("MaNCC"), ketQua.getString("TenNCC"), ketQua.getString("DiaChi"), ketQua.getString("SDT")); }

    public List<NhaCungCap> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaNCC", this::taoDoiTuong);
    }
    public Optional<NhaCungCap> timTheoMa(String ma) throws SQLException {
        List<NhaCungCap> danhSach = truyVan(CAU_LENH_CHON + " WHERE MaNCC = ?", this::taoDoiTuong, ma);
        return danhSach.stream().findFirst();
    }
    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaNCC LIKE ? ESCAPE '!' OR TenNCC LIKE ? ESCAPE '!' ORDER BY MaNCC",
            this::taoDoiTuong, taoMauTimKiem(tuKhoa), taoMauTimKiem(tuKhoa));
    }
    public void them(NhaCungCap nhaCungCap) throws SQLException {
        thucThiCapNhat("NHA_CUNG_CAP", new String[]{"MaNCC"}, new Object[]{nhaCungCap.getMaNCC()}, "INSERT INTO dbo.NHA_CUNG_CAP (MaNCC, TenNCC, DiaChi, SDT) VALUES (?, ?, ?, ?)", nhaCungCap.getMaNCC(), nhaCungCap.getTenNCC(), nhaCungCap.getDiaChi(), nhaCungCap.getSdt());
    }
    public boolean sua(NhaCungCap nhaCungCap) throws SQLException {
        return thucThiCapNhat("NHA_CUNG_CAP", new String[]{"MaNCC"}, new Object[]{nhaCungCap.getMaNCC()}, "UPDATE dbo.NHA_CUNG_CAP SET TenNCC = ?, DiaChi = ?, SDT = ? WHERE MaNCC = ?", nhaCungCap.getTenNCC(), nhaCungCap.getDiaChi(), nhaCungCap.getSdt(), nhaCungCap.getMaNCC()) > 0;
    }
    public boolean xoaTheoMa(String ma) throws SQLException {
        return thucThiCapNhat("NHA_CUNG_CAP", new String[]{"MaNCC"}, new Object[]{ma}, "DELETE FROM dbo.NHA_CUNG_CAP WHERE MaNCC = ?", ma) > 0;
    }
}