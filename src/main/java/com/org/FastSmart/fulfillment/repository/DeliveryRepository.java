package com.org.FastSmart.fulfillment.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.fulfillment.entity.Delivery;
public interface DeliveryRepository extends JpaRepository<Delivery,UUID>{Optional<Delivery> findBySellerOrderId(UUID sellerOrderId);Optional<Delivery> findByIdAndSellerOrderOrderBuyerId(UUID id,UUID buyerId);}
