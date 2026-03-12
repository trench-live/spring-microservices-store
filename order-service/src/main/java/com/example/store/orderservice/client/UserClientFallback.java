package com.example.store.orderservice.client;

import com.example.store.common.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UserClientFallback implements UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClientFallback.class);

    @Override
    public UserDto getUserById(Long id) {
        log.warn("Fallback for user-service triggered for user id={}", id);
        return null;
    }
}
