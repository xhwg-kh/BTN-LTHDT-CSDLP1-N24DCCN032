package vn.quanlyvattu.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import vn.quanlyvattu.config.DBConnection;

/** Lưu tối đa 100 thao tác đã commit trong phiên chạy hiện tại. */
public final class UndoService {
    @FunctionalInterface
    public interface CongViec<T> {
        T thucHien(Connection ketNoi) throws SQLException;
    }

    @FunctionalInterface
    public interface ThaoTacHoanTac {
        void thucHien(Connection ketNoi) throws SQLException;
    }

    private static final class MacDinh {
        private static final UndoService DICH_VU = new UndoService(new DBConnection());
    }

    private static final class GiaoDich {
        private final Connection ketNoi;
        private final List<ThaoTacHoanTac> thayDoi = new ArrayList<>();
        private boolean phaiHuy;
        private GiaoDich(Connection ketNoi) { this.ketNoi = ketNoi; }
    }

    private static final class Buoc {
        private final String moTa;
        private final List<ThaoTacHoanTac> thayDoi;
        private Buoc(String moTa, List<ThaoTacHoanTac> thayDoi) {
            this.moTa = moTa;
            this.thayDoi = new ArrayList<>(thayDoi);
        }
    }

    private final DBConnection ketNoiCSDL;
    private final Deque<Buoc> lichSu = new ArrayDeque<>();
    private GiaoDich giaoDich;

    public UndoService(DBConnection ketNoiCSDL) {
        this.ketNoiCSDL = Objects.requireNonNull(ketNoiCSDL, "Thiếu cấu hình kết nối.");
    }

    public static UndoService layMacDinh() { return MacDinh.DICH_VU; }

    public synchronized <T> T docDuLieu(CongViec<T> congViec) throws SQLException {
        Objects.requireNonNull(congViec, "Thiếu thao tác đọc.");
        if (giaoDich != null) return congViec.thucHien(giaoDich.ketNoi);
        try (Connection ketNoi = ketNoiCSDL.moKetNoi()) {
            return congViec.thucHien(ketNoi);
        }
    }

    /** Các DAO dùng cùng dịch vụ sẽ dùng chung transaction khi gọi bên trong hàm này. */
    public synchronized <T> T trongGiaoDich(String moTa, CongViec<T> congViec) throws SQLException {
        Objects.requireNonNull(moTa, "Thiếu mô tả thao tác.");
        Objects.requireNonNull(congViec, "Thiếu công việc.");
        if (giaoDich != null) {
            try {
                return congViec.thucHien(giaoDich.ketNoi);
            } catch (SQLException | RuntimeException | Error loi) {
                giaoDich.phaiHuy = true;
                throw loi;
            }
        }
        try (Connection ketNoi = ketNoiCSDL.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            giaoDich = new GiaoDich(ketNoi);
            try {
                T ketQua = congViec.thucHien(ketNoi);
                if (giaoDich.phaiHuy)
                    throw new SQLException("Giao dịch có thao tác bị lỗi nên phải hủy.");
                ketNoi.commit();
                if (!giaoDich.thayDoi.isEmpty()) {
                    lichSu.push(new Buoc(moTa, giaoDich.thayDoi));
                    while (lichSu.size() > 100) lichSu.removeLast();
                }
                return ketQua;
            } catch (SQLException | RuntimeException | Error loi) {
                huyGiaoDich(ketNoi, loi);
                throw loi;
            } finally {
                giaoDich = null;
            }
        }
    }

    /** DAO đăng ký thao tác ngược trong transaction; chỉ được giữ lại sau khi commit. */
    public synchronized void ghiNhanHoanTac(ThaoTacHoanTac thaoTac) {
        if (giaoDich == null) throw new IllegalStateException("Chưa mở giao dịch để ghi nhận hoàn tác.");
        giaoDich.thayDoi.add(Objects.requireNonNull(thaoTac, "Thiếu thao tác hoàn tác."));
    }

    public synchronized boolean coTheHoanTac() { return !lichSu.isEmpty(); }
    public synchronized int soThaoTac() { return lichSu.size(); }
    public synchronized Optional<String> layMoTaThaoTacCuoi() {
        return lichSu.isEmpty() ? Optional.empty() : Optional.of(lichSu.peek().moTa);
    }

    public synchronized boolean hoanTac() throws SQLException {
        if (giaoDich != null) throw new IllegalStateException("Không thể hoàn tác trong một giao dịch đang chạy.");
        if (lichSu.isEmpty()) return false;
        Buoc buoc = lichSu.peek();
        try (Connection ketNoi = ketNoiCSDL.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                for (int i = buoc.thayDoi.size() - 1; i >= 0; i--)
                    buoc.thayDoi.get(i).thucHien(ketNoi);
                ketNoi.commit();
                lichSu.pop();
                return true;
            } catch (SQLException | RuntimeException | Error loi) {
                huyGiaoDich(ketNoi, loi);
                throw loi;
            }
        }
    }

    private static void huyGiaoDich(Connection ketNoi, Throwable loi) {
        try { ketNoi.rollback(); }
        catch (SQLException loiHuy) { loi.addSuppressed(loiHuy); }
    }
}
