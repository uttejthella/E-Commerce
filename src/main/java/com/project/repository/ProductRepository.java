package com.project.repository;

import com.project.model.Product;
import com.project.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(Category category);

    Page<Product> findByCategory(Category category, Pageable pageable);
    Optional<Product> findByNameIgnoreCase(String name);


    List<Product> findByNameContainingIgnoreCase(String keyword);
}
