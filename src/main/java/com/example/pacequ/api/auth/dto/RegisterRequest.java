package com.example.pacequ.api.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.util.Objects;

public class RegisterRequest {

    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    @Size(max = 255, message = "Email maksimal 255 karakter")
    @JsonProperty("email")
    public String email;

    @NotBlank(message = "Password wajib diisi")
    @Size(min = 12, message = "Panjang password minimal 12 karakter")
    @JsonProperty("password")
    String password;

    @NotBlank(message = "Konfirmasi password wajib diisi")
    @JsonProperty("confirm_password")
    String confirmPassword;

    @AssertTrue(message = "Password dan konfirmasi password harus sama")
    public boolean isPasswordMatch() {
        return Objects.equals(password, confirmPassword);
    }

    public String email() {
        return email;
    }

    public String password() {
        return password;
    }
}
