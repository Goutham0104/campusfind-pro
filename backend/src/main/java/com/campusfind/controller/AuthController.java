package com.campusfind.controller;

import com.campusfind.dto.AuthDto;
import com.campusfind.entity.AccountStatus;
import com.campusfind.entity.Role;
import com.campusfind.entity.User;
import com.campusfind.repository.UserRepository;
import com.campusfind.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody AuthDto.LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .or(() -> userRepository.findByEmail(loginRequest.getUsername()))
                .orElse(null);

        if (user != null) {
            if (user.getAccountStatus() == AccountStatus.PENDING_APPROVAL) {
                return ResponseEntity.status(403).body(Map.of("message", "Your account is pending administrator approval."));
            }
            if (user.getAccountStatus() == AccountStatus.REJECTED) {
                return ResponseEntity.status(403).body(Map.of("message", "Your registration request was rejected by campus administration."));
            }
            if (!user.isActive()) {
                return ResponseEntity.status(403).body(Map.of("message", "Account is deactivated. Please contact campus admin."));
            }
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User authenticatedUser = userRepository.findByUsername(loginRequest.getUsername())
                .or(() -> userRepository.findByEmail(loginRequest.getUsername()))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String jwt = jwtUtils.generateToken(authenticatedUser.getUsername(), authenticatedUser.getRole().name());

        return ResponseEntity.ok(new AuthDto.AuthResponse(
                jwt,
                authenticatedUser.getId(),
                authenticatedUser.getUsername(),
                authenticatedUser.getEmail(),
                authenticatedUser.getFullName(),
                authenticatedUser.getRole().name()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody AuthDto.RegisterRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Email is already registered!"));
        }

        User user = User.builder()
                .username(signUpRequest.getUsername().trim().toLowerCase())
                .email(signUpRequest.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(signUpRequest.getPassword()))
                .fullName(signUpRequest.getFullName())
                .phoneNumber(signUpRequest.getPhoneNumber())
                .department(signUpRequest.getDepartment())
                .studentId(signUpRequest.getStudentId())
                .role(Role.ROLE_USER)
                .active(true)
                .accountStatus(AccountStatus.PENDING_APPROVAL)
                .build();

        userRepository.save(user);

        return ResponseEntity.status(201).body(Map.of(
                "message", "Registration submitted. Your account is pending administrator approval.",
                "accountStatus", AccountStatus.PENDING_APPROVAL.name(),
                "username", user.getUsername()
        ));
    }
}
