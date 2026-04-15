package com.project.web;

import com.project.model.Customer;
import com.project.repository.CustomerRepository;
import com.project.service.CartService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class CartApiController {
    private final CartService cartService;
    private final CustomerRepository customerRepository;

    public CartApiController(CartService cartService,
                             CustomerRepository customerRepository) {
        this.cartService = cartService;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/cart")
    public ResponseEntity<?> getCart(HttpSession session) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null)
            return ResponseEntity.status(401).build();

        Customer customer = customerRepository.findById(customerId)
                .orElse(null);

        if (customer == null)
            return ResponseEntity.status(404).body("Customer not found");

        var cartItems = cartService.getCartForCustomer(customer);

        List<Map<String, Object>> result = cartItems.stream().map(ci -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", ci.getId());
            m.put("name", ci.getName());
            m.put("price", ci.getPrice());
            m.put("quantity", ci.getQuantity());
            m.put("unit", ci.getUnit());
            m.put("imageUrl", ci.getImageUrl());
            m.put("productId", ci.getProduct() != null ? ci.getProduct().getId() : null);
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}
