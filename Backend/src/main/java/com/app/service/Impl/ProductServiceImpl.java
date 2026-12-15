package com.app.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.app.custom_exception.CustomException;
import com.app.dto.PageResponse;
import com.app.dto.ProductDto;
import com.app.entities.Product;
import com.app.repository.ProductRepository;
import com.app.service.ProductService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepository productRepository;

	@Override
	public ProductDto addNewProduct(ProductDto productDto) {
		Product product = productDto.toEntity();
		Product saved = productRepository.save(product);
		return ProductDto.fromEntity(saved);
	}

	@Override
	public PageResponse<ProductDto> getAllProducts(Pageable pageable) {
		Page<Product> page = productRepository.findAll(pageable);
		return PageResponse.of(page.map(ProductDto::fromEntity));
	}

	@Override
	public ProductDto updateProduct(Long id, ProductDto productDto) {
		if (!productRepository.existsById(id)) {
			throw new CustomException("Product not found with id: " + id);
		}
		Product product = productDto.toEntity();
		product.setId(id);
		Product saved = productRepository.save(product);
		return ProductDto.fromEntity(saved);
	}

	@Override
	public String deleteProduct(Long pid) {
		if (!productRepository.existsById(pid)) {
			throw new CustomException("Product not found with id: " + pid);
		}
		productRepository.deleteById(pid);
		return "Product deleted successfully";
	}

	@Override
	public ProductDto getById(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new CustomException("Product not found with id: " + id));
		return ProductDto.fromEntity(product);
	}

}
