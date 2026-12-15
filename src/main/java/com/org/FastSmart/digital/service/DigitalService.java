package com.org.FastSmart.digital.service;

import com.org.FastSmart.catalog.repository.CategoryRepository;
import com.org.FastSmart.digital.api.DigitalApi;
import com.org.FastSmart.digital.entity.*;
import com.org.FastSmart.digital.repository.*;
import com.org.FastSmart.digital.storage.DigitalAssetStorage;
import com.org.FastSmart.identity.repository.UserAccountRepository;
import com.org.FastSmart.seller.service.StoreService;
import com.org.FastSmart.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;
import java.util.*;

@Service
public class DigitalService {
    private final DigitalProductRepository products;
    private final DigitalAssetRepository assets;
    private final DigitalEntitlementRepository entitlements;
    private final CategoryRepository categories;
    private final UserAccountRepository users;
    private final StoreService stores;
    private final DigitalAssetStorage storage;

    public DigitalService(DigitalProductRepository products, DigitalAssetRepository assets,
            DigitalEntitlementRepository entitlements, CategoryRepository categories,
            UserAccountRepository users, StoreService stores, DigitalAssetStorage storage) {
        this.products=products; this.assets=assets; this.entitlements=entitlements; this.categories=categories;
        this.users=users; this.stores=stores; this.storage=storage;
    }

    @Transactional(readOnly=true) public List<DigitalApi.ProductView> list(int page,int size) {
        if(page<0||size<1||size>100) throw new IllegalArgumentException("Página/tamanho inválidos.");
        return products.findByStatus("ACTIVE", PageRequest.of(page,size)).map(DigitalApi.ProductView::of).toList();
    }
    @Transactional(readOnly=true) public DigitalApi.ProductView bySlug(String slug) {
        return DigitalApi.ProductView.of(products.findBySlugAndStatus(slug,"ACTIVE").orElseThrow(()->new ResourceNotFoundException("Produto digital não encontrado.")));
    }
    @Transactional public DigitalApi.ProductView create(UUID uid,DigitalApi.CreateProduct r) {
        var user=users.findById(uid).orElseThrow(()->new ResourceNotFoundException("Utilizador não encontrado."));
        var category=r.categoryId()==null?null:categories.findById(r.categoryId()).filter(c->c.isActive()&&c.getScope().equals("DIGITAL")).orElseThrow(()->new IllegalArgumentException("Categoria digital inválida."));
        var store=r.storeId()==null?null:stores.managed(uid,r.storeId());
        String base=slug(r.name()),slug=base; int n=2; while(products.existsBySlug(slug)) slug=base+"-"+n++;
        return DigitalApi.ProductView.of(products.save(new DigitalProduct(user,store,category,r.name().trim(),slug,r.description(),r.price(),r.currency(),"DRAFT")));
    }
    @Transactional public DigitalApi.ProductView update(UUID uid,UUID id,DigitalApi.UpdateProduct r) {
        var p=owned(uid,id); if(r.name()==null&&r.description()==null&&r.price()==null&&r.currency()==null) throw new IllegalArgumentException("Indica pelo menos um campo.");
        p.update(r.name(),r.description(),r.price(),r.currency()); return DigitalApi.ProductView.of(p);
    }
    @Transactional public DigitalApi.ProductView publish(UUID uid,UUID id) {
        var p=owned(uid,id); if(assets.findByProductIdOrderByCreatedAtAsc(id).isEmpty()) throw new IllegalArgumentException("Adiciona pelo menos um ficheiro antes de publicar.");
        p.publish(); return DigitalApi.ProductView.of(p);
    }
    @Transactional public DigitalApi.AssetView upload(UUID uid,UUID id,MultipartFile file) {
        var p=owned(uid,id); if(file==null||file.isEmpty()||file.getSize()>100L*1024*1024) throw new IllegalArgumentException("O ficheiro deve ter entre 1 byte e 100 MiB.");
        String filename=file.getOriginalFilename()==null?"download":java.nio.file.Path.of(file.getOriginalFilename()).getFileName().toString();
        if(filename.length()>255) filename=filename.substring(filename.length()-255);
        UUID assetId=UUID.randomUUID(); try {
            String key=storage.store(assetId,filename,file.getInputStream());
            return DigitalApi.AssetView.of(assets.save(new DigitalAsset(assetId,p,key,filename,file.getContentType()==null?"application/octet-stream":file.getContentType(),file.getSize())));
        } catch(Exception e) { throw new IllegalStateException("Não foi possível guardar o ficheiro digital.",e); }
    }
    @Transactional(readOnly=true) public List<DigitalApi.ProductView> mine(UUID uid) { return products.findByProviderIdOrderByCreatedAtDesc(uid).stream().map(DigitalApi.ProductView::of).toList(); }
    @Transactional(readOnly=true) public List<DigitalApi.EntitlementView> library(UUID uid) { return entitlements.findByBuyerIdAndRevokedAtIsNullOrderByGrantedAtDesc(uid).stream().map(DigitalApi.EntitlementView::of).toList(); }
    @Transactional(readOnly=true) public DigitalApi.AccessView access(UUID uid,UUID assetId) {
        var a=assets.findById(assetId).orElseThrow(()->new ResourceNotFoundException("Ficheiro digital não encontrado."));
        if(!a.getVisibility().equals("PUBLIC")&&!entitlements.existsByBuyerIdAndProductIdAndRevokedAtIsNull(uid,a.getProduct().getId())) throw new AccessDeniedException("Não tens acesso a este ficheiro.");
        Instant expiry=Instant.now().plusSeconds(300); String token=storage.createAccessToken(assetId,uid,expiry.getEpochSecond());
        return new DigitalApi.AccessView(assetId,"/api/v1/digital-assets/"+assetId+"/download?expires="+expiry.getEpochSecond()+"&signature="+token.substring(token.indexOf('.')+1),expiry);
    }
    @Transactional(readOnly=true) public Download download(UUID uid,UUID assetId,long expires,String signature) {
        if(!storage.verifyAccessToken(assetId,uid,expires,signature)) throw new AccessDeniedException("Ligação temporária inválida ou expirada.");
        var a=assets.findById(assetId).orElseThrow(()->new ResourceNotFoundException("Ficheiro digital não encontrado."));
        if(!a.getVisibility().equals("PUBLIC")&&!entitlements.existsByBuyerIdAndProductIdAndRevokedAtIsNull(uid,a.getProduct().getId())) throw new AccessDeniedException("O acesso ao ficheiro foi revogado.");
        try { return new Download(a.getFileName(),a.getMimeType(),storage.open(a.getStorageKey())); }
        catch(Exception e) { throw new ResourceNotFoundException("Ficheiro digital indisponível."); }
    }
    private DigitalProduct owned(UUID uid,UUID id) { var p=products.findById(id).orElseThrow(()->new ResourceNotFoundException("Produto digital não encontrado.")); if(!p.getProvider().getId().equals(uid)) throw new AccessDeniedException("Não és proprietário deste produto."); return p; }
    private static String slug(String value) { String s=java.text.Normalizer.normalize(value,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$",""); return s.substring(0,Math.min(180,s.length())); }
    public record Download(String fileName,String mimeType,java.io.InputStream stream) { }
}
