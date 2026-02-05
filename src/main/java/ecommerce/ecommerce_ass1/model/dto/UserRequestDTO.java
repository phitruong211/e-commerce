package ecommerce.ecommerce_ass1.model.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserRequestDTO(
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotBlank @Pattern(regexp = "^(0[3|5|7|8|9])[0-9]{8}$") String phone,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Past LocalDate birthday,
        @NotNull boolean gender


) {}

