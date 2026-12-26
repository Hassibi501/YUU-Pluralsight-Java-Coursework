package com.pluralsight.northwind_traders_springboot.service;

import com.pluralsight.northwind_traders_springboot.dto.ActiveDiscountResponse;
import com.pluralsight.northwind_traders_springboot.model.Product;
import com.pluralsight.northwind_traders_springboot.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository mockProductRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        mockProductRepository = mock(ProductRepository.class);
        productService = new ProductService(mockProductRepository, new StandardDiscountService());
    }

    private Product buildProduct(String name, Integer categoryId, BigDecimal price) {
        Product product = new Product();
        product.setName(name);
        product.setCategoryId(categoryId);
        product.setPrice(price);
        return product;
    }

    // --- Validation rules (createProduct) ---

    @Test
    void createProduct_rejectsNullName() {
        Product invalidProduct = buildProduct(null, 3, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsBlankName() {
        Product invalidProduct = buildProduct("   ", 3, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsNullPrice() {
        Product invalidProduct = buildProduct("Chai Tea", 3, null);
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsNegativePrice() {
        Product invalidProduct = buildProduct("Chai Tea", 3, new BigDecimal("-1.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsZeroPrice() {
        Product invalidProduct = buildProduct("Chai Tea", 3, BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsNullCategoryId() {
        Product invalidProduct = buildProduct("Chai Tea", null, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsCategoryIdBelowOne() {
        Product invalidProduct = buildProduct("Chai Tea", 0, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_rejectsCategoryIdAboveEight() {
        Product invalidProduct = buildProduct("Chai Tea", 9, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
    }

    // --- Validation rules (updateProduct) ---

    @Test
    void updateProduct_rejectsBlankName() {
        Product invalidUpdate = buildProduct("   ", 3, new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(1L, invalidUpdate));
    }

    @Test
    void updateProduct_rejectsNegativePrice() {
        Product invalidUpdate = buildProduct("Chai Tea", 3, new BigDecimal("-5.00"));
        assertThrows(IllegalArgumentException.class, () -> productService.updateProduct(1L, invalidUpdate));
    }

    // --- Price formatting & happy-path writes ---

    @Test
    void createProduct_formatsWholeNumberPriceToTwoDecimalPlaces() {
        when(mockProductRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        Product sampleProduct = buildProduct("Chai Tea", 1, new BigDecimal("10"));

        Product saved = productService.createProduct(sampleProduct);

        assertEquals(new BigDecimal("10.00"), saved.getPrice());
    }

    @Test
    void createProduct_roundsPriceWithExtraDecimalsToTwoDecimalPlaces() {
        when(mockProductRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        Product sampleProduct = buildProduct("Chai Tea", 1, new BigDecimal("12.345"));

        Product saved = productService.createProduct(sampleProduct);

        assertEquals(new BigDecimal("12.35"), saved.getPrice());
    }

    @Test
    void updateProduct_updatesFieldsAndFormatsPriceWhenFound() {
        Product existingProduct = buildProduct("Old Tea", 1, new BigDecimal("5.00"));
        Product incomingUpdate = buildProduct("New Tea", 3, new BigDecimal("18.5"));
        when(mockProductRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(mockProductRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Product> result = productService.updateProduct(1L, incomingUpdate);

        assertTrue(result.isPresent());
        assertEquals("New Tea", result.get().getName());
        assertEquals(3, result.get().getCategoryId());
        assertEquals(new BigDecimal("18.50"), result.get().getPrice());
    }

    @Test
    void updateProduct_returnsEmptyOptionalWhenIdDoesNotExist() {
        Product validUpdate = buildProduct("New Tea", 3, new BigDecimal("18.50"));
        when(mockProductRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.updateProduct(999L, validUpdate);

        assertTrue(result.isEmpty());
        verify(mockProductRepository, never()).save(any());
    }

    // --- Reads, delete, and discount ---

    @Test
    void getAllProducts_returnsAllProductsFromRepository() {
        List<Product> expected = List.of(
                buildProduct("Chai Tea", 1, new BigDecimal("18.00")),
                buildProduct("Stroopwafels", 3, new BigDecimal("4.50"))
        );
        when(mockProductRepository.findAll()).thenReturn(expected);

        List<Product> result = productService.getAllProducts();

        assertEquals(2, result.size());
        assertEquals("Chai Tea", result.get(0).getName());
    }

    @Test
    void getProductById_returnsEmptyOptionalWhenIdDoesNotExist() {
        when(mockProductRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteProduct_callsRepositoryDeleteById() {
        productService.deleteProduct(1L);
        verify(mockProductRepository).deleteById(1L);
    }

    @Test
    void getProductsByName_returnsMatchingProducts() {
        List<Product> expected = List.of(buildProduct("Chai Tea", 1, new BigDecimal("18.00")));
        when(mockProductRepository.findByNameContainingIgnoreCase("tea")).thenReturn(expected);

        List<Product> result = productService.getProductsByName("tea");

        assertEquals(1, result.size());
    }

    @Test
    void getProductsByCategory_returnsMatchingProducts() {
        List<Product> expected = List.of(buildProduct("Stroopwafels", 3, new BigDecimal("4.50")));
        when(mockProductRepository.findByCategoryId(3)).thenReturn(expected);

        List<Product> result = productService.getProductsByCategory(3);

        assertEquals(1, result.size());
    }

    @Test
    void getProductsByPrice_returnsMatchingProducts() {
        BigDecimal targetPrice = new BigDecimal("4.50");
        List<Product> expected = List.of(buildProduct("Stroopwafels", 3, targetPrice));
        when(mockProductRepository.findByPrice(targetPrice)).thenReturn(expected);

        List<Product> result = productService.getProductsByPrice(targetPrice);

        assertEquals(1, result.size());
    }

    @Test
    void getActiveDiscount_returnsStandardDiscountDetails() {
        ActiveDiscountResponse response = productService.getActiveDiscount();

        assertEquals("Standard", response.name());
        assertEquals(5.0, response.percentage());
    }
}