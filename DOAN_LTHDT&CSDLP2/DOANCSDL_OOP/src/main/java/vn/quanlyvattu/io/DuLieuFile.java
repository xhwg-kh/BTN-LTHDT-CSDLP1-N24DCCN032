package vn.quanlyvattu.io;

import java.io.IOException;
import java.io.PushbackReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import vn.quanlyvattu.model.*;

/** Đọc CSV UTF-8 có dòng tiêu đề; chỉ tạo Model, chưa ghi vào CSDL. */
public final class DuLieuFile {
    private DuLieuFile() { }

    public static List<NhanVien> docNhanVien(Path tep) throws IOException {
        return doc(tep, new String[]{"MaNV", "TenNV", "SDT", "ChucVu", "MaNQL"}, b -> {
            String ma = b.chuoi("MaNV", 20, true);
            String quanLy = b.chuoi("MaNQL", 20, false);
            if (ma.equalsIgnoreCase(quanLy)) throw b.loi("MaNQL", "Nhân viên không được tự quản lý.");
            return new NhanVien(ma, b.chuoi("TenNV", 50, true), b.dienThoai(),
                    b.chuoi("ChucVu", 50, false), quanLy);
        });
    }

    public static List<KhachHang> docKhachHang(Path tep) throws IOException {
        return doc(tep, new String[]{"MaKH", "TenKH", "DiaChi", "SDT"},
                b -> new KhachHang(b.chuoi("MaKH", 20, true), b.chuoi("TenKH", 100, true),
                        b.chuoi("DiaChi", 255, false), b.dienThoai()));
    }

    public static List<NhaCungCap> docNhaCungCap(Path tep) throws IOException {
        return doc(tep, new String[]{"MaNCC", "TenNCC", "DiaChi", "SDT"},
                b -> new NhaCungCap(b.chuoi("MaNCC", 20, true), b.chuoi("TenNCC", 100, true),
                        b.chuoi("DiaChi", 255, false), b.dienThoai()));
    }

    public static List<VatTu> docVatTu(Path tep) throws IOException {
        return doc(tep, new String[]{"MaVT", "TenVT", "DonViTinh", "GiaGoc", "MaNCC"},
                b -> new VatTu(b.chuoi("MaVT", 20, true), b.chuoi("TenVT", 100, true),
                        b.chuoi("DonViTinh", 20, true), b.tien("GiaGoc"), b.chuoi("MaNCC", 20, true)));
    }

    public static List<HoaDon> docHoaDon(Path tep) throws IOException {
        return doc(tep, new String[]{"MaHD", "NgayLap", "TongTien", "MaNV", "MaKH"},
                b -> new HoaDon(b.chuoi("MaHD", 20, true), b.ngay(), b.tien("TongTien"),
                        b.chuoi("MaNV", 20, true), b.chuoi("MaKH", 20, true)));
    }

    public static List<ChiTietHoaDon> docChiTietHoaDon(Path tep) throws IOException {
        return doc(tep, new String[]{"MaHD", "MaVT", "SoLuong", "DonGia"},
                b -> new ChiTietHoaDon(b.chuoi("MaHD", 20, true), b.chuoi("MaVT", 20, true),
                        b.soLuong(), b.tien("DonGia")));
    }

    @FunctionalInterface
    private interface BoTao<T> { T tao(BanGhi banGhi) throws IOException; }

    private static final class DongCSV {
        private final int soDong;
        private final List<String> giaTri;
        private DongCSV(int soDong, List<String> giaTri) { this.soDong = soDong; this.giaTri = giaTri; }
    }

    private static final class BanGhi {
        private final DongCSV dong;
        private final Map<String, Integer> chiSo;
        private BanGhi(DongCSV dong, Map<String, Integer> chiSo) { this.dong = dong; this.chiSo = chiSo; }

        private IOException loi(String cot, String thongBao) {
            return new IOException("Dòng " + dong.soDong + ", cột " + cot + ": " + thongBao);
        }

        private String chuoi(String cot, int doDai, boolean batBuoc) throws IOException {
            String giaTri = dong.giaTri.get(chiSo.get(cot.toUpperCase(Locale.ROOT))).trim();
            if (giaTri.isEmpty()) {
                if (batBuoc) throw loi(cot, "Không được rỗng.");
                return null;
            }
            if (giaTri.length() > doDai) throw loi(cot, "Vượt độ dài tối đa " + doDai + ".");
            return giaTri;
        }

        private String dienThoai() throws IOException {
            String so = chuoi("SDT", 15, false);
            if (so != null && !so.matches("[0-9]{9,15}")) throw loi("SDT", "Cần 9–15 chữ số.");
            return so;
        }

        private BigDecimal tien(String cot) throws IOException {
            String so = chuoi(cot, 100, true);
            try {
                if (!so.matches("[0-9]+(?:\\.[0-9]+)?")) throw new NumberFormatException();
                BigDecimal giaTri = new BigDecimal(so).setScale(2, RoundingMode.UNNECESSARY);
                if (giaTri.signum() < 0 || giaTri.precision() > 18) throw new NumberFormatException();
                return giaTri;
            } catch (ArithmeticException | NumberFormatException loi) {
                throw loi(cot, "Cần số tiền không âm, tối đa 16 chữ số phần nguyên và 2 chữ số thập phân.");
            }
        }

        private int soLuong() throws IOException {
            String so = chuoi("SoLuong", 20, true);
            try {
                int giaTri = Integer.parseInt(so);
                if (giaTri <= 0) throw new NumberFormatException();
                return giaTri;
            } catch (NumberFormatException loi) {
                throw loi("SoLuong", "Cần số nguyên dương trong phạm vi INT.");
            }
        }

        private LocalDate ngay() throws IOException {
            String ngay = chuoi("NgayLap", 10, true);
            try {
                LocalDate giaTri = LocalDate.parse(ngay);
                if (giaTri.getYear() < 1 || giaTri.getYear() > 9999) throw new DateTimeParseException("Năm sai", ngay, 0);
                return giaTri;
            } catch (DateTimeParseException loi) {
                throw loi("NgayLap", "Cần ngày hợp lệ dạng yyyy-MM-dd, năm 1–9999.");
            }
        }
    }

    private static <T> List<T> doc(Path tep, String[] cacCot, BoTao<T> boTao) throws IOException {
        List<DongCSV> cacDong = docCSV(tep);
        if (cacDong.isEmpty()) throw new IOException("Tệp CSV thiếu dòng tiêu đề.");
        DongCSV tieuDe = cacDong.get(0);
        if (tieuDe.giaTri.size() != cacCot.length) throw new IOException("Dòng tiêu đề không đúng số cột.");
        Map<String, Integer> chiSo = new HashMap<>();
        for (int i = 0; i < tieuDe.giaTri.size(); i++) {
            String ten = tieuDe.giaTri.get(i).trim().toUpperCase(Locale.ROOT);
            if (chiSo.put(ten, i) != null) throw new IOException("Dòng tiêu đề có tên cột trùng: " + ten);
        }
        for (String cot : cacCot) {
            if (!chiSo.containsKey(cot.toUpperCase(Locale.ROOT))) throw new IOException("Dòng tiêu đề thiếu cột " + cot + ".");
        }
        List<T> ketQua = new ArrayList<>();
        for (int i = 1; i < cacDong.size(); i++) {
            DongCSV dong = cacDong.get(i);
            if (dong.giaTri.size() != cacCot.length)
                throw new IOException("Dòng " + dong.soDong + ": Số trường không khớp tiêu đề.");
            ketQua.add(boTao.tao(new BanGhi(dong, chiSo)));
        }
        return ketQua;
    }

    private static List<DongCSV> docCSV(Path tep) throws IOException {
        List<DongCSV> ketQua = new ArrayList<>();
        try (PushbackReader doc = new PushbackReader(Files.newBufferedReader(tep, StandardCharsets.UTF_8), 1)) {
            List<String> truong = new ArrayList<>();
            StringBuilder noiDung = new StringBuilder();
            boolean trongNgoac = false, daDongNgoac = false, daBatDau = false;
            int soDong = 1, dauDong = 1, kyTu;
            boolean kyTuDau = true;
            while ((kyTu = doc.read()) != -1) {
                char c = (char) kyTu;
                if (kyTuDau) { kyTuDau = false; if (c == '\uFEFF') continue; }
                if (trongNgoac) {
                    if (c == '"') {
                        int sau = doc.read();
                        if (sau == '"') noiDung.append('"');
                        else { trongNgoac = false; daDongNgoac = true; if (sau != -1) doc.unread(sau); }
                    } else if (c == '\r' || c == '\n') {
                        if (c == '\r') boQuaLF(doc);
                        noiDung.append('\n'); soDong++;
                    } else noiDung.append(c);
                    continue;
                }
                if (c == ',') {
                    truong.add(noiDung.toString()); noiDung.setLength(0);
                    daBatDau = false; daDongNgoac = false;
                } else if (c == '\r' || c == '\n') {
                    if (c == '\r') boQuaLF(doc);
                    truong.add(noiDung.toString()); themDong(ketQua, dauDong, truong);
                    truong = new ArrayList<>(); noiDung.setLength(0);
                    daBatDau = false; daDongNgoac = false; soDong++; dauDong = soDong;
                } else if (daDongNgoac) {
                    throw new IOException("Dòng " + soDong + ": Có ký tự sau dấu đóng ngoặc kép.");
                } else if (c == '"') {
                    if (daBatDau) throw new IOException("Dòng " + soDong + ": Ngoặc kép phải bắt đầu trường CSV.");
                    trongNgoac = true; daBatDau = true;
                } else {
                    noiDung.append(c); daBatDau = true;
                }
            }
            if (trongNgoac) throw new IOException("Dòng " + dauDong + ": Chưa đóng ngoặc kép.");
            if (daBatDau || daDongNgoac || noiDung.length() > 0 || !truong.isEmpty()) {
                truong.add(noiDung.toString()); themDong(ketQua, dauDong, truong);
            }
        }
        return ketQua;
    }

    private static void boQuaLF(PushbackReader doc) throws IOException {
        int sau = doc.read();
        if (sau != '\n' && sau != -1) doc.unread(sau);
    }

    private static void themDong(List<DongCSV> ketQua, int soDong, List<String> truong) {
        if (truong.size() != 1 || !truong.get(0).trim().isEmpty()) ketQua.add(new DongCSV(soDong, truong));
    }
}
