package com.org.FastSmart.cart.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.cart.entity.CartItem;
public interface CartItemRepository extends JpaRepository<CartItem,UUID>{List<CartItem> findByCartIdOrderByAddedAtAsc(UUID cartId);Optional<CartItem> findByCartIdAndProductId(UUID cartId,UUID productId);Optional<CartItem> findByIdAndCartId(UUID id,UUID cartId);void deleteByCartIdAndId(UUID cartId,UUID id);}
