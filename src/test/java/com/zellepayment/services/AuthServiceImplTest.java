package com.zellepayment.services;

import com.zellepayment.entity.Users;
import com.zellepayment.exception.UsersException;
import com.zellepayment.model.AuthResponse;
import com.zellepayment.model.LoginRequest;
import com.zellepayment.model.RegisterRequest;
import com.zellepayment.repository.UsersRepository;
import com.zellepayment.security.JwtTokenProvider;
import com.zellepayment.security.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("Register new user successfully without JWT token")
    public void register_whenValidRequest_success() throws UsersException {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Alice Smith")
                .email("alice@example.com")
                .phoneNumber("9876543210")
                .password("password123")
                .build();

        Users savedUser = new Users();
        savedUser.setUserId(10);
        savedUser.setFullName("Alice Smith");
        savedUser.setEmail("alice@example.com");
        savedUser.setPhoneNumber("9876543210");
        savedUser.setPasswordHash("encodedPassword");

        when(usersRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(usersRepository.existsByPhoneNumber("9876543210")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(usersRepository.save(any(Users.class))).thenReturn(savedUser);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNull(response.getAccessToken());
        assertNull(response.getTokenType());
        assertNull(response.getExpiresIn());
        assertEquals(10, response.getUserId());
        assertEquals("alice@example.com", response.getEmail());
        assertEquals("Alice Smith", response.getFullName());
        assertEquals("9876543210", response.getPhoneNumber());
        assertEquals("User registered successfully", response.getMessage());
        verify(usersRepository, times(1)).save(any(Users.class));
        verify(jwtTokenProvider, never()).generateTokenFromUser(anyInt(), anyString(), anyString());
    }

    @Test
    @DisplayName("Register throws UsersException when email is already in use")
    public void register_whenEmailExists_throwsException() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Alice Smith")
                .email("alice@example.com")
                .phoneNumber("9876543210")
                .password("password123")
                .build();

        when(usersRepository.existsByEmail("alice@example.com")).thenReturn(true);

        UsersException exception = assertThrows(UsersException.class, () -> authService.register(request));
        assertTrue(exception.getMessage().contains("already registered"));
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    @DisplayName("Register throws UsersException when phone number is already in use")
    public void register_whenPhoneExists_throwsException() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Alice Smith")
                .email("alice@example.com")
                .phoneNumber("9876543210")
                .password("password123")
                .build();

        when(usersRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(usersRepository.existsByPhoneNumber("9876543210")).thenReturn(true);

        UsersException exception = assertThrows(UsersException.class, () -> authService.register(request));
        assertTrue(exception.getMessage().contains("already registered"));
        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    @DisplayName("Login successfully with valid credentials")
    public void login_whenValidCredentials_success() throws UsersException {
        LoginRequest request = LoginRequest.builder()
                .email("alice@example.com")
                .password("password123")
                .build();

        UserPrincipal principal = new UserPrincipal(10, "Alice Smith", "alice@example.com", "9876543210", "encoded", Collections.emptyList());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("mock-login-token");
        when(jwtTokenProvider.getExpirationInMs()).thenReturn(86400000L);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-login-token", response.getAccessToken());
        assertEquals(10, response.getUserId());
        assertEquals("alice@example.com", response.getEmail());
    }

    @Test
    @DisplayName("Login fails with BadCredentialsException")
    public void login_whenBadCredentials_throwsException() {
        LoginRequest request = LoginRequest.builder()
                .email("alice@example.com")
                .password("wrongPassword")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
