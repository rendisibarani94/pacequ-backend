package com.example.pacequ.api.auth;

import com.example.pacequ.api.auth.dto.RegisterRequest;
import com.example.pacequ.api.auth.dto.UserResponse;
import com.example.pacequ.api.common.ApiExceptionHandler;
import com.example.pacequ.api.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    private static final String VALID_REQUEST = """
            {
                "email": "runner@example.com",
                "password": "BelajarPacequ123!",
                "confirm_password": "BelajarPacequ123!"
            }
            """;

    @Test
    void register_returns201_whenRequestIsValid() throws Exception {
        // Arrange: tentukan hasil dari service tiruan.
        UserResponse response = new UserResponse(
                1L,
                "runner@example.com",
                Instant.parse("2026-12-12T06:00:00Z")
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        // Act + Assert: kirim request dan periksa response.
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("runner@example.com"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(authService).register(argThat(request ->
                "runner@example.com".equals(request.email())
                        && "BelajarPacequ123!".equals(request.password())
        ));
    }

    @Test
    void register_returns403_whenCsrfIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isForbidden());

        verifyNoInteractions(authService);
    }

    @Test
    void register_returns400_whenPasswordIsTooShort() throws Exception {
        String request = """
                {
                    "email": "runner@example.com",
                    "password": "short",
                    "confirm_password": "short"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());

        verifyNoInteractions(authService);
    }

    @Test
    void register_returns400_whenPasswordsDoNotMatch() throws Exception {
        String request = """
                {
                    "email": "runner@example.com",
                    "password": "BelajarPacequ123!",
                    "confirm_password": "PasswordBerbeda123!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.passwordMatch").exists());

        verifyNoInteractions(authService);
    }

    @Test
    void register_returns409_whenServiceReportsDuplicateEmail()
            throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email sudah terdaftar"
                ));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Email sudah terdaftar"));
    }
}