# Tính Năng Khuyến Mãi và Thanh Toán - Hướng Dẫn Sử Dụng

## 📋 Các Tính Năng Được Thêm

### 1. **Quản Lý Khuyến Mãi (Promotion)**

#### Entity: `Promotion`

- **Mã Khuyến Mãi (code)**: Mã duy nhất để áp dụng khuyến mãi
- **Mô Tả (description)**: Mô tả chi tiết về khuyến mãi
- **Kiểu Giảm Giá (discountType)**:
  - `PERCENTAGE`: Giảm theo phần trăm (%)
  - `FIXED_AMOUNT`: Giảm số tiền cố định
- **Giá Trị Giảm (discountValue)**: Mức giảm (%, VND)
- **Đơn Hàng Tối Thiểu (minOrderAmount)**: Điều kiện áp dụng tối thiểu
- **Số Lần Sử Dụng Tối Đa (maxUses)**: NULL = Không giới hạn
- **Ngày Bắt Đầu (startDate)**: Thời gian bắt đầu khuyến mãi
- **Ngày Kết Thúc (endDate)**: Thời gian kết thúc khuyến mãi
- **Trạng Thái (isActive)**: Kích hoạt/Vô hiệu hóa khuyến mãi

#### Các Endpoint:

```
GET  /promotions                    - Danh sách khuyến mãi hoạt động
GET  /promotions/{id}               - Chi tiết khuyến mãi
GET  /promotions/admin/create       - Form tạo khuyến mãi
POST /promotions/admin/create       - Tạo khuyến mãi mới
GET  /promotions/admin/edit/{id}    - Form chỉnh sửa khuyến mãi
POST /promotions/admin/edit/{id}    - Cập nhật khuyến mãi
POST /promotions/admin/delete/{id}  - Xóa khuyến mãi
```

### 2. **Giỏ Hàng Cập Nhật**

#### Tính Năng Mới:

- **Áp Dụng Mã Khuyến Mãi**: Thêm mã khuyến mãi để giảm giá
- **Xem Tính Toán Giảm Giá**:
  - Tiền gốc (Subtotal)
  - Tiền giảm (Discount)
  - Tổng cộng cuối cùng (Final Total)
- **Gỡ Khuyến Mãi**: Hủy mã khuyến mãi đã áp dụng

#### Các Endpoint Giỏ Hàng:

```
GET    /cart                        - Xem giỏ hàng
POST   /cart/applyPromotion         - Áp dụng mã khuyến mãi
GET    /cart/removePromotion        - Gỡ khuyến mãi
GET    /cart/removeFromCart/{id}    - Xóa sản phẩm khỏi giỏ
GET    /cart/updateCart/{id}/{qty}  - Cập nhật số lượng
GET    /cart/checkout               - Thanh toán (deprecated)
POST   /cart/payment                - Xử lý thanh toán
POST   /cart/confirmPayment/{id}    - Xác nhận thanh toán
GET    /cart/clearCart              - Xóa tất cả giỏ hàng
```

### 3. **Hệ Thống Thanh Toán (Payment)**

#### Entity: `Payment`

- **ID Giao Dịch (transactionId)**: Mã giao dịch duy nhất
- **Số Tiền (amount)**: Số tiền thanh toán
- **Phương Thức Thanh Toán (paymentMethod)**:
  - `CREDIT_CARD`: Thẻ tín dụng
  - `DEBIT_CARD`: Thẻ ghi nợ
  - `BANK_TRANSFER`: Chuyển khoản ngân hàng
  - `E_WALLET`: Ví điện tử
  - `CASH`: Tiền mặt
- **Trạng Thái (status)**:
  - `PENDING`: Đang chờ xử lý
  - `SUCCESS`: Thành công
  - `FAILED`: Thất bại
  - `CANCELLED`: Đã hủy
  - `REFUNDED`: Đã hoàn tiền
- **Ngày Thanh Toán (paymentDate)**: Thời gian thanh toán
- **Mô Tả (description)**: Thông tin chi tiết
- **Liên Kết**: Kết nối với Invoice và User

## 🔄 Luồng Thanh Toán

1. **Người Dùng Chọn Phương Thức Thanh Toán**
   - Chọn: Credit Card, Debit Card, Bank Transfer, E-Wallet

2. **Tạo Hóa Đơn (Invoice)**
   - Tính tổng tiền cuối cùng (bao gồm giảm giá)
   - Lưu các chi tiết hóa đơn

3. **Tạo Bản Ghi Thanh Toán**
   - Tạo Payment record với trạng thái PENDING
   - Tạo Transaction ID duy nhất

4. **Xác Nhận Thanh Toán**
   - Mô phỏng xử lý thanh toán (90% thành công)
   - Cập nhật trạng thái thành SUCCESS hoặc FAILED

5. **Hiển Thị Kết Quả**
   - Thành công: Hiển thị chi tiết giao dịch
   - Thất bại: Hướng dẫn thử lại

## 📝 Dữ Liệu Mẫu

### Khuyến Mãi Sẵn Có:

| Mã       | Mô Tả                             | Kiểu | Giá Trị | Tối Thiểu |
| -------- | --------------------------------- | ---- | ------- | --------- |
| SAVE10   | Tiết kiệm 10% cho đơn hàng > 50   | %    | 10      | 50        |
| SAVE20   | Tiết kiệm 20% cho đơn hàng > 100  | %    | 20      | 100       |
| FLAT15   | Giảm 15 VND (tối đa 100 lần dùng) | VND  | 15      | 50        |
| WELCOME5 | Chào mừng giảm 5%                 | %    | 5       | 0         |

### Tài Khoản Test:

- **Username**: user
- **Password**: 123456

## 🛠️ Kiến Trúc Kỹ Thuật

### Services:

- **PromotionService**: Quản lý khuyến mãi, tính toán giảm giá
- **PaymentService**: Quản lý thanh toán, xử lý giao dịch
- **CartService**: Cập nhật thêm logic khuyến mãi

### Repositories:

- **IPromotionRepository**: CRUD khuyến mãi
- **IPaymentRepository**: CRUD thanh toán

### Controllers:

- **CartController**: Xử lý giỏ hàng, áp dụng khuyến mãi, thanh toán
- **PromotionController**: Quản lý danh sách khuyến mãi

### Templates:

- **cart.html**: Cập nhật với form áp dụng khuyến mãi, chọn phương thức thanh toán
- **payment-confirmation.html**: Xác nhận trước thanh toán
- **payment-success.html**: Thông báo thanh toán thành công
- **payment-failed.html**: Thông báo thanh toán thất bại
- **promotion/list.html**: Danh sách khuyến mãi
- **promotion/create.html**: Form tạo khuyến mãi
- **promotion/edit.html**: Form chỉnh sửa khuyến mãi
- **promotion/detail.html**: Chi tiết khuyến mãi

## 📊 Database Schema

### Bảng PROMOTIONS

```sql
CREATE TABLE promotions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(50) UNIQUE NOT NULL,
  description TEXT,
  discount_type VARCHAR(20),
  discount_value DOUBLE,
  min_order_amount DOUBLE DEFAULT 0,
  max_uses INT,
  current_uses INT DEFAULT 0,
  start_date DATETIME,
  end_date DATETIME,
  is_active BOOLEAN DEFAULT true
);
```

### Bảng PAYMENTS

```sql
CREATE TABLE payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
  amount DOUBLE NOT NULL,
  payment_method VARCHAR(30),
  status VARCHAR(20),
  transaction_id VARCHAR(100) UNIQUE,
  invoice_id BIGINT,
  user_id BIGINT,
  description TEXT,
  FOREIGN KEY (invoice_id) REFERENCES invoices(id),
  FOREIGN KEY (user_id) REFERENCES user(id)
);
```

## 🎯 Cách Sử Dụng

### 1. Áp Dụng Mã Khuyến Mãi:

```
1. Vào giỏ hàng (/cart)
2. Nhập mã khuyến mãi (VD: SAVE10)
3. Nhấn "Apply"
4. Xem giảm giá được tính tự động
```

### 2. Thanh Toán:

```
1. Chọn phương thức thanh toán (Credit Card, Bank Transfer, v.v.)
2. Nhấn "Proceed to Payment"
3. Xem chi tiết đơn hàng
4. Nhấn "Confirm Payment"
5. Xem kết quả (Success/Failed)
```

### 3. Quản Lý Khuyến Mãi (Admin):

```
1. Vào /promotions
2. Nhấn "Add New Promotion"
3. Nhập thông tin khuyến mãi
4. Chọn ngày bắt đầu/kết thúc
5. Chọn trạng thái Active/Inactive
```

## ⚠️ Lưu Ý

- Khuyến mãi chỉ hoạt động nếu **isActive = true**
- Khuyến mãi chỉ áp dụng nếu đơn hàng >= minOrderAmount
- Nếu maxUses đạt tối đa, khuyến mãi không thể sử dụng
- Thanh toán mô phỏng có 90% xác suất thành công
- Mỗi giao dịch có Transaction ID duy nhất
