package vn.quanlyvattu.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import vn.quanlyvattu.dao.ChiTietHoaDonDao;
import vn.quanlyvattu.dao.HoaDonDao;
import vn.quanlyvattu.model.ChiTietHoaDon;
import vn.quanlyvattu.model.HoaDon;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.view.CrudPanel;

/** Quản lý các dòng chi tiết của hóa đơn đang chọn, sau mỗi thay đổi tự tính lại TongTien */
public class ChiTietHoaDonController extends CrudController<ChiTietHoaDon> {
    public interface NguoiNgheDoi { void khiTongTienDoi(String maHD) throws SQLException; }

    private final ChiTietHoaDonDao dao = new ChiTietHoaDonDao(lichSu);
    private final HoaDonDao hoaDonDao = new HoaDonDao(lichSu);
    private final NguoiNgheDoi nguoiNghe;
    private String maHD;

    public ChiTietHoaDonController(NguoiNgheDoi nguoiNghe) {
        this(nguoiNghe, UndoService.layMacDinh());
    }

    public ChiTietHoaDonController(NguoiNgheDoi nguoiNghe, UndoService lichSu) {
        super(taoView(), lichSu);
        this.nguoiNghe = nguoiNghe;
    }
    private static CrudPanel taoView() {
        CrudPanel v = new CrudPanel("CHI TIẾT HÓA ĐƠN (chọn hóa đơn ở bảng trên)",
            new String[]{"Mã HD", "Mã VT", "Số lượng", "Đơn giá", "Thành tiền"}, new int[]{0, 1}, false);
        v.datChiDoc(0);
        v.datChiDoc(4);
        return v;
    }

    /** Gọi khi người dùng chọn một hóa đơn khác (null = không chọn) */
    public void hienTheoHoaDon(String ma) {
        maHD = (ma == null || ma.isEmpty()) ? null : ma;
        try { lamMoi(); } catch (SQLException e) { view.loi(dichLoiSql(e)); }
        datLaiForm();
    }

    @Override protected List<ChiTietHoaDon> layTatCa() throws SQLException {
        return maHD == null ? Collections.<ChiTietHoaDon>emptyList() : dao.timTheoMaHoaDon(maHD);
    }
    @Override protected List<ChiTietHoaDon> timKiem(String k) throws SQLException { return layTatCa(); }
    @Override protected void them(ChiTietHoaDon d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(ChiTietHoaDon d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException { return dao.xoaTheoMa(maHD, view.layGiaTri(1)); }
    @Override protected void datLaiForm() { view.xoaForm(); view.datGiaTri(0, maHD); }
    @Override protected Object[] thanhDong(ChiTietHoaDon c) {
        return new Object[]{c.getMaHD(), c.getMaVT(), c.getSoLuong(), c.getDonGia().toPlainString(),
            c.getDonGia().multiply(BigDecimal.valueOf(c.getSoLuong())).toPlainString()};
    }
    @Override protected ChiTietHoaDon docForm() {
        if (maHD == null) throw new IllegalArgumentException("Hãy chọn một hóa đơn ở bảng phía trên trước.");
        String maVT = batBuoc(view.layGiaTri(1), "Mã vật tư", 20);
        int soLuong;
        try { soLuong = Integer.parseInt(view.layGiaTri(2)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Số lượng phải là số nguyên."); }
        if (soLuong <= 0) throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        return new ChiTietHoaDon(maHD, maVT, soLuong, soTien(view.layGiaTri(3), "Đơn giá"));
    }

    /** TongTien = tổng SoLuong × DonGia */
    @Override protected void saoKhiThayDoi() throws SQLException {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon c : dao.timTheoMaHoaDon(maHD))
            tong = tong.add(c.getDonGia().multiply(BigDecimal.valueOf(c.getSoLuong())));
        HoaDon hd = hoaDonDao.timTheoMa(maHD).orElse(null);
        if (hd != null) { hd.setTongTien(tong); hoaDonDao.sua(hd); }
    }

    @Override protected void sauKhiLuu() throws SQLException {
        nguoiNghe.khiTongTienDoi(maHD);
    }
}
