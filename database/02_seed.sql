-- Chạy sau 01_schema.sql để thêm dữ liệu mẫu một lần.
-- Nếu trùng khóa, lệnh sẽ báo lỗi và không tự ghi đè dữ liệu đã có.
USE QuanLyVatTu;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;


INSERT dbo.NHAN_VIEN (MaNV,TenNV,SDT,ChucVu,MaNQL) VALUES
('NV001',N'Nguyễn Văn An','0901234567',N'Quản lý',NULL);


INSERT dbo.NHAN_VIEN (MaNV,TenNV,SDT,ChucVu,MaNQL) VALUES
('NV002',N'Trần Thị Bình','0912345678',N'Bán hàng','NV001'),
('NV003',N'Lê Minh Cường','0923456789',N'Bán hàng','NV001');


INSERT dbo.KHACH_HANG (MaKH,TenKH,DiaChi,SDT) VALUES
('KH001',N'Công ty Xây dựng Minh Phát',N'Thành phố Hồ Chí Minh','0934567890'),
('KH002',N'Phạm Thị Dung',N'Đồng Nai','0945678901'),
('KH003',N'Võ Quốc Huy',N'Tây Ninh',NULL);


INSERT dbo.NHA_CUNG_CAP (MaNCC,TenNCC,DiaChi,SDT) VALUES
('NCC001',N'Công ty Vật liệu An Phú',N'Thành phố Hồ Chí Minh','02812345678'),
('NCC002',N'Công ty Thép Minh Long',N'Đồng Nai','02511234567');


INSERT dbo.VAT_TU (MaVT,TenVT,DonViTinh,GiaGoc,MaNCC) VALUES
('VT001',N'Xi măng',N'Bao',80000,'NCC001'),
('VT002',N'Gạch xây',N'Viên',1000,'NCC001'),
('VT003',N'Thép D10',N'Cây',110000,'NCC002'),
('VT004',N'Thép D12',N'Cây',150000,'NCC002');


INSERT dbo.HOA_DON (MaHD,NgayLap,MaNV,MaKH) VALUES
('HD001','20261001','NV002','KH001'),
('HD002','20261002','NV003','KH002');


INSERT dbo.CHI_TIET_HOA_DON (MaHD,MaVT,SoLuong,DonGia) VALUES
('HD001','VT001',10,95000),
('HD001','VT002',1000,1500),
('HD002','VT003',5,130000),
('HD002','VT004',2,175000);


-- Ghi sẵn tổng tiền cho dữ liệu mẫu.
-- Việc tính tổng khi chương trình chạy thuộc phần của thành viên phụ trách nghiệp vụ.
UPDATE dbo.HOA_DON SET TongTien = 2450000 WHERE MaHD = 'HD001';
UPDATE dbo.HOA_DON SET TongTien = 1000000 WHERE MaHD = 'HD002';
COMMIT;


-- Tổng tiền mong đợi: HD001 = 2450000.00; HD002 = 1000000.00.
SELECT * FROM dbo.HOA_DON ORDER BY MaHD;
GO
