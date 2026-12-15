package com.org.FastSmart.admin.service;

import com.org.FastSmart.admin.api.AdminApi;
import com.org.FastSmart.admin.entity.ContentReport;
import com.org.FastSmart.admin.repository.*;
import com.org.FastSmart.catalog.repository.PhysicalProductRepository;
import com.org.FastSmart.digital.repository.DigitalProductRepository;
import com.org.FastSmart.identity.entity.*;
import com.org.FastSmart.identity.repository.UserAccountRepository;import com.org.FastSmart.identity.repository.RefreshTokenRepository;
import com.org.FastSmart.order.repository.OrderRepository;
import com.org.FastSmart.rental.repository.RentalListingRepository;
import com.org.FastSmart.saas.repository.SaasSolutionRepository;
import com.org.FastSmart.seller.repository.StoreRepository;
import com.org.FastSmart.service.repository.ServiceOfferingRepository;
import com.org.FastSmart.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class AdminService {
    private final UserAccountRepository users; private final StoreRepository stores;
    private final PhysicalProductRepository physical; private final DigitalProductRepository digital;
    private final SaasSolutionRepository saas; private final ServiceOfferingRepository services;
    private final RentalListingRepository rentals; private final ContentReportRepository reports;
    private final AuditLogRepository audit; private final NotificationService notifications;
    private final AuditService auditService; private final JdbcTemplate jdbc;private final RefreshTokenRepository refreshTokens;
    public AdminService(UserAccountRepository u,StoreRepository st,PhysicalProductRepository ph,DigitalProductRepository d,
            SaasSolutionRepository sa,ServiceOfferingRepository sv,RentalListingRepository r,ContentReportRepository cr,
            AuditLogRepository a,NotificationService n,AuditService au,JdbcTemplate j,RefreshTokenRepository rt){users=u;stores=st;physical=ph;digital=d;saas=sa;services=sv;rentals=r;reports=cr;audit=a;notifications=n;auditService=au;jdbc=j;refreshTokens=rt;}

    @Transactional(readOnly=true) public List<AdminApi.UserView> users(int page,int size){checkPage(page,size);return users.findAll(org.springframework.data.domain.PageRequest.of(page,size,org.springframework.data.domain.Sort.by("createdAt").descending())).map(AdminApi.UserView::of).toList();}
    @Transactional public AdminApi.UserView updateUser(UUID actor,UUID id,AccountStatus status){if(actor.equals(id))throw new IllegalArgumentException("Não podes alterar o estado da tua própria conta.");var user=users.findById(id).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));if(user.getRoles().stream().anyMatch(r->r.getName().equals("ADMIN"))&&status!=AccountStatus.ACTIVE)throw new IllegalArgumentException("A conta de administrador não pode ser suspensa por esta operação.");AccountStatus previous=user.getStatus();user.setStatus(status);if(status!=AccountStatus.ACTIVE)refreshTokens.revokeActiveByUser(id,java.time.Instant.now());auditService.record(actor,"USER_STATUS_CHANGED","USER",id,previous+"->"+status);return AdminApi.UserView.of(user);}

    @Transactional(readOnly=true) public List<AdminApi.ModerationItem> moderationQueue(){List<AdminApi.ModerationItem> q=new ArrayList<>();stores.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("STORE",x.getId(),x.getName(),x.getOwner().getId(),x.getCreatedAt())));physical.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("PHYSICAL_PRODUCT",x.getId(),x.getName(),x.getStore().getOwner().getId(),x.getCreatedAt())));digital.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("DIGITAL_PRODUCT",x.getId(),x.getName(),x.getProvider().getId(),x.getCreatedAt())));saas.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("SAAS_SOLUTION",x.getId(),x.getName(),x.getProvider().getId(),x.getCreatedAt())));services.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("SERVICE_OFFERING",x.getId(),x.getTitle(),x.getProfile().getUser().getId(),x.getCreatedAt())));rentals.findByStatus("PENDING_REVIEW").forEach(x->q.add(new AdminApi.ModerationItem("RENTAL_LISTING",x.getId(),x.getTitle(),x.getOwner().getId(),x.getCreatedAt())));q.sort(Comparator.comparing(AdminApi.ModerationItem::createdAt));return List.copyOf(q);}
    @Transactional public AdminApi.ModerationItem moderate(UUID actor,String type,UUID id,boolean approve){String t=type.toUpperCase(Locale.ROOT);UUID owner;String label;switch(t){case "STORE"->{var x=stores.findById(id).orElseThrow(()->new ResourceNotFoundException("Loja não encontrada."));x.moderate(approve?"ACTIVE":"REJECTED");owner=x.getOwner().getId();label=x.getName();}case "PHYSICAL_PRODUCT"->{var x=physical.findById(id).orElseThrow(()->new ResourceNotFoundException("Produto não encontrado."));x.moderate(approve?"ACTIVE":"REJECTED");owner=x.getStore().getOwner().getId();label=x.getName();}case "DIGITAL_PRODUCT"->{var x=digital.findById(id).orElseThrow(()->new ResourceNotFoundException("Produto digital não encontrado."));x.moderate(approve);owner=x.getProvider().getId();label=x.getName();}case "SAAS_SOLUTION"->{var x=saas.findById(id).orElseThrow(()->new ResourceNotFoundException("Solução SaaS não encontrada."));x.moderate(approve);owner=x.getProvider().getId();label=x.getName();}case "SERVICE_OFFERING"->{var x=services.findById(id).orElseThrow(()->new ResourceNotFoundException("Serviço não encontrado."));x.moderate(approve);owner=x.getProfile().getUser().getId();label=x.getTitle();}case "RENTAL_LISTING"->{var x=rentals.findById(id).orElseThrow(()->new ResourceNotFoundException("Anúncio não encontrado."));x.moderate(approve);owner=x.getOwner().getId();label=x.getTitle();}default->throw new IllegalArgumentException("Tipo de recurso moderável inválido.");}String action=approve?"MODERATION_APPROVED":"MODERATION_REJECTED";auditService.record(actor,action,t,id,null);notifications.notify(owner,action,"Revisão de conteúdo",approve?"O conteúdo foi aprovado.":"O conteúdo não foi aprovado.","{\"resourceType\":\""+t+"\",\"resourceId\":\""+id+"\"}");return new AdminApi.ModerationItem(t,id,label,owner,java.time.Instant.now());}

    @Transactional public AdminApi.ReportView report(UUID reporter,AdminApi.ReportCreate r){String type=r.resourceType().toUpperCase(Locale.ROOT);UUID owner=resourceOwner(type,r.resourceId());if(owner.equals(reporter))throw new IllegalArgumentException("Não podes denunciar o teu próprio conteúdo.");if(reports.existsByReporterIdAndResourceTypeAndResourceIdAndStatus(reporter,type,r.resourceId(),"OPEN"))throw new IllegalArgumentException("Já existe uma denúncia aberta para este recurso.");var user=users.findById(reporter).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));var saved=reports.save(new ContentReport(user,type,r.resourceId(),r.reason().trim()));return AdminApi.ReportView.of(saved);}
    @Transactional(readOnly=true) public List<AdminApi.ReportView> reportQueue(int page,int size){checkPage(page,size);return reports.findByStatusOrderByCreatedAtAsc("OPEN",PageRequest.of(page,size)).stream().map(AdminApi.ReportView::of).toList();}
    @Transactional public AdminApi.ReportView resolveReport(UUID actor,UUID id,String status,String resolution){var report=reports.findById(id).orElseThrow(()->new ResourceNotFoundException("Denúncia não encontrada."));var reviewer=users.findById(actor).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));report.resolve(reviewer,status,resolution.trim());auditService.record(actor,"REPORT_"+status,report.getResourceType(),report.getResourceId(),"reportId="+id);return AdminApi.ReportView.of(report);}
    @Transactional(readOnly=true) public List<AdminApi.AuditView> auditLogs(int page,int size){checkPage(page,size);return audit.findAllByOrderByOccurredAtDesc(PageRequest.of(page,size)).stream().map(AdminApi.AuditView::of).toList();}
    @Transactional(readOnly=true) public AdminApi.Dashboard dashboard(){return new AdminApi.Dashboard(count("users"),count("stores"),count("physical_products"),count("saas_solutions"),count("orders"),reports.countByStatus("OPEN"));}

    private UUID resourceOwner(String type,UUID id){return switch(type){case "STORE"->stores.findById(id).map(x->x.getOwner().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));case "PHYSICAL_PRODUCT"->physical.findById(id).map(x->x.getStore().getOwner().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));case "DIGITAL_PRODUCT"->digital.findById(id).map(x->x.getProvider().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));case "SAAS_SOLUTION"->saas.findById(id).map(x->x.getProvider().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));case "SERVICE_OFFERING"->services.findById(id).map(x->x.getProfile().getUser().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));case "RENTAL_LISTING"->rentals.findById(id).map(x->x.getOwner().getId()).orElseThrow(()->new ResourceNotFoundException("Recurso não encontrado."));default->throw new IllegalArgumentException("Tipo de recurso denunciável inválido.");};}
    private long count(String table){return jdbc.queryForObject("select count(*) from "+table,Long.class);}
    private static void checkPage(int page,int size){if(page<0||size<1||size>100)throw new IllegalArgumentException("Página/tamanho inválidos.");}
}
