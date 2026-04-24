# Bài tập 4 - Tối ưu hóa cập nhật giá hàng loạt

## Phần A - Phân tích I/O và đề xuất 2 giải pháp

### 1) Phân tích Input/Output

**Input từ Controller xuống Service**
- `categoryName` (String): tên danh mục cần giảm giá (ví dụ: `Laptop`).
- `discountPercentage` (BigDecimal): phần trăm giảm giá (ví dụ: `15`).

**Output từ Service trả về**
- Thành công: trả về object `BulkDiscountResult` gồm:
  - `categoryName`: tên danh mục đã xử lý.
  - `updatedCount`: số sản phẩm ACTIVE đã cập nhật giá.
- Thất bại: ném `BusinessException` với thông báo rõ ràng:
  - Bẫy 1: `% giảm giá` < 0 hoặc > 100.
  - Bẫy 2: không có sản phẩm nào đủ điều kiện cập nhật.

### 2) Đề xuất 2 giải pháp Spring Data JPA

**Giải pháp 1 - Load entity lên RAM rồi cập nhật**
- Dùng `findByCategoryAndStatus(...)` lấy toàn bộ sản phẩm ACTIVE.
- Duyệt `for` hoặc `stream` để set giá mới cho từng entity.
- Dùng `saveAll(...)` hoặc dựa vào Dirty Checking để ghi DB.

**Giải pháp 2 - JPQL bulk update trực tiếp DB**
- Dùng `@Modifying` + `@Query` (JPQL UPDATE) để cập nhật giá trực tiếp.
- Chỉ cập nhật theo điều kiện danh mục + trạng thái ACTIVE.
- Không cần load 50.000 entity vào bộ nhớ.

## Phần B - So sánh và lựa chọn

| Tiêu chí | Giải pháp 1 (load list + saveAll/dirty checking) | Giải pháp 2 (JPQL UPDATE trực tiếp) |
|---|---|---|
| RAM | Cao (giữ nhiều entity trong Persistence Context) | Thấp (không giữ nhiều entity) |
| Tốc độ / SQL | Chậm hơn, phát sinh rất nhiều câu lệnh hoặc xử lý entity nặng | Nhanh hơn, chủ yếu 1 câu UPDATE lớn |
| Rủi ro đồng bộ Persistence Context | Thấp hơn vì entity đang được quản lý trực tiếp | Cần chú ý clear/flush context sau bulk update |
| Phù hợp với 50.000 bản ghi | Không tối ưu | Tối ưu hơn |

**Lựa chọn chốt**: Chọn **Giải pháp 2 (JPQL bulk update)** vì phù hợp dữ liệu lớn 50.000 sản phẩm, giảm tải RAM và tăng tốc độ xử lý.

## Phần C - Thiết kế luồng logic Service (giải pháp đã chọn)

1. Nhận `categoryName` và `discountPercentage` từ Controller.
2. Kiểm tra `discountPercentage`:
   - Nếu null, âm, hoặc > 100 => ném `BusinessException` (chặn Bẫy 1).
3. Tìm danh mục theo `categoryName`:
   - Không tìm thấy => ném `BusinessException` (chặn Bẫy 2).
4. Đếm số sản phẩm ACTIVE của danh mục:
   - Nếu bằng 0 => ném `BusinessException` (chặn Bẫy 2).
5. Gọi JPQL bulk update để giảm giá cho sản phẩm ACTIVE.
6. Nếu `updatedRows` = 0 => ném `BusinessException`.
7. Trả về `BulkDiscountResult` cho Controller hiển thị thông báo thành công.