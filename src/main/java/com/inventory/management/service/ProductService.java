package com.inventory.management.service;

import com.inventory.management.dto.ProductDto;
import com.inventory.management.dto.StockTransactionDto;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    ProductDto.Response create(ProductDto.Request request);
    ProductDto.Response getById(Long id);
    ProductDto.Response getBySku(String sku);
    List<ProductDto.Response> getAll();
    List<ProductDto.Response> search(String name);
    List<ProductDto.Response> getByCategory(Long categoryId);
    List<ProductDto.Response> getBySupplier(Long supplierId);
    List<ProductDto.Response> getLowStock();
    ProductDto.Response update(Long id, ProductDto.Request request);
    void delete(Long id);
    BigDecimal getTotalInventoryValue();

    StockTransactionDto.Response adjustStock(Long productId, StockTransactionDto.Request request);
    List<StockTransactionDto.Response> getTransactionHistory(Long productId);
}
