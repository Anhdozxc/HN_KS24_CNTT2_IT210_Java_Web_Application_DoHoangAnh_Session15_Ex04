package com.dohoanganh.session15_04.dto;

import java.math.BigDecimal;

public class BulkDiscountRequest {
    private String categoryName;
    private BigDecimal discountPercentage;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }
}

