package com.project.web;

import com.project.model.Customer;
import com.project.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

   
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("customer", new Customer());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@ModelAttribute Customer customer,
                             HttpSession session,
                             Model model) {
        try {
            Customer saved = customerService.register(customer);
         
            session.setAttribute("customerId", saved.getId());
            session.setAttribute("customerName", saved.getFullName());
            return "redirect:/welcome";
        } catch (RuntimeException ex) {
         
            model.addAttribute("customer", customer);
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            Model model) {
        model.addAttribute("loginError", error);
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        return customerService.findByEmail(email)
                .filter(c -> c.getPassword().equals(password))
                .map(c -> {
                    session.setAttribute("customerId", c.getId());
                    session.setAttribute("customerName", c.getFullName());
                    return "redirect:/home"; 
                })
                .orElse("redirect:/login?error=Invalid+credentials");
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
  
        Long customerId = (Long) session.getAttribute("customerId");
        
     
        if (customerId == null) {
            Object userObj = session.getAttribute("loggedInUser");
            if (userObj instanceof Customer) {
                customerId = ((Customer) userObj).getId();
            }
        }

      
        if (customerId == null) {
            return "redirect:/login";
        }

        Customer customer = customerService.getById(customerId);
        model.addAttribute("customer", customer);
        return "profile";
    }

  
    @PostMapping("/update-profile")
    public String updateProfile(@ModelAttribute Customer customer, 
                                HttpSession session, 
                                RedirectAttributes redirectAttributes) {
        
        Long customerId = (Long) session.getAttribute("customerId");
        
     
        if (customerId == null) {
            Object userObj = session.getAttribute("loggedInUser");
            if (userObj instanceof Customer) {
                customerId = ((Customer) userObj).getId();
            }
        }

        if (customerId == null) return "redirect:/login";

  
        customer.setId(customerId);

        try {
        
            Customer updated = customerService.updateProfile(customer);
            
        
            session.setAttribute("customerName", updated.getFullName());
            session.setAttribute("loggedInUser", updated);
            
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully! ✅");
        } catch (Exception e) {
            e.printStackTrace(); 
            redirectAttributes.addFlashAttribute("error", "Update failed: " + e.getMessage());
        }
        
        return "redirect:/profile";
    }

   
    @PostMapping("/delete-account")
    public String deleteAccount(HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId != null) {
            customerService.deleteAccount(customerId);
            session.invalidate();
        }
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
