package vn.quanlyvattu.view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** View báo cáo: lọc theo khoảng ngày, bảng Top 10 vật tư và bảng doanh thu theo ngày. Không chứa logic. */
public class BaoCaoPanel extends JPanel {
    public final JButton btnLoc = new JButton("Lọc theo thời gian");
    public final JButton btnTatCa = new JButton("Xem tất cả");
    public final JButton btnXuatTop10 = new JButton("Xuất Top 10 (CSV)");
    public final JButton btnXuatDoanhThu = new JButton("Xuất doanh thu theo ngày (CSV)");
    private final JTextField oTu = new JTextField(9);
    private final JTextField oDen = new JTextField(9);
    private final DefaultTableModel mhTop = taoMoHinh("Hạng", "Mã VT", "Tên vật tư", "Đơn vị tính", "Tổng số lượng xuất", "Doanh thu");
    private final DefaultTableModel mhNgay = taoMoHinh("Ngày lập", "Số hóa đơn", "Tổng số lượng", "Doanh thu");

    public BaoCaoPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createTitledBorder("THỐNG KÊ: TOP 10 VẬT TƯ XUẤT NHIỀU NHẤT"));

        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlLoc.add(new JLabel("Từ ngày (dd/MM/yyyy):"));
        pnlLoc.add(oTu);
        pnlLoc.add(new JLabel("Đến ngày:"));
        pnlLoc.add(oDen);
        pnlLoc.add(btnLoc);
        pnlLoc.add(btnTatCa);
        pnlLoc.add(btnXuatTop10);
        pnlLoc.add(btnXuatDoanhThu);
        add(pnlLoc, BorderLayout.NORTH);

        JScrollPane top = new JScrollPane(new JTable(mhTop));
        top.setBorder(BorderFactory.createTitledBorder("Top 10 vật tư xuất nhiều"));
        JScrollPane ngay = new JScrollPane(new JTable(mhNgay));
        ngay.setBorder(BorderFactory.createTitledBorder("Doanh thu theo ngày (chỉ ngày có hóa đơn)"));
        JSplitPane chia = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, ngay);
        chia.setResizeWeight(0.5);
        add(chia, BorderLayout.CENTER);
    }

    private static DefaultTableModel taoMoHinh(String... cot) {
        return new DefaultTableModel(cot, 0) {
            @Override public boolean isCellEditable(int hang, int c) { return false; }
        };
    }

    public String layTuNgay() { return oTu.getText().trim(); }
    public String layDenNgay() { return oDen.getText().trim(); }
    public void xoaNgay() { oTu.setText(""); oDen.setText(""); }

    public void hienTop10(List<Object[]> cacDong) { nap(mhTop, cacDong); }
    public void hienDoanhThu(List<Object[]> cacDong) { nap(mhNgay, cacDong); }
    private static void nap(DefaultTableModel mh, List<Object[]> cacDong) {
        mh.setRowCount(0);
        for (Object[] d : cacDong) mh.addRow(d);
    }

    public void thongBao(String nd) { JOptionPane.showMessageDialog(this, nd, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    public void loi(String nd) { JOptionPane.showMessageDialog(this, nd, "Lỗi", JOptionPane.ERROR_MESSAGE); }
}
