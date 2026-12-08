package org.route;

import java.math.BigDecimal;

public class ObjectFactory {

    public static ProductService createProductServiceObject() {
        return new ProductService(new InMemoryProductRepository(),
                new StandardPricingService());
    }
    public static ProductService createProductServiceObjectWithPromotionalPrice() {
        return new ProductService(new InMemoryProductRepository(),
                new PromotionalPricingService(BigDecimal.valueOf(10)));
    }

    public static ShippingQuoteService createShippingQuoteService() {

        ShippingCalculator zoneCalculator = new ZoneShippingCalculator();

        ShippingCalculator freeCalculator = new FreeShippingCalculator();

        BigDecimal threshold = new BigDecimal("5000.00");

        return new ShippingQuoteService(
                zoneCalculator,
                freeCalculator,
                threshold
        );
    }
}
