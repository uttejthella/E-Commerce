package com.project.web;

import com.project.model.Order;
import com.project.service.CartService;
import com.project.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@Controller
public class CartPageController {

    private final CartService cartService;
    private final OrderService orderService;

    public CartPageController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/login";
        }
        model.addAttribute("customerId", customerId);
        return "cart";
    }

    @PostMapping("/remove")
    @ResponseBody
    public ResponseEntity<?> removeCartItem(@RequestParam(name = "id", required = false) String idStr,
                                            HttpSession session) {
        if (idStr == null || idStr.isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "MISSING_ID"));
        }

        Long cartItemId;
        try {
            cartItemId = Long.valueOf(idStr);
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "INVALID_ID"));
        }

        Object cidObj = session.getAttribute("customerId");
        Long customerId = null;
        if (cidObj instanceof Long) {
            customerId = (Long) cidObj;
        } else if (cidObj instanceof Integer) {
            customerId = Long.valueOf(((Integer) cidObj).longValue());
        }

        boolean ok = cartService.removeFromCart(cartItemId, customerId);
        if (ok) {
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } else {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "NOT_REMOVED"));
        }
    }

  
    @PostMapping(value = "/cart/checkout", consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.ALL_VALUE })
    public @ResponseBody Object checkout(HttpSession session, @RequestBody(required = false) Map<String, Object> payload,
                                         @RequestHeader(value = "X-Requested-With", required = false) String requestedWith) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
         
            if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
                return ResponseEntity.status(401).body("NOT_AUTHENTICATED");
            } else {
                return "redirect:/login";
            }
        }

        Order saved;
        if (payload != null && !payload.isEmpty()) {
            saved = orderService.placeOrder(customerId, payload);
        } else {
            saved = orderService.placeOrder(customerId);
        }

   
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith) || payload != null) {
            return ResponseEntity.ok().body(String.valueOf(saved.getId()));
        }

  
        return "redirect:/orders";
    }
}
