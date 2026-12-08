package org.route;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> store = new HashMap<>();

    @PostConstruct
    public void loadProducts() {

        save(Product.builder()
                .name("Smartphone X5 128GB")
                .sku("PH-X5-128")
                .price(new BigDecimal("16000.00"))
                .category("Electronics")
                .isActive(true)
                .stockQuantity(12)
                .build());

        save(Product.builder()
                .name("Fast Charger 20W")
                .sku("ACC-CHG-20W")
                .price(new BigDecimal("650.00"))
                .category("Electronics")
                .isActive(true)
                .stockQuantity(40)
                .build());

        save(Product.builder()
                .name("Wireless Earbuds")
                .sku("ACC-BUDS-6")
                .price(new BigDecimal("1100.00"))
                .category("Electronics")
                .isActive(true)
                .stockQuantity(8)
                .build());

        save(Product.builder()
                .name("Cotton Galabeya")
                .sku("FSH-GAL-001")
                .price(new BigDecimal("900.00"))
                .category("Fashion")
                .isActive(true)
                .stockQuantity(25)
                .build());

        save(Product.builder()
                .name("Non-stick Frying Pan 28cm")
                .sku("HOM-PAN-28")
                .price(new BigDecimal("1200.00"))
                .category("Home & Kitchen")
                .isActive(true)
                .stockQuantity(3)
                .build());

        save(Product.builder()
                .name("Wooden Spice Rack")
                .sku("HOM-SPC-RCK")
                .price(new BigDecimal("750.00"))
                .category("Home & Kitchen")
                .isActive(true)
                .stockQuantity(10)
                .build());

        save(Product.builder()
                .name("Sun Cream SPF50")
                .sku("BTY-SUN-50")
                .price(new BigDecimal("350.00"))
                .category("Beauty")
                .isActive(true)
                .stockQuantity(0)
                .build());

        save(Product.builder()
                .name("The Cairo Trilogy")
                .sku("BK-CAI-TRI")
                .price(new BigDecimal("450.00"))
                .category("Books")
                .isActive(true)
                .stockQuantity(15)
                .build());

    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return Optional.ofNullable(store.get(sku));
    }

    @Override
    public void save(Product product) {
        store.put(product.getSku(), product);
    }

    @PreDestroy
    public void closeCatalog() {
        System.out.println("Catalog closed");
    }
}