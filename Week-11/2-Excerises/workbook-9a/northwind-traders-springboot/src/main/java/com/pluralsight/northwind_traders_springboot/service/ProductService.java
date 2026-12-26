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
        validateAndFormatProduct(product);
        return productRepository.save(product);
    }

    public Optional<Product> updateProduct(Long id, Product updatedProduct) {
        validateAndFormatProduct(updatedProduct);

        Optional<Product> existingOptional = productRepository.findById(id);

        if (existingOptional.isEmpty()) {
            return Optional.empty();
        }

        Product existing = existingOptional.get();
        existing.setName(updatedProduct.getName());
        existing.setCategoryId(updatedProduct.getCategoryId());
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

    public List<Product> getProductsByCategory(int categoryId) {
        return productRepository.findByCategoryId(categoryId);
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

    private void validateAndFormatProduct(Product product) {
        // 1. Reject null or blank name
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Product name is mandatory");
        }

        // 2. Reject null categoryId, or categoryId < 1 or > 8
        if (product.getCategoryId() == null || product.getCategoryId() < 1 || product.getCategoryId() > 8) {
            throw new IllegalArgumentException("Category id is invalid");
        }

        // 3. Reject null price, or price <= 0 (hint: price.compareTo(BigDecimal.ZERO) <= 0)
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price is invalid");
        }
        // 4. Format price to 2 decimal places:
        product.setPrice(product.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
    }
}
