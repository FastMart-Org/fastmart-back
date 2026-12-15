package com.org.FastSmart.catalog.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.catalog.entity.ProductMedia;
public interface ProductMediaRepository extends JpaRepository<ProductMedia,UUID>{List<ProductMedia> findByProductIdOrderBySortOrderAsc(UUID productId);Optional<ProductMedia> findByIdAndProductId(UUID id,UUID productId);void deleteByIdAndProductId(UUID id,UUID productId);}
