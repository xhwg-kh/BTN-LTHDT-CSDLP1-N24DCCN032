package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import vn.quanlyvattu.model.HoaDon;
import vn.quanlyvattu.service.UndoService;

/** Truy cập dữ liệu của đối tượng hoaDon trong SQL Server. */
public final class HoaDonDao extends JdbcSupport {
    private static final String CAU_LENH_CHON = "SELECT MaHD, NgayLap, TongTien, MaNV, MaKH FROM dbo.HOA_DON";
    public HoaDonDao() { }
    public HoaDonDao(UndoService lichSu) { super(lichSu); }

    private HoaDon taoDoiTuong(ResultSet ketQua) throws SQLException { return new HoaDon(ketQua.getString("MaHD"), ketQua.getDate("NgayLap").toLocalDate(), ketQua.getBigDecimal("TongTien"), ketQua.getString("MaNV"), ketQua.getString("MaKH")); }

    public List<HoaDon> layTatCa() throws SQLException {
        return truyVan(CAU_LENH_CHON + " ORDER BY MaHD", this::taoDoiTuong);
    }

    /** Lấy cả hai ngày đầu/cuối, sắp xếp theo ngày rồi mã hóa đơn. */
    public List<HoaDon> locTheoKhoangNgay(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
        kiemTraKhoangNgay(tuNgay, denNgay);
        return truyVan(CAU_LENH_CHON + " WHERE NgayLap >= ? AND NgayLap <= ? ORDER BY NgayLap, MaHD",
                this::taoDoiTuong, tuNgay, denNgay);
    }
    public Optional<HoaDon> timTheoMa(String ma) throws SQLException {
        List<HoaDon> danhSach = truyVan(CAU_LENH_CHON + " WHERE MaHD = ?", this::taoDoiTuong, ma);
        return danhSach.stream().findFirst();
    }
    public List<HoaDon> timKiem(String tuKhoa) throws SQLException {
        return truyVan(CAU_LENH_CHON + " WHERE MaHD LIKE ? ESCAPE '!' OR MaKH LIKE ? ESCAPE '!' ORDER BY MaHD",
            this::taoDoiTuong, taoMauTimKiem(tuKhoa), taoMauTimKiem(tuKhoa));
    }
    public void them(HoaDon hoaDon) throws SQLException {
        thucThiCapNhat("HOA_DON", new String[]{"MaHD"}, new Object[]{hoaDon.getMaHD()}, "INSERT INTO dbo.HOA_DON (MaHD, NgayLap, TongTien, MaNV, MaKH) VALUES (?, ?, ?, ?, ?)",
            hoaDon.getMaHD(), hoaDon.getNgayLap(), hoaDon.getTongTien(), hoaDon.getMaNV(), hoaDon.getMaKH());
    }
    public boolean sua(HoaDon hoaDon) throws SQLException {
        return thucThiCapNhat("HOA_DON", new String[]{"MaHD"}, new Object[]{hoaDon.getMaHD()}, "UPDATE dbo.HOA_DON SET NgayLap = ?, TongTien = ?, MaNV = ?, MaKH = ? WHERE MaHD = ?",
            hoaDon.getNgayLap(), hoaDon.getTongTien(), hoaDon.getMaNV(), hoaDon.getMaKH(), hoaDon.getMaHD()) > 0;
    }
    public boolean xoaTheoMa(String ma) throws SQLException {
        return thucThiCapNhat("HOA_DON", new String[]{"MaHD"}, new Object[]{ma}, "DELETE FROM dbo.HOA_DON WHERE MaHD = ?", ma) > 0;
    }
}
