package com.dohoanganh.session15_04.service;

import com.dohoanganh.session15_04.dto.BulkDiscountResult;
import com.dohoanganh.session15_04.entity.Category;
import com.dohoanganh.session15_04.entity.ProductStatus;
import com.dohoanganh.session15_04.exception.BusinessException;
import com.dohoanganh.session15_04.repository.CategoryRepository;
import com.dohoanganh.session15_04.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldThrowWhenDiscountNegative() {
        // Bẫy 1: discount âm phải bị chặn ngay ở service
        BusinessException ex = Assertions.assertThrows(
                BusinessException.class,
                () -> productService.applyBulkDiscount("Laptop", BigDecimal.valueOf(-10))
        );

        Assertions.assertEquals("Phần trăm giảm giá phải nằm trong khoảng từ 0 đến 100", ex.getMessage());
    }

    @Test
    void shouldThrowWhenCategoryNotFound() {
        when(categoryRepository.findByNameIgnoreCase("Laptop")).thenReturn(Optional.empty());

        // Bẫy 2: danh mục không tồn tại
        BusinessException ex = Assertions.assertThrows(
                BusinessException.class,
                () -> productService.applyBulkDiscount("Laptop", BigDecimal.valueOf(10))
        );

        Assertions.assertEquals("Không tìm thấy sản phẩm nào để cập nhật", ex.getMessage());
    }

    @Test
    void shouldThrowWhenNoActiveProducts() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Laptop");

        when(categoryRepository.findByNameIgnoreCase("Laptop")).thenReturn(Optional.of(category));
        when(productRepository.countByCategoryAndStatus(category, ProductStatus.ACTIVE)).thenReturn(0L);

        BusinessException ex = Assertions.assertThrows(
                BusinessException.class,
                () -> productService.applyBulkDiscount("Laptop", BigDecimal.valueOf(10))
        );

        Assertions.assertEquals("Không tìm thấy sản phẩm nào để cập nhật", ex.getMessage());
    }

    @Test
    void shouldUpdateSuccessWhenValidInput() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Laptop");

        when(categoryRepository.findByNameIgnoreCase("Laptop")).thenReturn(Optional.of(category));
        when(productRepository.countByCategoryAndStatus(category, ProductStatus.ACTIVE)).thenReturn(5L);
        when(productRepository.updatePriceByCategoryAndStatus(eq(category), eq(ProductStatus.ACTIVE), any(BigDecimal.class)))
                .thenReturn(5);

        BulkDiscountResult result = productService.applyBulkDiscount("Laptop", BigDecimal.valueOf(15));

        // Kiểm tra output đúng theo mong đợi
        Assertions.assertEquals("Laptop", result.getCategoryName());
        Assertions.assertEquals(5, result.getUpdatedCount());
    }
}

