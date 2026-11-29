package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import vn.quanlyvattu.model.NhanVien;
import vn.quanlyvattu.service.UndoService;

/** Truy cập dữ liệu của đối tượng nhanVien trong SQL Server. */
public final class NhanVienDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaNV, TenNV, SDT, ChucVu, MaNQL FROM dbo.NHAN_VIEN";
    public NhanVienDao() { }
    public NhanVienDao(UndoService lichSu) { super(lichSu); }

    private NhanVien taoDoiTuong(ResultSet ketQua) throws SQLException { return new NhanVien(ketQua.getString("MaNV"), ketQua.getString("TenNV"), ketQua.getString("SDT"), ketQua.getString("ChucVu"), ketQua.getString("MaNQL")); }

    public List<NhanVien> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaNV", this::taoDoiTuong);
    }
    public Optional<NhanVien> timTheoMa(String ma) throws SQLException {
        List<NhanVien> danhSach = truyVan(CAU_LENH_CHON + " WHERE MaNV = ?", this::taoDoiTuong, ma);
        return danhSach.stream().findFirst();
    }
    public List<NhanVien> timKiem(String tuKhoa) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaNV LIKE ? ESCAPE '!' OR TenNV LIKE ? ESCAPE '!' ORDER BY MaNV",
            this::taoDoiTuong, taoMauTimKiem(tuKhoa), taoMauTimKiem(tuKhoa));
    }
    public void them(NhanVien nhanVien) throws SQLException {
        thucThiCapNhat("NHAN_VIEN", new String[]{"MaNV"}, new Object[]{nhanVien.getMaNV()}, "INSERT INTO dbo.NHAN_VIEN (MaNV, TenNV, SDT, ChucVu, MaNQL) VALUES (?, ?, ?, ?, ?)", nhanVien.getMaNV(), nhanVien.getTenNV(), nhanVien.getSdt(), nhanVien.getChucVu(), nhanVien.getMaNQL());
    }
    public boolean sua(NhanVien nhanVien) throws SQLException {
        return thucThiCapNhat("NHAN_VIEN", new String[]{"MaNV"}, new Object[]{nhanVien.getMaNV()}, "UPDATE dbo.NHAN_VIEN SET TenNV = ?, SDT = ?, ChucVu = ?, MaNQL = ? WHERE MaNV = ?", nhanVien.getTenNV(), nhanVien.getSdt(), nhanVien.getChucVu(), nhanVien.getMaNQL(), nhanVien.getMaNV()) > 0;
    }
    public boolean xoaTheoMa(String ma) throws SQLException {
        return thucThiCapNhat("NHAN_VIEN", new String[]{"MaNV"}, new Object[]{ma}, "DELETE FROM dbo.NHAN_VIEN WHERE MaNV = ?", ma) > 0;
    }
}