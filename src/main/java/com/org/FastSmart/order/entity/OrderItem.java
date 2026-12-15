package com.org.FastSmart.order.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;

@Entity @Table(name="order_items")
public class OrderItem {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="order_id",nullable=false) private Order order;
    @Column(name="seller_store_id") private UUID sellerStoreId;
    @Column(name="product_type",nullable=false,length=24) private String productType;
    @Column(name="product_id",nullable=false) private UUID productId;
    @Column(name="category_id") private UUID categoryId;
    @Column(name="product_name_snapshot",nullable=false,length=180) private String productNameSnapshot;
    @Column(name="unit_price",nullable=false,precision=19,scale=4) private BigDecimal unitPrice;
    @Column(nullable=false) private int quantity;
    @Column(name="line_total",nullable=false,precision=19,scale=4) private BigDecimal lineTotal;
    protected OrderItem() {}
    public OrderItem(Order order,UUID storeId,UUID productId,UUID categoryId,String name,BigDecimal price,int quantity){this(order,storeId,"PHYSICAL",productId,categoryId,name,price,quantity);}public OrderItem(Order order,UUID storeId,String type,UUID productId,UUID categoryId,String name,BigDecimal price,int quantity){this.id=UUID.randomUUID();this.order=order;this.sellerStoreId=storeId;this.productType=type;this.productId=productId;this.categoryId=categoryId;this.productNameSnapshot=name;this.unitPrice=price;this.quantity=quantity;this.lineTotal=price.multiply(BigDecimal.valueOf(quantity));}
    public UUID getId(){return id;} public Order getOrder(){return order;} public UUID getSellerStoreId(){return sellerStoreId;} public String getProductType(){return productType;} public UUID getProductId(){return productId;} public UUID getCategoryId(){return categoryId;} public String getProductNameSnapshot(){return productNameSnapshot;} public BigDecimal getUnitPrice(){return unitPrice;} public int getQuantity(){return quantity;} public BigDecimal getLineTotal(){return lineTotal;}
}
