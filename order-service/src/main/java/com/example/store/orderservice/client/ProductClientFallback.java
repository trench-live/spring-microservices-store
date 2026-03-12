package com.example.store.orderservice.client;

import com.example.store.common.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductClientFallback implements ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClientFallback.class);

    @Override
    public ProductDto getProductById(Long id) {
        log.warn("Fallback for product-service triggered for product id={}", id);
        return null;
    }
}
