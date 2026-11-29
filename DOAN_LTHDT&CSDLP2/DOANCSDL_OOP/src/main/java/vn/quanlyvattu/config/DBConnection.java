package vn.quanlyvattu.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Ưu tiên biến môi trường, cấu hình cục bộ, rồi cấu hình mặc định trong thư mục tài nguyên. */
public final class DBConnection {
    private final String diaChiKetNoi;
    private final Properties thongTinDangNhap = new Properties();

    public DBConnection() {
        Properties cauHinh = new Properties();
        try (InputStream tepMacDinh = DBConnection.class.getResourceAsStream("/database.properties")) {
            if (tepMacDinh != null) cauHinh.load(tepMacDinh);
            Path duongDanCucBo = Paths.get("config", "database.properties");
            if (Files.exists(duongDanCucBo)) {
                try (InputStream tepCucBo = Files.newInputStream(duongDanCucBo)) { cauHinh.load(tepCucBo); }
            }
        } catch (IOException loi) { throw new IllegalStateException("Không thể đọc cấu hình cơ sở dữ liệu.", loi); }
        diaChiKetNoi = layGiaTri("DB_URL", "db.url", cauHinh);
        if (diaChiKetNoi == null || diaChiKetNoi.trim().isEmpty())
            throw new IllegalStateException("Thiếu địa chỉ kết nối: cần cấu hình DB_URL hoặc db.url.");
        String tenDangNhap = layGiaTri("DB_USER", "db.user", cauHinh);
        String matKhau = layGiaTri("DB_PASSWORD", "db.password", cauHinh);
        if (tenDangNhap != null && !tenDangNhap.isEmpty()) thongTinDangNhap.setProperty("user", tenDangNhap);
        if (matKhau != null) thongTinDangNhap.setProperty("password", matKhau);
    }

    /** Cho phép dùng cấu hình riêng, chẳng hạn cơ sở dữ liệu kiểm thử. */
    public DBConnection(String diaChiKetNoi, String tenDangNhap, String matKhau) {
        if (diaChiKetNoi == null || diaChiKetNoi.trim().isEmpty())
            throw new IllegalArgumentException("Địa chỉ kết nối không được rỗng.");
        this.diaChiKetNoi = diaChiKetNoi;
        if (tenDangNhap != null && !tenDangNhap.isEmpty()) thongTinDangNhap.setProperty("user", tenDangNhap);
        if (matKhau != null) thongTinDangNhap.setProperty("password", matKhau);
    }

    private static String layGiaTri(String tenBienMoiTruong, String khoaCauHinh, Properties cauHinh) {
        String giaTri = System.getenv(tenBienMoiTruong);
        return giaTri == null ? cauHinh.getProperty(khoaCauHinh) : giaTri;
    }

    /** Mở kết nối mới; nơi gọi phương thức chịu trách nhiệm đóng kết nối. */
    public Connection moKetNoi() throws SQLException {
        return DriverManager.getConnection(diaChiKetNoi, thongTinDangNhap);
    }
}
