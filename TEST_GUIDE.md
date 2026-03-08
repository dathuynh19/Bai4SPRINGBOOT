# 🧪 Hướng Dẫn Test Nhanh

## Chuẩn Bị

1. **Build & Chạy ứng dụng:**

```bash
cd /Users/huynhducdat/Downloads/huynhducdatb4
./mvnw spring-boot:run
```

2. **Truy cập ứng dụng:**

```
http://localhost:8080
```

3. **Đăng nhập:**

- Username: `user`
- Password: `123456`

## Test 1: Áp Dụng Khuyến Mãi

### Bước 1: Thêm Sản Phẩm vào Giỏ

1. Vào trang `/books` hoặc home
2. Nhấn "Add to Cart" trên sản phẩm
3. Thêm 2-3 sản phẩm

### Bước 2: Kiểm Tra Giỏ Hàng

1. Vào `/cart`
2. Xem tổng tiền gốc (Subtotal)
3. Kiểm tra bảng "Order Summary"

### Bước 3: Áp Dụng Mã Khuyến Mãi

**Mã có sẵn:**

- `SAVE10` - Tiết kiệm 10% (tối thiểu 50)
- `SAVE20` - Tiết kiệm 20% (tối thiểu 100)
- `FLAT15` - Giảm 15 VND (tối thiểu 50)
- `WELCOME5` - Giảm 5% (không tối thiểu)

**Thực hiện:**

1. Nhập mã `SAVE10` vào ô "Enter promotion code"
2. Nhấn "Apply"
3. Xem thay đổi:
   - Dòng "Discount:" hiển thị số tiền giảm
   - Dòng "Final Total:" cập nhật
   - Thông báo "Promotion Applied!" xuất hiện

### Bước 4: Gỡ Khuyến Mãi

1. Nhấn "Remove Promotion" trong thông báo
2. Xem giá quay về bình thường

## Test 2: Thanh Toán

### Bước 1: Chuẩn Bị

1. Thêm sản phẩm vào giỏ
2. Áp dụng mã khuyến mãi (tuỳ chọn)
3. Vào `/cart`

### Bước 2: Chọn Phương Thức Thanh Toán

1. Chọn từ dropdown:
   - Credit Card
   - Debit Card
   - Bank Transfer
   - E-Wallet
2. Nhấn "Proceed to Payment"

### Bước 3: Xác Nhận Đơn Hàng

1. Xem chi tiết:
   - Order ID
   - Amount to Pay
   - Payment Method
   - Transaction ID
2. Nhấn "Confirm Payment"

### Bước 4: Xem Kết Quả

**Thành công (90% xác suất):**

- Chuyển đến trang "Payment Success"
- Hiển thị:
  - Transaction ID
  - Amount Paid
  - Payment Method
  - Date
  - Status: SUCCESS

**Thất bại (10% xác suất):**

- Chuyển đến trang "Payment Failed"
- Hiển thị lý do thất bại
- Hướng dẫn: Chọn phương thức khác hoặc thử lại

## Test 3: Quản Lý Khuyến Mãi (Admin)

### Bước 1: Xem Danh Sách

1. Vào `/promotions`
2. Xem tất cả khuyến mãi hoạt động
3. Kiểm tra các cột:
   - Code
   - Description
   - Discount Type
   - Discount Value
   - Min Order
   - Uses
   - Status

### Bước 2: Tạo Khuyến Mãi Mới

1. Nhấn "Add New Promotion"
2. Điền thông tin:
   - **Code**: `TEST50` (phải duy nhất)
   - **Description**: "Test 50% discount"
   - **Discount Type**: PERCENTAGE
   - **Discount Value**: 50
   - **Min Order Amount**: 100
   - **Max Uses**: 10 (hoặc để trống)
   - **Start Date**: Hôm nay
   - **End Date**: 30 ngày tới
   - **Active**: Checked
3. Nhấn "Create Promotion"
4. Kiểm tra: Mã mới xuất hiện trong danh sách

### Bước 3: Chỉnh Sửa Khuyến Mãi

1. Tìm khuyến mãi `TEST50`
2. Nhấn "Edit"
3. Thay đổi:
   - Description: "Updated test promotion"
   - Discount Value: 30
4. Nhấn "Update Promotion"
5. Quay lại danh sách, kiểm tra cập nhật

### Bước 4: Xem Chi Tiết

1. Nhấn "View" trên bất kì khuyến mãi
2. Xem thông tin chi tiết
3. Kiểm tra trạng thái "Valid" hoặc "Not Valid"

### Bước 5: Xóa Khuyến Mãi

1. Tìm khuyến mãi `TEST50`
2. Nhấn "Delete"
3. Xác nhận xóa
4. Kiểm tra: Mã biến mất

## Test 4: Trường Hợp Đặc Biệt

### Test Invalid Promotion

1. Vào `/cart` với tổng giá < 50
2. Thử áp dụng `SAVE10` (yêu cầu tối thiểu 50)
3. **Kết quả:** Khuyến mãi không được áp dụng

### Test Promotion Hết Lần Dùng

1. Vào `/promotions`
2. Tìm mã có `Max Uses: 10` và `Current Uses: 10`
3. Vào giỏ hàng, thử áp dụng
4. **Kết quả:** Không thể áp dụng (hết lần dùng)

### Test Multiple Payments

1. Thanh toán lần đầu → Success
2. Đăng xuất, đăng nhập lại
3. Thanh toán lần thứ hai với phương thức khác
4. Kiểm tra: Mỗi giao dịch có Transaction ID riêng

## 🐛 Kiểm Tra Lỗi

### Database Error

```
Lỗi: Bảng promotions/payments không tồn tại
Fix: Đảm bảo Spring Boot tự tạo tables (JPA)
```

### Khuyến Mãi Không Áp Dụng

```
Nguyên nhân có thể:
1. Mã không chính xác (phân biệt hoa/thường)
2. Khuyến mãi không hoạt động (isActive = false)
3. Đơn hàng < min_order_amount
4. Hết lần dùng (current_uses >= max_uses)
5. Ngoài thời gian áp dụng
```

### Thanh Toán Không Thành Công

```
Nguyên nhân:
1. Giỏ hàng trống
2. Người dùng chưa đăng nhập
3. Lỗi hệ thống (kiểm tra logs)
```

## 📊 Kiểm Tra Database

### SQL Queries để Test:

```sql
-- Kiểm tra khuyến mãi
SELECT * FROM promotions;

-- Kiểm tra thanh toán
SELECT * FROM payments;

-- Kiểm tra hóa đơn
SELECT * FROM invoices;

-- Kiểm tra chi tiết hóa đơn
SELECT * FROM item_invoice;

-- Kiểm tra người dùng
SELECT * FROM user;
```

## ✅ Checklist Test

- [ ] Thêm sản phẩm vào giỏ hàng
- [ ] Áp dụng mã khuyến mãi hợp lệ
- [ ] Xem tính toán giảm giá chính xác
- [ ] Gỡ mã khuyến mãi
- [ ] Chọn phương thức thanh toán
- [ ] Xác nhận thanh toán
- [ ] Xem kết quả thanh toán
- [ ] Tạo mã khuyến mãi mới
- [ ] Chỉnh sửa mã khuyến mãi
- [ ] Xóa mã khuyến mãi
- [ ] Test mã khuyến mãi đã xóa (không hoạt động)
- [ ] Kiểm tra Transaction ID duy nhất

## 🎯 Kết Quả Mong Đợi

Sau hoàn thành test, bạn sẽ:

- ✅ Thêm/sửa/xóa khuyến mãi
- ✅ Áp dụng khuyến mãi vào giỏ hàng
- ✅ Thực hiện thanh toán
- ✅ Xem chi tiết giao dịch
- ✅ Hiểu luồng hoạt động của hệ thống
