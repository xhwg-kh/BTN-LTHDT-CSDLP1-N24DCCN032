package vn.quanlyvattu.view;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** View dùng chung cho mọi màn hình quản lý: ô tìm kiếm, JTable, form nhập và các nút chức năng. Không chứa logic */
public class CrudPanel extends JPanel {
    public final JButton btnThem = new JButton("Thêm");
    public final JButton btnSua = new JButton("Sửa");
    public final JButton btnXoa = new JButton("Xóa");
    public final JButton btnXoaForm = new JButton("Xóa trắng form");
    public final JButton btnTim = new JButton("Tìm kiếm");
    public final JButton btnLamMoi = new JButton("Làm mới");

    private final JTextField[] oNhap;
    private final boolean[] chiDoc;
    private final int[] chiSoKhoa;
    private final DefaultTableModel moHinh;
    private final JTable bang = new JTable();
    private final JTextField oTimKiem = new JTextField(20);
    private final List<Runnable> nguoiNgheChon = new ArrayList<>();

    /**
     * @param nhan      tên cột bảng, đồng thời là nhãn các ô nhập 
     * @param chiSoKhoa chỉ số các ô khóa chính, bị khóa khi đang sửa một dòng
     * @param coTimKiem hiện thanh tìm kiếm / làm mới hay không
     */
    public CrudPanel(String tieuDe, String[] nhan, int[] chiSoKhoa, boolean coTimKiem) {
        super(new BorderLayout(8, 8));
        this.chiSoKhoa = chiSoKhoa;
        this.oNhap = new JTextField[nhan.length];
        this.chiDoc = new boolean[nhan.length];
        setBorder(BorderFactory.createTitledBorder(tieuDe));

        moHinh = new DefaultTableModel(nhan, 0) {
            @Override public boolean isCellEditable(int hang, int cot) { return false; }
        };
        bang.setModel(moHinh);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setRowHeight(24);
        bang.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) khiChonDong(); });
        add(new JScrollPane(bang), BorderLayout.CENTER);

        if (coTimKiem) {
            JPanel pnlTim = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            pnlTim.add(new JLabel("Từ khóa:"));
            pnlTim.add(oTimKiem);
            pnlTim.add(btnTim);
            pnlTim.add(btnLamMoi);
            oTimKiem.addActionListener(e -> btnTim.doClick());
            add(pnlTim, BorderLayout.NORTH);
        }

        JPanel pnlForm = new JPanel(new GridLayout(0, 4, 8, 6));
        for (int i = 0; i < nhan.length; i++) {
            oNhap[i] = new JTextField();
            pnlForm.add(new JLabel(nhan[i] + ":"));
            pnlForm.add(oNhap[i]);
        }
        if (nhan.length % 2 == 1) { pnlForm.add(new JLabel()); pnlForm.add(new JLabel()); }

        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        pnlNut.add(btnThem); pnlNut.add(btnSua); pnlNut.add(btnXoa); pnlNut.add(btnXoaForm);

        JPanel pnlDuoi = new JPanel(new BorderLayout(0, 6));
        pnlDuoi.add(pnlForm, BorderLayout.NORTH);
        pnlDuoi.add(pnlNut, BorderLayout.CENTER);
        add(pnlDuoi, BorderLayout.SOUTH);
    }

    // ---------- Đọc / ghi form ----------
    public String layGiaTri(int chiSo) { return oNhap[chiSo].getText().trim(); }
    public void datGiaTri(int chiSo, String giaTri) { oNhap[chiSo].setText(giaTri == null ? "" : giaTri); }
    public String layTuKhoa() { return oTimKiem.getText().trim(); }

    /** Ô luôn chỉ đọc (ví dụ Tổng tiền, Thành tiền do hệ thống tính) */
    public void datChiDoc(int chiSo) {
        chiDoc[chiSo] = true;
        oNhap[chiSo].setEditable(false);
        oNhap[chiSo].setBackground(new Color(238, 238, 238));
    }

    /** Xóa trắng form, bỏ chọn dòng, mở khóa các ô khóa chính */
    public void xoaForm() {
        bang.clearSelection();
        for (int i = 0; i < oNhap.length; i++) { oNhap[i].setText(""); oNhap[i].setEditable(!chiDoc[i]); }
        oNhap[0].requestFocusInWindow();
    }

    // ---------- Bảng ----------
    public void hienDanhSach(List<Object[]> cacDong) {
        moHinh.setRowCount(0);
        for (Object[] dong : cacDong) moHinh.addRow(dong);
    }
    public boolean dangChon() { return bang.getSelectedRow() >= 0; }

    /** Chọn dòng có giá trị ở cột {@code cot} bằng {@code giaTri} */
    public void chonDong(int cot, String giaTri) {
        for (int h = 0; h < moHinh.getRowCount(); h++) {
            if (String.valueOf(moHinh.getValueAt(h, cot)).equals(giaTri)) { bang.setRowSelectionInterval(h, h); return; }
        }
    }
    public void addChonDongListener(Runnable r) { nguoiNgheChon.add(r); }

    private void khiChonDong() {
        int h = bang.getSelectedRow();
        if (h < 0) return;
        for (int i = 0; i < oNhap.length; i++) {
            Object v = moHinh.getValueAt(h, i);
            oNhap[i].setText(v == null ? "" : v.toString());
            oNhap[i].setEditable(!chiDoc[i]);
        }
        for (int k : chiSoKhoa) oNhap[k].setEditable(false); // không cho đổi khóa chính khi sửa
        for (Runnable r : nguoiNgheChon) r.run();
    }

    // ---------- Hộp thoại ----------
    public void thongBao(String nd) { JOptionPane.showMessageDialog(this, nd, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    public void loi(String nd) { JOptionPane.showMessageDialog(this, nd, "Lỗi", JOptionPane.ERROR_MESSAGE); }
    public boolean xacNhan(String nd) {
        return JOptionPane.showConfirmDialog(this, nd, "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
