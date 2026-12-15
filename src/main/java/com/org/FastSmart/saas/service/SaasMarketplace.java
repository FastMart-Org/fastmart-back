package com.org.FastSmart.saas.service;

import com.org.FastSmart.catalog.repository.CategoryRepository;
import com.org.FastSmart.identity.repository.*;
import com.org.FastSmart.saas.api.SaasApi;
import com.org.FastSmart.saas.entity.*;
import com.org.FastSmart.saas.repository.*;
import com.org.FastSmart.shared.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.text.Normalizer;
import java.util.*;

@Service
public class SaasMarketplace {
    private final SaasSolutionRepository solutions; private final SaasPlanRepository plans;
    private final SaasSubscriptionRepository subscriptions; private final UserAccountRepository users;
    private final RoleRepository roles; private final CategoryRepository categories; private final ObjectMapper mapper;
    public SaasMarketplace(SaasSolutionRepository s,SaasPlanRepository p,SaasSubscriptionRepository subs,
            UserAccountRepository u,RoleRepository r,CategoryRepository c,ObjectMapper m){solutions=s;plans=p;subscriptions=subs;users=u;roles=r;categories=c;mapper=m;}

    @Transactional(readOnly=true) public List<SaasApi.SolutionView> publicSolutions(){return solutions.findByStatusOrderByCreatedAtDesc("ACTIVE").stream().map(SaasApi.SolutionView::of).toList();}
    @Transactional(readOnly=true) public SaasApi.SolutionView get(String slug){return SaasApi.SolutionView.of(solutions.findBySlugAndStatus(slug,"ACTIVE").orElseThrow(()->new ResourceNotFoundException("Solução SaaS não encontrada.")));}
    @Transactional public SaasApi.SolutionView create(UUID uid,SaasApi.SolutionCreate r){var user=users.findById(uid).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));var category=r.categoryId()==null?null:categories.findById(r.categoryId()).filter(c->c.isActive()&&c.getScope().equals("SAAS")).orElseThrow(()->new IllegalArgumentException("Categoria SaaS inválida."));String base=slug(r.name()),candidate=base;int n=2;while(solutions.existsBySlug(candidate))candidate=base+"-"+n++;var saved=solutions.save(new SaasSolution(user,category,r.name().trim(),candidate,r.description(),r.websiteUrl()));roles.findById("SAAS_PROVIDER").ifPresent(user::addRole);return SaasApi.SolutionView.of(saved);}
    @Transactional public SaasApi.SolutionView update(UUID uid,UUID id,SaasApi.SolutionCreate r){var s=owned(uid,id);s.update(r.name(),r.description(),r.websiteUrl());return SaasApi.SolutionView.of(s);}
    @Transactional public SaasApi.SolutionView submit(UUID uid,UUID id){var s=owned(uid,id);s.submit();return SaasApi.SolutionView.of(s);}
    @Transactional public SaasApi.PlanView createPlan(UUID uid,UUID solutionId,SaasApi.PlanCreate r){var s=owned(uid,solutionId);String interval=r.billingInterval().toUpperCase(Locale.ROOT);if(!Set.of("MONTHLY","YEARLY","ONE_TIME").contains(interval))throw new IllegalArgumentException("billingInterval inválido.");String features;try{features=mapper.writeValueAsString(r.features()==null?List.of():r.features());}catch(Exception e){throw new IllegalArgumentException("features inválidas.");}return SaasApi.PlanView.of(plans.save(new SaasPlan(s,r.name().trim(),r.description(),r.price(),r.currency(),interval,features)));}
    @Transactional(readOnly=true) public List<SaasApi.PlanView> publicPlans(UUID solutionId){var s=solutions.findById(solutionId).filter(x->x.getStatus().equals("ACTIVE")).orElseThrow(()->new ResourceNotFoundException("Solução SaaS não encontrada."));return plans.findBySolutionIdAndActiveTrue(s.getId()).stream().map(SaasApi.PlanView::of).toList();}
    @Transactional public SaasApi.SubscriptionView subscribe(UUID uid,SaasApi.SubscriptionCreate r){var plan=plans.findById(r.planId()).filter(SaasPlan::isActive).orElseThrow(()->new ResourceNotFoundException("Plano SaaS não encontrado."));if(!plan.getSolution().getStatus().equals("ACTIVE"))throw new IllegalArgumentException("A solução SaaS não está disponível.");if(plan.getSolution().getProvider().getId().equals(uid))throw new IllegalArgumentException("Não podes subscrever a tua própria solução.");var buyer=users.findById(uid).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));return SaasApi.SubscriptionView.of(subscriptions.save(new SaasSubscription(buyer,plan)));}
    @Transactional(readOnly=true) public List<SaasApi.SubscriptionView> mySubscriptions(UUID uid){return subscriptions.findByBuyerIdOrderByCreatedAtDesc(uid).stream().map(SaasApi.SubscriptionView::of).toList();}
    @Transactional public SaasApi.SubscriptionView cancel(UUID uid,UUID id){var sub=subscriptions.findById(id).orElseThrow(()->new ResourceNotFoundException("Subscrição não encontrada."));if(!sub.getBuyer().getId().equals(uid))throw new AccessDeniedException("Não tens acesso a esta subscrição.");sub.cancel();return SaasApi.SubscriptionView.of(sub);}
    private SaasSolution owned(UUID uid,UUID id){var s=solutions.findById(id).orElseThrow(()->new ResourceNotFoundException("Solução SaaS não encontrada."));if(!s.getProvider().getId().equals(uid))throw new AccessDeniedException("Não és proprietário desta solução.");return s;}
    private static String slug(String text){String value=Normalizer.normalize(text,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");return value.isBlank()?UUID.randomUUID().toString():value.substring(0,Math.min(value.length(),190));}
}
