package vn.quanlyvattu.controller;

import java.sql.SQLException;
import java.util.List;
import vn.quanlyvattu.dao.VatTuDao;
import vn.quanlyvattu.model.VatTu;
import vn.quanlyvattu.view.CrudPanel;

public class VatTuController extends CrudController<VatTu> {
    private final VatTuDao dao = new VatTuDao();

    public VatTuController() {
        super(new CrudPanel("THỰC THỂ: VẬT TƯ",
            new String[]{"Mã VT", "Tên VT", "Đơn vị tính", "Giá gốc", "Mã NCC"}, new int[]{0}, true));
        taiBanDau();
    }
    @Override protected List<VatTu> layTatCa() throws SQLException { return dao.layTatCa(); }
    @Override protected List<VatTu> timKiem(String k) throws SQLException { return dao.timKiem(k); }
    @Override protected void them(VatTu d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(VatTu d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException { return dao.xoaTheoMa(view.layGiaTri(0)); }
    @Override protected Object[] thanhDong(VatTu v) {
        return new Object[]{v.getMaVT(), v.getTenVT(), v.getDonViTinh(), v.getGiaGoc().toPlainString(), v.getMaNCC()};
    }
    @Override protected VatTu docForm() {
        return new VatTu(batBuoc(view.layGiaTri(0), "Mã vật tư", 20), batBuoc(view.layGiaTri(1), "Tên vật tư", 100),
            batBuoc(view.layGiaTri(2), "Đơn vị tính", 20), soTien(view.layGiaTri(3), "Giá gốc"),
            batBuoc(view.layGiaTri(4), "Mã nhà cung cấp", 20));
    }
}
