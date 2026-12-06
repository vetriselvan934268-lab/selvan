package com.nexora.edushild.service;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.exception.ApiException;
import com.nexora.edushild.model.Role;
import com.nexora.edushild.model.Student;
import com.nexora.edushild.model.User;
import com.nexora.edushild.repository.StudentRepository;
import com.nexora.edushild.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminService {
    private final UserRepository users;
    private final StudentRepository students;
    private final StudentViewMapper mapper;

    public AdminService(UserRepository users, StudentRepository students, StudentViewMapper mapper) {
        this.users = users;
        this.students = students;
        this.mapper = mapper;
    }

    @Transactional
    public ApiDtos.StudentResponse registerStudent(ApiDtos.StudentRegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String studentNumber = request.studentNumber().trim();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account already exists for that email.");
        }
        if (students.existsByStudentNumber(studentNumber)) {
            throw new ApiException(HttpStatus.CONFLICT, "That student number is already registered.");
        }
        User user = users.save(new User(email, request.name(), null, Role.STUDENT));
        Student student = students.save(new Student(
                user, studentNumber, request.program(), request.studyYear()));
        return mapper.response(student);
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.StudentListItem> listStudents() {
        return students.findAllByOrderByStudentNumberAsc().stream()
                .map(mapper::listItem)
                .toList();
    }

    @Transactional
    public ApiDtos.StudentResponse updateProgress(Long id, ApiDtos.ProgressUpdateRequest request) {
        Student student = students.findWithUserById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student not found."));
        student.updateProgress(request.averageMarks(), request.attendancePercent());
        return mapper.response(student);
    }
}
