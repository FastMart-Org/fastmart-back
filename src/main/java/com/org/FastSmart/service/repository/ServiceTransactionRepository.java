package com.org.FastSmart.service.repository;
import com.org.FastSmart.service.entity.ServiceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ServiceTransactionRepository extends JpaRepository<ServiceTransaction,UUID> {
    Optional<ServiceTransaction> findByRequestId(UUID requestId);
}
