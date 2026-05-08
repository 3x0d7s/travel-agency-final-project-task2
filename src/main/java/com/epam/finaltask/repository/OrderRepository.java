package com.epam.finaltask.repository;

import com.epam.finaltask.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByVoucherId(UUID voucherId);
    List<Order> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    void deleteByVoucherId(UUID voucherId);
}
