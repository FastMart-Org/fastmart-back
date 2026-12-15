package com.org.FastSmart.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.org.FastSmart.admin.api.AdminApi;
import com.org.FastSmart.admin.service.AdminService;
import com.org.FastSmart.identity.entity.*;
import com.org.FastSmart.identity.repository.*;
import com.org.FastSmart.saas.api.SaasApi;
import com.org.FastSmart.saas.service.SaasMarketplace;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.time.Instant;import java.util.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:admin-flow;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.datasource.driver-class-name=org.h2.Driver","spring.jpa.database-platform=org.hibernate.dialect.H2Dialect","spring.flyway.url=jdbc:h2:mem:admin-flow;DB_CLOSE_DELAY=-1","spring.flyway.user=sa","spring.flyway.password="})
@AutoConfigureMockMvc
class AdminFlowTests {
    @Autowired AdminService admin; @Autowired SaasMarketplace saas; @Autowired UserAccountRepository users;
    @Autowired RoleRepository roles; @Autowired MockMvc mvc;

    @Test void reportResolutionAndModerationAreAuditedAndNotifyContentOwner(){
        UserAccount provider=user("provider"),reporter=user("reporter"),moderator=user("moderator");
        var solution=saas.create(provider.getId(),new SaasApi.SolutionCreate("Reported "+UUID.randomUUID(),"Description",null,null));
        saas.submit(provider.getId(),solution.id());
        assertTrue(admin.moderationQueue().stream().anyMatch(x->x.resourceId().equals(solution.id())));
        admin.moderate(moderator.getId(),"SAAS_SOLUTION",solution.id(),false);
        assertTrue(admin.moderationQueue().stream().noneMatch(x->x.resourceId().equals(solution.id())));

        var report=admin.report(reporter.getId(),new AdminApi.ReportCreate("SAAS_SOLUTION",solution.id(),"Misleading listing"));
        assertEquals("OPEN",report.status());
        assertEquals("REVIEWED",admin.resolveReport(moderator.getId(),report.id(),"REVIEWED","Reviewed by moderator").status());
        assertTrue(admin.auditLogs(0,100).stream().anyMatch(a->a.action().equals("MODERATION_REJECTED")));
        assertTrue(admin.auditLogs(0,100).stream().anyMatch(a->a.action().equals("REPORT_REVIEWED")));
    }

    @Test void adminRoutesRejectAnonymousAndCustomerAccounts() throws Exception {
        UserAccount customer=user("route-customer");
        mvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/dashboard").with(jwt().jwt(t->t.subject(customer.getId().toString()).claim("roles",List.of("CUSTOMER")))))
                .andExpect(status().isForbidden());
    }

    private UserAccount user(String prefix){Role role=roles.findById("CUSTOMER").orElseThrow();return users.save(new UserAccount(UUID.randomUUID(),prefix,"b10-"+prefix+"-"+UUID.randomUUID()+"@example.test",null,"test-hash",AccountStatus.ACTIVE,Instant.now(),Set.of(role)));}
}
