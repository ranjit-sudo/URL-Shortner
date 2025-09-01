package com.MiniProject.URLShortner.Repository;

import com.MiniProject.URLShortner.Models.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {
    Optional<Url> findByCode(String code);
    boolean existsByCode(String code);
}
