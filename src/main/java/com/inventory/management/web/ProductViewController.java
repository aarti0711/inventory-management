package com.inventory.management.web;

import com.inventory.management.dto.ProductDto;
import com.inventory.management.dto.StockTransactionDto;
import com.inventory.management.service.CategoryService;
import com.inventory.management.service.ProductService;
import com.inventory.management.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductViewController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    @GetMapping
    public String list(@RequestParam(required = false) String name, Model model) {
        var products = (name != null && !name.isBlank())
                ? productService.search(name)
                : productService.getAll();
        model.addAttribute("products", products);
        model.addAttribute("searchTerm", name);
        return "products/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("product", new ProductDto.Request());
        model.addAttribute("isEdit", false);
        addDropdowns(model);
        return "products/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("product") ProductDto.Request request,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            addDropdowns(model);
            return "products/form";
        }
        productService.create(request);
        redirectAttributes.addFlashAttribute("success", "Product created successfully.");
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        var existing = productService.getById(id);
        var request = ProductDto.Request.builder()
                .sku(existing.getSku())
                .name(existing.getName())
                .description(existing.getDescription())
                .price(existing.getPrice())
                .quantity(existing.getQuantity())
                .reorderLevel(existing.getReorderLevel())
                .categoryId(existing.getCategoryId())
                .supplierId(existing.getSupplierId())
                .build();
        model.addAttribute("product", request);
        model.addAttribute("productId", id);
        model.addAttribute("isEdit", true);
        addDropdowns(model);
        return "products/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("product") ProductDto.Request request,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("productId", id);
            addDropdowns(model);
            return "products/form";
        }
        productService.update(id, request);
        redirectAttributes.addFlashAttribute("success", "Product updated successfully.");
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted.");
        return "redirect:/products";
    }

    // ---- Stock management ----

    @GetMapping("/{id}/stock")
    public String stockPage(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getById(id));
        model.addAttribute("history", productService.getTransactionHistory(id));
        model.addAttribute("stockRequest", new StockTransactionDto.Request());
        return "products/stock";
    }

    @PostMapping("/{id}/stock")
    public String adjustStock(@PathVariable Long id,
                               @Valid @ModelAttribute("stockRequest") StockTransactionDto.Request request,
                               BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("product", productService.getById(id));
            model.addAttribute("history", productService.getTransactionHistory(id));
            return "products/stock";
        }
        try {
            productService.adjustStock(id, request);
            redirectAttributes.addFlashAttribute("success", "Stock updated successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products/" + id + "/stock";
    }

    private void addDropdowns(Model model) {
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("suppliers", supplierService.getAll());
    }
}
