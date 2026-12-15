package com.org.FastSmart.fulfillment.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.fulfillment.entity.SellerOrder;
public interface SellerOrderRepository extends JpaRepository<SellerOrder,UUID>{List<SellerOrder> findByOrderId(UUID orderId);List<SellerOrder> findByStoreIdInAndStatusNotOrderByCreatedAtDesc(Collection<UUID> storeIds,String excludedStatus);Optional<SellerOrder> findByIdAndStoreId(UUID id,UUID storeId);List<SellerOrder> findByOrderOrderNumberAndOrderBuyerId(String orderNumber,UUID buyerId);}
