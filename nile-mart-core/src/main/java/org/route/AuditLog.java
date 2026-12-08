package org.route;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditLog {

    @Before("execution(* org.route.CheckoutService.placeOrder(..))")
    public void logCheckout(JoinPoint joinPoint) {

        Object[] arguments = joinPoint.getArgs();

        ShoppingCart cart = (ShoppingCart) arguments[0];
        Governorate governorate = (Governorate) arguments[1];

        System.out.println("AUDIT: Checkout attempt for cart "
                + cart.getCartNumber() + " to " + governorate);
    }
}