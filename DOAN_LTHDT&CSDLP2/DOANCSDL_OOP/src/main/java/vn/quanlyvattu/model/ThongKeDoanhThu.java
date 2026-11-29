package vn.quanlyvattu.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ThongKeDoanhThu {
    private final LocalDate ngayLap;
    private final long soHoaDon;
    private final long tongSoLuong;
    private final BigDecimal doanhThu;

    public ThongKeDoanhThu(LocalDate ngayLap, long soHoaDon, long tongSoLuong, BigDecimal doanhThu) {
        this.ngayLap = ngayLap;
        this.soHoaDon = soHoaDon;
        this.tongSoLuong = tongSoLuong;
        this.doanhThu = doanhThu;
    }

    public LocalDate getNgayLap() { return ngayLap; }
    public long getSoHoaDon() { return soHoaDon; }
    public long getTongSoLuong() { return tongSoLuong; }
    public BigDecimal getDoanhThu() { return doanhThu; }
}
