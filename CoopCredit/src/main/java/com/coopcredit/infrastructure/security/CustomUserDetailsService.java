package com.coopcredit.infrastructure.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    
    // En producción, esto vendría de una base de datos
    private static final Map<String, UserCredential> USERS = new HashMap<>();

    static {
        USERS.put("admin@coopcredit.com", new UserCredential("admin@coopcredit.com", "admin123", List.of("ROLE_ADMIN")));
        USERS.put("analyst@coopcredit.com", new UserCredential("analyst@coopcredit.com", "analyst123", List.of("ROLE_ANALISTA")));
        USERS.put("affiliate@coopcredit.com", new UserCredential("affiliate@coopcredit.com", "affiliate123", List.of("ROLE_AFILIADO")));
    }

    public CustomUserDetailsService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserCredential cred = USERS.get(username);
        if (cred == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }
        
        return User.builder()
                .username(cred.username)
                .password(cred.password)
                .authorities(cred.roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList())
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    public void registerUser(String username, String password, String role) {
        if (USERS.containsKey(username)) {
            throw new IllegalArgumentException("Usuario ya existe: " + username);
        }
        USERS.put(username, new UserCredential(username, passwordEncoder.encode(password), List.of(role)));
    }

    private static class UserCredential {
        String username;
        String password;
        List<String> roles;

        UserCredential(String username, String password, List<String> roles) {
            this.username = password.startsWith("$2a$") ? password : username.startsWith("$2a$") ? username : password;
            this.password = password.startsWith("$2a$") ? password : username.startsWith("$2a$") ? password : password;
            this.roles = roles;
        }
    }
}