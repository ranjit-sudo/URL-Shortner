package com.MiniProject.URLShortner.Controller;

import com.MiniProject.URLShortner.Models.CreateUrlRequest;
import com.MiniProject.URLShortner.Models.CreateUrlResponse;
import com.MiniProject.URLShortner.Service.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class UrlController {

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<CreateUrlResponse> shorten(@Valid @RequestBody CreateUrlRequest req) {
        var saved = service.createShortUrl(req);
        return ResponseEntity.ok(new CreateUrlResponse(saved.getCode(), service.buildShortUrl(saved.getCode()), saved.getOriginal()));
    }

    @GetMapping("api/{code}")
    public ResponseEntity<Void> resolve(@PathVariable String code) {
        return service.resolveOriginal(code)
                .<ResponseEntity<Void>>map(url -> ResponseEntity.status(302)
                        .header(HttpHeaders.LOCATION, url)
                        .build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
