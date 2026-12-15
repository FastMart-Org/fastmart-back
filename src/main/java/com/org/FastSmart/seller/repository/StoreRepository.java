package com.org.FastSmart.seller.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.seller.entity.Store;
public interface StoreRepository extends JpaRepository<Store,UUID>{boolean existsBySlug(String slug);List<Store> findByStatus(String status);List<Store> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);}
