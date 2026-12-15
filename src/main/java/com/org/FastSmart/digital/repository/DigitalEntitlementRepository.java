package com.org.FastSmart.digital.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.digital.entity.DigitalEntitlement;
public interface DigitalEntitlementRepository extends JpaRepository<DigitalEntitlement,UUID>{List<DigitalEntitlement> findByBuyerIdAndRevokedAtIsNullOrderByGrantedAtDesc(UUID buyerId);boolean existsByBuyerIdAndProductIdAndRevokedAtIsNull(UUID buyerId,UUID productId);boolean existsByOrderItemId(UUID id);List<DigitalEntitlement> findByOrderItemOrderId(UUID orderId);}
