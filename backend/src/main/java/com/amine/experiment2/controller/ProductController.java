
package com.amine.experiment2.controller;

import com.amine.experiment2.entity.Product;
import com.amine.experiment2.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long id) {

        Product product = productService.getProductById(id);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(product);
    }

    // Search products by name
    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String keyword) {

        return productService.searchProducts(keyword);
    }

    // Create product
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody Product product) {

        productService.createProduct(product);

        return ResponseEntity.status(201).body(productService.getProductById(product.getId()));
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {

        product.setId(id);

        int result = productService.updateProduct(product);

        if (result == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productService.getProductById(id));
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        int result = productService.deleteProduct(id);

        if (result == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Dashboard statistics
    @GetMapping("/stats")
    public Map<String, Object> getStatistics() {

        var products = productService.getAllProducts();
        var categories = products.stream().collect(java.util.stream.Collectors.groupingBy(Product::getCategory, java.util.TreeMap::new, java.util.stream.Collectors.counting()));
        return Map.of("totalProducts", products.size(), "inventoryValue", products.stream().map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock()))).reduce(BigDecimal.ZERO, BigDecimal::add),
          "totalStock", products.stream().mapToLong(Product::getStock).sum(), "lowStockCount", products.stream().filter(p -> p.getStock() <= 10).count(),
          "categoryCount", categories.size(), "categories", categories, "recentProducts", products.stream().limit(5).toList(), "lowStockProducts", products.stream().filter(p -> p.getStock() <= 10).toList());
    }
}
