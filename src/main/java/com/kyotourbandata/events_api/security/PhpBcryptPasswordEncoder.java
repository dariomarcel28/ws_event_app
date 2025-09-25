package com.kyotourbandata.events_api.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Verifica hashes PHP ($2y$) usando BCrypt de Spring.
 * Para comparar, convierte $2y$ -> $2a$ (mismo coste y salt).
 */
public class PhpBcryptPasswordEncoder implements PasswordEncoder {
    private final BCryptPasswordEncoder delegate;

    public PhpBcryptPasswordEncoder(int strength) {
        this.delegate = new BCryptPasswordEncoder(strength);
    }

    public PhpBcryptPasswordEncoder() {
        this(10);
    }

    @Override
    public String encode(CharSequence rawPassword) {
        // Genera $2a$, si quisieras $2y$ podrías reemplazar el prefijo:
        String enc = delegate.encode(rawPassword);
        return enc; // o enc.replace("$2a$", "$2y$");
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null) return false;
        String fixed = encodedPassword.startsWith("$2y$")
                ? "$2a$" + encodedPassword.substring(4)
                : encodedPassword;
        return delegate.matches(rawPassword, fixed);
    }
}

