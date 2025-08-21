package com.skd.qwikbit.security.jwt;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Simple DTO sent back to the client right after login:
 * { "token": "eyJhbGciOiJIUzI1Ni..." }
 */
@Data
@AllArgsConstructor
public class JwtAuthenticationResponse {
    private String token;
}