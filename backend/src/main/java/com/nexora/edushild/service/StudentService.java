package com.nexora.edushild.service;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.exception.ApiException;
import com.nexora.edushild.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {
    private final StudentRepository students;
    private final StudentViewMapper mapper;

    public StudentService(StudentRepository students, StudentViewMapper mapper) {
        this.students = students;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public ApiDtos.StudentResponse getMyProgress(String email) {
        return students.findByUserEmail(email)
                .map(mapper::response)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student profile not found."));
    }
}
