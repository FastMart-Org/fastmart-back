package com.org.FastSmart.saas;

import static org.junit.jupiter.api.Assertions.*;
import com.org.FastSmart.admin.service.AdminService;
import com.org.FastSmart.identity.entity.*;
import com.org.FastSmart.identity.repository.*;
import com.org.FastSmart.integrations.api.IntegrationApi;
import com.org.FastSmart.integrations.service.IntegrationService;
import com.org.FastSmart.saas.api.SaasApi;
import com.org.FastSmart.saas.service.SaasMarketplace;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal;import java.time.Instant;import java.util.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:saas-flow;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.datasource.driver-class-name=org.h2.Driver","spring.jpa.database-platform=org.hibernate.dialect.H2Dialect","spring.flyway.url=jdbc:h2:mem:saas-flow;DB_CLOSE_DELAY=-1","spring.flyway.user=sa","spring.flyway.password="})
class SaasFlowTests {
    @Autowired SaasMarketplace saas; @Autowired AdminService admin; @Autowired IntegrationService integrations;
    @Autowired UserAccountRepository users; @Autowired RoleRepository roles;

    @Test void saasSolutionRequiresModerationAndSubscriptionRemainsPendingUntilBillingIsIntegrated(){
        UserAccount provider=user("provider"),buyer=user("buyer"),reviewer=user("reviewer");
        var solution=saas.create(provider.getId(),new SaasApi.SolutionCreate("Cloud Desk "+UUID.randomUUID(),"Hosted tool","https://example.test",null));
        saas.submit(provider.getId(),solution.id());
        assertFalse(saas.publicSolutions().stream().anyMatch(x->x.id().equals(solution.id())));
        admin.moderate(reviewer.getId(),"SAAS_SOLUTION",solution.id(),true);
        var plan=saas.createPlan(provider.getId(),solution.id(),new SaasApi.PlanCreate("Monthly","Standard",new BigDecimal("49.00"),"MZN","MONTHLY",List.of("Team access")));
        var sub=saas.subscribe(buyer.getId(),new SaasApi.SubscriptionCreate(plan.id()));
        assertEquals("PENDING",sub.status());
        assertEquals("CANCELLED",saas.cancel(buyer.getId(),sub.id()).status());
        assertThrows(AccessDeniedException.class,()->saas.cancel(provider.getId(),sub.id()));
    }

    @Test void externalConnectionNeverReturnsCredentialReferenceAndSyncFailsClosedWithoutAdapter(){
        UserAccount owner=user("external-owner");
        var connection=integrations.create(owner.getId(),new IntegrationApi.ConnectionCreate("UNSELECTED_PLATFORM","https://shop.example.test","vault://external/shop/credential"));
        assertEquals("PENDING_CONFIGURATION",connection.status());
        var job=integrations.sync(owner.getId(),connection.id());
        assertEquals("FAILED",job.status());
        assertTrue(job.errorSummary().contains("adapter"));
        assertThrows(com.org.FastSmart.shared.exception.ResourceNotFoundException.class,()->integrations.sync(UUID.randomUUID(),connection.id()));
        assertThrows(IllegalArgumentException.class,()->integrations.create(owner.getId(),new IntegrationApi.ConnectionCreate("PLATFORM","https://shop.example.test","raw-api-secret")));
    }

    private UserAccount user(String prefix){Role role=roles.findById("CUSTOMER").orElseThrow();return users.save(new UserAccount(UUID.randomUUID(),prefix,"b9-"+prefix+"-"+UUID.randomUUID()+"@example.test",null,"test-hash",AccountStatus.ACTIVE,Instant.now(),Set.of(role)));}
}
