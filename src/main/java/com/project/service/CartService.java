package com.project.service;

import com.project.model.CartItem;
import com.project.model.Customer;
import com.project.model.Order;
import com.project.model.OrderItem;
import com.project.model.Product;
import com.project.repository.CartItemRepository;
import com.project.repository.CustomerRepository;
import com.project.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository,
                       CustomerRepository customerRepository,
                       ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

 
    @Transactional(readOnly = true)
    public List<CartItem> getCartForCustomer(Customer customer) {
        return cartItemRepository.findByCustomer(customer);
    }

    // ============================================================
    // CLEAR CART
    // ============================================================
    @Transactional
    public void clearCart(Customer customer) {
        List<CartItem> cart = cartItemRepository.findByCustomer(customer);
        if (cart != null && !cart.isEmpty()) {
            cartItemRepository.deleteAll(cart);
        }
    }

    @Transactional
    public CartItem addOrIncrementCartItem(Customer customer,
                                           Product product,
                                           String name,
                                           BigDecimal price,
                                           String unit,
                                           String imageUrl,
                                           int quantityToAdd) {

        List<CartItem> cart = cartItemRepository.findByCustomer(customer);

        Optional<CartItem> match = cart.stream()
                .filter(ci -> {
                    if (ci.getProduct() != null && product != null) {
                        return ci.getProduct().getId().equals(product.getId());
                    }
                    if (ci.getName() != null && name != null) {
                        return ci.getName().equalsIgnoreCase(name);
                    }
                    return false;
                })
                .findFirst();

        if (match.isPresent()) {
            CartItem ci = match.get();
            ci.setQuantity(ci.getQuantity() + Math.max(1, quantityToAdd));
            if (price != null) ci.setPrice(price);
            if (unit != null) ci.setUnit(unit);
            if (imageUrl != null) ci.setImageUrl(imageUrl);
            return cartItemRepository.save(ci);
        }

        CartItem ci = new CartItem();
        ci.setCustomer(customer);
        ci.setProduct(product);
        ci.setName(name != null ? name : "Item");
        ci.setPrice(price != null ? price : BigDecimal.ZERO);
        ci.setUnit(unit);
        ci.setImageUrl(imageUrl);
        ci.setQuantity(Math.max(1, quantityToAdd));

        return cartItemRepository.save(ci);
    }

  
    @Transactional
    public boolean removeFromCart(Long cartItemId, Long customerId) {
        if (cartItemId == null) return false;

        Optional<CartItem> maybe = cartItemRepository.findById(cartItemId);
        if (!maybe.isPresent()) return false;

        CartItem ci = maybe.get();

        if (ci.getCustomer() != null && customerId != null) {
            if (!ci.getCustomer().getId().equals(customerId)) {
                return false; 
            }
        }

        cartItemRepository.delete(ci);
        return true;
    }

    @Transactional
    public boolean removeFromCart(Long cartItemId) {
        if (cartItemId == null) return false;
        if (!cartItemRepository.existsById(cartItemId)) return false;
        cartItemRepository.deleteById(cartItemId);
        return true;
    }


    @Transactional
    public int reorderFromOrder(Customer customer, Order order) {
        if (customer == null)
            throw new IllegalArgumentException("customer cannot be null");
        if (order == null)
            throw new IllegalArgumentException("order cannot be null");

        List<CartItem> cart = cartItemRepository.findByCustomer(customer);

        for (OrderItem oi : order.getItems()) {
            if (oi == null) continue;

            Product product = oi.getProduct();
            String name = oi.getName();
            int qty = Math.max(1, oi.getQuantity());

           
            Optional<CartItem> existing = cart.stream().filter(ci -> {
                if (ci.getProduct() != null && product != null) {
                    return ci.getProduct().getId().equals(product.getId());
                }
                if (name != null && ci.getName() != null) {
                    return ci.getName().equalsIgnoreCase(name);
                }
                return false;
            }).findFirst();

            if (existing.isPresent()) {
                CartItem ci = existing.get();
                ci.setQuantity(ci.getQuantity() + qty);
                cartItemRepository.save(ci);
            } else {
                CartItem ci = new CartItem();
                ci.setCustomer(customer);

             
                if (product != null && product.getId() != null) {
                    productRepository.findById(product.getId()).ifPresent(ci::setProduct);
                }

                ci.setName(name != null ? name : "Item");
                ci.setUnit(oi.getUnit());
                ci.setImageUrl(oi.getImageUrl());

                try {
                    ci.setPrice(BigDecimal.valueOf(oi.getPrice()));
                } catch (Exception e) {
                    ci.setPrice(BigDecimal.ZERO);
                }

                ci.setQuantity(qty);
                cartItemRepository.save(ci);
                cart.add(ci);
            }
        }

        return cart.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
