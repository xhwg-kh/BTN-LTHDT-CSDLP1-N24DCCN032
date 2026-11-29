package vn.quanlyvattu.model;

import java.math.BigDecimal;

/** Đối tượng dữ liệu tương ứng bảng VAT_TU; ràng buộc dữ liệu được khai báo trong CSDL. */
public class VatTu {
    private String maVT;
    private String tenVT;
    private String donViTinh;
    private BigDecimal giaGoc;
    private String maNCC;

    public VatTu() { }
    public VatTu(String maVT, String tenVT, String donViTinh, BigDecimal giaGoc, String maNCC) {
        this.maVT = maVT;
        this.tenVT = tenVT;
        this.donViTinh = donViTinh;
        this.giaGoc = giaGoc;
        this.maNCC = maNCC;
    }

    public String getMaVT() { return maVT; }
    public void setMaVT(String maVT) { this.maVT = maVT; }

    public String getTenVT() { return tenVT; }
    public void setTenVT(String tenVT) { this.tenVT = tenVT; }

    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }

    public BigDecimal getGiaGoc() { return giaGoc; }
    public void setGiaGoc(BigDecimal giaGoc) { this.giaGoc = giaGoc; }

    public String getMaNCC() { return maNCC; }
    public void setMaNCC(String maNCC) { this.maNCC = maNCC; }

}
