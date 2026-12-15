package com.org.FastSmart.fulfillment.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.fulfillment.entity.DeliveryEvent;
public interface DeliveryEventRepository extends JpaRepository<DeliveryEvent,UUID>{List<DeliveryEvent> findByDeliveryIdOrderByOccurredAtAsc(UUID deliveryId);}
