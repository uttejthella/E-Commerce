package com.project.web;

import com.project.model.Product;
import com.project.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

   

    @GetMapping("/{slug}")
    public String categoryPage(@PathVariable("slug") String slug, Model model, HttpSession session) {
        if (slug == null) slug = "";
        String normalized = slug.trim().toLowerCase();

        List<Product> products;
        try {
      
            products = productService.getProductsByCategory(normalized);
            if (products == null || products.isEmpty()) {
       
                products = productService.getAllProducts();
            }
        } catch (NoSuchMethodError | AbstractMethodError | UnsupportedOperationException ex) {
        
            products = productService.getAllProducts();
        } catch (Exception ex) {
         
            products = productService.getAllProducts();
        }

        model.addAttribute("categorySlug", normalized);
        model.addAttribute("categoryName", titleize(normalized));
        model.addAttribute("products", products);

        Object customerName = session.getAttribute("customerName");
        if (customerName != null) model.addAttribute("customerName", customerName.toString());

        if (normalized.equals("fruit") ) {
            return "fruit";         
        } else if (normalized.equals("vegetable") ) {
            return "vegetable";      
        } else if (normalized.equals("dairy")) {
            return "dairy";           
        } else if (normalized.equals("bakery")) {
            return "bakery";
        } else if (normalized.equals("snacks")) {
            return "snacks";
        }else if (normalized.equals("beverages")) {
            return "beverages";
        }else if (normalized.equals("herbs")) {
            return "herbs";
        } else {
                       return "category";
        }
    }

    private String titleize(String slug) {
        if (slug == null || slug.isBlank()) return "Category";
        String s = slug.replace('-', ' ').trim();
        if (s.isEmpty()) return "Category";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
