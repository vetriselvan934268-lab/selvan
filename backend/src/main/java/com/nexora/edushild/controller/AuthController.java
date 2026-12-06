package com.nexora.edushild.controller;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/admin/login")
    public ApiDtos.TokenResponse adminLogin(@Valid @RequestBody ApiDtos.AdminLoginRequest request) {
        return authService.loginAdmin(request);
    }

    @PostMapping("/student/request-code")
    public ApiDtos.MessageResponse requestCode(@Valid @RequestBody ApiDtos.RequestCodeRequest request) {
        return authService.requestStudentCode(request);
    }

    @PostMapping("/student/verify-code")
    public ApiDtos.TokenResponse verifyCode(@Valid @RequestBody ApiDtos.VerifyCodeRequest request) {
        return authService.verifyStudentCode(request);
    }
}
