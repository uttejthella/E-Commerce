package com.project.repository;

import com.project.model.CartItem;
import com.project.model.Customer;
import com.project.model.Product;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCustomer(Customer customer);

    List<CartItem> findByCustomerId(Long customerId);

    Optional<CartItem> findByCustomerAndProduct(Customer customer, Product product);
    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.customer.id = :customerId")
    void deleteByCustomerId(@Param("customerId") Long customerId);

    void deleteByCustomer(Customer customer);

  
    int countByCustomer(Customer customer);
}
