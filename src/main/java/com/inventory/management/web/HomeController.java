package com.inventory.management.web;

import com.inventory.management.service.CategoryService;
import com.inventory.management.service.ProductService;
import com.inventory.management.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    @GetMapping("/")
    public String dashboard(Model model) {
        var products = productService.getAll();
        var lowStock = productService.getLowStock();

        model.addAttribute("totalProducts", products.size());
        model.addAttribute("totalCategories", categoryService.getAll().size());
        model.addAttribute("totalSuppliers", supplierService.getAll().size());
        model.addAttribute("totalInventoryValue", productService.getTotalInventoryValue());
        model.addAttribute("lowStockProducts", lowStock);
        model.addAttribute("lowStockCount", lowStock.size());

        return "index";
    }
}
