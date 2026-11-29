package vn.quanlyvattu.service;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import vn.quanlyvattu.dao.*;
import vn.quanlyvattu.io.DuLieuFile;

/** Nhập thêm dữ liệu CSV: mỗi tệp là một transaction và một bước Undo. */
public final class NhapDuLieuService {
    private final UndoService lichSu;

    public NhapDuLieuService() { this(UndoService.layMacDinh()); }
    public NhapDuLieuService(UndoService lichSu) {
        this.lichSu = Objects.requireNonNull(lichSu, "Thiếu dịch vụ hoàn tác.");
    }

    public int nhapNhanVien(Path tep) throws IOException, SQLException {
        NhanVienDao dao = new NhanVienDao(lichSu);
        return nhap("nhân viên", DuLieuFile.docNhanVien(tep), dao::them);
    }

    public int nhapKhachHang(Path tep) throws IOException, SQLException {
        KhachHangDao dao = new KhachHangDao(lichSu);
        return nhap("khách hàng", DuLieuFile.docKhachHang(tep), dao::them);
    }

    public int nhapNhaCungCap(Path tep) throws IOException, SQLException {
        NhaCungCapDao dao = new NhaCungCapDao(lichSu);
        return nhap("nhà cung cấp", DuLieuFile.docNhaCungCap(tep), dao::them);
    }

    public int nhapVatTu(Path tep) throws IOException, SQLException {
        VatTuDao dao = new VatTuDao(lichSu);
        return nhap("vật tư", DuLieuFile.docVatTu(tep), dao::them);
    }

    public int nhapHoaDon(Path tep) throws IOException, SQLException {
        HoaDonDao dao = new HoaDonDao(lichSu);
        return nhap("hóa đơn", DuLieuFile.docHoaDon(tep), dao::them);
    }

    public int nhapChiTietHoaDon(Path tep) throws IOException, SQLException {
        ChiTietHoaDonDao dao = new ChiTietHoaDonDao(lichSu);
        return nhap("chi tiết hóa đơn", DuLieuFile.docChiTietHoaDon(tep), dao::them);
    }

    @FunctionalInterface
    private interface BoThem<T> { void them(T doiTuong) throws SQLException; }

    private <T> int nhap(String tenLoai, List<T> danhSach, BoThem<T> boThem) throws SQLException {
        if (danhSach.isEmpty()) return 0;
        return lichSu.trongGiaoDich("Nhập " + danhSach.size() + " " + tenLoai + " từ CSV", ketNoi -> {
            for (int i = 0; i < danhSach.size(); i++) {
                try {
                    boThem.them(danhSach.get(i));
                } catch (SQLException loi) {
                    throw new SQLException("Không thể nhập bản ghi " + (i + 1) + " (" + tenLoai
                            + ") từ CSV: " + loi.getMessage(), loi.getSQLState(), loi.getErrorCode(), loi);
                }
            }
            return danhSach.size();
        });
    }
}
