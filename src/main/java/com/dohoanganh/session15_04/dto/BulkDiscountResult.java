package com.dohoanganh.session15_04.dto;

public class BulkDiscountResult {
    private final String categoryName;
    private final int updatedCount;

    public BulkDiscountResult(String categoryName, int updatedCount) {
        this.categoryName = categoryName;
        this.updatedCount = updatedCount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }
}

