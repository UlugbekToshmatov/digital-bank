package com.example.auth.dtos.client;

public record CachedToken(
    String token,
    long expiresAtSec
) {
}
