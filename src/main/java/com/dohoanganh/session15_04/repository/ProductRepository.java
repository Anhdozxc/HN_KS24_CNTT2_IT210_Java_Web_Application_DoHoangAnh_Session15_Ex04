package com.dohoanganh.session15_04.repository;

import com.dohoanganh.session15_04.entity.Category;
import com.dohoanganh.session15_04.entity.Product;
import com.dohoanganh.session15_04.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Hàm này giữ lại để minh họa Giải pháp 1: load danh sách sản phẩm lên RAM rồi cập nhật
    List<Product> findByCategoryAndStatus(Category category, ProductStatus status);

    long countByCategoryAndStatus(Category category, ProductStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Product p
            SET p.price = p.price - (p.price * :discountPercentage / 100)
            WHERE p.category = :category
              AND p.status = :status
            """)
    int updatePriceByCategoryAndStatus(@Param("category") Category category,
                                       @Param("status") ProductStatus status,
                                       @Param("discountPercentage") BigDecimal discountPercentage);
}

