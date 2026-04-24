package com.dohoanganh.session15_04.service;

import com.dohoanganh.session15_04.dto.BulkDiscountResult;
import com.dohoanganh.session15_04.entity.Category;
import com.dohoanganh.session15_04.entity.ProductStatus;
import com.dohoanganh.session15_04.exception.BusinessException;
import com.dohoanganh.session15_04.repository.CategoryRepository;
import com.dohoanganh.session15_04.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ProductService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public BulkDiscountResult applyBulkDiscount(String categoryName, BigDecimal discountPercentage) {
        // Bẫy 1: chặn dữ liệu giảm giá âm hoặc lớn hơn 100 trước khi đụng vào DB
        if (discountPercentage == null) {
            throw new BusinessException("Phần trăm giảm giá không được để trống");
        } else if (discountPercentage.compareTo(BigDecimal.ZERO) < 0
                || discountPercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Phần trăm giảm giá phải nằm trong khoảng từ 0 đến 100");
        }

        Category category = categoryRepository.findByNameIgnoreCase(categoryName)
                // Bẫy 2: danh mục không tồn tại thì báo không có sản phẩm để cập nhật
                .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm nào để cập nhật"));

        long activeProductCount = productRepository.countByCategoryAndStatus(category, ProductStatus.ACTIVE);

        // Bẫy 2: danh mục có tồn tại nhưng không có sản phẩm ACTIVE
        if (activeProductCount <= 0) {
            throw new BusinessException("Không tìm thấy sản phẩm nào để cập nhật");
        }

        // Giải pháp 2: cập nhật trực tiếp bằng JPQL để tối ưu cho dữ liệu lớn (50.000 bản ghi)
        int updatedRows = productRepository.updatePriceByCategoryAndStatus(
                category,
                ProductStatus.ACTIVE,
                discountPercentage
        );

        if (updatedRows <= 0) {
            throw new BusinessException("Không tìm thấy sản phẩm nào để cập nhật");
        } else {
            return new BulkDiscountResult(category.getName(), updatedRows);
        }
    }
}

