package vn.quanlyvattu.model;

import java.math.BigDecimal;

/** Đối tượng dữ liệu tương ứng bảng CHI_TIET_HOA_DON; ràng buộc dữ liệu được khai báo trong CSDL. */
public class ChiTietHoaDon {
    private String maHD;
    private String maVT;
    private int soLuong;
    private BigDecimal donGia;

    public ChiTietHoaDon() { }
    public ChiTietHoaDon(String maHD, String maVT, int soLuong, BigDecimal donGia) {
        this.maHD = maHD;
        this.maVT = maVT;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }

    public String getMaVT() { return maVT; }
    public void setMaVT(String maVT) { this.maVT = maVT; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }

}
