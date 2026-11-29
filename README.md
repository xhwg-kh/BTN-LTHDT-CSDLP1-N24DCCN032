# BTN-LTHĐT-CSDLP1-N24DCCN032
# Quản lý vật tư

Ứng dụng quản lý vật tư được xây dựng bằng **Java Swing/AWT**, sử dụng **Microsoft SQL Server** để lưu dữ liệu. Đây là đồ án dùng chung cho hai môn **Cơ sở dữ liệu** và **Lập trình hướng đối tượng**.

Hệ thống quản lý nhân viên, khách hàng, nhà cung cấp, vật tư, hóa đơn và chi tiết hóa đơn; hỗ trợ tìm kiếm, lọc thời gian, thống kê, trao đổi dữ liệu CSV và hoàn tác thao tác.

## 1. Chức năng hiện có

Các chức năng dưới đây đã có mã xử lý trong bản dự án này:

| Chức năng | Cách hoạt động |
|---|---|
| Quản lý dữ liệu | Thêm, sửa, xóa, tìm kiếm và làm mới thông tin qua các màn hình quản lý. |
| Hóa đơn và chi tiết | Chọn hóa đơn để thao tác chi tiết; Controller cập nhật tổng tiền khi thêm/sửa/xóa chi tiết trên giao diện. |
| Lọc hóa đơn theo ngày | Nhập từ ngày và đến ngày; lấy cả hai ngày biên, hoặc bỏ lọc để xem toàn bộ. |
| Top 10 và doanh thu | Truy vấn dữ liệu thật qua `BaoCaoDao`; có bộ lọc thời gian và xuất báo cáo CSV. |
| Nhập CSV | Chọn một trong sáu loại dữ liệu; kiểm tra tệp rồi nhập toàn bộ trong một giao dịch. |
| Xuất CSV | Xuất dữ liệu của từng bảng, Top 10 hoặc doanh thu theo ngày ra tệp. |
| Save Data / Ctrl+S | Hiển thị thông báo dữ liệu CRUD đã được lưu và chuyển sang màn hình File để xuất bản sao CSV. |
| Undo / Ctrl+Z | Xác nhận hoàn tác thao tác ghi gần nhất, sau đó tải lại các màn hình và báo cáo. |
| Đăng nhập và điều hướng | Đăng nhập mẫu, chọn danh mục, Next, Back, đăng xuất và xem hướng dẫn. |

**Thêm/Sửa/Xóa ghi vào CSDL ngay khi thao tác thành công.** Không cần bấm Save Data để xác nhận các thay đổi này. Tệp CSV chỉ được tạo sau khi chọn chức năng xuất và nơi lưu.

Bản hiện tại hỗ trợ xuất **CSV**; chưa có chức năng xuất **PDF**.

## 2. Công nghệ và yêu cầu

- JDK có `java` và `javac`; `pom.xml` đặt mục tiêu biên dịch Java 8 bằng `maven.compiler.release=8`.
- Maven để tải thư viện, biên dịch và chạy kiểm thử.
- Microsoft SQL Server đang chạy; dùng SSMS hoặc `sqlcmd` để tạo CSDL.
- JDBC driver `mssql-jdbc:13.2.0.jre8`; JUnit 4 dùng cho kiểm thử.
- Có thể sử dụng VS Code, IntelliJ IDEA hoặc IDE hỗ trợ dự án Maven.

Kiểm tra công cụ trong terminal:

```powershell
java -version
javac -version
mvn -version
```

Các lệnh bên dưới được chạy tại **thư mục chứa `pom.xml`**. Maven có thể cần mạng để tải thư viện trong lần đầu.

## 3. Cài đặt và chạy chương trình

### Bước 1: Chuẩn bị CSDL

Mở SSMS, kết nối SQL Server bằng tài khoản có quyền tạo CSDL/bảng, rồi chạy lần lượt:

1. [database/01_schema.sql](database/01_schema.sql): tạo `QuanLyVatTu`, sáu bảng, khóa và ràng buộc.
2. [database/02_seed.sql](database/02_seed.sql): nạp dữ liệu mẫu.

Hai script dành cho cài mới. Nếu máy đã có CSDL và dữ liệu của dự án, sử dụng lại cấu hình đó; chạy lại script có thể gặp lỗi bảng hoặc khóa đã tồn tại. `GO` là dấu phân lô của SSMS/sqlcmd, không gửi nguyên script chứa `GO` qua JDBC.

Tài khoản SQL dùng cho ứng dụng cần quyền đọc, thêm, sửa và xóa trên sáu bảng của `QuanLyVatTu`.

### Bước 2: Cấu hình kết nối SQL Server

Nếu chưa có cấu hình riêng, tạo từ tệp mẫu:

```powershell
New-Item -ItemType Directory -Path ./config -Force | Out-Null
if (-not (Test-Path ./config/database.properties)) {
    Copy-Item ./src/main/resources/database.properties ./config/database.properties
}
```

Sửa `config/database.properties` theo máy của bạn:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=QuanLyVatTu;encrypt=true;trustServerCertificate=false;loginTimeout=10
db.user=YOUR_SQL_USER
db.password=YOUR_SQL_PASSWORD
```

Thay hostname, cổng, tài khoản và mật khẩu bằng thông tin thực tế. Với SQL Server local dùng chứng chỉ tự ký, có thể đổi `trustServerCertificate=true` để chạy thử; khi có chứng chỉ hợp lệ, giữ xác minh chứng chỉ.

`DBConnection` ưu tiên cấu hình theo thứ tự:

1. Biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD`.
2. Tệp cục bộ `config/database.properties`.
3. Tệp mặc định `src/main/resources/database.properties`.

Tệp cấu hình cục bộ đã được khai báo trong `.gitignore`. Giữ mật khẩu thật trong cấu hình riêng; tài khoản đăng nhập giao diện ở bước dưới là tài khoản khác với tài khoản SQL Server.

### Bước 3: Biên dịch và khởi động

**Chạy bằng IDE:** mở thư mục chứa `pom.xml`, nạp dự án Maven, rồi chạy hàm `main` của lớp `vn.quanlyvattu.mmenu` trong [menu.java](src/main/java/vn/quanlyvattu/menu.java). Đặt working directory là thư mục gốc dự án để đọc đúng cấu hình cục bộ.

**Chạy bằng PowerShell trên Windows:**

```powershell
mvn compile dependency:copy-dependencies '-DincludeScope=runtime'
java -cp 'target/classes;target/dependency/*' vn.quanlyvattu.mmenu
```

Lệnh Maven biên dịch mã nguồn, sao chép tài nguyên và chuẩn bị thư viện chạy trong `target/dependency`. Chạy lại lệnh này sau khi thay đổi mã nguồn hoặc thư viện.

### Bước 4: Đăng nhập

Tài khoản trình diễn hiện được khai báo trong `LoginFrame`:

| Thông tin | Giá trị mẫu |
|---|---|
| MSSV | `N24DCCN073` |
| Mật khẩu | `123456` |

Nhấn **OK - Vào Hệ Thống** hoặc Enter. Màn hình có tùy chọn hiện/ẩn mật khẩu. Đây là đăng nhập mẫu của ứng dụng, chưa phải cơ chế quản lý tài khoản và phân quyền trong CSDL.

## 4. Hướng dẫn sử dụng

### Điều hướng

Chọn mục ở danh sách bên trái rồi bấm **Next >>** để mở. **<< Back** quay về màn hình chào mừng; **Cancel** hoặc **Đăng xuất** quay lại màn hình đăng nhập. Menu **Help** chứa hướng dẫn và thông tin nhóm.

### Thêm, sửa, xóa và tìm kiếm

1. Mở màn hình quản lý Vật tư, Nhân viên, Khách hàng hoặc Nhà cung cấp.
2. Nhập các trường trên form, gồm mã định danh do người dùng tự đặt, rồi bấm **Thêm**.
3. Muốn sửa, chọn dòng trong bảng, chỉnh thông tin và bấm **Sửa**; khóa chính của dòng đang sửa được giữ nguyên.
4. Muốn xóa, chọn dòng, bấm **Xóa** và xác nhận. Bản ghi đang được tham chiếu có thể bị từ chối bởi khóa ngoại.
5. Nhập từ khóa để **Tìm kiếm**; dùng **Làm mới** để nạp lại danh sách hoặc **Xóa trắng form** để nhập bản ghi khác.

Các mã liên kết như `MaNCC`, `MaNV`, `MaKH` phải tồn tại. Sau khi thao tác thành công, dữ liệu đã được ghi vào SQL Server.

### Hóa đơn và chi tiết

- Tạo hóa đơn với mã hóa đơn, ngày lập, mã nhân viên và mã khách hàng.
- Chọn hóa đơn ở bảng trên trước khi thêm/sửa/xóa chi tiết ở bảng dưới.
- Nhập mã vật tư, số lượng nguyên dương và đơn giá không âm; tổng tiền được Controller tính lại sau khi chi tiết thay đổi.
- Khi xóa hóa đơn qua màn hình này, Controller xử lý chi tiết và hóa đơn trong một giao dịch, có thể Undo cùng nhau.
- Để lọc hóa đơn, nhập đủ hai ô ngày và bấm **Lọc theo ngày**. Bấm **Bỏ lọc**, hoặc để cả hai ô trống rồi lọc để xem tất cả.

Ngày trên giao diện dùng **`dd/MM/yyyy`**, ví dụ `01/10/2026`; tiền dùng dấu chấm thập phân, ví dụ `95000.50`, không có dấu phân cách hàng nghìn. Nên nhập tiền với tối đa hai chữ số thập phân.

### Top 10 và doanh thu

Mở **Top 10 vật tư xuất nhiều** để xem bảng xếp hạng và thống kê doanh thu theo ngày. Nhập khoảng ngày, bấm **Lọc theo thời gian**, hoặc bấm **Xem tất cả**. Dùng **Xuất Top 10 (CSV)** hoặc **Xuất doanh thu theo ngày (CSV)** để chọn tệp lưu theo khoảng đang áp dụng.

Top 10 xếp theo tổng số lượng giảm dần, bằng nhau thì tăng dần mã vật tư. Doanh thu tính từ `SoLuong × DonGia` trong chi tiết; không dựa vào `TongTien` lưu sẵn. Số hóa đơn được đếm một lần dù có nhiều chi tiết; hóa đơn chưa có chi tiết có doanh thu bằng 0.

### Đọc và xuất dữ liệu file

Mở **Đọc/Ghi dữ liệu File**, chọn loại dữ liệu trong danh sách:

- **Đọc dữ liệu từ file CSV vào hệ thống...**: chọn tệp đúng loại để nhập. Dịch vụ chỉ thêm mới; lỗi bất kỳ bản ghi nào sẽ hủy cả lần nhập. Tệp chỉ có tiêu đề không tạo dữ liệu hoặc bước Undo.
- **Xuất dữ liệu ra file CSV...**: chọn tên và nơi lưu để xuất toàn bộ dữ liệu của loại đang chọn. Nếu tệp đã tồn tại, ứng dụng hỏi xác nhận ghi đè.

Khung nhật ký hiển thị kết quả hoặc lỗi. Xuất CSV chỉ ghi tệp, không thay đổi dữ liệu CSDL và không tạo bước Undo. Xuất rồi nhập lại vào cùng CSDL có thể gặp trùng khóa; chức năng nhập không tự ghi đè bản ghi cũ.

### Save Data và Undo

- **File > Save Data / Ctrl+S**: nhắc dữ liệu CRUD đã lưu và mở màn hình File. Muốn tạo bản sao, tiếp tục chọn loại dữ liệu và xuất CSV.
- **Edit > Undo / Ctrl+Z**: hiển thị thao tác gần nhất để xác nhận, khôi phục dữ liệu và tải lại các màn hình. Nếu lịch sử rỗng, ứng dụng thông báo không có thao tác để hoàn tác.
- Undo hỗ trợ thêm/sửa/xóa và toàn bộ một lần nhập CSV; giữ tối đa **100 bước trong RAM**, mất khi đóng chương trình và chưa có Redo.
- Nếu dữ liệu đã bị thay đổi bên ngoài hoặc khóa ngoại ngăn hoàn tác, ứng dụng báo lỗi và giữ bước Undo trong lịch sử. Undo dữ liệu không xóa hoặc khôi phục tệp CSV đã xuất trên ổ đĩa.

## 5. Định dạng CSV và dữ liệu mẫu

Các tệp trong [examples/csv/](examples/csv/) dùng UTF-8, có dòng tiêu đề và dấu phẩy phân cách. Hỗ trợ BOM, trường có dấu phẩy/xuống dòng trong ngoặc kép và `""` cho ký tự ngoặc kép. Tên cột không phân biệt hoa/thường và có thể đổi thứ tự, nhưng phải đủ cột, không trùng hoặc thêm cột.

| Loại dữ liệu | Các cột tiêu đề |
|---|---|
| Nhân viên | `MaNV,TenNV,SDT,ChucVu,MaNQL` |
| Khách hàng | `MaKH,TenKH,DiaChi,SDT` |
| Nhà cung cấp | `MaNCC,TenNCC,DiaChi,SDT` |
| Vật tư | `MaVT,TenVT,DonViTinh,GiaGoc,MaNCC` |
| Hóa đơn | `MaHD,NgayLap,TongTien,MaNV,MaKH` |
| Chi tiết hóa đơn | `MaHD,MaVT,SoLuong,DonGia` |

Ngày trong CSV dùng **`yyyy-MM-dd`**, ví dụ `2026-10-01`; tiền không âm, biểu diễn chính xác được bằng `DECIMAL(18,2)`; số lượng là số nguyên dương. Trường cho phép NULL có thể để trống.

Thứ tự nhập đề xuất: **nhân viên → khách hàng → nhà cung cấp → vật tư → hóa đơn → chi tiết**. Trong dữ liệu nhân viên, người quản lý phải tồn tại trước nhân viên phụ thuộc. Mã trong các tệp mẫu có hậu tố `CSV01`; nhập lại có thể trùng khóa.

**Nhập CSV hoặc gọi DAO chi tiết trực tiếp chưa tự tính lại `TongTien`.** Quy tắc tự tính hiện nằm trong Controller chi tiết. Khi xây dựng luồng nhập khác, cần tính tổng và lưu cùng giao dịch nếu muốn dữ liệu nhất quán và Undo theo nhóm.

## 6. Cấu trúc dự án

```text
database/                         Schema và dữ liệu SQL mẫu
config/database.properties        Cấu hình kết nối riêng trên máy
src/main/java/vn/quanlyvattu/
  model/                          6 POJO và 2 lớp kết quả thống kê
  dao/                            CRUD, lọc ngày, báo cáo, JDBC dùng chung
  config/DBConnection.java         Đọc cấu hình và mở kết nối SQL Server
  controller/                     Sự kiện CRUD, hóa đơn, báo cáo, nhập/xuất file
  view/                           Form, bảng, báo cáo và hộp thoại chọn file
  io/                             Đọc và ghi CSV
  service/                        Nhập/xuất dữ liệu, transaction và Undo
  menu.java                       Đăng nhập, menu và điều hướng ứng dụng
src/main/resources/               Cấu hình mặc định được đóng gói khi build
src/test/java/                    Các bộ kiểm thử tự động
examples/csv/                     6 tệp CSV mẫu
scripts/Test-DataLayer.ps1         Chạy kiểm thử trên SQL Server tạm
pom.xml                          Thư viện và cấu hình Maven
```

Mô hình dữ liệu gồm `NHAN_VIEN`, `KHACH_HANG`, `NHA_CUNG_CAP`, `VAT_TU`, `HOA_DON` và `CHI_TIET_HOA_DON`. Chi tiết dùng khóa ghép `(MaHD, MaVT)`; `MaNQL` là khóa ngoại tự tham chiếu. Schema không cấu hình xóa dây chuyền; chưa có bảng tồn kho hoặc phiếu nhập kho riêng.

Dữ liệu SQL mẫu có 3 nhân viên, 3 khách hàng, 2 nhà cung cấp, 4 vật tư, 2 hóa đơn và 4 dòng chi tiết. Tổng mẫu: `HD001 = 2450000.00`, `HD002 = 1000000.00`.

## 7. Kiểm thử

Chạy các bộ kiểm thử đã có:

```powershell
mvn test
```

Khi chưa có `QLVT_TEST_DB_URL`, bộ SQL integration sẽ bỏ qua; kiểm thử CSV và khoảng ngày/Undo rỗng vẫn chạy. Để chạy trên CSDL tạm:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File ./scripts/Test-DataLayer.ps1
```

Script cần `sqlcmd`, tài khoản Windows có quyền tạo/xóa CSDL và SQL login ứng dụng đã được cấu hình. Script tạo CSDL có tiền tố `QuanLyVatTu_Test_`, cấp quyền cho login, chạy kiểm thử rồi dọn CSDL tạm. Có thể truyền `-Server` và `-JdbcAddress` nếu dùng máy hoặc cổng khác.

Các ca integration xóa/nạp dữ liệu trong CSDL kiểm thử trước mỗi ca; chỉ dùng CSDL dành riêng cho kiểm thử. Kết quả các bộ test dữ liệu không thay thế việc kiểm thử thao tác giao diện, nhập/xuất file và phím tắt bằng tay.

## 8. Lỗi thường gặp

| Hiện tượng | Cách kiểm tra |
|---|---|
| Không nhận lệnh `java`, `javac` hoặc `mvn` | Kiểm tra JDK, Maven và biến `PATH`; mở lại terminal sau khi cấu hình. |
| Không tìm thấy `vn.quanlyvattu.mmenu` | Chạy tại thư mục chứa `pom.xml`, biên dịch trước và dùng đúng classpath như hướng dẫn. |
| Thiếu JDBC driver | Chạy lại lệnh chuẩn bị thư viện Maven; bảo đảm `target/dependency/*` có trong classpath. |
| Không kết nối được SQL Server | Kiểm tra dịch vụ SQL Server, TCP/IP, hostname/cổng và tên CSDL trong `db.url`. |
| Login failed khi mở dữ liệu | Kiểm tra SQL login, mật khẩu, quyền trên `QuanLyVatTu` và các biến môi trường đang ghi đè cấu hình. |
| Lỗi chứng chỉ TLS | Kiểm tra chứng chỉ; với máy thử local có thể dùng `trustServerCertificate=true` như mục cấu hình. |
| Trùng khóa hoặc lỗi khóa ngoại | Dùng mã mới; tạo bản ghi được tham chiếu trước; kiểm tra dữ liệu phụ thuộc trước khi xóa. |
| Lỗi ngày hoặc tệp CSV | Giao diện dùng `dd/MM/yyyy`, CSV dùng `yyyy-MM-dd`; kiểm tra tiêu đề, định dạng và bản ghi được báo lỗi. |

## 9. Tài liệu và hướng phát triển

- [Hướng dẫn DAO và dịch vụ dữ liệu](HUONG_DAN_DAO_MO_RONG.md): API, transaction, quy tắc CSV và Undo. Một số ghi chú bàn giao trong tài liệu này còn mô tả thời điểm trước khi tích hợp; cách sử dụng giao diện hiện tại được trình bày trong README này.
- [Phân công.docx](<Phân công.docx>): phân công trách nhiệm các thành viên.
- [Lược đồ CSDL](<Lược đồ CSDL quan hệ đồ án vật tư (1).docx>): tài liệu thiết kế dữ liệu của nhóm.

Các hướng cần phát triển thêm gồm xuất PDF, quản lý tài khoản/phân quyền thực tế, lịch sử Undo bền vững/Redo và quản lý tồn kho nếu mở rộng nghiệp vụ.
