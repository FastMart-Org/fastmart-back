package com.org.FastSmart.cart.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.cart.entity.Cart;
public interface CartRepository extends JpaRepository<Cart,UUID>{Optional<Cart> findFirstByUserIdAndStatus(UUID userId,String status);}
