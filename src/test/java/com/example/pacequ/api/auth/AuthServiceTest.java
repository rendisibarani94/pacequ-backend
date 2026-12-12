package com.example.pacequ.api.auth;

import com.example.pacequ.api.auth.dto.RegisterRequest;
import com.example.pacequ.api.user.User;
import com.example.pacequ.api.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    void register_rejectsDuplicateEmail_withoutSavingUser() {
        // DTO kamu belum menyediakan constructor pengisi semua field.
        // Untuk test service ini, cukup stub accessor yang digunakan.
        RegisterRequest request = mock(RegisterRequest.class);

        when(request.email()).thenReturn("Runner@Example.com");
        when(request.password()).thenReturn("BelajarPacequ123!");

        when(userRepository.existsByEmail("runner@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Email sudah terdaftar", exception.getReason());

        verify(userRepository).existsByEmail("runner@example.com");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }
}