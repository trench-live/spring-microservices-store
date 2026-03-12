package com.example.store.userservice.config;

import com.example.store.userservice.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    public CommandLineRunner seedAdmin(UserService userService) {
        return args -> userService.ensureAdminUser();
    }
}
