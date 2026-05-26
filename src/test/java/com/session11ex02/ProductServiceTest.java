package com.session11ex02;

import com.session11ex02.ProductService.Product;
import com.session11ex02.ProductService.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("Thêm số lượng hợp lệ vào sản phẩm hiện có")
    void updateStock_WhenAddValidQuantity_ShouldReturnUpdatedStock() {
        // Arrange
        String productId = "P001";
        Product product = new Product(productId, 10);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        int result = productService.updateStock(productId, 5);

        // Assert
        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).findById(productId);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Trừ số lượng hợp lệ từ sản phẩm hiện có")
    void updateStock_WhenSubtractValidQuantity_ShouldReturnUpdatedStock() {
        // Arrange
        String productId = "P002";
        Product product = new Product(productId, 20);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        int result = productService.updateStock(productId, -7);

        // Assert
        assertThat(result).isEqualTo(13);
        assertThat(product.getStockQuantity()).isEqualTo(13);

        verify(productRepository).findById(productId);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Không cho phép trừ số lượng lớn hơn tồn kho hiện có")
    void updateStock_WhenSubtractMoreThanCurrentStock_ShouldThrowException() {
        // Arrange
        String productId = "P003";
        Product product = new Product(productId, 10);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Stock cannot be negative");

        assertThat(product.getStockQuantity()).isEqualTo(10);

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Không cho phép cập nhật tồn kho cho sản phẩm không tồn tại")
    void updateStock_WhenProductNotFound_ShouldThrowException() {
        // Arrange
        String productId = "P999";

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P999");

        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Sau khi cập nhật hợp lệ thì phương thức save phải được gọi đúng cách")
    void updateStock_WhenUpdateSuccessfully_ShouldCallSaveWithUpdatedProduct() {
        // Arrange
        String productId = "P004";
        Product product = new Product(productId, 30);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);

        // Act
        int result = productService.updateStock(productId, 10);

        // Assert
        assertThat(result).isEqualTo(40);

        verify(productRepository).save(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();

        assertThat(savedProduct.getId()).isEqualTo("P004");
        assertThat(savedProduct.getStockQuantity()).isEqualTo(40);
    }
}
