package com.org.FastSmart.digital.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.digital.entity.DigitalCartItem;
public interface DigitalCartItemRepository extends JpaRepository<DigitalCartItem,UUID>{List<DigitalCartItem> findByCartIdOrderByAddedAtAsc(UUID cartId);Optional<DigitalCartItem> findByCartIdAndProductId(UUID cartId,UUID productId);Optional<DigitalCartItem> findByIdAndCartId(UUID id,UUID cartId);void deleteByCartIdAndId(UUID cartId,UUID id);}
