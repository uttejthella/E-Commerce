package com.project.service;
import com.project.model.Customer;
import com.project.repository.CartItemRepository;
import com.project.repository.CustomerRepository;
import com.project.repository.OrderItemRepository;
import com.project.repository.OrderRepository;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class CustomerService {

	private final CartItemRepository cartItemRepository;
	private final OrderItemRepository orderItemRepository;
	private final OrderRepository orderRepository;
	private final CustomerRepository customerRepository;


	public CustomerService(CustomerRepository customerRepository,
            CartItemRepository cartItemRepository,
            OrderItemRepository orderItemRepository,
            OrderRepository orderRepository) {
this.customerRepository = customerRepository;
this.cartItemRepository = cartItemRepository;
this.orderItemRepository = orderItemRepository;
this.orderRepository = orderRepository;
}


    public Customer register(Customer customer) {
        customerRepository.findByEmail(customer.getEmail())
                .ifPresent(c -> { 
                    throw new RuntimeException("Email already registered , Please register with new email or login directly "); 
                });
        return customerRepository.save(customer);
    }

    public Optional<Customer> findByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }
    


    public Customer updateProfile(Customer input) {
        Customer existing = getById(input.getId());
        
     
        if (input.getFullName() != null) existing.setFullName(input.getFullName());
        if (input.getPhone() != null) existing.setPhone(input.getPhone());
        if (input.getAddress() != null) existing.setAddress(input.getAddress());

   
        if (input.getPassword() != null && !input.getPassword().isEmpty()) {
            existing.setPassword(input.getPassword());
            

            existing.setConfirmPassword(input.getConfirmPassword()); 
        } else {
           
            existing.setConfirmPassword(existing.getPassword()); 
        }
        
        return customerRepository.save(existing);
    }

    @Transactional
    public void deleteAccount(Long customerId) {


        cartItemRepository.deleteByCustomerId(customerId);

     
        orderItemRepository.deleteByCustomerId(customerId);

     
        orderRepository.deleteByCustomerId(customerId);

        customerRepository.deleteById(customerId);
    }



	
	}

