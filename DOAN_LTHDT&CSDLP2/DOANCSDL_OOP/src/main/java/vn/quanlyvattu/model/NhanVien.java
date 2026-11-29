package vn.quanlyvattu.model;


/** Đối tượng dữ liệu tương ứng bảng NHAN_VIEN; ràng buộc dữ liệu được khai báo trong CSDL. */
public class NhanVien {
    private String maNV;
    private String tenNV;
    private String sdt;
    private String chucVu;
    private String maNQL;

    public NhanVien() { }
    public NhanVien(String maNV, String tenNV, String sdt, String chucVu, String maNQL) {
        this.maNV = maNV;
        this.tenNV = tenNV;
        this.sdt = sdt;
        this.chucVu = chucVu;
        this.maNQL = maNQL;
    }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getTenNV() { return tenNV; }
    public void setTenNV(String tenNV) { this.tenNV = tenNV; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }

    public String getMaNQL() { return maNQL; }
    public void setMaNQL(String maNQL) { this.maNQL = maNQL; }

}
