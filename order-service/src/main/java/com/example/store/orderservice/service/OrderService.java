package com.example.store.orderservice.service;

import com.example.store.common.dto.OrderRequestDto;
import com.example.store.common.dto.OrderResponseDto;
import com.example.store.common.dto.ProductDto;
import com.example.store.common.dto.UserDto;
import com.example.store.orderservice.client.ProductClient;
import com.example.store.orderservice.client.UserClient;
import com.example.store.orderservice.entity.StoreOrder;
import com.example.store.orderservice.mapper.OrderMapper;
import com.example.store.orderservice.repository.OrderRepository;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository,
                        UserClient userClient,
                        ProductClient productClient,
                        OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.productClient = productClient;
        this.orderMapper = orderMapper;
    }

    @HystrixCommand(fallbackMethod = "createOrderFallback")
    public OrderResponseDto createOrder(OrderRequestDto request) {
        validateOrderRequest(request);

        UserDto user = userClient.getUserById(request.getUserId());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable");
        }

        ProductDto product = productClient.getProductById(request.getProductId());
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        StoreOrder order = new StoreOrder();
        order.setUserId(user.getId());
        order.setUsername(user.getUsername());
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(product.getPrice());
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());

        return orderMapper.toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    @HystrixCommand(fallbackMethod = "getOrderByIdFallback")
    public OrderResponseDto getOrderById(Long id) {
        return orderMapper.toDto(orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found")));
    }

    @Transactional(readOnly = true)
    @HystrixCommand(fallbackMethod = "getOrdersByUserIdFallback")
    public List<OrderResponseDto> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderResponseDto createOrderFallback(OrderRequestDto request, Throwable throwable) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Order creation is temporarily unavailable: " + throwable.getMessage());
    }

    public OrderResponseDto getOrderByIdFallback(Long id, Throwable throwable) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Order service fallback triggered: " + throwable.getMessage());
    }

    public List<OrderResponseDto> getOrdersByUserIdFallback(Long userId, Throwable throwable) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Orders for user are temporarily unavailable: " + throwable.getMessage());
    }

    private void validateOrderRequest(OrderRequestDto request) {
        if (request.getUserId() == null || request.getProductId() == null
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid userId, productId and quantity are required");
        }
    }
}
