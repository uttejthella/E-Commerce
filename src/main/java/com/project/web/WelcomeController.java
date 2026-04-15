package com.project.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;
import java.util.stream.Collectors;

@Controller
public class WelcomeController {

    @GetMapping("/welcome")
    public String welcome(HttpSession session, Model model) {
        Object customerName = session.getAttribute("customerName");
        if (customerName != null) {
            String name = customerName.toString().trim();
            if (!name.isEmpty()) {
          
                String titleCase = Arrays.stream(name.split("\\s+"))
                        .map(w -> {
                            if (w.length() == 1) return w.toUpperCase();
                            return w.substring(0, 1).toUpperCase() + w.substring(1).toLowerCase();
                        })
                        .collect(Collectors.joining(" "));
                model.addAttribute("customerName", titleCase);
            } else {
                model.addAttribute("customerName", name);
            }
        }
        return "welcome";
    }
}
