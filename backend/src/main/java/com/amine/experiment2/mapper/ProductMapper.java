
package com.amine.experiment2.mapper;

import com.amine.experiment2.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    // Get all products
    @Select("SELECT * FROM products ORDER BY created_at DESC, id DESC")
    List<Product> findAll();

    // Get product by ID
    @Select("SELECT * FROM products WHERE id = #{id}")
    Product findById(Long id);

    // Search products by name
    @Select("""
        SELECT * FROM products
        WHERE name LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%') OR category LIKE CONCAT('%', #{keyword}, '%')
        ORDER BY id DESC
        """)
    List<Product> searchByName(String keyword);

    // Insert a new product
    @Insert("""
        INSERT INTO products
        (name, description, category, price, stock, image_url)
        VALUES
        (#{name}, #{description}, #{category}, #{price}, #{stock}, #{imageUrl})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    // Update product
    @Update("""
        UPDATE products
        SET name = #{name},
            description = #{description},
            category = #{category},
            price = #{price},
            stock = #{stock}, image_url = COALESCE(#{imageUrl}, image_url)
        WHERE id = #{id}
        """)
    int update(Product product);

    // Delete product
    @Delete("DELETE FROM products WHERE id = #{id}")
    int deleteById(Long id);

    // Count products
    @Select("SELECT COUNT(*) FROM products")
    long countProducts();

    // Calculate total inventory value
    @Select("SELECT COALESCE(SUM(price * stock), 0) FROM products")
    java.math.BigDecimal getTotalInventoryValue();
}
