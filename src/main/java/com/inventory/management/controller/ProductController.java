package com.inventory.management.controller;

import com.inventory.management.dto.ProductDto;
import com.inventory.management.dto.StockTransactionDto;
import com.inventory.management.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDto.Response> create(@Valid @RequestBody ProductDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDto.Response> getBySku(@PathVariable String sku) {
        return ResponseEntity.ok(productService.getBySku(sku));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto.Response>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long supplierId) {

        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(productService.search(name));
        }
        if (categoryId != null) {
            return ResponseEntity.ok(productService.getByCategory(categoryId));
        }
        if (supplierId != null) {
            return ResponseEntity.ok(productService.getBySupplier(supplierId));
        }
        return ResponseEntity.ok(productService.getAll());
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductDto.Response>> getLowStock() {
        return ResponseEntity.ok(productService.getLowStock());
    }

    @GetMapping("/inventory-value")
    public ResponseEntity<Map<String, BigDecimal>> getTotalInventoryValue() {
        return ResponseEntity.ok(Map.of("totalInventoryValue", productService.getTotalInventoryValue()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto.Response> update(@PathVariable Long id, @Valid @RequestBody ProductDto.Request request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Stock management ----

    @PostMapping("/{id}/stock")
    public ResponseEntity<StockTransactionDto.Response> adjustStock(
            @PathVariable Long id, @Valid @RequestBody StockTransactionDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.adjustStock(id, request));
    }

    @GetMapping("/{id}/stock/history")
    public ResponseEntity<List<StockTransactionDto.Response>> getStockHistory(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getTransactionHistory(id));
    }
}
