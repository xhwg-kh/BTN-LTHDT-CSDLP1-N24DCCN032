package vn.quanlyvattu.dao;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import vn.quanlyvattu.service.UndoService;

/** Các thao tác JDBC dùng chung; tự đóng kết nối và tài nguyên sau khi sử dụng. */
abstract class JdbcSupport {
    private static final BigDecimal TIEN_TOI_DA = new BigDecimal("9999999999999999.99");
    protected final UndoService lichSu;

    protected JdbcSupport() { this(UndoService.layMacDinh()); }
    protected JdbcSupport(UndoService lichSu) {
        this.lichSu = Objects.requireNonNull(lichSu, "Thiếu dịch vụ hoàn tác.");
    }

    interface BoAnhXa<T> { T taoDoiTuong(ResultSet ketQua) throws SQLException; }
    protected <T> List<T> truyVan(String cauLenhSql, BoAnhXa<T> boAnhXa, Object... thamSo) throws SQLException {
        return lichSu.docDuLieu(ketNoi -> {
            try (PreparedStatement cauLenh = ketNoi.prepareStatement(cauLenhSql)) {
                ganThamSo(cauLenh, thamSo);
                try (ResultSet ketQua = cauLenh.executeQuery()) {
                    List<T> danhSach = new ArrayList<>();
                    while (ketQua.next()) danhSach.add(boAnhXa.taoDoiTuong(ketQua));
                    return danhSach;
                }
            }
        });
    }

    protected int thucThiCapNhat(String tenBang, String[] cotKhoa, Object[] giaTriKhoa,
                                String cauLenhSql, Object... thamSo) throws SQLException {
        String bang = "dbo." + dinhDanh(tenBang);
        String dieuKien = taoDieuKien(cotKhoa);
        Object[] khoa = giaTriKhoa.clone();
        if (cotKhoa.length != khoa.length) throw new IllegalArgumentException("Số cột khóa không khớp.");
        String hanhDong = cauLenhSql.startsWith("INSERT") ? "Thêm" : cauLenhSql.startsWith("DELETE") ? "Xóa" : "Sửa";
        return lichSu.trongGiaoDich(hanhDong + " " + tenBang + " " + Arrays.toString(khoa), ketNoi -> {
            Map<String, Object> truoc = docDong(ketNoi, bang, dieuKien, khoa);
            int soDong = thucThiCapNhat(ketNoi, cauLenhSql, thamSo);
            if (soDong > 0) {
                Map<String, Object> sau = docDong(ketNoi, bang, dieuKien, khoa);
                if (!cungDuLieu(truoc, sau))
                    lichSu.ghiNhanHoanTac(c -> khoiPhuc(c, bang, dieuKien, khoa, cotKhoa, truoc, sau));
            }
            return soDong;
        });
    }
    protected static int thucThiCapNhat(Connection ketNoi, String cauLenhSql, Object... thamSo) throws SQLException {
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(cauLenhSql)) { ganThamSo(cauLenh, thamSo); return cauLenh.executeUpdate(); }
    }
    protected static void ganThamSo(PreparedStatement cauLenh, Object... thamSo) throws SQLException {
        for (int chiSo = 0; chiSo < thamSo.length; chiSo++) {
            Object giaTri = thamSo[chiSo];
            if (giaTri instanceof LocalDate) {
                LocalDate ngay = (LocalDate) giaTri;
                if (ngay.getYear() < 1 || ngay.getYear() > 9999)
                    throw new IllegalArgumentException("Ngày phải nằm trong năm 1–9999.");
                cauLenh.setDate(chiSo + 1, java.sql.Date.valueOf(ngay));
            }
            else if (giaTri instanceof BigDecimal) cauLenh.setBigDecimal(chiSo + 1, tienSql((BigDecimal) giaTri));
            else if (giaTri instanceof String) cauLenh.setNString(chiSo + 1, (String) giaTri);
            else cauLenh.setObject(chiSo + 1, giaTri);
        }
    }

    private static BigDecimal tienSql(BigDecimal soTien) {
        if (soTien.signum() < 0 || soTien.compareTo(TIEN_TOI_DA) > 0)
            throw new IllegalArgumentException("Tiền phải không âm và không vượt 9999999999999999.99.");
        BigDecimal chinhXac = soTien.stripTrailingZeros();
        if (chinhXac.scale() > 2)
            throw new IllegalArgumentException("Tiền phải biểu diễn chính xác được với tối đa 2 chữ số thập phân.");
        return chinhXac.setScale(2);
    }
    protected static String taoMauTimKiem(String tuKhoa) {
        String noiDung = tuKhoa == null ? "" : tuKhoa;
        return "%" + noiDung.replace("!", "!!").replace("%", "!%").replace("_", "!_").replace("[", "![") + "%";
    }

    protected static void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) throw new IllegalArgumentException("Cần nhập đủ từ ngày và đến ngày.");
        if (tuNgay.getYear() < 1 || denNgay.getYear() > 9999 || tuNgay.isAfter(denNgay))
            throw new IllegalArgumentException("Khoảng ngày phải tăng dần và nằm trong năm 1–9999.");
    }

    private static String dinhDanh(String ten) {
        if (ten == null || !ten.matches("[A-Za-z_][A-Za-z0-9_]*"))
            throw new IllegalArgumentException("Tên bảng hoặc cột không hợp lệ.");
        return "[" + ten + "]";
    }

    private static String taoDieuKien(String[] cotKhoa) {
        if (cotKhoa.length == 0) throw new IllegalArgumentException("Thiếu cột khóa.");
        StringJoiner dieuKien = new StringJoiner(" AND ");
        for (String cot : cotKhoa) dieuKien.add(dinhDanh(cot) + " = ?");
        return dieuKien.toString();
    }

    private static Map<String, Object> docDong(Connection ketNoi, String bang, String dieuKien,
                                               Object[] khoa) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(
                "SELECT * FROM " + bang + " WITH (UPDLOCK, HOLDLOCK) WHERE " + dieuKien)) {
            ganThamSo(lenh, khoa);
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) return null;
                Map<String, Object> dong = new LinkedHashMap<>();
                ResultSetMetaData cot = kq.getMetaData();
                for (int i = 1; i <= cot.getColumnCount(); i++) dong.put(cot.getColumnName(i), kq.getObject(i));
                return dong;
            }
        }
    }

    private static boolean cungDuLieu(Map<String, Object> a, Map<String, Object> b) {
        if (a == null || b == null) return a == b;
        if (!a.keySet().equals(b.keySet())) return false;
        for (String cot : a.keySet()) {
            Object x = a.get(cot), y = b.get(cot);
            if (x instanceof BigDecimal && y instanceof BigDecimal) {
                if (((BigDecimal) x).compareTo((BigDecimal) y) != 0) return false;
            } else if (!Objects.equals(x, y)) return false;
        }
        return true;
    }

    private static void khoiPhuc(Connection ketNoi, String bang, String dieuKien, Object[] khoa,
                                 String[] cotKhoa, Map<String, Object> truoc,
                                 Map<String, Object> sau) throws SQLException {
        if (!cungDuLieu(docDong(ketNoi, bang, dieuKien, khoa), sau))
            throw new SQLException("Dữ liệu đã thay đổi ngoài thao tác này; không thể hoàn tác an toàn.", "40001");
        if (truoc == null) {
            thucThiCapNhat(ketNoi, "DELETE FROM " + bang + " WHERE " + dieuKien, khoa);
        } else if (sau == null) {
            StringJoiner cot = new StringJoiner(", "), dauHoi = new StringJoiner(", ");
            for (String ten : truoc.keySet()) { cot.add(dinhDanh(ten)); dauHoi.add("?"); }
            thucThiCapNhat(ketNoi, "INSERT INTO " + bang + " (" + cot + ") VALUES (" + dauHoi + ")",
                    truoc.values().toArray());
        } else {
            Set<String> khoaChinh = new HashSet<>();
            for (String cot : cotKhoa) khoaChinh.add(cot.toLowerCase(Locale.ROOT));
            StringJoiner gan = new StringJoiner(", ");
            List<Object> giaTri = new ArrayList<>();
            for (Map.Entry<String, Object> cot : truoc.entrySet()) {
                if (!khoaChinh.contains(cot.getKey().toLowerCase(Locale.ROOT))) {
                    gan.add(dinhDanh(cot.getKey()) + " = ?");
                    giaTri.add(cot.getValue());
                }
            }
            Collections.addAll(giaTri, khoa);
            thucThiCapNhat(ketNoi, "UPDATE " + bang + " SET " + gan + " WHERE " + dieuKien, giaTri.toArray());
        }
    }
}
