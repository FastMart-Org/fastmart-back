package com.org.FastSmart.seller.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.seller.entity.StoreMember;
public interface StoreMemberRepository extends JpaRepository<StoreMember,UUID>{List<StoreMember> findByStoreIdOrderByCreatedAtAsc(UUID storeId);List<StoreMember> findByUserIdAndStatus(UUID userId,String status);boolean existsByStoreIdAndUserIdAndStatus(UUID storeId,UUID userId,String status);boolean existsByStoreIdAndUserId(UUID storeId,UUID userId);}
