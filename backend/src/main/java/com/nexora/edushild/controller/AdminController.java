package com.nexora.edushild.controller;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/students")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public List<ApiDtos.StudentListItem> listStudents() {
        return adminService.listStudents();
    }

    @PostMapping
    public ApiDtos.StudentResponse registerStudent(
            @Valid @RequestBody ApiDtos.StudentRegisterRequest request) {
        return adminService.registerStudent(request);
    }

    @PutMapping("/{id}/progress")
    public ApiDtos.StudentResponse updateProgress(
            @PathVariable Long id,
            @Valid @RequestBody ApiDtos.ProgressUpdateRequest request) {
        return adminService.updateProgress(id, request);
    }
}
