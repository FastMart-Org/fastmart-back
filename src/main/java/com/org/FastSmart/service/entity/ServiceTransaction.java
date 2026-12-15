package com.org.FastSmart.service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="service_transactions")
public class ServiceTransaction {
    @Id private UUID id;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="service_request_id",nullable=false,unique=true)
    private ServiceRequest request;
    @Column(name="payment_id") private UUID paymentId;
    @Column(nullable=false,precision=19,scale=4) private BigDecimal amount;
    @Column(name="commission_amount",nullable=false,precision=19,scale=4) private BigDecimal commissionAmount;
    @Column(nullable=false,length=24) private String status;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected ServiceTransaction() { }
    public UUID getId(){return id;} public ServiceRequest getRequest(){return request;}
    public UUID getPaymentId(){return paymentId;} public BigDecimal getAmount(){return amount;}
    public BigDecimal getCommissionAmount(){return commissionAmount;} public String getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;}
}
