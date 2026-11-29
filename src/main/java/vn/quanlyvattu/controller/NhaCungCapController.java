package vn.quanlyvattu.controller;

import java.sql.SQLException;
import java.util.List;
import vn.quanlyvattu.dao.NhaCungCapDao;
import vn.quanlyvattu.model.NhaCungCap;
import vn.quanlyvattu.view.CrudPanel;

public class NhaCungCapController extends CrudController<NhaCungCap> {
    private final NhaCungCapDao dao = new NhaCungCapDao();

    public NhaCungCapController() {
        super(new CrudPanel("THỰC THỂ: NHÀ CUNG CẤP",
            new String[]{"Mã NCC", "Tên NCC", "Địa chỉ", "SĐT"}, new int[]{0}, true));
        taiBanDau();
    }
    @Override protected List<NhaCungCap> layTatCa() throws SQLException { return dao.layTatCa(); }
    @Override protected List<NhaCungCap> timKiem(String k) throws SQLException { return dao.timKiem(k); }
    @Override protected void them(NhaCungCap d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(NhaCungCap d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException { return dao.xoaTheoMa(view.layGiaTri(0)); }
    @Override protected Object[] thanhDong(NhaCungCap n) {
        return new Object[]{n.getMaNCC(), n.getTenNCC(), s(n.getDiaChi()), s(n.getSdt())};
    }
    @Override protected NhaCungCap docForm() {
        return new NhaCungCap(batBuoc(view.layGiaTri(0), "Mã nhà cung cấp", 20), batBuoc(view.layGiaTri(1), "Tên nhà cung cấp", 100),
            tuyChon(view.layGiaTri(2), "Địa chỉ", 255), soDienThoai(view.layGiaTri(3)));
    }
}
