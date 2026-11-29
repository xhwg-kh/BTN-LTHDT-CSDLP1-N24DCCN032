package vn.quanlyvattu.controller;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import vn.quanlyvattu.dao.BaoCaoDao;
import vn.quanlyvattu.model.ThongKeDoanhThu;
import vn.quanlyvattu.model.ThongKeVatTu;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.service.XuatDuLieuService;
import vn.quanlyvattu.view.BaoCaoPanel;
import vn.quanlyvattu.view.HopThoaiFile;

/** Màn hình Top 10 / doanh thu: lọc khoảng ngày bằng BaoCaoDao và xuất kết quả đang hiển thị ra CSV. */
public class BaoCaoController {
    private interface TacVu { void chay() throws Exception; }

    private static final LocalDate NGAY_NHO_NHAT = LocalDate.of(1, 1, 1);
    private static final LocalDate NGAY_LON_NHAT = LocalDate.of(9999, 12, 31);

    private final BaoCaoPanel view = new BaoCaoPanel();
    private final BaoCaoDao dao;
    private final XuatDuLieuService xuat;
    private LocalDate tuNgay, denNgay; // khoảng đang áp dụng; null = toàn bộ

    public BaoCaoController() { this(UndoService.layMacDinh()); }

    public BaoCaoController(UndoService lichSu) {
        dao = new BaoCaoDao(lichSu);
        xuat = new XuatDuLieuService(lichSu);
        view.btnLoc.addActionListener(e -> thucHien(this::loc));
        view.btnTatCa.addActionListener(e -> thucHien(this::xemTatCa));
        view.btnXuatTop10.addActionListener(e -> thucHien(this::xuatTop10));
        view.btnXuatDoanhThu.addActionListener(e -> thucHien(this::xuatDoanhThu));
    }

    public JComponent getView() { return view; }

    public void lamMoi() throws SQLException {
        List<ThongKeVatTu> top = tuNgay == null ? dao.layTop10VatTuXuatNhieu()
                : dao.layTop10VatTuXuatNhieu(tuNgay, denNgay);
        List<Object[]> dongTop = new ArrayList<>();
        for (int i = 0; i < top.size(); i++) {
            ThongKeVatTu t = top.get(i);
            dongTop.add(new Object[]{i + 1, t.getMaVT(), t.getTenVT(), t.getDonViTinh(),
                t.getTongSoLuong(), t.getDoanhThu().toPlainString()});
        }
        view.hienTop10(dongTop);

        List<ThongKeDoanhThu> theoNgay = dao.thongKeDoanhThuTheoNgay(
                tuNgay == null ? NGAY_NHO_NHAT : tuNgay, denNgay == null ? NGAY_LON_NHAT : denNgay);
        List<Object[]> dongNgay = new ArrayList<>();
        for (ThongKeDoanhThu t : theoNgay)
            dongNgay.add(new Object[]{t.getNgayLap().format(DinhDangNgay.DINH_DANG), t.getSoHoaDon(),
                t.getTongSoLuong(), t.getDoanhThu().toPlainString()});
        view.hienDoanhThu(dongNgay);
    }

    /** Dùng khi mở màn hình hoặc sau Undo/nhập file: tự báo lỗi thay vì ném ra ngoài. */
    public void lamMoiAnToan() {
        try { lamMoi(); }
        catch (SQLException e) { view.loi(CrudController.dichLoiSql(e)); }
    }

    private void loc() throws SQLException {
        LocalDate[] khoang = DinhDangNgay.docKhoang(view.layTuNgay(), view.layDenNgay());
        if (khoang == null) { xemTatCa(); return; }
        tuNgay = khoang[0];
        denNgay = khoang[1];
        lamMoi();
    }

    private void xemTatCa() throws SQLException {
        view.xoaNgay();
        tuNgay = null;
        denNgay = null;
        lamMoi();
    }

    private void xuatTop10() throws Exception {
        Path tep = HopThoaiFile.chonFileLuu(view, "top10_vat_tu.csv");
        if (tep == null) return;
        int n = xuat.xuatTop10(tep, tuNgay, denNgay);
        view.thongBao("Đã xuất " + n + " vật tư ra:\n" + tep);
    }

    private void xuatDoanhThu() throws Exception {
        Path tep = HopThoaiFile.chonFileLuu(view, "doanh_thu_theo_ngay.csv");
        if (tep == null) return;
        int n = xuat.xuatDoanhThuTheoNgay(tep,
                tuNgay == null ? NGAY_NHO_NHAT : tuNgay, denNgay == null ? NGAY_LON_NHAT : denNgay);
        view.thongBao("Đã xuất " + n + " ngày ra:\n" + tep);
    }

    private void thucHien(TacVu tacVu) {
        try { tacVu.chay(); }
        catch (IllegalArgumentException e) { view.loi(e.getMessage()); }
        catch (SQLException e) { view.loi(CrudController.dichLoiSql(e)); }
        catch (Exception e) { view.loi("Lỗi không xác định: " + e); }
    }
}
