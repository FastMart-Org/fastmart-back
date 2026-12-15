package com.org.FastSmart.order.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.order.entity.Order;
public interface OrderRepository extends JpaRepository<Order,UUID>{List<Order> findByBuyerIdOrderByCreatedAtDesc(UUID buyerId);Optional<Order> findByIdAndBuyerId(UUID id,UUID buyerId);Optional<Order> findByOrderNumberAndBuyerId(String orderNumber,UUID buyerId);}
