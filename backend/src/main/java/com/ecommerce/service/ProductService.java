package com.ecommerce.service;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    
    public Page<Product> getAllProducts(String keyword, @NonNull Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return productRepository.searchProducts(keyword.trim(), pageable);
        }
        return productRepository.findAll(pageable);
    }
    
    public Optional<Product> getProductById(@NonNull Long id) {
        return productRepository.findById(id);
    }
    
    @Transactional
    @NonNull
    public Product createProduct(@NonNull Product product) {
        return productRepository.save(product);
    }
    
    @Transactional
    @NonNull
    public Product updateProduct(@NonNull Long id, @NonNull Product productDetails) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("商品不存在，ID: " + id));
        
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        product.setCategory(productDetails.getCategory());
        product.setImageUrl(productDetails.getImageUrl());
        
        return productRepository.save(product);
    }
    
    @Transactional
    public void deleteProduct(@NonNull Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("商品不存在，ID: " + id);
        }
        productRepository.deleteById(id);
    }
}
