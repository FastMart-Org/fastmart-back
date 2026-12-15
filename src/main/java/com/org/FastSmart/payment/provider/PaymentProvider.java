package com.org.FastSmart.payment.provider;
import java.math.BigDecimal;import java.util.UUID;
public interface PaymentProvider {String name();String createReference(UUID orderId,BigDecimal amount,String currency);}
