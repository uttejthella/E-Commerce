package com.project.repository;

import com.project.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

 
	  @Modifying
	    @Transactional
	    @Query("""
	        DELETE FROM OrderItem oi
	        WHERE oi.order.customer.id = :customerId
	    """)
	    void deleteByCustomerId(@Param("customerId") Long customerId);
}
