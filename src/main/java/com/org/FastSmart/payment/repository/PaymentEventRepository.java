package com.org.FastSmart.payment.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.payment.entity.PaymentEvent;
public interface PaymentEventRepository extends JpaRepository<PaymentEvent,UUID>{boolean existsByProviderEventId(String providerEventId);}
