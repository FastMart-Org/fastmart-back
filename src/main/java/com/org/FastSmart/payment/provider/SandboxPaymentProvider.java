package com.org.FastSmart.payment.provider;
import java.math.BigDecimal;import java.util.UUID;import org.springframework.context.annotation.Profile;import org.springframework.stereotype.Component;
@Component @Profile({"dev","test"}) public class SandboxPaymentProvider implements PaymentProvider {public String name(){return "SANDBOX";}public String createReference(UUID orderId,BigDecimal amount,String currency){return "SBX-"+UUID.randomUUID().toString().replace("-","");}}
