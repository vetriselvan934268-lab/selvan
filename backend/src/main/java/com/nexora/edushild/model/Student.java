package com.nexora.edushild.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "student_number", nullable = false, unique = true, length = 40)
    private String studentNumber;

    @Column(nullable = false, length = 120)
    private String program;

    @Column(name = "study_year", nullable = false)
    private int studyYear;

    @Column(name = "average_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal averageMarks = BigDecimal.ZERO;

    @Column(name = "attendance_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal attendancePercent = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Student() {
    }

    public Student(User user, String studentNumber, String program, int studyYear) {
        this.user = user;
        this.studentNumber = studentNumber.trim();
        this.program = program.trim();
        this.studyYear = studyYear;
    }

    @PrePersist
    @PreUpdate
    void setUpdatedAt() {
        updatedAt = Instant.now();
    }

    public void updateProgress(BigDecimal averageMarks, BigDecimal attendancePercent) {
        this.averageMarks = averageMarks;
        this.attendancePercent = attendancePercent;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getStudentNumber() { return studentNumber; }
    public String getProgram() { return program; }
    public int getStudyYear() { return studyYear; }
    public BigDecimal getAverageMarks() { return averageMarks; }
    public BigDecimal getAttendancePercent() { return attendancePercent; }
    public Instant getUpdatedAt() { return updatedAt; }
}
