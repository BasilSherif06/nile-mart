package org.route;

import lombok.Getter;
import lombok.AccessLevel;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
@Getter
@Setter
@Scope("prototype")
public class ShoppingCart {

    private int cartNumber;
    private Customer customer;

    @Getter(AccessLevel.NONE)
    private final Map<String, Integer> lines = new HashMap<>();

    private final ProductService productService;
    private final int maxQuantityPerProduct;

    public ShoppingCart(
            ProductService productService,
            @Value("${store.max-quantity-per-product}") int maxQuantityPerProduct) {

        this.productService = productService;
        this.maxQuantityPerProduct = maxQuantityPerProduct;
    }

    public Map<String, Integer> getLines() {
        return Map.copyOf(lines);
    }

    public void addItem(String sku, int qty) {

        if (qty <= 0) {
            throw new StoreException("Quantity must be positive.");
        }

        Product product = productService.findBySku(sku);

        if (product.getStockQuantity() == 0) {
            throw new StoreException("Product is out of stock: " + sku);
        }

        int currentQuantity = lines.getOrDefault(sku, 0);
        int newQuantity = currentQuantity + qty;

        if (newQuantity > maxQuantityPerProduct) {
            throw new StoreException(
                    "Maximum allowed quantity per product is "
                            + maxQuantityPerProduct
            );
        }

        if (newQuantity > product.getStockQuantity()) {
            throw new StoreException(
                    "Insufficient stock for product: " + sku
                            + ". Available: " + product.getStockQuantity()
            );
        }

        lines.put(sku, newQuantity);
    }

    public BigDecimal subtotal() {

        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entry : lines.entrySet()) {

            BigDecimal linePrice = productService.getPrice(
                    entry.getKey(),
                    entry.getValue()
            );

            subtotal = subtotal.add(linePrice);
        }

        return subtotal;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public void clear() {
        lines.clear();
    }
}