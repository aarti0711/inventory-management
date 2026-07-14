package com.inventory.management.service.impl;

import com.inventory.management.dto.ProductDto;
import com.inventory.management.dto.StockTransactionDto;
import com.inventory.management.entity.Category;
import com.inventory.management.entity.Product;
import com.inventory.management.entity.StockTransaction;
import com.inventory.management.entity.Supplier;
import com.inventory.management.entity.TransactionType;
import com.inventory.management.exception.DuplicateResourceException;
import com.inventory.management.exception.InsufficientStockException;
import com.inventory.management.exception.ResourceNotFoundException;
import com.inventory.management.repository.CategoryRepository;
import com.inventory.management.repository.ProductRepository;
import com.inventory.management.repository.StockTransactionRepository;
import com.inventory.management.repository.SupplierRepository;
import com.inventory.management.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockTransactionRepository stockTransactionRepository;

    @Override
    public ProductDto.Response create(ProductDto.Request request) {
        if (productRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new DuplicateResourceException("Product already exists with SKU: " + request.getSku());
        }

        Category category = resolveCategory(request.getCategoryId());
        Supplier supplier = resolveSupplier(request.getSupplierId());

        Product product = Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .reorderLevel(request.getReorderLevel() != null ? request.getReorderLevel() : 10)
                .category(category)
                .supplier(supplier)
                .build();

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto.Response getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto.Response getBySku(String sku) {
        return productRepository.findBySkuIgnoreCase(sku)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto.Response> getAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto.Response> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto.Response> getByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto.Response> getBySupplier(Long supplierId) {
        return productRepository.findBySupplierId(supplierId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto.Response> getLowStock() {
        return productRepository.findLowStockProducts().stream().map(this::toResponse).toList();
    }

    @Override
    public ProductDto.Response update(Long id, ProductDto.Request request) {
        Product product = findEntity(id);

        if (!product.getSku().equalsIgnoreCase(request.getSku())
                && productRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new DuplicateResourceException("Product already exists with SKU: " + request.getSku());
        }

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        if (request.getReorderLevel() != null) {
            product.setReorderLevel(request.getReorderLevel());
        }
        product.setCategory(resolveCategory(request.getCategoryId()));
        product.setSupplier(resolveSupplier(request.getSupplierId()));

        return toResponse(productRepository.save(product));
    }

    @Override
    public void delete(Long id) {
        Product product = findEntity(id);
        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalInventoryValue() {
        return productRepository.calculateTotalInventoryValue();
    }

    @Override
    public StockTransactionDto.Response adjustStock(Long productId, StockTransactionDto.Request request) {
        Product product = findEntity(productId);

        if (request.getType() == TransactionType.STOCK_OUT) {
            if (product.getQuantity() < request.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName() + "'. Available: "
                                + product.getQuantity() + ", requested: " + request.getQuantity());
            }
            product.setQuantity(product.getQuantity() - request.getQuantity());
        } else {
            product.setQuantity(product.getQuantity() + request.getQuantity());
        }

        productRepository.save(product);

        StockTransaction transaction = StockTransaction.builder()
                .product(product)
                .type(request.getType())
                .quantity(request.getQuantity())
                .reason(request.getReason())
                .build();
        StockTransaction saved = stockTransactionRepository.save(transaction);

        return StockTransactionDto.Response.builder()
                .id(saved.getId())
                .productId(product.getId())
                .productName(product.getName())
                .type(saved.getType())
                .quantity(saved.getQuantity())
                .reason(saved.getReason())
                .resultingQuantity(product.getQuantity())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockTransactionDto.Response> getTransactionHistory(Long productId) {
        Product product = findEntity(productId);
        return stockTransactionRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(t -> StockTransactionDto.Response.builder()
                        .id(t.getId())
                        .productId(product.getId())
                        .productName(product.getName())
                        .type(t.getType())
                        .quantity(t.getQuantity())
                        .reason(t.getReason())
                        .createdAt(t.getCreatedAt())
                        .build())
                .toList();
    }

    private Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private Supplier resolveSupplier(Long supplierId) {
        if (supplierId == null) return null;
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));
    }

    private ProductDto.Response toResponse(Product product) {
        return ProductDto.Response.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .reorderLevel(product.getReorderLevel())
                .lowStock(product.isLowStock())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .supplierName(product.getSupplier() != null ? product.getSupplier().getName() : null)
                .supplierId(product.getSupplier() != null ? product.getSupplier().getId() : null)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
