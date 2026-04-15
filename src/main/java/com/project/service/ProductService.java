package com.project.service;

import com.project.model.Category;
import com.project.model.Product;
import com.project.repository.CategoryRepository;
import com.project.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }


    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product create(Product product) {
        return productRepository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        existing.setCategory(updated.getCategory());
        existing.setImageUrl(updated.getImageUrl());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return Collections.emptyList();

        try {
          
            return productRepository.findByNameContainingIgnoreCase(keyword.trim());
        } catch (Throwable ignore) {
            
            final String q = keyword.trim().toLowerCase();
            return productRepository.findAll().stream()
                    .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(q))
                            || (p.getDescription() != null && p.getDescription().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }
    }

    public List<Product> getByCategory(Long categoryId) {
        Category cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        try {
            return productRepository.findByCategory(cat);
        } catch (Throwable ignore) {
           
            final Long cid = cat.getId();
            return productRepository.findAll().stream()
                    .filter(p -> p.getCategory() != null && cid.equals(p.getCategory().getId()))
                    .collect(Collectors.toList());
        }
    }

   
    public List<Product> getProductsByCategory(String slug) {
        if (slug == null || slug.isBlank()) return Collections.emptyList();
        String normalized = normalizeSlug(slug);

        // Attempt to find a Category entity by common repository methods.
        Optional<Category> maybeCategory = findCategoryBySlugOrName(normalized);

        if (maybeCategory.isPresent()) {
            Category category = maybeCategory.get();
            try {
         
                return productRepository.findByCategory(category);
            } catch (Throwable ignore) {
               
                final Long cid = category.getId();
                return productRepository.findAll().stream()
                        .filter(p -> p.getCategory() != null && cid.equals(p.getCategory().getId()))
                        .collect(Collectors.toList());
            }
        }

     
        final String q = normalized.toLowerCase();
        return productRepository.findAll().stream()
                .filter(p -> {
                    if (p.getCategory() == null) return false;
                    String catName = p.getCategory().getName() != null ? p.getCategory().getName().toLowerCase() : "";
                    String catSlug = p.getCategory().getSlug() != null ? p.getCategory().getSlug().toLowerCase() : "";
                    return catName.contains(q) || catSlug.contains(q);
                })
                .collect(Collectors.toList());
    }

   
    public Page<Product> getProductsByCategory(String slug, Pageable pageable) {
        if (slug == null || slug.isBlank()) return new PageImpl<>(Collections.emptyList(), pageable, 0);
        String normalized = normalizeSlug(slug);

        Optional<Category> maybeCategory = findCategoryBySlugOrName(normalized);

        if (maybeCategory.isPresent()) {
            Category category = maybeCategory.get();
            try {
             
                return productRepository.findByCategory(category, pageable);
            } catch (Throwable ignore) {
              
                List<Product> list = getProductsByCategory(normalized);
                int start = (int) pageable.getOffset();
                int end = Math.min(start + pageable.getPageSize(), list.size());
                List<Product> content = (start <= end) ? list.subList(start, end) : Collections.emptyList();
                return new PageImpl<>(content, pageable, list.size());
            }
        }

   
        List<Product> filtered = getProductsByCategory(normalized);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<Product> content = (start <= end) ? filtered.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(content, pageable, filtered.size());
    }

    
    private String normalizeSlug(String raw) {
        String s = raw.trim().toLowerCase();
    
        if (s.endsWith("ies")) { 

        } else if (s.endsWith("s") && s.length() > 3) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    
    private Optional<Category> findCategoryBySlugOrName(String normalized) {
        if (normalized == null || normalized.isEmpty()) return Optional.empty();

        try {
        
            Optional<Category> bySlug = categoryRepository.findBySlugIgnoreCase(normalized);
            if (bySlug != null && bySlug.isPresent()) return bySlug;
        } catch (Throwable ignore) {
     
        }

        try {
            Optional<Category> byName = categoryRepository.findByNameIgnoreCase(normalized);
            if (byName != null && byName.isPresent()) return byName;
        } catch (Throwable ignore) {
         
        }

        try {
            Long id = Long.parseLong(normalized);
            return categoryRepository.findById(id);
        } catch (Throwable ignore) {
            
        }

        return Optional.empty();
    }
}
