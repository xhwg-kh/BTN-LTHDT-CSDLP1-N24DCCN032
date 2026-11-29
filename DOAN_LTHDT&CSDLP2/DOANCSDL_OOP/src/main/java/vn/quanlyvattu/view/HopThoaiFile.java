package vn.quanlyvattu.view;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Hộp thoại chọn tệp CSV dùng chung; trả null nếu người dùng hủy. */
public final class HopThoaiFile {
    private HopThoaiFile() { }

    public static Path chonFileMo(Component cha) {
        JFileChooser c = new JFileChooser();
        c.setDialogTitle("Chọn tệp CSV cần đọc");
        c.setFileFilter(new FileNameExtensionFilter("Tệp CSV (*.csv)", "csv"));
        if (c.showOpenDialog(cha) != JFileChooser.APPROVE_OPTION) return null;
        return c.getSelectedFile().toPath();
    }

    public static Path chonFileLuu(Component cha, String tenMacDinh) {
        JFileChooser c = new JFileChooser();
        c.setDialogTitle("Chọn nơi lưu tệp CSV");
        c.setFileFilter(new FileNameExtensionFilter("Tệp CSV (*.csv)", "csv"));
        c.setSelectedFile(new File(tenMacDinh));
        if (c.showSaveDialog(cha) != JFileChooser.APPROVE_OPTION) return null;
        File f = c.getSelectedFile();
        if (!f.getName().contains(".")) f = new File(f.getPath() + ".csv");
        if (f.exists() && JOptionPane.showConfirmDialog(cha, "Tệp " + f.getName() + " đã tồn tại. Ghi đè?",
                "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION)
            return null;
        return f.toPath();
    }
}
