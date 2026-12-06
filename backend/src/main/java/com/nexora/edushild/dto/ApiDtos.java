package com.nexora.edushild.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record AdminLoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 200) String password) {
    }

    public record StudentRegisterRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 40) String studentNumber,
            @NotBlank @Size(max = 120) String program,
            @Min(1) @Max(10) int studyYear) {
    }

    public record ProgressUpdateRequest(
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal averageMarks,
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal attendancePercent) {
    }

    public record RequestCodeRequest(
            @NotBlank @Email @Size(max = 254) String email) {
    }

    public record VerifyCodeRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "\\d{6}") String code) {
    }

    public record AskQuestionRequest(
            @NotBlank @Size(max = 2000) String question) {
    }

    public record MessageResponse(String message) {
    }

    public record TokenResponse(String token, String role, String displayName) {
    }

    public record StudentResponse(
            Long id,
            String name,
            String email,
            String studentNumber,
            String program,
            int studyYear,
            BigDecimal averageMarks,
            BigDecimal attendancePercent,
            String riskLevel,
            String riskMessage,
            Instant updatedAt) {
    }

    public record StudentListItem(
            Long id,
            String name,
            String email,
            String studentNumber,
            String program,
            int studyYear,
            BigDecimal averageMarks,
            BigDecimal attendancePercent,
            String riskLevel) {
    }

    public record AnswerResponse(String answer) {
    }

    public record ErrorResponse(String message) {
    }
}
