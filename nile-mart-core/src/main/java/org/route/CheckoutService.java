package org.route;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final ProductService productService;
    private final ShippingQuoteService shippingQuoteService;
    private final TaxCalculator taxCalculator;
    private final OrderRegistry orderRegistry;
    private final List<NotificationSender> notificationSenders;

    public Order placeOrder(ShoppingCart cart, Governorate governorate) {

        if (cart.isEmpty()) {
            throw new StoreException("Cannot checkout an empty cart.");
        }

        // Validate stock for all products first
        for (Map.Entry<String, Integer> entry : cart.getLines().entrySet()) {
            Product product = productService.findBySku(entry.getKey());

            if (product.getStockQuantity() < entry.getValue()) {
                throw new StoreException(
                        "Insufficient stock for product: " + entry.getKey()
                                + ". Available: " + product.getStockQuantity()
                );
            }
        }

        // Calculate order amounts
        BigDecimal subtotal = cart.subtotal();
        BigDecimal vat = taxCalculator.calculateVat(subtotal);
        BigDecimal shippingFee = shippingQuoteService.quote(governorate, subtotal);
        BigDecimal total = subtotal.add(vat).add(shippingFee);

        // Reduce stock after validating everything
        for (Map.Entry<String, Integer> entry : cart.getLines().entrySet()) {
            productService.reduceStock(entry.getKey(), entry.getValue());
        }

        // Create and save order
        Order order = new Order(
                orderRegistry.generateOrderNumber(),
                cart.getCustomer(),
                governorate,
                new HashMap<>(cart.getLines()),
                subtotal,
                vat,
                shippingFee,
                total
        );

        orderRegistry.save(order);

        // Notify customer
        String message = "Your NileMart order " + order.orderNumber()
                + " has been placed successfully. Total: "
                + order.total() + " EGP";

        for (NotificationSender sender : notificationSenders) {
            sender.send(cart.getCustomer(), message);
        }

        // Clear cart after successful checkout
        cart.clear();

        return order;
    }
}