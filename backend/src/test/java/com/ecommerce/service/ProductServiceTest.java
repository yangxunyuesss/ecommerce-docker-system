package com.ecommerce.service;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private ProductService productService;
    
    private Product testProduct;
    
    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("测试商品");
        testProduct.setDescription("测试描述");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setStock(100);
        testProduct.setCategory("测试分类");
        testProduct.setImageUrl("http://example.com/image.jpg");
        testProduct.setCreatedAt(LocalDateTime.now());
    }
    
    @Test
    void testGetAllProducts_WithKeyword() {
        // Given
        String keyword = "测试";
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);
        
        when(productRepository.searchProducts(keyword, pageable)).thenReturn(productPage);
        
        // When
        Page<Product> result = productService.getAllProducts(keyword, pageable);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testProduct.getName(), result.getContent().get(0).getName());
        verify(productRepository, times(1)).searchProducts(keyword, pageable);
    }
    
    @Test
    void testGetAllProducts_WithoutKeyword() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products, pageable, 1);
        
        when(productRepository.findAll(pageable)).thenReturn(productPage);
        
        // When
        Page<Product> result = productService.getAllProducts(null, pageable);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(pageable);
    }
    
    @Test
    void testGetProductById_Found() {
        // Given
        Long id = 1L;
        when(productRepository.findById(id)).thenReturn(Optional.of(testProduct));
        
        // When
        Optional<Product> result = productService.getProductById(id);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(testProduct.getName(), result.get().getName());
        verify(productRepository, times(1)).findById(id);
    }
    
    @Test
    void testGetProductById_NotFound() {
        // Given
        Long id = 999L;
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        
        // When
        Optional<Product> result = productService.getProductById(id);
        
        // Then
        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findById(id);
    }
    
    @Test
    void testCreateProduct() {
        // Given
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        
        // When
        Product result = productService.createProduct(testProduct);
        
        // Then
        assertNotNull(result);
        assertEquals(testProduct.getName(), result.getName());
        verify(productRepository, times(1)).save(testProduct);
    }
    
    @Test
    void testUpdateProduct_Success() {
        // Given
        Long id = 1L;
        Product updatedProduct = new Product();
        updatedProduct.setName("更新后的商品");
        updatedProduct.setPrice(new BigDecimal("199.99"));
        
        when(productRepository.findById(id)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        
        // When
        Product result = productService.updateProduct(id, updatedProduct);
        
        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(id);
        verify(productRepository, times(1)).save(any(Product.class));
    }
    
    @Test
    void testUpdateProduct_NotFound() {
        // Given
        Long id = 999L;
        Product updatedProduct = new Product();
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            productService.updateProduct(id, updatedProduct);
        });
        verify(productRepository, times(1)).findById(id);
        verify(productRepository, never()).save(any());
    }
    
    @Test
    void testDeleteProduct_Success() {
        // Given
        Long id = 1L;
        when(productRepository.existsById(id)).thenReturn(true);
        doNothing().when(productRepository).deleteById(id);
        
        // When
        productService.deleteProduct(id);
        
        // Then
        verify(productRepository, times(1)).existsById(id);
        verify(productRepository, times(1)).deleteById(id);
    }
    
    @Test
    void testDeleteProduct_NotFound() {
        // Given
        Long id = 999L;
        when(productRepository.existsById(id)).thenReturn(false);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            productService.deleteProduct(id);
        });
        verify(productRepository, times(1)).existsById(id);
        verify(productRepository, never()).deleteById(any());
    }
}
