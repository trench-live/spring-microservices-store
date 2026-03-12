package com.example.store.productservice.config;

import com.example.store.productservice.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    public CommandLineRunner seedProducts(ProductService productService) {
        return args -> productService.seedProducts();
    }
}
