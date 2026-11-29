package vn.quanlyvattu.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import javax.swing.JComponent;
import vn.quanlyvattu.service.NhapDuLieuService;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.service.XuatDuLieuService;
import vn.quanlyvattu.view.FilePanel;
import vn.quanlyvattu.view.HopThoaiFile;

/** Màn hình đọc/ghi file: nhập CSV (một giao dịch, một bước Undo) và xuất CSV. */
public class FileController {
    private static final String[] TEN_TEP = {"nhan_vien.csv", "khach_hang.csv", "nha_cung_cap.csv",
        "vat_tu.csv", "hoa_don.csv", "chi_tiet_hoa_don.csv"};

    private final FilePanel view = new FilePanel();
    private final NhapDuLieuService nhap;
    private final XuatDuLieuService xuat;
    private final Runnable sauKhiNhap;

    /** @param sauKhiNhap chạy sau khi nhập thành công để tải lại các bảng khác (có thể null) */
    public FileController(Runnable sauKhiNhap) { this(UndoService.layMacDinh(), sauKhiNhap); }

    public FileController(UndoService lichSu, Runnable sauKhiNhap) {
        this.nhap = new NhapDuLieuService(lichSu);
        this.xuat = new XuatDuLieuService(lichSu);
        this.sauKhiNhap = sauKhiNhap;
        view.btnNhap.addActionListener(e -> nhapFile());
        view.btnXuat.addActionListener(e -> xuatFile());
    }

    public JComponent getView() { return view; }

    private void nhapFile() {
        int loai = view.loaiDangChon();
        String ten = FilePanel.LOAI[loai].toLowerCase();
        Path tep = HopThoaiFile.chonFileMo(view);
        if (tep == null) return;
        try {
            int n = nhapTheoLoai(loai, tep);
            if (n == 0) {
                view.ghiNhatKy("Tệp " + tep.getFileName() + " chỉ có dòng tiêu đề, không nhập gì.");
                view.thongBao("Tệp không có dòng dữ liệu nào.");
                return;
            }
            view.ghiNhatKy("Đã nhập " + n + " " + ten + " từ " + tep.getFileName() + " (hoàn tác bằng Edit > Undo).");
            if (loai == 5) view.ghiNhatKy("Lưu ý: nhập chi tiết không tự tính lại Tổng tiền của hóa đơn.");
            if (sauKhiNhap != null) sauKhiNhap.run();
            view.thongBao("Đã nhập " + n + " " + ten + ".");
        } catch (IOException e) {
            baoLoi("Tệp CSV không hợp lệ: " + e.getMessage());
        } catch (SQLException e) {
            String goc = e.getMessage() == null ? "" : e.getMessage();
            int i = goc.indexOf(" từ CSV:");
            String viTri = i > 0 ? goc.substring(0, i + " từ CSV".length()) + " — " : "";
            baoLoi("Không nhập được, toàn bộ tệp đã bị hủy. " + viTri + CrudController.dichLoiSql(e));
        } catch (RuntimeException e) {
            baoLoi("Lỗi không xác định: " + e);
        }
    }

    private void xuatFile() {
        int loai = view.loaiDangChon();
        Path tep = HopThoaiFile.chonFileLuu(view, TEN_TEP[loai]);
        if (tep == null) return;
        try {
            int n = xuatTheoLoai(loai, tep);
            view.ghiNhatKy("Đã xuất " + n + " " + FilePanel.LOAI[loai].toLowerCase() + " ra " + tep);
            view.thongBao("Đã xuất " + n + " dòng ra:\n" + tep);
        } catch (IOException e) {
            baoLoi("Không ghi được tệp: " + e.getMessage());
        } catch (SQLException e) {
            baoLoi(CrudController.dichLoiSql(e));
        } catch (RuntimeException e) {
            baoLoi("Lỗi không xác định: " + e);
        }
    }

    private void baoLoi(String nd) {
        view.ghiNhatKy("LỖI: " + nd);
        view.loi(nd);
    }

    private int nhapTheoLoai(int loai, Path tep) throws IOException, SQLException {
        switch (loai) {
            case 0: return nhap.nhapNhanVien(tep);
            case 1: return nhap.nhapKhachHang(tep);
            case 2: return nhap.nhapNhaCungCap(tep);
            case 3: return nhap.nhapVatTu(tep);
            case 4: return nhap.nhapHoaDon(tep);
            default: return nhap.nhapChiTietHoaDon(tep);
        }
    }

    private int xuatTheoLoai(int loai, Path tep) throws IOException, SQLException {
        switch (loai) {
            case 0: return xuat.xuatNhanVien(tep);
            case 1: return xuat.xuatKhachHang(tep);
            case 2: return xuat.xuatNhaCungCap(tep);
            case 3: return xuat.xuatVatTu(tep);
            case 4: return xuat.xuatHoaDon(tep);
            default: return xuat.xuatChiTietHoaDon(tep);
        }
    }
}
