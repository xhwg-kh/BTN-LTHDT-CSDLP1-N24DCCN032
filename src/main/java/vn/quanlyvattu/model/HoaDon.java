package vn.quanlyvattu.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Đối tượng dữ liệu tương ứng bảng HOA_DON; ràng buộc dữ liệu được khai báo trong CSDL. */
public class HoaDon {
    private String maHD;
    private LocalDate ngayLap;
    private BigDecimal tongTien;
    private String maNV;
    private String maKH;

    public HoaDon() { }
    public HoaDon(String maHD, LocalDate ngayLap, BigDecimal tongTien, String maNV, String maKH) {
        this.maHD = maHD;
        this.ngayLap = ngayLap;
        this.tongTien = tongTien;
        this.maNV = maNV;
        this.maKH = maKH;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }

    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }

}