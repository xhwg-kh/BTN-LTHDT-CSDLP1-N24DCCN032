package vn.quanlyvattu.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Đọc ngày dd/MM/yyyy từ ô nhập; ô trống trả null. */
final class DinhDangNgay {
    static final DateTimeFormatter DINH_DANG =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DinhDangNgay() { }

    static LocalDate doc(String chu, String ten) {
        if (chu == null || chu.trim().isEmpty()) return null;
        try { return LocalDate.parse(chu.trim(), DINH_DANG); }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException(ten + " phải đúng dạng dd/MM/yyyy, ví dụ 16/10/2026.");
        }
    }

    /** Trả {tu, den}; cả hai trống = null (không lọc). Nhập thiếu một ngày hoặc ngược thứ tự là lỗi. */
    static LocalDate[] docKhoang(String tuChu, String denChu) {
        LocalDate tu = doc(tuChu, "Từ ngày"), den = doc(denChu, "Đến ngày");
        if (tu == null && den == null) return null;
        if (tu == null || den == null) throw new IllegalArgumentException("Cần nhập đủ cả Từ ngày và Đến ngày.");
        if (tu.isAfter(den)) throw new IllegalArgumentException("Từ ngày không được sau Đến ngày.");
        return new LocalDate[]{tu, den};
    }
}
