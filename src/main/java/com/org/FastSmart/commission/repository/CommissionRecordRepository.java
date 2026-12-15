package com.org.FastSmart.commission.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.commission.entity.CommissionRecord;
public interface CommissionRecordRepository extends JpaRepository<CommissionRecord,UUID>{List<CommissionRecord> findBySellerStoreIdInOrderByCreatedAtDesc(Collection<UUID> storeIds);List<CommissionRecord> findByOrderItemOrderId(UUID orderId);}
