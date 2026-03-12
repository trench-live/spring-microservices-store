package com.example.store.orderservice.repository;

import com.example.store.orderservice.entity.StoreOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<StoreOrder, Long> {

    List<StoreOrder> findByUserId(Long userId);
}
