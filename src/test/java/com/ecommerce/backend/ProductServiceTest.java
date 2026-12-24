
package com.ecommerce.backend;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.ProductNotFoundException;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Create sample product
    private Product createProduct() {
        Product product = new Product();

        product.setName("Laptop");
        product.setDescription("Dell Laptop");
        product.setPrice(BigDecimal.valueOf(55000));
        product.setStockQuantity(10);
        product.setCategory("Laptops");

        return product;
    }

    // 1. Test adding product
    @Test
    void testAddProduct() {

        Product product = createProduct();

        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.addProduct(product);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());

        verify(productRepository, times(1)).save(product);
    }

    // 2. Test getting all products
    @Test
    void testGetAllProducts() {

        List<Product> products = List.of(createProduct());

        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        verify(productRepository, times(1)).findAll();
    }

    // 3. Test getting product by ID
    @Test
    void testGetProductById() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals("Laptop", result.get().getName());
    }

    // 4. Test updating product
    @Test
    void testUpdateProduct() {

        Product existingProduct = createProduct();

        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Laptop");
        updatedProduct.setDescription("Updated Dell Laptop");
        updatedProduct.setPrice(BigDecimal.valueOf(60000));
        updatedProduct.setStockQuantity(15);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        Product result = productService.updateProduct(1L, updatedProduct);

        assertEquals("Updated Laptop", result.getName());
        assertEquals(BigDecimal.valueOf(60000), result.getPrice());
        assertEquals(15, result.getStockQuantity());
    }

    // 5. Test updating product that does not exist
    @Test
    void testUpdateProductNotFound() {

        when(productRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(100L, createProduct())
        );
    }

    // 6. Test deleting product
    @Test
    void testDeleteProduct() {

        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository, times(1)).deleteById(1L);
    }

    // 7. Test deleting product that does not exist
    @Test
    void testDeleteProductNotFound() {

        when(productRepository.existsById(100L)).thenReturn(false);

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(100L)
        );

        verify(productRepository, never()).deleteById(100L);
    }

    // 8. Test pagination and sorting
    @Test
    void testGetProductsPaginationAndSorting() {

        Product product = createProduct();

        Pageable pageable = PageRequest.of(
                0, 5, Sort.by("price").ascending());

        Page<Product> expectedPage =
                new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<Product> result =
                productService.getProducts(0, 5, "price", "asc");

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getName());

        verify(productRepository).findAll(any(Pageable.class));
    }

    // 9. Test searching products by name
    @Test
    void testSearchProducts() {

        Product product = createProduct();

        Pageable pageable = PageRequest.of(0, 5);

        Page<Product> expectedPage =
                new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findByNameContainingIgnoreCase(
                "Laptop", pageable))
                .thenReturn(expectedPage);

        Page<Product> result =
                productService.searchProducts("Laptop", 0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getName());
    }

    // 10. Test filtering products by category
    @Test
    void testFilterByCategory() {

        Product product = createProduct();

        Pageable pageable = PageRequest.of(0, 5);

        Page<Product> expectedPage =
                new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findByCategoryContainingIgnoreCase(
                "Laptops", pageable))
                .thenReturn(expectedPage);

        Page<Product> result =
                productService.filterByCategory("Laptops", 0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptops", result.getContent().get(0).getCategory());
    }

    // 11. Test filtering products by price range
    @Test
    void testFilterByPriceRange() {

        Product product = createProduct();

        Pageable pageable = PageRequest.of(0, 5);

        Page<Product> expectedPage =
                new PageImpl<>(List.of(product), pageable, 1);

        BigDecimal minPrice = BigDecimal.valueOf(50000);
        BigDecimal maxPrice = BigDecimal.valueOf(70000);

        when(productRepository.findByPriceBetween(
                minPrice, maxPrice, pageable))
                .thenReturn(expectedPage);

        Page<Product> result = productService.filterByPriceRange(
                minPrice, maxPrice, 0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals(BigDecimal.valueOf(55000),
                result.getContent().get(0).getPrice());
    }

    // 12. Test invalid price range
    @Test
    void testFilterByInvalidPriceRange() {

        BigDecimal minPrice = BigDecimal.valueOf(70000);
        BigDecimal maxPrice = BigDecimal.valueOf(50000);

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.filterByPriceRange(
                        minPrice, maxPrice, 0, 5)
        );

        verify(productRepository, never()).findByPriceBetween(
                any(BigDecimal.class),
                any(BigDecimal.class),
                any(Pageable.class)
        );
    }
}
