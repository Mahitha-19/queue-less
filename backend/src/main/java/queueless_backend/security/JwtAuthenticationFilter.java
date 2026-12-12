package queueless_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final SecretKey secretKey;

    private final SecurityExceptionHandler securityExceptionHandler;

    public JwtAuthenticationFilter(
            @Value("${jwt.secret}") String secret,
            SecurityExceptionHandler securityExceptionHandler
    ) {

        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.securityExceptionHandler =
                securityExceptionHandler;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // ==========================================
        // NO AUTHORIZATION HEADER
        // ==========================================

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            // Do NOT immediately return 401 here.
            //
            // Why?
            // Public endpoints are allowed without JWT.
            //
            // If this endpoint is protected,
            // Spring Security will later generate
            // the 401 response.

            filterChain.doFilter(request, response);

            return;
        }

        // ==========================================
        // EXTRACT JWT
        // ==========================================

        String token =
                authorizationHeader.substring(7);

        try {

            // ==========================================
            // VERIFY JWT
            // ==========================================

            Claims claims =
                    Jwts.parser()
                            .verifyWith(secretKey)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

            // ==========================================
            // GET SUBJECT
            // ==========================================

            String subject =
                    claims.getSubject();

            // ==========================================
            // GET ROLE
            // ==========================================

            String role =
                    claims.get(
                            "role",
                            String.class
                    );

            // ==========================================
            // VALIDATE CLAIMS
            // ==========================================

            if (subject == null ||
                    subject.isBlank() ||
                    role == null ||
                    role.isBlank()) {

                SecurityContextHolder.clearContext();

                securityExceptionHandler.commence(
                        request,
                        response,
                        new InvalidJwtAuthenticationException(
                                "Invalid JWT claims"
                        )
                );

                return;
            }

            // ==========================================
            // CREATE AUTHENTICATION
            // ==========================================

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            subject,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + role
                                    )
                            )
                    );

            // ==========================================
            // STORE AUTHENTICATION
            // ==========================================

            SecurityContextHolder
                    .getContext()
                    .setAuthentication(
                            authentication
                    );

            // ==========================================
            // CONTINUE REQUEST
            // ==========================================

            filterChain.doFilter(
                    request,
                    response
            );

        } catch (Exception e) {

            // ==========================================
            // INVALID / EXPIRED JWT
            // ==========================================

            SecurityContextHolder.clearContext();

            securityExceptionHandler.commence(
                    request,
                    response,
                    new InvalidJwtAuthenticationException(
                            "Invalid or expired JWT"
                    )
            );
        }
    }
}