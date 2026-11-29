import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors; 

public class Main {
    // ========== Custom functional interfaces ==========
    @FunctionalInterface 
    interface DiscountRule {
        double apply(double price);
    }

    @FunctionalInterface 
    interface OrderValidator {
        List<String> validate(Order order);
    }

    public static void main(String[] args) throws Exception {
        
        // ========== Rules as lambdas ==========
        List<DiscountRule> rules = List.of(
            price -> price >= 50000 ? price * 0.10 : 0, // 10% off above 50k
            price -> price >= 10000 ? price * 0.05 : 0, // 5% off above 10k
            price -> price >= 5000  ? price * 0.02 : 0   // 2% off above 5k
        );

        // ========== Validator as lambda ==========
        OrderValidator validator = order -> {
            List<String> errors = new ArrayList<>();
            if(order.items == null || order.items.isEmpty()) errors.add("No items");
            if(order.total <= 0) errors.add("Invalid total");
            if(order.customer == null || order.customer.isEmpty()) errors.add("Customer required");

            return errors;
        };

        // ========== Orders ==========
        List<Order> orders = List.of(
            new Order(1, "Amit", List.of("Laptop", "Mouse"), 55000),
            new Order(2, "Priya", List.of("Phone"), 30000),
            new Order(3, "", List.of("Book"), 500),
            new Order(4, "Rahul", List.of(), 0),
            new Order(5, "Sneha", List.of("TV"), 8000)
        );

        // ========== Full pipeline ==========
        System.out.println("--- Order Processing ---");
        
        orders.stream()
            .map(order -> {
                List<String> errors = validator.validate(order);
                
                if(!errors.isEmpty()){
                    return new Result(order, null, errors);        
                }

                double discount = rules.stream()
                  .mapToDouble(r -> r.apply(order.total))
                  .filter(d -> d > 0.0)
                  .findFirst()
                  .orElse(0.0);

                double finalPrice = order.total - discount;
                return new Result(order, finalPrice, List.of());
            })
            .forEach(r -> {
                if(r.errors.isEmpty()){
                    System.out.printf("  Order #%d: %.0f → %.0f (discount: %.0f)%n",
                        r.order.id, r.order.total, r.finalPrice,
                        r.order.total - r.finalPrice);
                }else {
                    System.out.println("  Order #" + r.order.id + " FAILED: " + r.errors);
                }
            });

        // ========== Async processing (CompletableFuture) ==========
        System.out.println("\n--- Async Processing ---");
        List<CompletableFuture<String>> futures = orders.stream()
        .map(o -> CompletableFuture.supplyAsync(() -> {
            sleep(100);
            return "Processed " + o.customer;
        }))
        .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        futures.stream()
        .map(CompletableFuture::join)
        .forEach(s -> System.out.println(" "+s));   

        // ========== Aggregation ==========
        System.out.println("\n--- Aggregation ---");
        double totalRevenue = orders.stream()
           .filter(o -> validator.validate(o).isEmpty())
           .mapToDouble(o -> o.total)
           .sum();
        System.out.println("Valid revenue: " + totalRevenue);

        Map<String, Long> validCount = orders.stream()
                   .collect(Collectors.partitioningBy(
                    o -> validator.validate(o).isEmpty(),
                    Collectors.counting()
                   ))
                   .entrySet().stream()
                   .collect(Collectors.toMap(
                    e -> e.getKey() ? "valid" : "invalid",
                    Map.Entry::getValue
                    ));
        System.out.println("Counts: " + validCount);
    }

    static void sleep(long ms){
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            // TODO: handle exception
        }
    }

    record Order(
        int id, 
        String customer, 
        List<String> items, 
        double total){};

    record Result(
        Order order, 
        Double finalPrice, 
        List<String> errors){};
}
