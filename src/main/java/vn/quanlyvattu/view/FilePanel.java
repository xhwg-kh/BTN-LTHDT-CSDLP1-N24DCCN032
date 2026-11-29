package vn.quanlyvattu.view;

import java.awt.*;
import java.time.LocalTime;
import javax.swing.*;

/** View đọc/ghi dữ liệu file CSV: chọn loại dữ liệu, hai nút nhập/xuất và khung nhật ký. Không chứa logic. */
public class FilePanel extends JPanel {
    /** Thứ tự cũng là thứ tự nên nhập (khóa ngoại phải có trước). */
    public static final String[] LOAI = {"Nhân viên", "Khách hàng", "Nhà cung cấp", "Vật tư", "Hóa đơn", "Chi tiết hóa đơn"};

    public final JButton btnNhap = new JButton("Đọc dữ liệu từ file CSV vào hệ thống...");
    public final JButton btnXuat = new JButton("Xuất dữ liệu ra file CSV...");
    private final JComboBox<String> cboLoai = new JComboBox<>(LOAI);
    private final JTextArea nhatKy = new JTextArea();

    public FilePanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("HỆ THỐNG: ĐỌC VÀ GHI DỮ LIỆU FILE"));

        JPanel pnlTren = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        pnlTren.add(new JLabel("Loại dữ liệu:"));
        pnlTren.add(cboLoai);
        pnlTren.add(btnNhap);
        pnlTren.add(btnXuat);
        add(pnlTren, BorderLayout.NORTH);

        nhatKy.setEditable(false);
        nhatKy.setFont(new Font("Consolas", Font.PLAIN, 14));
        nhatKy.setText("  [TRẠNG THÁI HỆ THỐNG LƯU TRỮ TỆP TIN]\n"
                + "  - Nhập CSV chỉ THÊM MỚI, toàn bộ tệp là một giao dịch và một bước Undo.\n"
                + "  - Thứ tự nhập nên theo: nhân viên → khách hàng → nhà cung cấp → vật tư → hóa đơn → chi tiết.\n"
                + "  - Tệp CSV UTF-8 có dòng tiêu đề; ngày dạng yyyy-MM-dd; tiền dùng dấu chấm thập phân.\n"
                + "  - Tệp xuất ra nhập lại được bằng chính chức năng này.\n");
        add(new JScrollPane(nhatKy), BorderLayout.CENTER);
    }

    public int loaiDangChon() { return cboLoai.getSelectedIndex(); }

    public void ghiNhatKy(String dong) {
        nhatKy.append("  [" + LocalTime.now().withNano(0) + "] " + dong + "\n");
        nhatKy.setCaretPosition(nhatKy.getDocument().getLength());
    }

    public void thongBao(String nd) { JOptionPane.showMessageDialog(this, nd, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    public void loi(String nd) { JOptionPane.showMessageDialog(this, nd, "Lỗi", JOptionPane.ERROR_MESSAGE); }
}
