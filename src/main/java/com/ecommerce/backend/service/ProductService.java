
package com.ecommerce.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.ProductNotFoundException;
import com.ecommerce.backend.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Add a new product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }
// Filter products by price range
public Page<Product> filterByPriceRange(
        BigDecimal minPrice,
        BigDecimal maxPrice,
        int page,
        int size) {

    if (minPrice.compareTo(maxPrice) > 0) {
        throw new IllegalArgumentException(
                "Minimum price cannot be greater than maximum price");
    }

    Pageable pageable = PageRequest.of(page, size);

    return productRepository.findByPriceBetween(
            minPrice, maxPrice, pageable);
}
    // Ge// Filter products by category
public Page<Product> filterByCategory(
        String category,
        int page,
        int size) {

    Pageable pageable = PageRequest.of(page, size);

    return productRepository.findByCategoryContainingIgnoreCase(
            category, pageable);
}
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with ID: " + id));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStockQuantity(updatedProduct.getStockQuantity());

        return productRepository.save(existingProduct);
    }

    // Delete product
    public void deleteProduct(Long id) {

        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + id);
        }

        productRepository.deleteById(id);
    }

    // Pagination and sorting
    public Page<Product> getProducts(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findAll(pageable);
    }

    // Search products by name
    public Page<Product> searchProducts(
            String name,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        return productRepository.findByNameContainingIgnoreCase(
                name, pageable);
    }
}
