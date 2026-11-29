# API dữ liệu mở rộng của thành viên 1

Áp dụng cho bản `C:\Users\Admin\Downloads\DOANCSDL_OOP\DOANCSDL_OOP`. Các API nằm trong `src/main/java/vn/quanlyvattu/`. `menu.java` đã được khôi phục đúng bản trước khi tích hợp Undo, nên mục Undo trong menu chưa có xử lý hoàn tác. Phần Undo ở DAO/service hoạt động độc lập với menu. Người làm Controller nối các chức năng bằng API dưới đây trong file thuộc phần việc của họ. Ví dụ đặt trong phương thức có `throws SQLException`/`throws IOException` hoặc `try/catch` thích hợp.

## 1. Các file và chức năng

| Chức năng | File |
|---|---|
| Thêm, sửa, xóa 6 bảng | Sáu `dao/*Dao.java`, `dao/JdbcSupport.java` |
| Lọc hóa đơn theo ngày | `dao/HoaDonDao.java` |
| Top 10 và doanh thu theo ngày | `dao/BaoCaoDao.java` |
| Kết quả báo cáo | `model/ThongKeVatTu.java`, `model/ThongKeDoanhThu.java` |
| Đọc CSV UTF-8 thành Model | `io/DuLieuFile.java` |
| Nhập CSV vào SQL Server | `service/NhapDuLieuService.java` |
| Transaction và Undo | `service/UndoService.java` |
| Gom một thao tác giao diện thành một bước Undo | `controller/CrudController.java`, `controller/HoaDonController.java`, `controller/ChiTietHoaDonController.java` |
| Nút Undo và tải lại bảng sau Undo | Thành viên 3 tích hợp trong Controller/View mới; xem mục 10 |

Các constructor không tham số của DAO được giữ nguyên. Chúng dùng chung `UndoService.layMacDinh()` trong cùng phiên chạy; mọi thao tác đọc/ghi vẫn dùng cấu hình DB hiện có.

Khi thêm/sửa qua DAO, số tiền phải không âm và biểu diễn chính xác được bằng `DECIMAL(18,2)`; ngày phải nằm trong năm 1–9999. Giá trị như `1.001` bị từ chối bằng `IllegalArgumentException`, không tự làm tròn thành `1.00`. Các số như `1.2300` vẫn hợp lệ vì lưu chính xác được thành `1.23`. Lỗi không ghi dữ liệu và không tạo bước Undo; nếu phát sinh trong nhóm giao dịch thì cả nhóm bị hủy, kể cả khi nơi gọi bắt lỗi bên trong.

## 2. Thêm/sửa và hoàn tác

```java
import java.util.Optional;
import vn.quanlyvattu.dao.KhachHangDao;
import vn.quanlyvattu.model.KhachHang;
import vn.quanlyvattu.service.UndoService;

KhachHangDao dao = new KhachHangDao();
dao.them(new KhachHang("KH004", "Nguyễn Văn Nam", null, "0901112233"));
dao.sua(new KhachHang("KH004", "Nguyễn Văn Nam", "Đồng Nai", "0901112233"));

UndoService undo = UndoService.layMacDinh();
Optional<String> thaoTacCuoi = undo.layMoTaThaoTacCuoi();
boolean daHoanTac = undo.hoanTac(); // Khôi phục lần sửa trước đó.
```

- Undo hỗ trợ thêm, sửa, xóa qua cả 6 DAO và nhập CSV. Đọc/tìm kiếm không thay đổi lịch sử.
- Chỉ ghi lịch sử khi dữ liệu thực sự thay đổi và transaction đã commit. Lệnh lỗi, không tìm thấy dòng hoặc sửa thành cùng giá trị không thêm bước Undo.
- `coTheHoanTac()` cho biết có thể hiển thị nút Undo hay không; `soThaoTac()` trả số bước hiện có. `hoanTac()` trả `false` nếu lịch sử rỗng.
- Giữ tối đa **100 bước trong bộ nhớ của phiên chạy**. Đóng chương trình sẽ mất lịch sử; chưa có Redo.
- Nếu dữ liệu bị sửa bên ngoài sau thao tác, Undo ném `SQLException` với SQLState `40001`. Nếu FK không cho khôi phục/xóa, SQL Server báo lỗi. Cả bước Undo được rollback, lịch sử vẫn giữ để người gọi xử lý.
- Không ghi thẳng SQL bên ngoài DAO rồi mong có Undo tự động cho câu SQL đó.

Nếu muốn lịch sử riêng cho một phiên/người dùng, tạo một dịch vụ và truyền **cùng đối tượng đó** cho các DAO liên quan:

```java
import vn.quanlyvattu.config.DBConnection;

UndoService phien = new UndoService(new DBConnection());
KhachHangDao khachHangDao = new KhachHangDao(phien);
// Sau khi ghi bằng khachHangDao, dùng phien.hoanTac().
```

## 3. Lưu nhiều bảng trong một transaction

```java
import vn.quanlyvattu.dao.HoaDonDao;
import vn.quanlyvattu.dao.ChiTietHoaDonDao;
import vn.quanlyvattu.model.HoaDon;
import vn.quanlyvattu.model.ChiTietHoaDon;

UndoService phien = UndoService.layMacDinh();
HoaDonDao hoaDonDao = new HoaDonDao(phien);
ChiTietHoaDonDao chiTietDao = new ChiTietHoaDonDao(phien);

phien.trongGiaoDich("Lưu hóa đơn và chi tiết", ketNoi -> {
    hoaDonDao.them(hoaDon);       // hoaDon là Model đã được chuẩn bị.
    for (ChiTietHoaDon ct : danhSachChiTiet) chiTietDao.them(ct);
    return null;
});
// phien.hoanTac() sẽ hoàn tác cả nhóm theo thứ tự ngược.
```

`hoaDon` và `danhSachChiTiet` trong ví dụ là các biến Model của nơi gọi. Các DAO trong khối phải được tạo bằng cùng `phien`; khi đó chúng dùng chung Connection. Nếu một thao tác ghi lỗi, cả nhóm bị hủy, kể cả khi callback bắt lỗi bên trong. Tổng hóa đơn vẫn do nghiệp vụ tính; DAO chưa tự cập nhật `TongTien`.

Trong giao diện hiện có, `CrudController.ghiThem/ghiSua/ghiXoa` gom thao tác DAO và `saoKhiThayDoi()` vào một transaction. `ChiTietHoaDonController` dùng cùng dịch vụ cho DAO chi tiết và hóa đơn, nên cập nhật dòng/tổng tiền được Undo cùng nhau. `HoaDonController` cũng nhóm việc xóa hóa đơn và chi tiết. Callback làm mới giao diện `sauKhiLuu()` chạy sau khi commit. Thành viên 3 khi nối Save nên đi qua luồng ghi này để giữ transaction, tính tổng và Undo.

## 4. Lọc hóa đơn theo ngày

```java
import java.time.LocalDate;
import java.util.List;

List<HoaDon> ds = new HoaDonDao().locTheoKhoangNgay(
    LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 2));
```

Lấy cả ngày đầu và ngày cuối, sắp xếp `NgayLap`, rồi `MaHD`. Hai ngày phải được cung cấp, từ ngày không vượt đến ngày và năm nằm trong 1–9999. Sai khoảng ngày ném `IllegalArgumentException` trước khi kết nối.

## 5. Báo cáo và Top 10

```java
import vn.quanlyvattu.dao.BaoCaoDao;
import vn.quanlyvattu.model.ThongKeVatTu;
import vn.quanlyvattu.model.ThongKeDoanhThu;

BaoCaoDao baoCao = new BaoCaoDao();
List<ThongKeVatTu> topTatCa = baoCao.layTop10VatTuXuatNhieu();
List<ThongKeVatTu> topTheoNgay = baoCao.layTop10VatTuXuatNhieu(tuNgay, denNgay);
List<ThongKeDoanhThu> theoNgay = baoCao.thongKeDoanhThuTheoNgay(tuNgay, denNgay);
```

`tuNgay` và `denNgay` là `LocalDate` hợp lệ.

- Top 10 tính `SUM(SoLuong)` của từng vật tư trong chi tiết hóa đơn, giảm dần; nếu bằng nhau thì tăng dần `MaVT`. Tối đa 10 vật tư có chi tiết; mô hình hiện tại hiểu các hóa đơn khách hàng là giao dịch xuất/bán.
- `ThongKeVatTu`: `getMaVT()`, `getTenVT()`, `getDonViTinh()`, `getTongSoLuong()` (`long`), `getDoanhThu()` (`BigDecimal`).
- `ThongKeDoanhThu`: `getNgayLap()`, `getSoHoaDon()`, `getTongSoLuong()`, `getDoanhThu()`. Chỉ trả các ngày có hóa đơn; hóa đơn không có chi tiết được tính số hóa đơn nhưng doanh thu/số lượng bằng 0.
- Doanh thu lấy từ `SoLuong × DonGia` trong chi tiết, không phụ thuộc `TongTien` lưu sẵn có đang khớp hay không. Số hóa đơn được đếm một lần dù có nhiều dòng chi tiết.
- Đây là API trả dữ liệu; phần vẽ bảng báo cáo hoặc tạo PDF/CSV do người tích hợp triển khai tiếp.

## 6. Đọc CSV mà chưa ghi CSDL

```java
import java.nio.file.Paths;
import vn.quanlyvattu.io.DuLieuFile;
import vn.quanlyvattu.model.VatTu;

List<VatTu> vatTu = DuLieuFile.docVatTu(Paths.get("examples/csv/vat_tu.csv"));
```

Có đủ `docNhanVien`, `docKhachHang`, `docNhaCungCap`, `docVatTu`, `docHoaDon`, `docChiTietHoaDon`. Mỗi hàm nhận `Path`, trả `List<Model>`, không mở kết nối hay thay đổi CSDL.

CSV dùng UTF-8 (có thể có BOM), dấu phẩy, dòng tiêu đề; hỗ trợ LF/CRLF, dấu phẩy/xuống dòng trong trường có ngoặc kép và `""` cho ký tự `"`. Thứ tự cột có thể thay đổi, tên cột không phân biệt hoa/thường; cần đủ các cột, không có cột trùng hoặc cột thêm. Bỏ qua dòng trống. Sai cú pháp/giá trị ném `IOException` có thông tin dòng/cột khi phù hợp.

| Loại | Các cột bắt buộc trong tiêu đề |
|---|---|
| Nhân viên | `MaNV,TenNV,SDT,ChucVu,MaNQL` |
| Khách hàng | `MaKH,TenKH,DiaChi,SDT` |
| Nhà cung cấp | `MaNCC,TenNCC,DiaChi,SDT` |
| Vật tư | `MaVT,TenVT,DonViTinh,GiaGoc,MaNCC` |
| Hóa đơn | `MaHD,NgayLap,TongTien,MaNV,MaKH` |
| Chi tiết | `MaHD,MaVT,SoLuong,DonGia` |

Ngày dùng `yyyy-MM-dd`; tiền dùng chữ số với dấu chấm thập phân, không dấu phân cách hàng nghìn, không dạng lũy thừa. Tiền phải không âm, biểu diễn chính xác được bằng `DECIMAL(18,2)`; số lượng là số nguyên dương trong phạm vi `INT`. Các trường cho NULL để trống. Khóa ngoại tồn tại và khóa trùng được SQL Server kiểm tra khi nhập vào CSDL.

## 7. Nhập CSV vào SQL Server rồi Undo

```java
import vn.quanlyvattu.service.NhapDuLieuService;

NhapDuLieuService nhap = new NhapDuLieuService();
int soDong = nhap.nhapKhachHang(Paths.get("examples/csv/khach_hang.csv"));
UndoService.layMacDinh().hoanTac(); // Hoàn tác toàn bộ tệp vừa nhập.
```

Có đủ `nhapNhanVien`, `nhapKhachHang`, `nhapNhaCungCap`, `nhapVatTu`, `nhapHoaDon`, `nhapChiTietHoaDon`. Chỉ **thêm mới**, không tự ghi đè mã đã có. Mỗi tệp được đọc/kiểm tra trước khi ghi, sau đó ghi toàn bộ trong một transaction. Lỗi bất kỳ dòng nào sẽ hủy cả tệp; tệp chỉ có tiêu đề trả 0 và không thêm bước Undo. Mã người quản lý phải được nhập trước nhân viên phụ thuộc.

Lỗi SQL khi nhập (chẳng hạn trùng khóa hoặc mã nhà cung cấp không tồn tại) nêu số thứ tự **bản ghi dữ liệu**, tính từ 1 và không tính tiêu đề, cùng loại dữ liệu bị lỗi. Đây là thứ tự bản ghi, không phải số dòng vật lý khi CSV có dòng trống hoặc trường chứa xuống dòng. `SQLException` gốc, SQLState và mã lỗi vẫn được giữ để nơi gọi xử lý; toàn bộ lần nhập được rollback và không thêm bước Undo.

Thứ tự chạy sáu tệp mẫu: nhân viên → khách hàng → nhà cung cấp → vật tư → hóa đơn → chi tiết. Mã mẫu dùng hậu tố `CSV01`, không trùng các mã seed hiện có. Nhập lại sẽ gặp lỗi PK; muốn thử lại có thể Undo các lần nhập theo thứ tự ngược. Không tự tính tổng hóa đơn khi nhập chi tiết; tệp mẫu đã ghi tổng tương ứng 200000.00.

## 8. Kiểm thử

```powershell
mvn test
```

Mặc định kiểm thử CSV/ngày chạy không cần SQL Server; bộ ghi CSDL sẽ bỏ qua nếu thiếu `QLVT_TEST_DB_URL`. Chạy đầy đủ trên database tạm bằng:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/Test-DataLayer.ps1
```

Script dùng Windows Authentication có quyền tạo/xóa database, đọc tên SQL login từ cấu hình cục bộ hoặc `DB_USER`, cấp quyền cho login đó trên database tạm, chạy kiểm thử và xóa database tạm khi kết thúc. Mật khẩu được test đọc từ cấu hình hiện có, không đưa vào câu lệnh/log. Có thể truyền `-Server` và `-JdbcAddress` nếu máy SQL Server khác mặc định.

Nếu tự chuẩn bị database kiểm thử, tên phải bắt đầu `QuanLyVatTu_Test_`, đã có sáu bảng từ schema và quyền đọc/ghi cho login. Đặt `QLVT_TEST_DB_URL` trỏ đến database đó rồi chạy `mvn test`. Bộ integration test sẽ xóa/nạp lại dữ liệu **trên database kiểm thử đó** trước mỗi ca; không dùng nó làm nơi lưu dữ liệu cần giữ.

Kết quả kiểm tra bản Downloads ngày 08/11/2026, trước khi khôi phục riêng `menu.java`: Maven biên dịch 29 file Java với `release 8`; 43 kiểm thử đều đạt, không lỗi và không bỏ qua. Gồm 30 kiểm thử tích hợp SQL Server, 10 kiểm thử CSV và 3 kiểm thử khoảng ngày/lịch sử rỗng. Đã kiểm tra thêm/sửa/xóa sáu DAO, khóa ghép, báo cáo, nhập CSV, Undo, xung đột dữ liệu và rollback khi lỗi. Các ca Controller xác nhận thay đổi chi tiết/tổng tiền là một bước Undo, xóa hóa đơn khôi phục được cả chi tiết, và lỗi tính tổng hủy cả cập nhật dòng. Database tạm đã được xóa sau kiểm thử. Chưa thử thủ công giao diện bằng chuột/phím. Sau khi khôi phục menu chỉ đối chiếu source và kiểm tra hash, không chạy lại build để tránh ghi vào các file `.class` hiện có.

## 9. Phần bàn giao cho thành viên 2, 3 và 4

| Thành viên | Việc tiếp theo |
|---|---|
| 2 - View | Thêm ô từ ngày/đến ngày, bảng báo cáo và thành phần chọn file. Có thể tạo View riêng để tránh đưa truy vấn vào `menu.java`. |
| 3 - Controller | Gọi API lọc ngày; thay dữ liệu mẫu trong `taoPanelTop10()` bằng kết quả BaoCaoDao; nối nút đọc file trong `taoPanelFile()` với NhapDuLieuService; hiển thị lỗi và tải lại bảng. |
| 3 - Save | Menu Save Data chưa có sự kiện. Các nút Thêm/Sửa hiện lưu ngay; nếu đổi thành chỉ lưu khi Save thì giữ trạng thái trên form, kiểm tra dữ liệu rồi gọi `ghiThem/ghiSua` trong Controller tương ứng, sau đó làm mới View. |
| 4 - Nghiệp vụ | Xác nhận công thức thống kê và quy tắc Undo; gom tính tổng hóa đơn với chi tiết khi nhập từ file hoặc lưu qua luồng khác; xử lý vòng quản lý nhân viên và kiểm thử tích hợp. |

Phần dữ liệu bàn giao gồm sáu DAO CRUD, DAO báo cáo, hai Model thống kê, bộ đọc/nhập CSV, UndoService, sáu file nhập mẫu và bộ kiểm thử. Chưa có code tạo file xuất PDF/CSV/TXT. Các truy vấn DAO trả dữ liệu để người được giao xuất file sử dụng sau.

Mục Undo có sẵn trong menu hiện chưa thực hiện hoàn tác. Khi thành viên 3 tích hợp giao diện riêng, cần gọi API Undo, báo trạng thái lịch sử rỗng/lỗi và tải lại bảng sau khi thành công. Đóng chương trình sẽ mất lịch sử Undo.

## 10. Hướng tích hợp Undo không sửa menu.java hoặc file .class

Thành viên 1 bàn giao `UndoService`, các DAO và API transaction. DAO tự ghi nhận thao tác ghi thành công; không cần menu để lưu lịch sử. Lời gọi hoàn tác cốt lõi là:

```java
import vn.quanlyvattu.service.UndoService;

// Đặt trong phương thức throws SQLException hoặc try/catch.
UndoService undo = UndoService.layMacDinh();
boolean daHoanTac = undo.hoanTac();
```

`false` nghĩa là chưa có bước để hoàn tác. Sau khi nhận `true`, người làm Controller gọi hàm làm mới View tương ứng; nếu lỗi SQL thì thông báo và giữ nguyên lịch sử. Các API `coTheHoanTac()`, `soThaoTac()` và `layMoTaThaoTacCuoi()` dùng để cập nhật trạng thái nút/thông báo.

Nếu cần sử dụng Undo mà vẫn giữ nguyên các file giao diện cũ, thành viên 3 có thể tạo hai file mới: `UngDungCoUndo.java` làm điểm chạy và `view/UndoFrame.java` chứa nút hoàn tác. Điểm chạy mới khởi động giao diện cũ và cửa sổ Undo trong cùng một JVM; nút trên cửa sổ mới gọi API ở trên. Sau Undo, người dùng bấm Làm mới ở màn hình CRUD, hoặc người tích hợp cung cấp callback làm mới nếu đã giữ được Controller. Đây là phương án bàn giao, chưa tạo hai file này.

Cửa sổ Undo phải chạy cùng JVM và dùng cùng đối tượng UndoService với DAO. Chạy một chương trình Java Undo riêng sẽ không thấy lịch sử trong bộ nhớ của chương trình quản lý đang chạy. Không chỉnh sửa trực tiếp các file `.class`.

Đối chiếu lần khôi phục: `menu.java` khớp từng byte với bản sao trước thay đổi. Không chạy Maven/javac hoặc ghi trực tiếp file `.class`. Ngay sau khi khôi phục, 83 file biên dịch còn nguyên; sau đó Java Language Server của IDE tự biên dịch lại `LoginFrame$1.class`, `LoginFrame.class`, `MainFrame.class` và `mmenu.class` trong `target/classes` khoảng nửa giây sau khi lưu source. Vì vậy không thể khẳng định các file `.class` hoàn toàn không đổi trong cả lần khôi phục; cần tắt tự biên dịch của IDE nếu muốn giữ nguyên đầu ra biên dịch khi lưu source.

Phạm vi khôi phục lần này chỉ gồm `menu.java`. Các thay đổi transaction trước đó trong `CrudController.java`, `HoaDonController.java` và `ChiTietHoaDonController.java` vẫn còn; không có chỉnh sửa mới vào ba Controller trong lần khôi phục này.
