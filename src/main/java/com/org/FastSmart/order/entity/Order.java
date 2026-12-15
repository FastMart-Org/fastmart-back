package com.org.FastSmart.order.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.org.FastSmart.identity.entity.UserAccount;
import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {
    @Id private UUID id;
    @Column(name="order_number",nullable=false,unique=true,length=40) private String orderNumber;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="buyer_id",nullable=false) private UserAccount buyer;
    @Column(nullable=false,length=32) private String status;
    @Column(nullable=false,precision=19,scale=4) private BigDecimal subtotal;
    @Column(name="delivery_fee",nullable=false,precision=19,scale=4) private BigDecimal deliveryFee;
    @Column(name="discount_total",nullable=false,precision=19,scale=4) private BigDecimal discountTotal;
    @Column(name="commission_total",nullable=false,precision=19,scale=4) private BigDecimal commissionTotal;
    @Column(name="grand_total",nullable=false,precision=19,scale=4) private BigDecimal grandTotal;
    @Column(nullable=false,length=3) private String currency;
    @Column(name="shipping_address_snapshot",columnDefinition="text") private String shippingAddressSnapshot;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    protected Order() {}
    public Order(UserAccount buyer,String orderNumber,BigDecimal subtotal,String currency) { this.id=UUID.randomUUID();this.buyer=buyer;this.orderNumber=orderNumber;this.status="PENDING_PAYMENT";this.subtotal=subtotal;this.deliveryFee=BigDecimal.ZERO;this.discountTotal=BigDecimal.ZERO;this.commissionTotal=BigDecimal.ZERO;this.grandTotal=subtotal;this.currency=currency;this.createdAt=Instant.now();this.updatedAt=this.createdAt; }
    public Order(UserAccount buyer,String orderNumber,BigDecimal subtotal,BigDecimal deliveryFee,String currency){this(buyer,orderNumber,subtotal,currency);this.deliveryFee=deliveryFee;this.grandTotal=subtotal.add(deliveryFee);}
    public UUID getId(){return id;} public UserAccount getBuyer(){return buyer;} public String getOrderNumber(){return orderNumber;} public String getStatus(){return status;} public BigDecimal getSubtotal(){return subtotal;} public BigDecimal getDeliveryFee(){return deliveryFee;} public BigDecimal getDiscountTotal(){return discountTotal;} public BigDecimal getCommissionTotal(){return commissionTotal;} public BigDecimal getGrandTotal(){return grandTotal;} public String getCurrency(){return currency;} public String getShippingAddressSnapshot(){return shippingAddressSnapshot;} public Instant getCreatedAt(){return createdAt;}
    public void markPaid(){if(!status.equals("PENDING_PAYMENT"))throw new IllegalStateException("A encomenda não está pendente de pagamento.");status="PAID";updatedAt=Instant.now();}
    public void markPaymentFailed(){if(!status.equals("PENDING_PAYMENT"))throw new IllegalStateException("A encomenda não está pendente de pagamento.");status="PAYMENT_FAILED";updatedAt=Instant.now();}
    public void markRefunded(){if(!status.equals("PAID"))throw new IllegalStateException("Só encomendas pagas podem ser reembolsadas.");status="REFUNDED";updatedAt=Instant.now();}
    public void beginPayment(){if(status.equals("PAYMENT_FAILED")){status="PENDING_PAYMENT";updatedAt=Instant.now();}else if(!status.equals("PENDING_PAYMENT"))throw new IllegalStateException("A encomenda não aceita novo pagamento.");}
    public void setCommissionTotal(BigDecimal value){commissionTotal=value;updatedAt=Instant.now();}
    public void updateFulfillmentStatus(String value){status=value;updatedAt=Instant.now();}
}
