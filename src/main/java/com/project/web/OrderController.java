package com.project.web;

import com.project.model.Customer;
import com.project.model.Order;
import com.project.service.CustomerService;
import com.project.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CustomerService customerService;

    public OrderController(OrderService orderService,
                           CustomerService customerService) {
        this.orderService = orderService;
        this.customerService = customerService;
    }

  
    @GetMapping("/orders")
    public String ordersPage(Model model, HttpSession session) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";

        // Fetch all orders for this customer
        var orders = orderService.getOrdersForCustomer(customerId);

        model.addAttribute("customerId", customerId);
        model.addAttribute("orders", orders);  // ⭐ REQUIRED

        return "orders";
    }


    @GetMapping("/ordersuccess")
    public String orderSuccess(@RequestParam("id") Long id,
                               HttpSession session,
                               Model model) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";

        Order order = orderService.getOrderById(id);

        if (order == null) {
            model.addAttribute("error", "Order not found");
            return "ordersuccess";
        }

        model.addAttribute("orderId", id);
        model.addAttribute("order", order);
        return "ordersuccess";
    }

    @GetMapping("/order/{id}")
    public String viewSingleOrder(@PathVariable Long id,
                                  HttpSession session,
                                  Model model) {

        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";

        Order order = orderService.getOrderById(id);
        if (order == null) {
            model.addAttribute("error", "Order not found");
            return "order-view";
        }

        model.addAttribute("order", order);
        return "order-view";
    }

  

}
