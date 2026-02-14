package com.example.shophomework.service;

import com.example.shophomework.dto.ProductDTO;
import com.example.shophomework.entity.Product;

import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();
    List<ProductDTO> getProductsByCategory(Long categoryId);
    ProductDTO getProductById(Long id);
    ProductDTO createProduct(ProductDTO productDTO, Long userId);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    void deleteProduct(Long id);
    Product findById(Long id);
}

