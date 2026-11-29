package vn.quanlyvattu.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import vn.quanlyvattu.model.ThongKeDoanhThu;
import vn.quanlyvattu.model.ThongKeVatTu;
import vn.quanlyvattu.service.UndoService;

/** Doanh thu được tính từ số lượng nhân đơn giá bán trong chi tiết. */
public final class BaoCaoDao extends JdbcSupport {
    private static final String TOP_VAT_TU =
            "SELECT TOP (10) v.MaVT, v.TenVT, v.DonViTinh, "
            + "SUM(CONVERT(BIGINT, ct.SoLuong)) AS TongSoLuong, "
            + "SUM(CONVERT(DECIMAL(18,0), ct.SoLuong) * ct.DonGia) AS DoanhThu "
            + "FROM dbo.CHI_TIET_HOA_DON ct "
            + "JOIN dbo.VAT_TU v ON v.MaVT = ct.MaVT "
            + "JOIN dbo.HOA_DON h ON h.MaHD = ct.MaHD ";
    private static final String XEP_HANG =
            " GROUP BY v.MaVT, v.TenVT, v.DonViTinh ORDER BY TongSoLuong DESC, v.MaVT ASC";

    public BaoCaoDao() { }
    public BaoCaoDao(UndoService lichSu) { super(lichSu); }

    public List<ThongKeVatTu> layTop10VatTuXuatNhieu() throws SQLException {
        return truyVan(TOP_VAT_TU + XEP_HANG, this::taoThongKeVatTu);
    }

    public List<ThongKeVatTu> layTop10VatTuXuatNhieu(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
        kiemTraKhoangNgay(tuNgay, denNgay);
        return truyVan(TOP_VAT_TU + "WHERE h.NgayLap >= ? AND h.NgayLap <= ?" + XEP_HANG,
                this::taoThongKeVatTu, tuNgay, denNgay);
    }

    public List<ThongKeDoanhThu> thongKeDoanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay)
            throws SQLException {
        kiemTraKhoangNgay(tuNgay, denNgay);
        String sql = "SELECT h.NgayLap, COUNT_BIG(*) AS SoHoaDon, "
                + "COALESCE(SUM(ct.TongSoLuong), 0) AS TongSoLuong, "
                + "COALESCE(SUM(ct.DoanhThu), 0) AS DoanhThu "
                + "FROM dbo.HOA_DON h LEFT JOIN ("
                + "SELECT MaHD, SUM(CONVERT(BIGINT, SoLuong)) AS TongSoLuong, "
                + "SUM(CONVERT(DECIMAL(18,0), SoLuong) * DonGia) AS DoanhThu "
                + "FROM dbo.CHI_TIET_HOA_DON GROUP BY MaHD) ct ON ct.MaHD = h.MaHD "
                + "WHERE h.NgayLap >= ? AND h.NgayLap <= ? "
                + "GROUP BY h.NgayLap ORDER BY h.NgayLap";
        return truyVan(sql, kq -> new ThongKeDoanhThu(kq.getDate("NgayLap").toLocalDate(),
                kq.getLong("SoHoaDon"), kq.getLong("TongSoLuong"), kq.getBigDecimal("DoanhThu")),
                tuNgay, denNgay);
    }

    private ThongKeVatTu taoThongKeVatTu(ResultSet kq) throws SQLException {
        return new ThongKeVatTu(kq.getString("MaVT"), kq.getString("TenVT"),
                kq.getString("DonViTinh"), kq.getLong("TongSoLuong"), kq.getBigDecimal("DoanhThu"));
    }
}
