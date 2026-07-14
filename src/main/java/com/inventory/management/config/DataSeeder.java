package com.inventory.management.config;

import com.inventory.management.entity.Category;
import com.inventory.management.entity.Product;
import com.inventory.management.entity.Supplier;
import com.inventory.management.repository.CategoryRepository;
import com.inventory.management.repository.ProductRepository;
import com.inventory.management.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds a small amount of sample data on startup so the API is immediately
 * explorable. Safe to delete this class (or clear the DB) for production use.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return; // already seeded
        }

        Category electronics = categoryRepository.save(Category.builder().name("Electronics").description("Electronic devices and accessories").build());
        Category stationery = categoryRepository.save(Category.builder().name("Stationery").description("Office and school supplies").build());

        Supplier acme = supplierRepository.save(Supplier.builder().name("Acme Supplies Co.").email("contact@acmesupplies.com").phone("+1-555-0100").address("123 Market St, Springfield").build());
        Supplier globex = supplierRepository.save(Supplier.builder().name("Globex Trading").email("sales@globex.com").phone("+1-555-0199").address("77 Industrial Ave, Metro City").build());

        productRepository.save(Product.builder()
                .sku("ELEC-001").name("Wireless Mouse").description("2.4GHz wireless mouse")
                .price(new BigDecimal("19.99")).quantity(150).reorderLevel(20)
                .category(electronics).supplier(acme).build());

        productRepository.save(Product.builder()
                .sku("ELEC-002").name("USB-C Cable 1m").description("Braided USB-C charging cable")
                .price(new BigDecimal("8.50")).quantity(8).reorderLevel(25)
                .category(electronics).supplier(globex).build());

        productRepository.save(Product.builder()
                .sku("STAT-001").name("Ballpoint Pen (Box of 12)").description("Blue ink ballpoint pens")
                .price(new BigDecimal("4.25")).quantity(300).reorderLevel(50)
                .category(stationery).supplier(acme).build());

        productRepository.save(Product.builder()
                .sku("STAT-002").name("A4 Notebook").description("100-page ruled notebook")
                .price(new BigDecimal("2.75")).quantity(5).reorderLevel(30)
                .category(stationery).supplier(globex).build());
    }
}
