package com.project.web;

import com.project.model.Customer;
import com.project.model.Order;
import com.project.service.CartService;
import com.project.service.OrderService;
import com.project.repository.CustomerRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Collections;

@RestController
@RequestMapping("/api")
public class OrderApiController {

    private final OrderService orderService;
    private final CartService cartService;
    private final CustomerRepository customerRepository;

    public OrderApiController(OrderService orderService,
                              CartService cartService,
                              CustomerRepository customerRepository) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/my-orders")
    public ResponseEntity<?> myOrders(HttpSession session,
                                      @RequestParam(value = "period", required = false) String period) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null)
            return ResponseEntity.status(401).build();

        var orders = orderService.getOrdersForCustomer(customerId);

        List<Map<String, Object>> result = orders.stream()
                .map(o -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", o.getId());
                    m.put("createdAt", o.getCreatedAt());
                    m.put("status", o.getStatus());

                    List<Map<String, Object>> items = o.getItems().stream()
                            .map(oi -> {
                                Map<String, Object> item = new HashMap<>();
                                item.put("name", oi.getName());
                                item.put("price", oi.getPrice());
                                item.put("quantity", oi.getQuantity());
                                item.put("imageUrl", oi.getImageUrl());
                                return item;
                            })
                            .collect(Collectors.toList());

                    m.put("items", items);
                    return m;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrderAsJson(
            @PathVariable Long id,
            HttpSession session) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return ResponseEntity.status(401).body("NOT_LOGGED_IN");
        }

        var order = orderService.getOrderById(id);
        if (order == null) {
            return ResponseEntity.status(404).body("ORDER_NOT_FOUND");
        }

    
        Map<String, Object> result = new HashMap<>();
        result.put("id", order.getId());
        result.put("createdAt", order.getCreatedAt());
        result.put("status", order.getStatus());
        result.put("totalAmount", order.getTotalAmount());

 
        List<Map<String, Object>> items = order.getItems().stream()
                .map(oi -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", oi.getName());
                    m.put("price", oi.getPrice());
                    m.put("quantity", oi.getQuantity());
                    m.put("unit", oi.getUnit());
                    m.put("imageUrl", oi.getImageUrl());
                    return m;
                })
                .collect(Collectors.toList());

        result.put("items", items);

        return ResponseEntity.ok(result);
    }


    @PostMapping("/reorder/{orderId}")
    public ResponseEntity<?> reorder(@PathVariable Long orderId,
                                     HttpSession session) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return ResponseEntity.status(401)
                    .body(Collections.singletonMap("error", "NOT_LOGGED_IN"));
        }

        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Collections.singletonMap("error", "CUSTOMER_NOT_FOUND"));
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return ResponseEntity.status(404)
                    .body(Collections.singletonMap("error", "ORDER_NOT_FOUND"));
        }

        Customer customer = customerOpt.get();

        try {
            cartService.reorderFromOrder(customer, order);
            return ResponseEntity.ok(Collections.singletonMap("status", "ADDED"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Collections.singletonMap("error", "FAILED_TO_REORDER"));
        }
    }
}
