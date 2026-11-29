package vn.quanlyvattu.model;

import java.math.BigDecimal;

/** Kết quả thống kê từ chi tiết hóa đơn, không phải một bảng mới. */
public final class ThongKeVatTu {
    private final String maVT;
    private final String tenVT;
    private final String donViTinh;
    private final long tongSoLuong;
    private final BigDecimal doanhThu;

    public ThongKeVatTu(String maVT, String tenVT, String donViTinh,
                       long tongSoLuong, BigDecimal doanhThu) {
        this.maVT = maVT;
        this.tenVT = tenVT;
        this.donViTinh = donViTinh;
        this.tongSoLuong = tongSoLuong;
        this.doanhThu = doanhThu;
    }

    public String getMaVT() { return maVT; }
    public String getTenVT() { return tenVT; }
    public String getDonViTinh() { return donViTinh; }
    public long getTongSoLuong() { return tongSoLuong; }
    public BigDecimal getDoanhThu() { return doanhThu; }
}
