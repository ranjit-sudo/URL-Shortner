package com.MiniProject.URLShortner.Models;

public record CreateUrlResponse(
        String code,
        String shortUrl,
        String original
) {}
