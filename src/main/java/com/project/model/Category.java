package com.project.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;   

    @Column(nullable = false, unique = true)
    private String slug;  

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

 

    public Category() {}

    public Category(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

   

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        if (this.slug == null || this.slug.isBlank()) {
            this.slug = generateSlug(name);
        }
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug != null ? slug.toLowerCase().trim() : null;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    
    private String generateSlug(String name) {
        return name.toLowerCase()
                   .trim()
                   .replaceAll("[^a-z0-9 ]", "")
                   .replaceAll("\\s+", "-");
    }
}
