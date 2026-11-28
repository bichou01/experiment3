
package com.amine.experiment2.service;

import com.amine.experiment2.entity.Product;
import com.amine.experiment2.mapper.ProductMapper;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productMapper.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {
        return productMapper.findById(id);
    }

    // Search products
    public List<Product> searchProducts(String keyword) {
        return productMapper.searchByName(keyword);
    }

    // Create product
    public int createProduct(Product product) {
        return productMapper.insert(product);
    }

    // Update product
    public int updateProduct(Product product) {
        return productMapper.update(product);
    }

    // Delete product
    public int deleteProduct(Long id) {
        return productMapper.deleteById(id);
    }

    // Count products
    public long countProducts() {
        return productMapper.countProducts();
    }

    // Calculate inventory value
    public BigDecimal getTotalInventoryValue() {
        return productMapper.getTotalInventoryValue();
    }
}
