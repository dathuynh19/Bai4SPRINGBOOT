# 📋 Hướng Dẫn Tính Năng Mã Khuyến Mãi và Lịch Sử Giao Dịch

## 🎯 Tổng Quan

Tài liệu này hướng dẫn cách sử dụng hai tính năng mới:

1. **Quản lý Mã Khuyến Mãi** (cho Admin)
2. **Xem Lịch Sử Giao Dịch** (cho Người Dùng)

---

## 📱 I. Quản Lý Mã Khuyến Mãi (Admin)

### 1.1 Truy Cập Giao Diện Quản Lý

**Đường dẫn:** `/promotions/admin/list`

**Cách truy cập:**

- Đăng nhập với tài khoản Admin
- Trong navbar, chọn menu **"Quản lý"** → **"Mã khuyến mãi"**
- Hoặc truy cập trực tiếp qua URL: `http://localhost:8080/promotions/admin/list`

### 1.2 Danh Sách Mã Khuyến Mãi

Trang danh sách hiển thị:

- **Mã khuyến mãi:** Mã được khách hàng sử dụng
- **Mô tả:** Mô tả chi tiết về khuyến mãi
- **Kiểu chiết khấu:** Phần trăm (%) hoặc Cố định (₫)
- **Giá trị:** Giá trị chiết khấu
- **Số lần dùng:** Số lần đã sử dụng / Tối đa
- **Ngày bắt đầu/kết thúc:** Thời gian áp dụng khuyến mãi
- **Trạng thái:** Hoạt động / Ngừng hoạt động

### 1.3 Tạo Mã Khuyến Mãi Mới

**Bước 1:** Nhấp nút **"+ Tạo mã mới"**

**Bước 2:** Điền form tạo mã:

#### Thông tin cơ bản:

```
Mã khuyến mãi *          : VD: SUMMER2024 (bắt buộc)
Mô tả                    : Mô tả chi tiết khuyến mãi
```

#### Thông tin chiết khấu:

```
Kiểu chiết khấu *        : Chọn "Chiết khấu phần trăm" hoặc "Chiết khấu cố định"
Giá trị chiết khấu *     : Ví dụ: 10 (nếu phần trăm) hoặc 50000 (nếu cố định)
Giá trị đơn hàng tối thiểu: Đơn hàng tối thiểu để áp dụng khuyến mãi
```

#### Hạn chế sử dụng:

```
Số lần sử dụng tối đa     : Để trống nếu không giới hạn
Ngày bắt đầu             : Khi nào khuyến mãi bắt đầu
Ngày kết thúc            : Khi nào khuyến mãi kết thúc
Kích hoạt                : Tích chọn để kích hoạt ngay
```

**Bước 3:** Nhấp **"Tạo mã khuyến mãi"**

**Ví dụ:**

```
Mã khuyến mãi: SUMMER20
Mô tả: Giảm 20% cho mua sắm mùa hè
Kiểu chiết khấu: Chiết khấu phần trăm (%)
Giá trị: 20
Giá trị đơn hàng tối thiểu: 100000
Số lần sử dụng tối đa: Để trống (không giới hạn)
```

### 1.4 Chỉnh Sửa Mã Khuyến Mãi

**Bước 1:** Nhấp nút **"Chỉnh sửa"** (biểu tượng ✎)

**Bước 2:** Sửa các thông tin cần thiết

**Lưu ý:**

- Số lần sử dụng hiện tại sẽ được giữ nguyên
- Chỉ có thể chỉnh sửa thông tin, không thể reset số lần dùng

**Bước 3:** Nhấp **"Cập nhật"**

### 1.5 Kích Hoạt / Vô Hiệu Hóa Mã

- **Nút Play (▶):** Kích hoạt mã đang ngừng hoạt động
- **Nút Pause (⏸):** Vô hiệu hóa mã đang hoạt động

Khách hàng chỉ có thể sử dụng mã **đang hoạt động** và trong khoảng thời gian hợp lệ.

### 1.6 Xóa Mã Khuyến Mãi

Nhấp nút **"Xóa"** (biểu tượng 🗑️)

**Cảnh báo:** Hành động này không thể hoàn tác!

---

## 💳 II. Lịch Sử Giao Dịch (Người Dùng)

### 2.1 Truy Cập Giao Diện Lịch Sử Giao Dịch

**Đường dẫn:** `/transactions/history`

**Cách truy cập:**

- Đăng nhập với tài khoản người dùng
- Trong navbar, chọn **"Lịch sử giao dịch"**
- Hoặc truy cập trực tiếp qua URL: `http://localhost:8080/transactions/history`

**Lưu ý:** Chỉ người dùng đã đăng nhập mới có thể xem lịch sử của họ.

### 2.2 Thông Tin Tổng Quát

Trang hiển thị các thống kê:

- **Tổng giao dịch:** Số lượng giao dịch
- **Giao dịch thành công:** Số giao dịch hoàn thành
- **Đang xử lý:** Số giao dịch chưa hoàn thành
- **Tổng chi tiêu:** Tổng giá trị đã chi tiêu

### 2.3 Danh Sách Giao Dịch

Bảng liệt kê tất cả giao dịch của bạn:

| Cột                    | Nội dung                                       |
| ---------------------- | ---------------------------------------------- |
| Ngày giao dịch         | Thời gian thực hiện giao dịch                  |
| Mã đơn hàng            | ID của hóa đơn                                 |
| Số tiền                | Giá trị đơn hàng gốc                           |
| Chiết khấu             | Số tiền giảm (nếu có)                          |
| Mã khuyến mãi          | Mã được sử dụng (nếu có)                       |
| Phương thức thanh toán | Cách thanh toán                                |
| Trạng thái             | Hoàn thành / Đang xử lý / Thất bại / Hoàn tiền |
| Chi tiết               | Xem chi tiết giao dịch                         |

### 2.4 Lọc Giao Dịch Theo Trạng Thái

**Bước 1:** Chọn trạng thái từ dropdown:

- Tất cả trạng thái
- Hoàn thành
- Đang xử lý
- Thất bại
- Hoàn tiền

**Bước 2:** Nhấp nút **"Lọc"**

### 2.5 Xem Chi Tiết Giao Dịch

Nhấp nút **"Xem"** trên từng dòng để xem chi tiết:

**Thông tin chính:**

- Mã giao dịch
- Ngày giờ giao dịch
- Mã đơn hàng
- Phương thức thanh toán
- Mô tả

**Chi tiết thanh toán:**

- Tổng tiền gốc
- Chiết khấu (nếu có)
- Mã khuyến mãi sử dụng
- Thành tiền cuối cùng
- Trạng thái thanh toán

**Danh sách sản phẩm:**

- Tên sách
- Số lượng
- Giá tiền

---

## 🔐 III. Quản Lý Giao Dịch (Admin)

### 3.1 Truy Cập Danh Sách Giao Dịch

**Đường dẫn:** `/transactions/admin/all`

**Cách truy cập:**

- Đăng nhập với tài khoản Admin
- Trong navbar, chọn **"Quản lý"** → **"Giao dịch"**

### 3.2 Xem Tất Cả Giao Dịch

Admin có thể xem tất cả giao dịch trong hệ thống:

- Tổng số giao dịch
- Tổng doanh thu
- Giao dịch trung bình

### 3.3 Quản Lý Trạng Thái Giao Dịch

**Bước 1:** Nhấp **"Xem"** trên giao dịch

**Bước 2:** Thay đổi trạng thái:

- COMPLETED (Hoàn thành)
- PENDING (Đang xử lý)
- FAILED (Thất bại)
- REFUNDED (Hoàn tiền)

**Bước 3:** Nhấp **"Cập nhật"**

---

## 📊 IV. Entities (Cấu Trúc Dữ Liệu)

### Promotion (Mã Khuyến Mãi)

```java
@Entity
public class Promotion {
    Long id
    String code                  // Mã khuyến mãi
    String description           // Mô tả
    DiscountType discountType    // PERCENTAGE hoặc FIXED_AMOUNT
    Double discountValue         // Giá trị chiết khấu
    Double minOrderAmount        // Giá trị đơn hàng tối thiểu
    Integer maxUses             // Số lần sử dụng tối đa
    Integer currentUses         // Số lần đã sử dụng
    Date startDate              // Ngày bắt đầu
    Date endDate                // Ngày kết thúc
    Boolean isActive            // Kích hoạt/Vô hiệu hóa
}
```

### TransactionHistory (Lịch Sử Giao Dịch)

```java
@Entity
public class TransactionHistory {
    Long id
    User user                           // Người dùng
    Invoice invoice                     // Hóa đơn
    Date transactionDate                // Ngày giao dịch
    Double amount                       // Số tiền
    TransactionStatus status            // Trạng thái
    String paymentMethod                // Phương thức thanh toán
    String promotionCodeUsed            // Mã khuyến mãi sử dụng
    Double discountAmount               // Số tiền giảm
    String description                  // Mô tả
}
```

### TransactionStatus (Trạng Thái Giao Dịch)

```
COMPLETED   - Hoàn thành
PENDING     - Đang xử lý
FAILED      - Thất bại
REFUNDED    - Hoàn tiền
```

### Invoice (Cập Nhật)

```java
@Entity
public class Invoice {
    // Các field cũ...

    // Mới thêm:
    String promotionCode        // Mã khuyến mãi sử dụng
    Double discountAmount       // Số tiền giảm
    Double finalTotal           // Tổng tiền cuối cùng
    PaymentStatus paymentStatus // Trạng thái thanh toán
}
```

---

## 🔗 V. API Endpoints

### Promotion API (Admin)

```
GET    /promotions                    - Danh sách khuyến mãi công khai
GET    /promotions/{id}               - Chi tiết khuyến mãi
GET    /promotions/admin/list         - Danh sách tất cả (Admin)
GET    /promotions/admin/create       - Form tạo mới
POST   /promotions/admin/create       - Tạo mới
GET    /promotions/admin/edit/{id}    - Form chỉnh sửa
POST   /promotions/admin/edit/{id}    - Cập nhật
POST   /promotions/admin/delete/{id}  - Xóa
POST   /promotions/admin/activate/{id} - Kích hoạt
POST   /promotions/admin/deactivate/{id} - Vô hiệu hóa
```

### Transaction API (Người Dùng)

```
GET    /transactions/history          - Lịch sử giao dịch
GET    /transactions/history/detail/{id} - Chi tiết giao dịch
GET    /transactions/history/filter   - Lọc theo trạng thái
```

### Transaction API (Admin)

```
GET    /transactions/admin/all        - Danh sách tất cả
GET    /transactions/admin/detail/{id} - Chi tiết
POST   /transactions/admin/status/{id} - Cập nhật trạng thái
```

---

## 🎓 VI. Ví Dụ Thực Tế

### Ví Dụ 1: Tạo Khuyến Mãi Mùa Hè

```
Mã: SUMMER20
Mô tả: Giảm 20% cho tất cả đơn hàng
Kiểu: Phần trăm (%)
Giá trị: 20
Đơn tối thiểu: 100000 VND
Số lần: Không giới hạn
Bắt đầu: 01/06/2024
Kết thúc: 31/08/2024
```

### Ví Dụ 2: Khuyến Mãi Cố Định

```
Mã: FLAT50
Mô tả: Giảm 50000 VND cho đơn từ 500000 VND
Kiểu: Cố định
Giá trị: 50000 VND
Đơn tối thiểu: 500000 VND
Số lần: 100 lần
```

### Ví Dụ 3: Khuyến Mãi Chào Mừng

```
Mã: WELCOME
Mô tả: Giảm 10% cho lần mua đầu tiên
Kiểu: Phần trăm (%)
Giá trị: 10
Đơn tối thiểu: 0 VND
Số lần: 1 lần / người
```

---

## ❓ VII. Câu Hỏi Thường Gặp

### Q: Khách hàng sẽ sử dụng mã khuyến mãi ở đâu?

**A:** Trong giỏ hàng (Cart page), có ô nhập mã khuyến mãi để áp dụng.

### Q: Có thể sửa mã khuyến mãi sau khi tạo?

**A:** Có, nhưng số lần sử dụng hiện tại sẽ không bị reset.

### Q: Làm sao biết khách hàng đã sử dụng mã bao nhiêu lần?

**A:** Xem cột "Số lần dùng" trong danh sách khuyến mãi admin.

### Q: Khách hàng có thể xem được tất cả giao dịch của họ?

**A:** Có, họ chỉ có thể xem giao dịch của chính họ, không thể xem người khác.

### Q: Admin có thể thay đổi trạng thái giao dịch?

**A:** Có, admin có thể chuyển đổi giữa các trạng thái (Hoàn thành, Đang xử lý, Thất bại, Hoàn tiền).

### Q: Giao dịch nào hiển thị trong lịch sử?

**A:** Tất cả giao dịch thanh toán được tạo, không phân biệt trạng thái.

---

## 🚀 VIII. Lưu Ý Quan Trọng

1. **Bảo Mật:**
   - Chỉ Admin có thể quản lý khuyến mãi
   - Người dùng chỉ có thể xem lịch sử của họ

2. **Hiệu Lực Khuyến Mãi:**
   - Mã phải nằm trong thời gian hợp lệ (start_date → end_date)
   - Mã phải ở trạng thái "Hoạt động"
   - Số lần sử dụng phải không vượt quá giới hạn
   - Giá trị đơn hàng phải ≥ mức tối thiểu

3. **Tính Toán Chiết Khấu:**
   - Chiết khấu phần trăm: `discount = amount × (value/100)`
   - Chiết khấu cố định: `discount = min(value, amount)`

4. **Cơ Sở Dữ Liệu:**
   - Tất cả giao dịch được lưu lại để theo dõi
   - Không thể xóa giao dịch, chỉ có thể thay đổi trạng thái

---

**Phiên bản:** 1.0  
**Cập nhật:** 04/02/2026  
**Tác giả:** Development Team
