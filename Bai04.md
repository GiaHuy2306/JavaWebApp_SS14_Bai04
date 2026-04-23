## Phần 1 – Phân tích và đề xuất

### 1. Phân tích I/O

**Dữ liệu vào:**
- Mã sản phẩm (productId)
- Số lượng (quantity)
- Thời điểm thêm vào giỏ
- Trạng thái đơn hàng (pending, paid, cancelled)

**Kết quả mong đợi:**
- Khi checkout: giữ tạm số lượng trong kho
- Nếu thanh toán thành công: trừ kho vĩnh viễn
- Nếu hết thời gian hoặc hủy: hoàn lại số lượng vào kho
- Không xảy ra mất dữ liệu hoặc sai lệch tồn kho

---

### 2. Đề xuất giải pháp

#### Giải pháp 1: Transaction + trạng thái đơn hàng tạm (Pending)
- Khi checkout: tạo đơn với trạng thái pending và trừ tạm kho
- Không giữ transaction lâu, chỉ xử lý nhanh rồi commit
- Sau 15 phút nếu chưa thanh toán thì cần cơ chế khác để hoàn kho

---

#### Giải pháp 2: Scheduled Task (nên dùng)
- Khi checkout: trừ tạm kho và lưu thời gian hết hạn
- Một tiến trình chạy định kỳ sẽ:
    - Quét các đơn pending đã quá 15 phút
    - Hoàn lại số lượng vào kho
    - Cập nhật trạng thái đơn thành cancelled

Ưu điểm:
- Không giữ transaction lâu
- Tránh deadlock
- Phù hợp hệ thống nhiều người dùng

---

## Phần 2 – So sánh và lựa chọn

### So sánh

**Giải pháp 1: Transaction + Pending**
- Tốc độ xử lý: nhanh trong từng request
- Độ an toàn dữ liệu: phụ thuộc xử lý bổ sung
- Tài nguyên: thấp
- Bảo trì: đơn giản nhưng thiếu hoàn chỉnh

**Giải pháp 2: Scheduled Task**
- Tốc độ xử lý: ổn định, không bị block
- Độ an toàn dữ liệu: cao, xử lý được trường hợp timeout
- Tài nguyên: tốn thêm cho tiến trình chạy nền
- Bảo trì: phức tạp hơn nhưng rõ ràng

---

### Lựa chọn

Chọn giải pháp Scheduled Task vì:
- Không gây transaction kéo dài
- Xử lý tốt trường hợp hết thời gian
- Phù hợp hệ thống thương mại điện tử có nhiều truy cập

---

## Phần 3 – Thiết kế và triển khai

### 1. Các bước xử lý

**Khi checkout:**
1. Bắt đầu transaction
2. Kiểm tra tồn kho
3. Nếu đủ:
    - Trừ tạm kho
    - Tạo đơn với trạng thái pending và thời gian hết hạn
4. Commit transaction

---

**Scheduled Task chạy định kỳ:**
1. Bắt đầu transaction
2. Lấy danh sách đơn pending đã quá hạn
3. Với từng đơn:
    - Kiểm tra sản phẩm còn tồn tại
    - Nếu còn:
        - Hoàn lại số lượng vào kho
    - Cập nhật trạng thái đơn thành cancelled
4. Commit transaction  