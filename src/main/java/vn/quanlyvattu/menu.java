package vn.quanlyvattu;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.controller.*;

// ==========================================
// 1. MÀN HÌNH ĐĂNG NHẬP (LOGIN)
// ==========================================
class LoginFrame extends JFrame {
    private JTextField txtMSSV;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword; 
    private JButton btnOK;

    public LoginFrame() {
        setTitle("Đăng Nhập Hệ Thống");
        setSize(420, 260); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ VẬT TƯ", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(new Color(25, 118, 210));
        lblTitle.setBorder(new EmptyBorder(15, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridLayout(3, 2, 10, 10));
        pnlForm.setBorder(new EmptyBorder(10, 35, 10, 35));

        pnlForm.add(new JLabel("Mã số sinh viên:"));
        txtMSSV = new JTextField();
        
        // TỰ ĐỘNG ÉP HOA CHO MSSV
        txtMSSV.setDocument(new javax.swing.text.PlainDocument() {
            @Override
            public void insertString(int offs, String str, javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                if (str == null) return;
                super.insertString(offs, str.toUpperCase(), a); 
            }
        });
        pnlForm.add(txtMSSV);

        pnlForm.add(new JLabel("Mật khẩu:"));
        txtPassword = new JPasswordField();
        pnlForm.add(txtPassword);

        pnlForm.add(new JLabel("")); 
        chkShowPassword = new JCheckBox("Hiện mật khẩu");
        pnlForm.add(chkShowPassword);

        add(pnlForm, BorderLayout.CENTER);

        char defaultEcho = txtPassword.getEchoChar(); 
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0); 
            } else {
                txtPassword.setEchoChar(defaultEcho); 
            }
        });

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnOK = new JButton("OK - Vào Hệ Thống");
        btnOK.setPreferredSize(new Dimension(160, 35));
        pnlBottom.add(btnOK);
        pnlBottom.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(pnlBottom, BorderLayout.SOUTH);

        btnOK.addActionListener((ActionEvent e) -> {
            String mssv = txtMSSV.getText().trim();
            String pass = new String(txtPassword.getPassword());

            if (mssv.isEmpty() && pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Hai trường trên không được phép để trống!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            } else if (mssv.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng điền thông tin mã số sinh viên!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            } else if (pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            } else if (mssv.equals("N24DCCN073") && pass.equals("123456")) {
                dispose();
                new MainFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập hoặc mật khẩu chưa chính xác!", "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
            }
        });

        getRootPane().setDefaultButton(btnOK);
    }
}

// ==========================================
// 2. MÀN HÌNH CHÍNH TÍCH HỢP SƠ ĐỒ ERD
// ==========================================
class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel pnlContentRight;
    private JList<String> listMenuChinh;
    private JLabel lblStatus; 
    private JLabel lblHuongDan;
    private JButton btnBack, btnCancel, btnNext;
    private final List<CrudController<?>> cacManHinh = new ArrayList<>();
    private BaoCaoController baoCao;
    private FileController dieuKhienFile;

    public MainFrame() {
        setTitle("HỆ THỐNG QUẢN LÝ CHUNG TÍCH HỢP CSDL");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- A. THANH MENU TRÊN CÙNG ---
        JMenuBar menuBar = new JMenuBar(); 

        JMenu menuFile = new JMenu("File"); 
        menuFile.setMnemonic('F'); 
        JMenuItem itemSave = new JMenuItem("Save Data");
        itemSave.setAccelerator(KeyStroke.getKeyStroke("control S"));
        itemSave.addActionListener(e -> luuDuLieu());
        JMenuItem itemExit = new JMenuItem("Exit");
        itemExit.addActionListener(event -> System.exit(0));
        menuFile.add(itemSave); 
        menuFile.addSeparator(); 
        menuFile.add(itemExit); 

        JMenu menuEdit = new JMenu("Edit");
        JMenuItem itemUndo = new JMenuItem("Undo");
        itemUndo.setAccelerator(KeyStroke.getKeyStroke("control Z"));
        itemUndo.addActionListener(e -> hoanTac()); 
        menuEdit.add(itemUndo);

        // Menu HELP với HTML Dialog
        JMenu menuHelp = new JMenu("Help");
        JMenuItem itemGuide = new JMenuItem("User Guide");
        JMenuItem itemAbout = new JMenuItem("About", 'A'); 

        itemGuide.addActionListener(e -> {
            String guideHtml = "<html><div style='width: 350px; font-family: Arial;'>"
                    + "<h2 style='color: #1976D2; margin-bottom: 5px;'>HỆ THỐNG QUẢN LÝ VẬT TƯ</h2>"
                    + "<b>1. Mô tả sơ bộ:</b><br>Phần mềm hỗ trợ lưu trữ, quản lý danh mục vật tư, nhân sự, đối tác và theo dõi hóa đơn xuất/nhập kho.<br><br>"
                    + "<b>2. Phiên bản:</b> v1.0.0 | <b>Bản quyền:</b> © 2026<br><br>"
                    + "<b>3. Quy tắc sử dụng:</b><br>"
                    + "- Chỉ cấp quyền thao tác khi đăng nhập đúng Mã số sinh viên.<br>"
                    + "- Đảm bảo lưu dữ liệu (Ctrl+S) trước khi thoát.<br><br>"
                    + "<b>4. Cách thức sử dụng:</b><br>"
                    + "- Sử dụng Danh mục bên trái để chọn tính năng muốn làm việc.<br>"
                    + "- Bấm <b>Next >></b> để truy cập vào màn hình chi tiết.<br>"
                    + "- Bấm <b><< Back</b> để quay về."
                    + "</div></html>";
            JOptionPane.showMessageDialog(this, guideHtml, "User Guide", JOptionPane.INFORMATION_MESSAGE);
        });

       itemAbout.addActionListener(e -> {
            String aboutHtml = "<html><div style='width: 350px; font-family: Arial;'>"
                + "<h2 style='color: #2E7D32; margin-bottom: 5px;'>THÔNG TIN NHÓM PHÁT TRIỂN</h2>"
                + "<b>Tên dự án:</b> Đồ án Quản lý theo mô hình ERD<br>"
                + "<b>Version:</b> 1.0.0 (Bản ổn định)<br>"
                + "<b>Copyright:</b> © 2026 PTITHCM<br><br>"
                + "<b>ĐỘI NGŨ PHÁT TRIỂN:</b><br>"
                + "- <b>Chủ trì dự án (CSDL):</b> Nguyễn Phạm Khánh Hưng <br>"
                + "- <b>Thiết kế giao diện UI:</b> Vũ Ngọc Thái (N24DCCN073)<br>"
                + "- <b>Code Logic & Sự kiện:</b> Huỳnh Nhất Khang <br>"  
                + "- <b>Kiểm thử (Tester):</b> Nguyễn Minh Khang <br><br>"
                + "<i style='color: gray;'>If you want to see more information, please visit: github.com/PTITHCM-Project</i>"
                + "</div></html>";
            JOptionPane.showMessageDialog(this, aboutHtml, "About Us", JOptionPane.PLAIN_MESSAGE);
        });

        menuHelp.add(itemGuide);
        menuHelp.add(itemAbout);

        menuBar.add(menuFile); 
        menuBar.add(menuEdit); 
        menuBar.add(menuHelp); 
        setJMenuBar(menuBar); 

        // --- B. TIÊU ĐỀ NẰM DƯỚI MENU ---
        JLabel lblHeader = new JLabel("HỆ THỐNG QUẢN LÝ CHUNG TÍCH HỢP CSDL", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));
        lblHeader.setForeground(new Color(0, 102, 204));
        lblHeader.setBorder(new EmptyBorder(12, 0, 8, 0));
        add(lblHeader, BorderLayout.NORTH);

        // --- C. BỐ CỤC CHIA ĐÔI CÓ THANH TRƯỢT ---
        JPanel pnlBody = new JPanel(new BorderLayout(15, 10));
        pnlBody.setBorder(new EmptyBorder(0, 15, 0, 15));

        // 1. BÊN TRÁI: DANH MỤC CHÍNH BÁM SÁT SƠ ĐỒ ERD
        String[] dsMenuChinh = {
            "1. Quản lý Vật Tư",
            "2. Quản lý Nhân Viên",
            "3. Quản lý Khách Hàng",
            "4. Quản lý Nhà Cung Cấp",
            "5. Quản lý Hóa Đơn",
            "6. Top 10 vật tư xuất nhiều",
            "7. Đọc/Ghi dữ liệu File",
            "0. Đăng xuất" 
        };
        listMenuChinh = new JList<>(dsMenuChinh);
        listMenuChinh.setFont(new Font("Tahoma", Font.PLAIN, 15));
        listMenuChinh.setFixedCellHeight(45);
        listMenuChinh.setSelectedIndex(0);

        // JScrollPane cho danh mục bên trái để kéo trượt dọc
        JScrollPane scrollMenu = new JScrollPane(listMenuChinh);
        scrollMenu.setPreferredSize(new Dimension(280, 0)); 
        scrollMenu.setBorder(BorderFactory.createTitledBorder("DANH MỤC QUẢN LÝ"));
        scrollMenu.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pnlBody.add(scrollMenu, BorderLayout.WEST);

        // 2. BÊN PHẢI: VÙNG HIỂN THỊ CÁC SUB-MENU
        cardLayout = new CardLayout();
        pnlContentRight = new JPanel(cardLayout);

        pnlContentRight.add(taoPanelChaoMung(), "WELCOME");
        pnlContentRight.add(them(new VatTuController()).getView(), "VATTU");
        pnlContentRight.add(them(new NhanVienController()).getView(), "NHANVIEN");
        pnlContentRight.add(them(new KhachHangController()).getView(), "KHACHHANG");
        pnlContentRight.add(them(new NhaCungCapController()).getView(), "NHACUNGCAP");
        pnlContentRight.add(them(new HoaDonController()).getView(), "HOADON");
        baoCao = new BaoCaoController();
        pnlContentRight.add(baoCao.getView(), "TOP10"); 
        dieuKhienFile = new FileController(this::lamMoiTatCa);
        pnlContentRight.add(dieuKhienFile.getView(), "FILE");

        pnlBody.add(pnlContentRight, BorderLayout.CENTER);
        add(pnlBody, BorderLayout.CENTER);

        // --- D. KHU VỰC DƯỚI CÙNG ---
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBorder(new EmptyBorder(10, 20, 15, 20));

        lblStatus = new JLabel(" Trạng thái: Sẵn sàng làm việc.");
        lblStatus.setFont(new Font("Arial", Font.BOLD, 13));
        lblStatus.setForeground(new Color(0, 102, 204));

        String textHuongDan = "<html><p style='margin-top:4px;'>- Nhấn phím <b>Next >></b> để sang thao tác kế tiếp.</p>"
            + "<p>- Nếu muốn quay lại trang trước đó thì bấm nút <b><< Back</b>.</p>"
            + "<p>- Nếu bạn muốn đăng xuất khỏi hệ thống hãy bấm nút <b>Đăng xuất</b>.</p></html>"; 
        lblHuongDan = new JLabel(textHuongDan);
        lblHuongDan.setFont(new Font("Arial", Font.PLAIN, 13));
        lblHuongDan.setForeground(new Color(80, 80, 80));

        JPanel pnlInfo = new JPanel(new BorderLayout());
        pnlInfo.add(lblStatus, BorderLayout.NORTH);
        pnlInfo.add(lblHuongDan, BorderLayout.CENTER);
        pnlFooter.add(pnlInfo, BorderLayout.WEST);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        btnBack = new JButton("<< Back");
        btnCancel = new JButton("Đăng xuất"); 
        btnNext = new JButton("Next >>");

        btnBack.setPreferredSize(new Dimension(100, 32));
        btnCancel.setPreferredSize(new Dimension(100, 32));
        btnNext.setPreferredSize(new Dimension(100, 32));

        pnlButtons.add(btnBack);
        pnlButtons.add(btnCancel);
        pnlButtons.add(btnNext);
        
        JPanel pnlBottomAlign = new JPanel(new BorderLayout());
        pnlBottomAlign.add(pnlButtons, BorderLayout.SOUTH);
        pnlFooter.add(pnlBottomAlign, BorderLayout.EAST);

        add(pnlFooter, BorderLayout.SOUTH);

        // --- E. GẮN SỰ KIỆN CHUYỂN TRANG (CHUẨN TƯƠNG THÍCH JAVA 8) ---
        btnNext.addActionListener((ActionEvent e) -> {
            int index = listMenuChinh.getSelectedIndex();
            switch (index) {
                case 0:
                    cardLayout.show(pnlContentRight, "VATTU");
                    lblStatus.setText(" Trạng thái: Đang mở QUẢN LÝ VẬT TƯ.");
                    break;
                case 1:
                    cardLayout.show(pnlContentRight, "NHANVIEN");
                    lblStatus.setText(" Trạng thái: Đang mở QUẢN LÝ NHÂN VIÊN.");
                    break;
                case 2:
                    cardLayout.show(pnlContentRight, "KHACHHANG");
                    lblStatus.setText(" Trạng thái: Đang mở QUẢN LÝ KHÁCH HÀNG.");
                    break;
                case 3:
                    cardLayout.show(pnlContentRight, "NHACUNGCAP");
                    lblStatus.setText(" Trạng thái: Đang mở QUẢN LÝ NHÀ CUNG CẤP.");
                    break;
                case 4:
                    cardLayout.show(pnlContentRight, "HOADON");
                    lblStatus.setText(" Trạng thái: Đang lập / xem HÓA ĐƠN CHI TIẾT.");
                    break;
                case 5: 
                    cardLayout.show(pnlContentRight, "TOP10");
                    baoCao.lamMoiAnToan();
                    lblStatus.setText(" Trạng thái: Đang xem TOP 10 VẬT TƯ XUẤT NHIỀU.");
                    break;
                case 6: 
                    cardLayout.show(pnlContentRight, "FILE");
                    lblStatus.setText(" Trạng thái: Đang mở ĐỌC/GHI DỮ LIỆU FILE.");
                    break;
                case 7:
                    dispose();
                    new LoginFrame().setVisible(true);
                    break;
                default:
                    lblStatus.setText(" Trạng thái: Đang chờ xử lý chức năng " + listMenuChinh.getSelectedValue());
                    break;
            }
        });

        btnBack.addActionListener((ActionEvent e) -> {
            cardLayout.show(pnlContentRight, "WELCOME");
            lblStatus.setText(" Trạng thái: Đã quay lại bàn làm việc chính.");
        });

        btnCancel.addActionListener((ActionEvent e) -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    // --- SAVE / UNDO / LÀM MỚI ---

    private <C extends CrudController<?>> C them(C controller) {
        cacManHinh.add(controller);
        return controller;
    }

    /** Thêm/Sửa/Xóa đã ghi vào CSDL ngay khi bấm nút, nên Save Data chỉ nhắc lại và chuyển tới màn xuất file. */
    private void luuDuLieu() {
        lblStatus.setText(" Trạng thái: Dữ liệu đã được ghi vào CSDL.");
        JOptionPane.showMessageDialog(this,
                "Mọi thao tác Thêm / Sửa / Xóa đã được ghi vào CSDL ngay khi bấm nút.\n"
                + "Muốn lưu bản sao ra tệp, dùng mục \"Đọc/Ghi dữ liệu File\" > Xuất dữ liệu ra file CSV.",
                "Save Data", JOptionPane.INFORMATION_MESSAGE);
        listMenuChinh.setSelectedIndex(6);
        cardLayout.show(pnlContentRight, "FILE");
    }

    /** Hoàn tác bước ghi gần nhất (UndoService dùng chung với các DAO) rồi tải lại mọi bảng. */
    private void hoanTac() {
        UndoService undo = UndoService.layMacDinh();
        if (!undo.coTheHoanTac()) {
            lblStatus.setText(" Trạng thái: Không có thao tác nào để hoàn tác.");
            JOptionPane.showMessageDialog(this, "Chưa có thao tác nào để hoàn tác.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String moTa = undo.layMoTaThaoTacCuoi().orElse("");
        if (JOptionPane.showConfirmDialog(this, "Hoàn tác thao tác: " + moTa + "?", "Undo",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            undo.hoanTac();
            lamMoiTatCa();
            lblStatus.setText(" Trạng thái: Đã hoàn tác: " + moTa);
        } catch (SQLException ex) {
            String nd = "40001".equals(ex.getSQLState()) ? ex.getMessage() : CrudController.dichLoiSql(ex);
            lblStatus.setText(" Trạng thái: Hoàn tác thất bại.");
            JOptionPane.showMessageDialog(this, "Không thể hoàn tác (lịch sử vẫn được giữ): " + nd,
                    "Undo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lamMoiTatCa() {
        for (CrudController<?> c : cacManHinh) {
            try { c.lamMoiSauHoanTac(); }
            catch (SQLException ex) { lblStatus.setText(" Trạng thái: Không tải lại được một màn hình: " + CrudController.dichLoiSql(ex)); }
        }
        baoCao.lamMoiAnToan();
    }

    // --- CÁC PANEL MÀN HÌNH CON TƯƠNG ỨNG CÁC THỰC THỂ TRÊN SƠ ĐỒ ERD ---

    private JPanel taoPanelChaoMung() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBorder(BorderFactory.createTitledBorder("BÀN LÀM VIỆC CHÍNH"));
       JLabel lbl = new JLabel("<html><center><h2>HỆ THỐNG ĐÃ KẾT NỐI CSDL!</h2>"
        + "<p style='color:gray;'>Vui lòng chọn 1 trong 7 danh mục bên trái và bấm <b>Next >></b></p></center></html>");
        pnl.add(lbl);
        return pnl;
    }

}

// ==========================================
// 3. HÀM CHẠY CHÍNH 
// ==========================================
class mmenu {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}