package com.app.service;

import com.app.dto.PageResponse;
import com.app.dto.ProductDto;

import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductDto addNewProduct(ProductDto productDto);
    PageResponse<ProductDto> getAllProducts(Pageable pageable);
    ProductDto updateProduct(Long id, ProductDto productDto);
    String deleteProduct(Long pid);
    ProductDto getById(Long id);
}
