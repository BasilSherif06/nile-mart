package org.route;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrderRegistry {

    private final List<Order> orders = new ArrayList<>();
    private int orderCounter = 0;

    public String generateOrderNumber() {
        orderCounter++;

        String date = LocalDate.now().toString().replace("-", "");

        return String.format("NM-%s-%05d", date, orderCounter);
    }

    public void save(Order order) {
        orders.add(order);
    }

    public List<Order> findAll() {
        return List.copyOf(orders);
    }

    @PreDestroy
    public void printEndOfDaySummary() {

        BigDecimal revenue = BigDecimal.ZERO;

        for (Order order : orders) {
            revenue = revenue.add(order.total());
        }

        System.out.println(
                "End of day: " + orders.size()
                        + " orders, revenue "
                        + revenue.setScale(2) + " EGP"
        );
    }
}