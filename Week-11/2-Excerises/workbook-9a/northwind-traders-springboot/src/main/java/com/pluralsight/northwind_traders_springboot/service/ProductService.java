package com.pluralsight.northwind_traders_springboot.service;


import com.pluralsight.northwind_traders_springboot.dto.ActiveDiscountResponse;
import com.pluralsight.northwind_traders_springboot.model.Product;
import com.pluralsight.northwind_traders_springboot.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final DiscountService discountService;

    public ProductService(ProductRepository productRepository, @Qualifier("holidayDiscountService") DiscountService discountService) {
        this.productRepository = productRepository;
        this.discountService = discountService;
        System.out.printf("\nProductService is using the %s discount (%.2f%%)\n\n", discountService.getName(), discountService.getPercentage());
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Optional<Product> updateProduct(Long id, Product updatedProduct) {
        Optional<Product> existingOptional = productRepository.findById(id);

        if (existingOptional.isEmpty()) {
            return Optional.empty();
        }

        Product existing = existingOptional.get();
        existing.setName(updatedProduct.getName());
        existing.setCategory(updatedProduct.getCategory());
        existing.setPrice(updatedProduct.getPrice());

        Product saved = productRepository.save(existing);
        return Optional.of(saved);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> getProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryContainingIgnoreCase(category);
    }

    public List<Product> getProductsByPrice(BigDecimal price) {
        return productRepository.findByPrice(price);
    }

    public ActiveDiscountResponse getActiveDiscount() {
        return new ActiveDiscountResponse(
                discountService.getName(),
                discountService.getPercentage()
        );
    }
}
