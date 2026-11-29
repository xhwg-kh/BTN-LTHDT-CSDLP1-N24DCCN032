package vn.quanlyvattu.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ghi CSV UTF-8 (có BOM, CRLF) theo đúng quy ước mà DuLieuFile đọc lại được. */
public final class XuatFile {
    private XuatFile() { }

    public static void ghiCSV(Path tep, String[] tieuDe, List<Object[]> cacDong) throws IOException {
        try (BufferedWriter ghi = Files.newBufferedWriter(tep, StandardCharsets.UTF_8)) {
            ghi.write('\uFEFF');
            ghiDong(ghi, tieuDe);
            for (Object[] dong : cacDong) ghiDong(ghi, dong);
        }
    }

    private static void ghiDong(Writer ghi, Object[] cacTruong) throws IOException {
        StringBuilder dong = new StringBuilder();
        for (int i = 0; i < cacTruong.length; i++) {
            if (i > 0) dong.append(',');
            dong.append(thoat(cacTruong[i]));
        }
        dong.append("\r\n");
        ghi.write(dong.toString());
    }

    /** Tiền ghi dạng số thường (không lũy thừa); trường có dấu phẩy, ngoặc kép, xuống dòng được đặt trong "...". */
    private static String thoat(Object giaTri) {
        if (giaTri == null) return "";
        String chu = giaTri instanceof BigDecimal ? ((BigDecimal) giaTri).toPlainString() : giaTri.toString();
        boolean canNgoac = chu.indexOf(',') >= 0 || chu.indexOf('"') >= 0 || chu.indexOf('\n') >= 0
                || chu.indexOf('\r') >= 0 || !chu.equals(chu.trim());
        return canNgoac ? "\"" + chu.replace("\"", "\"\"") + "\"" : chu;
    }
}
