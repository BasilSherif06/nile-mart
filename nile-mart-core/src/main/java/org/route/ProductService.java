package org.route;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final PricingService pricingService;

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findBySku(String sku) {

        return repository.findBySku(sku)
                .filter(Product::isActive)
                .orElseThrow(() ->
                        new StoreException("Product not found or unavailable: " + sku)
                );
    }

    public void reduceStock(String sku, int qty) {

        Product product = findBySku(sku);

        if (qty <= 0) {
            throw new StoreException("Quantity must be positive.");
        }

        if (product.getStockQuantity() < qty) {
            throw new StoreException(
                    "Insufficient stock for product: " + sku
            );
        }

        product.setStockQuantity(product.getStockQuantity() - qty);
    }

    public BigDecimal getPrice(String sku, int qty) {

        Product product = findBySku(sku);

        return pricingService.getPrice(product, qty);
    }
}