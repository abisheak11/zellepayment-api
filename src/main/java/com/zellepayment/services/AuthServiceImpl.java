package com.zellepayment.services;

import com.zellepayment.entity.Users;
import com.zellepayment.exception.UsersException;
import com.zellepayment.model.AuthResponse;
import com.zellepayment.model.LoginRequest;
import com.zellepayment.model.RegisterRequest;
import com.zellepayment.repository.UsersRepository;
import com.zellepayment.security.JwtTokenProvider;
import com.zellepayment.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) throws UsersException {
        log.info("Processing registration for email: {}", registerRequest.getEmail());

        String email = registerRequest.getEmail().toLowerCase().trim();
        String phoneNumber = registerRequest.getPhoneNumber().trim();

        if (Boolean.TRUE.equals(usersRepository.existsByEmail(email))) {
            log.warn("Registration failed: Email {} is already registered", email);
            throw new UsersException("Email is already registered: " + email);
        }

        if (Boolean.TRUE.equals(usersRepository.existsByPhoneNumber(phoneNumber))) {
            log.warn("Registration failed: Phone number {} is already registered", phoneNumber);
            throw new UsersException("Phone number is already registered: " + phoneNumber);
        }

        Users user = new Users();
        user.setFullName(registerRequest.getFullName().trim());
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setStatus("ACTIVE");

        Users savedUser = usersRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getUserId());

        return AuthResponse.builder()
                .userId(savedUser.getUserId())
                .fullName(savedUser.getFullName())
                .email(savedUser.getEmail())
                .phoneNumber(savedUser.getPhoneNumber())
                .message("User registered successfully")
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) throws UsersException {
        log.info("Processing login for identifier: {}", loginRequest.getEmail());

        String identifier = loginRequest.getEmail().trim();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwtToken = jwtTokenProvider.generateToken(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        log.info("User logged in successfully with ID: {}", userPrincipal.getId());

        return AuthResponse.builder()
                .accessToken(jwtToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpirationInMs())
                .userId(userPrincipal.getId())
                .fullName(userPrincipal.getFullName())
                .email(userPrincipal.getEmail())
                .phoneNumber(userPrincipal.getPhoneNumber())
                .message("User logged in successfully")
                .build();
    }
}
