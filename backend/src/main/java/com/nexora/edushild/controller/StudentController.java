package com.nexora.edushild.controller;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.service.AiService;
import com.nexora.edushild.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final StudentService studentService;
    private final AiService aiService;

    public StudentController(StudentService studentService, AiService aiService) {
        this.studentService = studentService;
        this.aiService = aiService;
    }

    @GetMapping("/me")
    public ApiDtos.StudentResponse myProgress(Authentication authentication) {
        return studentService.getMyProgress(authentication.getName());
    }

    @PostMapping("/ask")
    public ApiDtos.AnswerResponse askQuestion(
            @Valid @RequestBody ApiDtos.AskQuestionRequest request) {
        return aiService.answer(request.question());
    }
}
