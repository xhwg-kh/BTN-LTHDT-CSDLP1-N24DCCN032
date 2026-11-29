package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import vn.quanlyvattu.model.KhachHang;
import vn.quanlyvattu.service.UndoService;

/** Truy cập dữ liệu của đối tượng khachHang trong SQL Server. */
public final class KhachHangDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaKH, TenKH, DiaChi, SDT FROM dbo.KHACH_HANG";
    public KhachHangDao() { }
    public KhachHangDao(UndoService lichSu) { super(lichSu); }

    private KhachHang taoDoiTuong(ResultSet ketQua) throws SQLException { return new KhachHang(ketQua.getString("MaKH"), ketQua.getString("TenKH"), ketQua.getString("DiaChi"), ketQua.getString("SDT")); }

    public List<KhachHang> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaKH", this::taoDoiTuong);
    }
    public Optional<KhachHang> timTheoMa(String ma) throws SQLException {
        List<KhachHang> danhSach = truyVan(CAU_LENH_CHON + " WHERE MaKH = ?", this::taoDoiTuong, ma);
        return danhSach.stream().findFirst();
    }
    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaKH LIKE ? ESCAPE '!' OR TenKH LIKE ? ESCAPE '!' ORDER BY MaKH",
            this::taoDoiTuong, taoMauTimKiem(tuKhoa), taoMauTimKiem(tuKhoa));
    }
    public void them(KhachHang khachHang) throws SQLException {
        thucThiCapNhat("KHACH_HANG", new String[]{"MaKH"}, new Object[]{khachHang.getMaKH()}, "INSERT INTO dbo.KHACH_HANG (MaKH, TenKH, DiaChi, SDT) VALUES (?, ?, ?, ?)", khachHang.getMaKH(), khachHang.getTenKH(), khachHang.getDiaChi(), khachHang.getSdt());
    }
    public boolean sua(KhachHang khachHang) throws SQLException {
        return thucThiCapNhat("KHACH_HANG", new String[]{"MaKH"}, new Object[]{khachHang.getMaKH()}, "UPDATE dbo.KHACH_HANG SET TenKH = ?, DiaChi = ?, SDT = ? WHERE MaKH = ?", khachHang.getTenKH(), khachHang.getDiaChi(), khachHang.getSdt(), khachHang.getMaKH()) > 0;
    }
    public boolean xoaTheoMa(String ma) throws SQLException {
        return thucThiCapNhat("KHACH_HANG", new String[]{"MaKH"}, new Object[]{ma}, "DELETE FROM dbo.KHACH_HANG WHERE MaKH = ?", ma) > 0;
    }
}