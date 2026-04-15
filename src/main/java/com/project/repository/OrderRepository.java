package com.project.repository;

import com.project.model.Order;

import jakarta.transaction.Transactional;

import com.project.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomer(Customer customer);
    @Modifying
    @Transactional
    @Query("DELETE FROM Order o WHERE o.customer.id = :customerId")
    void deleteByCustomerId(@Param("customerId") Long customerId);
}
