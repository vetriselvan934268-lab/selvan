package com.nexora.edushild.service;

import com.nexora.edushild.dto.ApiDtos;
import com.nexora.edushild.model.Student;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StudentViewMapper {
    public ApiDtos.StudentResponse response(Student student) {
        String riskLevel = riskLevel(student);
        String riskMessage = switch (riskLevel) {
            case "HIGH" -> "Please contact your educator soon to plan extra support.";
            case "WATCH" -> "A check-in could help keep your progress on track.";
            default -> "Your current progress is on track. Keep it up.";
        };
        return new ApiDtos.StudentResponse(
                student.getId(),
                student.getUser().getDisplayName(),
                student.getUser().getEmail(),
                student.getStudentNumber(),
                student.getProgram(),
                student.getStudyYear(),
                student.getAverageMarks(),
                student.getAttendancePercent(),
                riskLevel,
                riskMessage,
                student.getUpdatedAt());
    }

    public ApiDtos.StudentListItem listItem(Student student) {
        return new ApiDtos.StudentListItem(
                student.getId(),
                student.getUser().getDisplayName(),
                student.getUser().getEmail(),
                student.getStudentNumber(),
                student.getProgram(),
                student.getStudyYear(),
                student.getAverageMarks(),
                student.getAttendancePercent(),
                riskLevel(student));
    }

    private String riskLevel(Student student) {
        BigDecimal marks = student.getAverageMarks();
        BigDecimal attendance = student.getAttendancePercent();
        if (marks.compareTo(BigDecimal.valueOf(50)) < 0
                || attendance.compareTo(BigDecimal.valueOf(75)) < 0) {
            return "HIGH";
        }
        if (marks.compareTo(BigDecimal.valueOf(65)) < 0
                || attendance.compareTo(BigDecimal.valueOf(85)) < 0) {
            return "WATCH";
        }
        return "ON_TRACK";
    }
}
