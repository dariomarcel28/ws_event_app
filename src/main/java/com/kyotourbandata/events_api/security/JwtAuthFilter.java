package com.kyotourbandata.events_api.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final int hostRoleId; // configurable: id numérico de ANFITRION

    public JwtAuthFilter(JwtService jwt,
                         @Value("${app.security.roles.host:-1}") int hostRoleId) {
        this.jwt = jwt;
        this.hostRoleId = hostRoleId; // -1 = desactivado hasta que lo configures
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = auth.substring(7);
        Claims claims = jwt.parse(token);
        String sub = claims.getSubject();
        String username = (String) claims.get("username");
        Integer rol = safeInt(claims.get("rol"));

        Long userId = null;
        try {
            userId = sub != null ? Long.valueOf(sub) : null;
        } catch (NumberFormatException ignore) {
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (rol != null) authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
        if (rol != null && hostRoleId > 0 && rol == hostRoleId) {
            authorities.add(new SimpleGrantedAuthority("ROLE_HOST"));
        }

        JwtUser principal = new JwtUser(userId, username, rol);
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authToken);
        chain.doFilter(request, response);
    }

    private Integer safeInt(Object o) {
        if (o == null) return null;
        if (o instanceof Integer i) return i;
        if (o instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (Exception e) {
            return null;
        }
    }
}