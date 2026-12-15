package com.org.FastSmart.digital.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.digital.entity.DigitalAsset;
public interface DigitalAssetRepository extends JpaRepository<DigitalAsset,UUID>{List<DigitalAsset> findByProductIdOrderByCreatedAtAsc(UUID productId);Optional<DigitalAsset> findByIdAndProductId(UUID id,UUID productId);}
