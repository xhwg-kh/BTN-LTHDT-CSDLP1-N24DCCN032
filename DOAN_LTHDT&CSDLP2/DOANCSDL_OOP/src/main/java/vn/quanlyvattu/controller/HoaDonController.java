package vn.quanlyvattu.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import vn.quanlyvattu.dao.ChiTietHoaDonDao;
import vn.quanlyvattu.dao.HoaDonDao;
import vn.quanlyvattu.model.ChiTietHoaDon;
import vn.quanlyvattu.model.HoaDon;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.view.CrudPanel;

/** Màn hình Hóa đơn: bảng hóa đơn ở trên, chi tiết của hóa đơn đang chọn ở dưới */
public class HoaDonController extends CrudController<HoaDon> {
    private static final DateTimeFormatter DINH_DANG =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final HoaDonDao dao = new HoaDonDao(lichSu);
    private final ChiTietHoaDonDao chiTietDao = new ChiTietHoaDonDao(lichSu);
    private final ChiTietHoaDonController chiTiet;
    private final JSplitPane khung;
    private final JPanel vung = new JPanel(new BorderLayout());
    private final JTextField oTu = new JTextField(9);
    private final JTextField oDen = new JTextField(9);
    private LocalDate tuNgay, denNgay; // khoảng ngày đang lọc; null = tất cả

    public HoaDonController() {
        this(UndoService.layMacDinh());
    }

    public HoaDonController(UndoService lichSu) {
        super(taoView(), lichSu);
        chiTiet = new ChiTietHoaDonController(ma -> { lamMoi(); view.chonDong(0, ma); }, lichSu);
        view.addChonDongListener(() -> chiTiet.hienTheoHoaDon(view.layGiaTri(0)));
        khung = new JSplitPane(JSplitPane.VERTICAL_SPLIT, view, chiTiet.getView());
        khung.setResizeWeight(0.55);
        vung.add(taoThanhLoc(), BorderLayout.NORTH);
        vung.add(khung, BorderLayout.CENTER);
        taiBanDau();
    }
    private static CrudPanel taoView() {
        CrudPanel v = new CrudPanel("THỰC THỂ: HÓA ĐƠN (Lập / Mua)",
            new String[]{"Mã HD", "Ngày lập (dd/MM/yyyy)", "Mã NV lập", "Mã KH mua", "Tổng tiền"}, new int[]{0}, true);
        v.datChiDoc(4);
        return v;
    }

    private JPanel taoThanhLoc() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnLoc = new JButton("Lọc theo ngày");
        JButton btnBoLoc = new JButton("Bỏ lọc");
        p.add(new JLabel("Từ ngày (dd/MM/yyyy):"));
        p.add(oTu);
        p.add(new JLabel("Đến ngày:"));
        p.add(oDen);
        p.add(btnLoc);
        p.add(btnBoLoc);
        btnLoc.addActionListener(e -> locTheoNgay());
        btnBoLoc.addActionListener(e -> { oTu.setText(""); oDen.setText(""); locTheoNgay(); });
        return p;
    }

    /** Hai ô ngày trống = bỏ lọc; lấy cả ngày đầu và ngày cuối (HoaDonDao.locTheoKhoangNgay). */
    private void locTheoNgay() {
        try {
            LocalDate[] khoang = DinhDangNgay.docKhoang(oTu.getText(), oDen.getText());
            tuNgay = khoang == null ? null : khoang[0];
            denNgay = khoang == null ? null : khoang[1];
            lamMoi();
            datLaiForm();
        } catch (IllegalArgumentException e) { view.loi(e.getMessage()); }
        catch (SQLException e) { view.loi(dichLoiSql(e)); }
    }

    @Override public JComponent getView() { return vung; }
    @Override protected void datLaiForm() { view.xoaForm(); chiTiet.hienTheoHoaDon(null); }
    @Override protected String cauXacNhanXoa() { return "Xóa hóa đơn đang chọn sẽ xóa luôn toàn bộ chi tiết của nó. Tiếp tục?"; }

    @Override protected List<HoaDon> layTatCa() throws SQLException {
        return tuNgay == null ? dao.layTatCa() : dao.locTheoKhoangNgay(tuNgay, denNgay);
    }
    @Override protected List<HoaDon> timKiem(String k) throws SQLException { return dao.timKiem(k); }
    @Override protected void them(HoaDon d) throws SQLException { dao.them(d); }
    @Override protected boolean sua(HoaDon d) throws SQLException { return dao.sua(d); }
    @Override protected boolean xoa() throws SQLException {
        String ma = view.layGiaTri(0);
        for (ChiTietHoaDon c : chiTietDao.timTheoMaHoaDon(ma)) chiTietDao.xoaTheoMa(c.getMaHD(), c.getMaVT());
        return dao.xoaTheoMa(ma);
    }
    @Override protected Object[] thanhDong(HoaDon h) {
        return new Object[]{h.getMaHD(), h.getNgayLap().format(DINH_DANG), h.getMaNV(), h.getMaKH(), h.getTongTien().toPlainString()};
    }
    @Override protected HoaDon docForm() {
        String ma = batBuoc(view.layGiaTri(0), "Mã hóa đơn", 20);
        String ngayChu = view.layGiaTri(1);
        LocalDate ngay;
        try { ngay = ngayChu.isEmpty() ? LocalDate.now() : LocalDate.parse(ngayChu, DINH_DANG); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Ngày lập phải đúng dạng dd/MM/yyyy, ví dụ 16/10/2026."); }
        BigDecimal tong = view.dangChon() && !view.layGiaTri(4).isEmpty() ? new BigDecimal(view.layGiaTri(4)) : BigDecimal.ZERO;
        return new HoaDon(ma, ngay, tong, batBuoc(view.layGiaTri(2), "Mã nhân viên", 20), batBuoc(view.layGiaTri(3), "Mã khách hàng", 20));
    }
}
