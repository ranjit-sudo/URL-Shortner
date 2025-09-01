package com.MiniProject.URLShortner.Models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUrlRequest(
        @NotBlank
        @Size(max = 2048)
        String url,
        // optional custom alias; if provided we’ll use it if available
        @Size(min = 3, max = 16)
        String alias
) {}
