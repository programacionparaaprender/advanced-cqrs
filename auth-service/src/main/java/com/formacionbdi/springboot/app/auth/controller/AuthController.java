package com.formacionbdi.springboot.app.auth.controller;

import com.formacionbdi.springboot.app.auth.dto.JwtResponse;
import com.formacionbdi.springboot.app.auth.dto.LoginRequest;
import com.formacionbdi.springboot.app.auth.dto.RegisterRequest;
import com.formacionbdi.springboot.app.auth.entity.User;
import com.formacionbdi.springboot.app.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user and return JWT token")
    public Mono<ResponseEntity<JwtResponse>> login(@RequestBody LoginRequest loginRequest) {
        return authService.login(loginRequest)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()));
    }

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account")
    public Mono<ResponseEntity<User>> register(@RequestBody RegisterRequest registerRequest) {
        return authService.register(registerRequest)
                .map(ResponseEntity.status(HttpStatus.CREATED)::body)
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build()));
    }

    @GetMapping("/validate/{token}")
    @Operation(summary = "Validate token", description = "Check if JWT token is valid")
    public Mono<ResponseEntity<Boolean>> validateToken(@PathVariable String token) {
        return authService.validateToken(token)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/username/{token}")
    @Operation(summary = "Get username from token", description = "Extract username from JWT token")
    public Mono<ResponseEntity<String>> getUsernameFromToken(@PathVariable String token) {
        return authService.getUsernameFromToken(token)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()));
    }

}