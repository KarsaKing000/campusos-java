package com.campusos.user.api;

import com.campusos.auth.service.JwtService;
import com.campusos.user.dto.AuthResponse;
import com.campusos.user.dto.LoginRequest;
import com.campusos.user.dto.RegisterRequest;
import com.campusos.user.dto.UserResponse;
import com.campusos.user.entity.UserEntity;
import com.campusos.user.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            UserAccountService userAccountService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userAccountService = userAccountService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserEntity user = userAccountService.register(
                request.email(), passwordEncoder.encode(request.password()), request.displayName());
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse(user));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserEntity user = userAccountService.getByEmail(authentication.getName());
        return authResponse(user);
    }

    private AuthResponse authResponse(UserEntity user) {
        return new AuthResponse(jwtService.generateToken(user.getEmail()), "Bearer",
                jwtService.getExpirationSeconds(), UserResponse.from(user));
    }
}
