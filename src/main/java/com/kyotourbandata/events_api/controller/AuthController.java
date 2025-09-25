package com.kyotourbandata.events_api.controller;

import com.kyotourbandata.events_api.core.ApiResponse;
import com.kyotourbandata.events_api.data.entity.Usuario;
import com.kyotourbandata.events_api.data.repository.UsuarioRepository;
import com.kyotourbandata.events_api.dto.AuthResponse;
import com.kyotourbandata.events_api.dto.LoginRequest;
import com.kyotourbandata.events_api.dto.UserView;
import com.kyotourbandata.events_api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UsuarioRepository users;
    private final JwtService jwt;

    public AuthController(AuthenticationManager authManager, UsuarioRepository users, JwtService jwt) {
        this.authManager = authManager;
        this.users = users;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        );
        UserDetails principal = (UserDetails) auth.getPrincipal();

        Usuario u = users.findByUsername(principal.getUsername())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("user not found"));

        String token = jwt.issue(
                String.valueOf(u.getId()),
                Map.of("username", u.getUsername(), "rol", u.getRol() == null ? 0 : u.getRol(), "typ", "access")
        );

        UserView view = new UserView(u.getId(), u.getUsername(), u.getFullName(), u.getRol(), u.getEmail(), u.getFoto(), u.getPhone());
        AuthResponse payload = new AuthResponse(token, view);

        return ResponseEntity.ok(ApiResponse.ok(payload, "OK"));
    }
}
