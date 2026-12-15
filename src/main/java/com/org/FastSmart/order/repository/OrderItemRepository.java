package com.org.FastSmart.order.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.order.entity.OrderItem;
public interface OrderItemRepository extends JpaRepository<OrderItem,UUID>{List<OrderItem> findByOrderId(UUID orderId);}
