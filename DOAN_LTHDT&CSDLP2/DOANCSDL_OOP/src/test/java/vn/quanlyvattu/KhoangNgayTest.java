package vn.quanlyvattu;

import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import vn.quanlyvattu.config.DBConnection;
import vn.quanlyvattu.dao.BaoCaoDao;
import vn.quanlyvattu.dao.HoaDonDao;
import vn.quanlyvattu.service.UndoService;

public class KhoangNgayTest {
    private UndoService lichSu() {
        return new UndoService(new DBConnection("jdbc:sqlserver://localhost:1;loginTimeout=1", null, null));
    }

    @Test public void tuChoiKhoangNgaySaiTruocKhiKetNoi() {
        HoaDonDao dao = new HoaDonDao(lichSu());
        LocalDate ngay = LocalDate.of(2026, 11, 7);
        assertThrows(IllegalArgumentException.class, () -> dao.locTheoKhoangNgay(null, ngay));
        assertThrows(IllegalArgumentException.class, () -> dao.locTheoKhoangNgay(ngay, null));
        assertThrows(IllegalArgumentException.class, () -> dao.locTheoKhoangNgay(ngay, ngay.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> dao.locTheoKhoangNgay(LocalDate.of(0, 1, 1), ngay));
        assertThrows(IllegalArgumentException.class, () -> dao.locTheoKhoangNgay(ngay, LocalDate.of(10000, 1, 1)));
    }

    @Test public void baoCaoCungKiemTraKhoangNgay() {
        BaoCaoDao dao = new BaoCaoDao(lichSu());
        LocalDate ngay = LocalDate.of(2026, 11, 7);
        assertThrows(IllegalArgumentException.class, () -> dao.layTop10VatTuXuatNhieu(ngay, ngay.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> dao.thongKeDoanhThuTheoNgay(null, ngay));
    }

    @Test public void lichSuRongKhongMoKetNoi() throws Exception {
        UndoService undo = lichSu();
        assertFalse(undo.coTheHoanTac());
        assertFalse(undo.hoanTac());
        assertFalse(undo.layMoTaThaoTacCuoi().isPresent());
    }
}
