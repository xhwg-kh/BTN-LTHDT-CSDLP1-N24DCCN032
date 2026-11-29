package vn.quanlyvattu.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import vn.quanlyvattu.service.UndoService;
import vn.quanlyvattu.view.CrudPanel;

/**
 * Controller dùng chung: gắn ActionListener cho Thêm / Sửa / Xóa / Tìm kiếm / Làm mới,
 * đọc form từ View, kiểm tra nhập liệu, gọi DAO (Model) rồi nạp lại JTable
 */
public abstract class CrudController<T> {
    protected final CrudPanel view;
    protected final UndoService lichSu;
    private static boolean daBaoLoiKetNoi = false;

    private interface TacVu { void chay() throws Exception; }

    protected CrudController(CrudPanel view) {
        this(view, UndoService.layMacDinh());
    }

    protected CrudController(CrudPanel view, UndoService lichSu) {
        this.view = view;
        this.lichSu = java.util.Objects.requireNonNull(lichSu, "Thiếu dịch vụ hoàn tác.");
        view.btnThem.addActionListener(e -> thucHien(this::xuLyThem));
        view.btnSua.addActionListener(e -> thucHien(this::xuLySua));
        view.btnXoa.addActionListener(e -> thucHien(this::xuLyXoa));
        view.btnTim.addActionListener(e -> thucHien(this::xuLyTim));
        view.btnLamMoi.addActionListener(e -> thucHien(() -> { lamMoi(); datLaiForm(); }));
        view.btnXoaForm.addActionListener(e -> datLaiForm());
    }

    // ---------- Các phần mỗi màn hình tự cài đặt ----------
    protected abstract List<T> layTatCa() throws SQLException;
    protected abstract List<T> timKiem(String tuKhoa) throws SQLException;
    /** Đọc + kiểm tra form; ném IllegalArgumentException kèm thông báo nếu sai */
    protected abstract T docForm();
    protected abstract void them(T doiTuong) throws SQLException;
    protected abstract boolean sua(T doiTuong) throws SQLException;
    /** Xóa theo khóa đang hiện trên form */
    protected abstract boolean xoa() throws SQLException;
    protected abstract Object[] thanhDong(T doiTuong);

    // ---------- Điểm mở rộng ----------
    protected void datLaiForm() { view.xoaForm(); }
    protected void saoKhiThayDoi() throws SQLException { }
    protected void sauKhiLuu() throws SQLException { }
    protected String cauXacNhanXoa() { return "Bạn có chắc muốn xóa bản ghi đang chọn?"; }
    public JComponent getView() { return view; }

    // ---------- Xử lý sự kiện ----------
    public void lamMoi() throws SQLException { hien(layTatCa()); }

    public void lamMoiSauHoanTac() throws SQLException {
        lamMoi();
        datLaiForm();
    }

    private void hien(List<T> ds) {
        List<Object[]> dong = new ArrayList<>();
        for (T t : ds) dong.add(thanhDong(t));
        view.hienDanhSach(dong);
    }

    /** Nạp dữ liệu lúc mở màn hình, chỉ báo lỗi kết nối một lần để khỏi hiện nhiều hộp thoại */
    protected void taiBanDau() {
        try { lamMoi(); }
        catch (Exception e) {
            if (!daBaoLoiKetNoi) {
                daBaoLoiKetNoi = true;
                view.loi(e instanceof SQLException ? dichLoiSql((SQLException) e) : "Không tải được dữ liệu: " + e);
            }
        }
    }

    protected final void ghiThem(T doiTuong) throws SQLException {
        lichSu.trongGiaoDich("Thêm dữ liệu", ketNoi -> {
            them(doiTuong);
            saoKhiThayDoi();
            return null;
        });
    }

    protected final void ghiSua(T doiTuong) throws SQLException {
        lichSu.trongGiaoDich("Sửa dữ liệu", ketNoi -> {
            if (!sua(doiTuong)) throw new IllegalArgumentException("Không tìm thấy bản ghi để sửa (có thể đã bị xóa).");
            saoKhiThayDoi();
            return null;
        });
    }

    protected final void ghiXoa() throws SQLException {
        lichSu.trongGiaoDich("Xóa dữ liệu", ketNoi -> {
            if (!xoa()) throw new IllegalArgumentException("Không tìm thấy bản ghi để xóa (có thể đã bị xóa).");
            saoKhiThayDoi();
            return null;
        });
    }

    private void xuLyThem() throws Exception {
        T d = docForm();
        ghiThem(d);
        sauKhiLuu();
        lamMoi();
        datLaiForm();
        view.thongBao("Đã thêm thành công.");
    }

    private void xuLySua() throws Exception {
        if (!view.dangChon()) throw new IllegalArgumentException("Hãy chọn một dòng trong bảng để sửa.");
        T d = docForm();
        ghiSua(d);
        sauKhiLuu();
        lamMoi();
        datLaiForm();
        view.thongBao("Đã cập nhật thành công.");
    }

    private void xuLyXoa() throws Exception {
        if (!view.dangChon()) throw new IllegalArgumentException("Hãy chọn một dòng trong bảng để xóa.");
        if (!view.xacNhan(cauXacNhanXoa())) return;
        ghiXoa();
        sauKhiLuu();
        lamMoi();
        datLaiForm();
        view.thongBao("Đã xóa thành công.");
    }

    private void xuLyTim() throws Exception {
        String tuKhoa = view.layTuKhoa();
        if (tuKhoa.isEmpty()) lamMoi(); else hien(timKiem(tuKhoa));
        datLaiForm();
    }

    private void thucHien(TacVu tacVu) {
        try { tacVu.chay(); }
        catch (IllegalArgumentException e) { view.loi(e.getMessage()); }
        catch (SQLException e) { view.loi(dichLoiSql(e)); }
        catch (Exception e) { view.loi("Lỗi không xác định: " + e); }
    }

    // ---------- Kiểm tra nhập liệu ----------
    protected static String batBuoc(String v, String ten, int toiDa) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(ten + " không được để trống.");
        v = v.trim();
        if (v.length() > toiDa) throw new IllegalArgumentException(ten + " tối đa " + toiDa + " ký tự.");
        return v;
    }
    protected static String tuyChon(String v, String ten, int toiDa) {
        if (v == null || v.trim().isEmpty()) return null;
        return batBuoc(v, ten, toiDa);
    }
    protected static String soDienThoai(String v) {
        v = tuyChon(v, "Số điện thoại", 15);
        if (v != null && !v.matches("\\d{9,15}"))
            throw new IllegalArgumentException("Số điện thoại phải gồm 9–15 chữ số, không có khoảng trắng hoặc dấu +.");
        return v;
    }
    protected static BigDecimal soTien(String v, String ten) {
        v = batBuoc(v, ten, 30);
        BigDecimal b;
        try { b = new BigDecimal(v); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(ten + " phải là số (ví dụ 95000 hoặc 95000.50)."); }
        if (b.signum() < 0) throw new IllegalArgumentException(ten + " không được âm.");
        b = b.setScale(2, RoundingMode.HALF_UP);
        if (b.precision() > 18) throw new IllegalArgumentException(ten + " quá lớn.");
        return b;
    }
    protected static String s(String v) { return v == null ? "" : v; }

    /** Đổi lỗi SQL Server thành thông báo */
    public static String dichLoiSql(SQLException e) {
        int ma = e.getErrorCode();
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (ma == 2627 || ma == 2601) return "Mã này đã tồn tại, hãy nhập mã khác.";
        if (ma == 547) {
            if (m.contains("DELETE statement")) return "Không thể xóa vì bản ghi đang được dùng ở bảng khác (hãy xóa dữ liệu liên quan trước).";
            if (m.contains("FK_NV_QuanLy")) return "Mã người quản lý không tồn tại.";
            if (m.contains("FK_VT_NCC")) return "Mã nhà cung cấp không tồn tại.";
            if (m.contains("FK_HD_NV")) return "Mã nhân viên không tồn tại.";
            if (m.contains("FK_HD_KH")) return "Mã khách hàng không tồn tại.";
            if (m.contains("FK_CT_VT")) return "Mã vật tư không tồn tại.";
            if (m.contains("FK_CT_HD")) return "Mã hóa đơn không tồn tại.";
            if (m.contains("CHECK")) return "Dữ liệu vi phạm ràng buộc của CSDL (giá trị âm, rỗng, sai định dạng...).";
            return "Dữ liệu vi phạm ràng buộc khóa ngoại.";
        }
        if (m.contains("Login failed")) return "Sai tài khoản/mật khẩu SQL Server (db.user / db.password trong config/database.properties).";
        if (e.getSQLState() != null && e.getSQLState().startsWith("08"))
            return "Không kết nối được SQL Server. Kiểm tra dịch vụ SQL Server, cổng TCP 1433 và file config/database.properties.";
        return "Lỗi CSDL: " + m;
    }
}
