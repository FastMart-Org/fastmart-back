package com.org.FastSmart.digital.controller;

import com.org.FastSmart.digital.api.DigitalApi;
import com.org.FastSmart.digital.service.DigitalService;
import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class DigitalController {
    private final DigitalService service;
    public DigitalController(DigitalService service) { this.service=service; }
    private UUID uid(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
    @GetMapping("/digital-products") public List<DigitalApi.ProductView> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return service.list(page,size); }
    @GetMapping("/digital-products/{slug}") public DigitalApi.ProductView get(@PathVariable String slug) { return service.bySlug(slug); }
    @PostMapping("/digital-products") public DigitalApi.ProductView create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody DigitalApi.CreateProduct r) { return service.create(uid(jwt),r); }
    @PatchMapping("/digital-products/{id}") public DigitalApi.ProductView update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody DigitalApi.UpdateProduct r) { return service.update(uid(jwt),id,r); }
    @PostMapping("/digital-products/{id}/publish") public DigitalApi.ProductView publish(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) { return service.publish(uid(jwt),id); }
    @PostMapping(value="/digital-products/{id}/assets",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public DigitalApi.AssetView upload(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestPart("file") MultipartFile file) { return service.upload(uid(jwt),id,file); }
    @GetMapping("/seller/digital-products") public List<DigitalApi.ProductView> mine(@AuthenticationPrincipal Jwt jwt) { return service.mine(uid(jwt)); }
    @GetMapping("/users/me/digital-library") public List<DigitalApi.EntitlementView> library(@AuthenticationPrincipal Jwt jwt) { return service.library(uid(jwt)); }
    @PostMapping("/digital-assets/{id}/access") public DigitalApi.AccessView access(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) { return service.access(uid(jwt),id); }
    @GetMapping("/digital-assets/{id}/download") public ResponseEntity<InputStreamResource> download(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestParam long expires,@RequestParam String signature) {
        var d=service.download(uid(jwt),id,expires,signature);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(d.mimeType())).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+d.fileName().replace("\"", "")+"\"").body(new InputStreamResource(d.stream()));
    }
}
