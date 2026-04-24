package com.dohoanganh.session15_04.controller;

import com.dohoanganh.session15_04.dto.BulkDiscountRequest;
import com.dohoanganh.session15_04.dto.BulkDiscountResult;
import com.dohoanganh.session15_04.exception.BusinessException;
import com.dohoanganh.session15_04.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/bulk-discount")
    public String showBulkDiscountForm(Model model) {
        model.addAttribute("request", new BulkDiscountRequest());
        return "bulk-discount-form";
    }

    @PostMapping("/bulk-discount")
    public String applyBulkDiscount(@ModelAttribute("request") BulkDiscountRequest request, Model model) {
        try {
            BulkDiscountResult result = productService.applyBulkDiscount(
                    request.getCategoryName(),
                    request.getDiscountPercentage()
            );

            // Thông báo khi cập nhật thành công để admin biết số lượng đã xử lý
            model.addAttribute("successMessage", "Đã cập nhật thành công " + result.getUpdatedCount() + " sản phẩm.");
        } catch (BusinessException e) {
            // Hiển thị lỗi nghiệp vụ ngay trên form để người dùng sửa dữ liệu đầu vào
            model.addAttribute("errorMessage", e.getMessage());
        }

        return "bulk-discount-form";
    }
}

