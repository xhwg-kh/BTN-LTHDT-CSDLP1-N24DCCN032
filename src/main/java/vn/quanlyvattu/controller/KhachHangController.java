package vn.quanlyvattu.controller;

import java.sql.SQLException;
import java.util.List;
import vn.quanlyvattu.dao.KhachHangDao;
import vn.quanlyvattu.model.KhachHang;
import vn.quanlyvattu.view.CrudPanel;

public class KhachHangController extends CrudController<KhachHang> {
    private final KhachHangDao dao = new KhachHangDao();

    public KhachHangController() {
        super(new CrudPanel("THỰC THỂ: KHÁCH HÀNG",
            new String[]{"Mã KH", "Tên KH", "Địa chỉ", "SĐT"}, new int[]{0}, true));
        taiBanDau();
    }
    @Override protected List<KhachHang> layTatCa() throws SQLException { return dao.layTatCa(); }
    @Override protected List<KhachHang> timKiem(String k) throws SQLException { return dao.timKiem(k); }
    @Override protected void them(KhachHang d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(KhachHang d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException { return dao.xoaTheoMa(view.layGiaTri(0)); }
    @Override protected Object[] thanhDong(KhachHang k) {
        return new Object[]{k.getMaKH(), k.getTenKH(), s(k.getDiaChi()), s(k.getSdt())};
    }
    @Override protected KhachHang docForm() {
        return new KhachHang(batBuoc(view.layGiaTri(0), "Mã khách hàng", 20), batBuoc(view.layGiaTri(1), "Tên khách hàng", 100),
            tuyChon(view.layGiaTri(2), "Địa chỉ", 255), soDienThoai(view.layGiaTri(3)));
    }
}
