package org.route;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class);
             Scanner scanner = new Scanner(System.in)) {

            ProductService productService =
                    context.getBean(ProductService.class);

            CheckoutService checkoutService =
                    context.getBean(CheckoutService.class);

            Map<Integer, ShoppingCart> carts = new HashMap<>();

            int nextCartNumber = 1;

            while (true) {

                System.out.println("\n========== NILEMART ==========");
                System.out.println("1. Show products");
                System.out.println("2. Create cart");
                System.out.println("3. Add product to cart");
                System.out.println("4. Show cart");
                System.out.println("5. Checkout");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                try {
                    switch (choice) {

                        case "1" -> {
                            System.out.println("\n========== PRODUCT CATALOG ==========");

                            for (Product product : productService.findAll()) {
                                System.out.println("-----------------------------------");
                                System.out.println("SKU: " + product.getSku());
                                System.out.println("Name: " + product.getName());
                                System.out.println("Category: " + product.getCategory());
                                System.out.println("Price: " + product.getPrice() + " EGP");
                                System.out.println("Stock: " + product.getStockQuantity());
                            }
                        }

                        case "2" -> {
                            System.out.println("\n========== CREATE CART ==========");

                            System.out.print("Customer full name: ");
                            String name = scanner.nextLine();

                            System.out.print("Customer phone: ");
                            String phone = scanner.nextLine();

                            System.out.print("Customer email (optional): ");
                            String email = scanner.nextLine();

                            Customer customer = new Customer(
                                    name,
                                    phone,
                                    email.isBlank() ? null : email
                            );

                            ShoppingCart cart = context.getBean(ShoppingCart.class);

                            cart.setCartNumber(nextCartNumber);
                            cart.setCustomer(customer);

                            carts.put(nextCartNumber, cart);

                            System.out.println("Cart created successfully!");
                            System.out.println("Cart number: " + nextCartNumber);

                            nextCartNumber++;
                        }

                        case "3" -> {
                            System.out.println("\n========== ADD PRODUCT TO CART ==========");

                            System.out.print("Enter cart number: ");
                            int cartNumber = Integer.parseInt(scanner.nextLine());

                            ShoppingCart cart = carts.get(cartNumber);

                            if (cart == null) {
                                throw new StoreException("Cart not found: " + cartNumber);
                            }

                            System.out.print("Enter product SKU: ");
                            String sku = scanner.nextLine();

                            System.out.print("Enter quantity: ");
                            int quantity = Integer.parseInt(scanner.nextLine());

                            cart.addItem(sku, quantity);

                            System.out.println("Product added successfully!");
                        }

                        case "4" -> {
                            System.out.println("\n========== SHOW CART ==========");

                            System.out.print("Enter cart number: ");
                            int cartNumber = Integer.parseInt(scanner.nextLine());

                            ShoppingCart cart = carts.get(cartNumber);

                            if (cart == null) {
                                throw new StoreException("Cart not found: " + cartNumber);
                            }

                            System.out.println("Cart Number: " + cart.getCartNumber());
                            System.out.println("Customer: " + cart.getCustomer().fullName());

                            if (cart.isEmpty()) {
                                System.out.println("Cart is empty.");
                            } else {
                                System.out.println("\nItems:");

                                for (Map.Entry<String, Integer> entry : cart.getLines().entrySet()) {
                                    Product product = productService.findBySku(entry.getKey());

                                    BigDecimal linePrice = productService.getPrice(
                                            entry.getKey(),
                                            entry.getValue()
                                    );

                                    System.out.println("-----------------------------------");
                                    System.out.println("Product: " + product.getName());
                                    System.out.println("SKU: " + entry.getKey());
                                    System.out.println("Quantity: " + entry.getValue());
                                    System.out.println("Line Price: " + linePrice + " EGP");
                                }

                                System.out.println("-----------------------------------");
                                System.out.println("Subtotal: " + cart.subtotal() + " EGP");
                            }
                        }

                        case "5" -> {
                            System.out.println("\n========== CHECKOUT ==========");

                            System.out.print("Enter cart number: ");
                            int cartNumber = Integer.parseInt(scanner.nextLine());

                            ShoppingCart cart = carts.get(cartNumber);

                            if (cart == null) {
                                throw new StoreException("Cart not found: " + cartNumber);
                            }

                            System.out.println("\nAvailable governorates:");

                            Governorate[] governorates = Governorate.values();

                            for (int i = 0; i < governorates.length; i++) {
                                System.out.println((i + 1) + ". " + governorates[i]);
                            }

                            System.out.print("\nChoose governorate number: ");
                            int governorateChoice = Integer.parseInt(scanner.nextLine());

                            if (governorateChoice < 1 || governorateChoice > governorates.length) {
                                throw new StoreException("Invalid governorate selection.");
                            }

                            Governorate governorate = governorates[governorateChoice - 1];

                            Order order = checkoutService.placeOrder(cart, governorate);

                            System.out.println("\n========== ORDER CONFIRMED ==========");
                            System.out.println("Order Number: " + order.orderNumber());
                            System.out.println("Customer: " + order.customer().fullName());
                            System.out.println("Governorate: " + order.governorate());
                            System.out.println("Subtotal: " + order.subtotal() + " EGP");
                            System.out.println("VAT: " + order.vat() + " EGP");
                            System.out.println("Shipping: " + order.shippingFee() + " EGP");
                            System.out.println("Total: " + order.total() + " EGP");

                            carts.remove(cartNumber);

                            System.out.println("Checkout completed successfully!");
                        }

                        case "0" -> {
                            System.out.println("Thank you for shopping at NileMart!");
                            return;
                        }

                        default ->
                                System.out.println("Invalid option. Try again.");
                    }

                } catch (StoreException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}