package vn.quanlyvattu.controller;

import java.sql.SQLException;
import java.util.List;
import vn.quanlyvattu.dao.NhanVienDao;
import vn.quanlyvattu.model.NhanVien;
import vn.quanlyvattu.view.CrudPanel;

public class NhanVienController extends CrudController<NhanVien> {
    private final NhanVienDao dao = new NhanVienDao();

    public NhanVienController() {
        super(new CrudPanel("THỰC THỂ: NHÂN VIÊN",
            new String[]{"Mã NV", "Tên NV", "SĐT", "Chức vụ", "Mã người quản lý"}, new int[]{0}, true));
        taiBanDau();
    }
    @Override protected List<NhanVien> layTatCa() throws SQLException { return dao.layTatCa(); }
    @Override protected List<NhanVien> timKiem(String k) throws SQLException { return dao.timKiem(k); }
    @Override protected void them(NhanVien d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(NhanVien d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException { return dao.xoaTheoMa(view.layGiaTri(0)); }
    @Override protected Object[] thanhDong(NhanVien n) {
        return new Object[]{n.getMaNV(), n.getTenNV(), s(n.getSdt()), s(n.getChucVu()), s(n.getMaNQL())};
    }
    @Override protected NhanVien docForm() {
        String ma = batBuoc(view.layGiaTri(0), "Mã nhân viên", 20);
        String nql = tuyChon(view.layGiaTri(4), "Mã người quản lý", 20);
        if (ma.equals(nql)) throw new IllegalArgumentException("Nhân viên không thể tự quản lý chính mình.");
        return new NhanVien(ma, batBuoc(view.layGiaTri(1), "Tên nhân viên", 50),
            soDienThoai(view.layGiaTri(2)), tuyChon(view.layGiaTri(3), "Chức vụ", 50), nql);
    }
}
