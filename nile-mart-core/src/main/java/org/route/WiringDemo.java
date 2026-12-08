package org.route;

import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.math.BigDecimal;

public class WiringDemo {

    public static void main(String[] args) {

        // 1. Manual dependency injection using ObjectFactory
        ShippingQuoteService manualService =
                ObjectFactory.createShippingQuoteService();

        // 2. Dependency injection using XML configuration
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("beans.xml")) {

            ShippingQuoteService xmlService =
                    context.getBean("shippingQuoteService",
                            ShippingQuoteService.class);

            Governorate governorate = Governorate.GIZA;
            BigDecimal subtotal = new BigDecimal("4350.00");

            System.out.println("Manual result: "
                    + manualService.quote(governorate, subtotal));

            System.out.println("XML result: "
                    + xmlService.quote(governorate, subtotal));
        }
    }
}