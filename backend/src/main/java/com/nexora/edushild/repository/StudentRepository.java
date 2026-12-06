package com.nexora.edushild.repository;

import com.nexora.edushild.model.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    @EntityGraph(attributePaths = "user")
    List<Student> findAllByOrderByStudentNumberAsc();

    @EntityGraph(attributePaths = "user")
    Optional<Student> findByUserEmail(String email);

    @EntityGraph(attributePaths = "user")
    Optional<Student> findWithUserById(Long id);

    boolean existsByStudentNumber(String studentNumber);
}
