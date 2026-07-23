package com.formacionbdi.springboot.app.auth.service;

import com.formacionbdi.springboot.app.auth.dto.JwtResponse;
import com.formacionbdi.springboot.app.auth.dto.LoginRequest;
import com.formacionbdi.springboot.app.auth.dto.RegisterRequest;
import com.formacionbdi.springboot.app.auth.entity.Role;
import com.formacionbdi.springboot.app.auth.entity.User;
import com.formacionbdi.springboot.app.auth.repository.RoleRepository;
import com.formacionbdi.springboot.app.auth.repository.UserRepository;
import com.formacionbdi.springboot.app.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public Mono<JwtResponse> login(LoginRequest loginRequest) {
        return userRepository.findByUsername(loginRequest.getUsername())
                .filter(user -> user.getEnabled() != null && user.getEnabled())
                .filter(user -> passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
                .map(user -> {
                    String token = jwtTokenProvider.generateToken(
                            user.getUsername(),
                            user.getEmail(),
                            user.getName()
                    );
                    return JwtResponse.builder()
                            .token(token)
                            .type("Bearer")
                            .expiresIn(jwtTokenProvider.getExpirationTime())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .name(user.getName())
                            .build();
                })
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Invalid credentials")));
    }

    public Mono<User> register(RegisterRequest registerRequest) {
        return userRepository.existsByUsername(registerRequest.getUsername())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException("Username already exists"));
                    }
                    return userRepository.existsByEmail(registerRequest.getEmail());
                })
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new IllegalArgumentException("Email already exists"));
                    }
                    return roleRepository.findByName("ROLE_USER");
                })
                .defaultIfEmpty(new Role())
                .flatMap(role -> {
                    User user = User.builder()
                            .username(registerRequest.getUsername())
                            .email(registerRequest.getEmail())
                            .password(passwordEncoder.encode(registerRequest.getPassword()))
                            .name(registerRequest.getName())
                            .lastname(registerRequest.getLastname())
                            .enabled(true)
                            .points(0)
                            .rols(Collections.singletonList(role))
                            .build();
                    return userRepository.save(user);
                });
    }

    public Mono<Boolean> validateToken(String token) {
        return Mono.just(jwtTokenProvider.isTokenValid(token));
    }

    public Mono<String> getUsernameFromToken(String token) {
        return Mono.just(jwtTokenProvider.getUsernameFromToken(token));
    }

}