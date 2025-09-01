package com.MiniProject.URLShortner.Service;

import com.MiniProject.URLShortner.Models.CreateUrlRequest;
import com.MiniProject.URLShortner.Models.Url;
import com.MiniProject.URLShortner.Repository.UrlRepository;
import com.MiniProject.URLShortner.Utility.Base62;
import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class UrlService {

    private final UrlRepository repo;
    private final StringRedisTemplate redis;
    private final UrlValidator validator = new UrlValidator(new String[]{"http","https"});

    private final String baseUrl;
    private final long ttlSeconds;

    public UrlService(UrlRepository repo, StringRedisTemplate redis,
                      @Value("${app.base-url}") String baseUrl,
                      @Value("${app.cache-ttl-seconds:0}") long ttlSeconds) {
        this.repo = repo;
        this.redis = redis;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.ttlSeconds = ttlSeconds;
    }

    @Transactional
    public Url createShortUrl(CreateUrlRequest req) {
        var original = req.url().trim();
        if (!validator.isValid(original)) {
            throw new IllegalArgumentException("Invalid URL");
        }

        // if alias requested, reserve it if not taken
        String alias = Optional.ofNullable(req.alias()).map(String::trim).filter(s -> !s.isEmpty()).orElse(null);
        if (alias != null) {
            if (repo.existsByCode(alias)) throw new IllegalArgumentException("Alias already in use");
            var now = OffsetDateTime.now();
            Url entity = Url.builder().original(original).code(alias).createdAt(now).build();
            try {
                var saved = repo.saveAndFlush(entity);
                cache(saved.getCode(), saved.getOriginal());
                return saved;
            } catch (DataIntegrityViolationException ex) {
                throw new IllegalArgumentException("Alias already in use");
            }
        }

        // create row to get an auto ID
        var now = OffsetDateTime.now();
        Url entity = Url.builder().original(original).code("PENDING").createdAt(now).build();
        entity = repo.saveAndFlush(entity);

        // encode id -> code
        String code = Base62.encode(entity.getId());
        entity.setCode(code);
        entity = repo.saveAndFlush(entity);

        cache(code, original);
        return entity;
    }

    public Optional<String> resolveOriginal(String code) {
        String cached = redis.opsForValue().get(redisKey(code));
        if (cached != null) return Optional.of(cached);

        return repo.findByCode(code).map(u -> {
            cache(code, u.getOriginal());
            return u.getOriginal();
        });
    }

    private void cache(String code, String original) {
        String key = redisKey(code);
        if (ttlSeconds > 0) {
            redis.opsForValue().set(key, original, Duration.ofSeconds(ttlSeconds));
        } else {
            redis.opsForValue().set(key, original);
        }
    }

    private String redisKey(String code) {
        return "url:" + code;
    }

    public String buildShortUrl(String code) {
        return baseUrl + code;
    }
}
