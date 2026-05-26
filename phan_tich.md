Dưới đây là bài làm đầy đủ cho bài **“Kiểm thử nghiệp vụ quản lý tồn kho sản phẩm”**.

---

# Phần 1: Phân tích logic

## Quy tắc nghiệp vụ

Hệ thống quản lý tồn kho cần đảm bảo:

```text
1. Không cho phép số lượng tồn kho xuống dưới 0.
2. Sản phẩm phải tồn tại trong hệ thống mới được cập nhật.
3. Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu.
```

---

## Phân tích lỗi trong phương thức `updateStock`

Code hiện tại:

```java
public int updateStock(String productId, int quantityChange) {
    Optional<Product> productOpt = productRepository.findById(productId);
    if (productOpt.isEmpty()) {
        throw new IllegalArgumentException("Product not found with ID: " + productId);
    }

    Product product = productOpt.get();
    int currentStock = product.getStockQuantity();
    int newStock = currentStock + quantityChange;

    if (newStock < 0) {
        throw new IllegalStateException("Resulting stock would be negative");
    }

    product.setStockQuantity(newStock);
    // productRepository.save(product);

    return newStock;
}
```

## Có 2 lỗi logic chính

### Lỗi 1: Dùng sai loại exception khi tồn kho bị âm

Khi trừ số lượng lớn hơn tồn kho hiện có, đây là lỗi nghiệp vụ do dữ liệu đầu vào không hợp lệ.

Ví dụ:

```text
Tồn kho hiện tại: 10
quantityChange: -20
newStock = 10 + (-20) = -10
```

Theo nghiệp vụ, không được để tồn kho âm.

Code hiện tại đang ném:

```java
throw new IllegalStateException("Resulting stock would be negative");
```

Nên sửa thành:

```java
throw new IllegalArgumentException("Stock cannot be negative");
```

---

### Lỗi 2: Không gọi `save()` sau khi cập nhật tồn kho

Code hiện tại có cập nhật object:

```java
product.setStockQuantity(newStock);
```

Nhưng lại quên lưu vào database:

```java
// productRepository.save(product);
```

Điều này khiến dữ liệu chỉ thay đổi trên object trong bộ nhớ, nhưng không được ghi nhận vào cơ sở dữ liệu.

Cần sửa thành:

```java
productRepository.save(product);
```

---