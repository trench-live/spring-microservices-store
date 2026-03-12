package com.example.store.productservice.service;

import com.example.store.common.dto.ProductDto;
import com.example.store.productservice.dto.ProductCreateRequest;
import com.example.store.productservice.dto.ProductUpdateRequest;
import com.example.store.productservice.entity.Product;
import com.example.store.productservice.mapper.ProductMapper;
import com.example.store.productservice.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        return productMapper.toDto(findProduct(id));
    }

    public ProductDto createProduct(ProductCreateRequest request) {
        validateCreateRequest(request);

        Product product = new Product();
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        return productMapper.toDto(productRepository.save(product));
    }

    public ProductDto updateProduct(Long id, ProductUpdateRequest request) {
        Product product = findProduct(id);

        if (request.getName() != null && !request.getName().isBlank()) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }

        return productMapper.toDto(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        productRepository.delete(findProduct(id));
    }

    public void seedProducts() {
        if (productRepository.count() > 0) {
            return;
        }

        createDemoProduct("SKU-1001", "Mechanical Keyboard", "Compact mechanical keyboard", new BigDecimal("79.99"));
        createDemoProduct("SKU-1002", "Wireless Mouse", "Ergonomic wireless mouse", new BigDecimal("39.99"));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void validateCreateRequest(ProductCreateRequest request) {
        if (request.getSku() == null || request.getSku().isBlank()
                || request.getName() == null || request.getName().isBlank()
                || request.getDescription() == null || request.getDescription().isBlank()
                || request.getPrice() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All product fields are required");
        }
        if (productRepository.existsBySku(request.getSku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU already exists");
        }
    }

    private void createDemoProduct(String sku, String name, String description, BigDecimal price) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        productRepository.save(product);
    }
}
