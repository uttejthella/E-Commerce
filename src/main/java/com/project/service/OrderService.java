package com.project.service;

import com.project.model.CartItem;
import com.project.model.Customer;
import com.project.model.Order;
import com.project.model.OrderItem;
import com.project.model.Product;
import com.project.repository.CartItemRepository;
import com.project.repository.CustomerRepository;
import com.project.repository.OrderRepository;
import com.project.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        CartItemRepository cartItemRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

 
    @Transactional
    public Order placeOrder(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = buildOrderFromCartItems(customer, cartItems);
        Order saved = orderRepository.save(order);

  
        cartItemRepository.deleteByCustomer(customer);

        return saved;
    }


    @Transactional
    public Order placeOrder(Long customerId, Map<String, Object> payload) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (payload == null) {
            return placeOrder(customerId);
        }

        List<Map<String, Object>> items =
                payload.get("items") instanceof List ?
                        (List<Map<String, Object>>) payload.get("items") :
                        new ArrayList<>();

        Order order = new Order();
        order.setCustomer(customer);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PLACED");

        List<OrderItem> orderItems = new ArrayList<>();
        List<String> nameList = new ArrayList<>();
        double total = 0.0;

        for (Map<String, Object> it : items) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);

            Product product = resolveProduct(it);
            oi.setProduct(product);
            String name = String.valueOf(it.getOrDefault("name", "Item"));
            oi.setName(name);
            nameList.add(name);

       
            int qty = 1;
            try {
                qty = (int) Math.round(Double.parseDouble(String.valueOf(
                        it.getOrDefault("qty", it.getOrDefault("quantity", "1"))
                )));
            } catch (Exception ignored) {}
            oi.setQuantity(qty);

      
            double price = 0.0;
            try {
                price = Double.parseDouble(String.valueOf(it.get("price")));
            } catch (Exception ignored) {}
            oi.setPrice(price);

        
            oi.setUnit(String.valueOf(it.getOrDefault("unit", null)));
            oi.setImageUrl(String.valueOf(it.getOrDefault("image", null)));

            total += price * qty;
            orderItems.add(oi);
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);

    
        String joined = nameList.stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
        order.setItemNames(joined);

        Order saved = orderRepository.save(order);

        try {
            cartItemRepository.deleteByCustomer(customer);
        } catch (Exception ignored) {}

        return saved;
    }

    private Product resolveProduct(Map<String, Object> itemMap) {

        Object rawId = itemMap.get("id");
        String rawName = String.valueOf(itemMap.getOrDefault("name", "")).trim();

        Product product = null;

        if (rawId != null) {
            try {
                Long pid = Long.valueOf(String.valueOf(rawId));
                product = productRepository.findById(pid).orElse(null);
            } catch (Exception ignored) {}
        }

      
        if (product == null && rawName != null && !rawName.isEmpty()) {
            try {
                Optional<Product> p = productRepository.findByNameIgnoreCase(rawName);
                if (p.isPresent()) {
                    product = p.get();
                }
            } catch (Exception ignored) {}
        }

        return product; 
    }

    private Order buildOrderFromCartItems(Customer customer, List<CartItem> cartItems) {

        Order order = new Order();
        order.setCustomer(customer);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PLACED");

        List<OrderItem> orderItems = new ArrayList<>();
        List<String> nameList = new ArrayList<>();
        double total = 0.0;

        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);

            if (ci.getProduct() != null) oi.setProduct(ci.getProduct());

            oi.setName(ci.getName());
            nameList.add(ci.getName());

            oi.setQuantity(ci.getQuantity());

            BigDecimal p = ci.getPrice();
            double priceDouble = p != null ? p.doubleValue() : 0.0;
            oi.setPrice(priceDouble);

            oi.setUnit(ci.getUnit());
            oi.setImageUrl(ci.getImageUrl());

            total += priceDouble * oi.getQuantity();
            orderItems.add(oi);
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);

        String joined = nameList.stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
        order.setItemNames(joined);

        return order;
    }

    public List<Order> getOrdersForCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return orderRepository.findByCustomer(customer);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}

