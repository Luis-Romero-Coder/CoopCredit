package com.coopcredit.infrastructure.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;

    // No usar mapa estático con contraseñas en texto; inicializamos en el constructor con encoder.
    private final Map<String, UserCredential> users = new HashMap<>();

    public CustomUserDetailsService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        // Registrar usuarios iniciales (ejemplo; en producción usa BD)
        registerInitialUsers();
    }

    private void registerInitialUsers() {
        // Contraseñas codificadas con bcrypt
        users.put("admin@coopcredit.com", new UserCredential("admin@coopcredit.com", passwordEncoder.encode("admin123"), List.of("ROLE_ADMIN")));
        users.put("analyst@coopcredit.com", new UserCredential("analyst@coopcredit.com", passwordEncoder.encode("analyst123"), List.of("ROLE_ANALISTA")));
        users.put("affiliate@coopcredit.com", new UserCredential("affiliate@coopcredit.com", passwordEncoder.encode("affiliate123"), List.of("ROLE_AFILIADO")));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserCredential cred = users.get(username);
        if (cred == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        return User.builder()
                .username(cred.username)
                .password(cred.password)
                .authorities(cred.roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList()))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    public void registerUser(String username, String password, String role) {
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Usuario ya existe: " + username);
        }
        users.put(username, new UserCredential(username, passwordEncoder.encode(password), List.of(role)));
    }

    private static class UserCredential {
        final String username;
        final String password;
        final List<String> roles;

        UserCredential(String username, String password, List<String> roles) {
            this.username = username;
            this.password = password;
            this.roles = List.copyOf(roles);
        }
    }
}
