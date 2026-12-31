package com.lab.student;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(int marks);
    boolean existsByEmail(String email);

    // Custom JPQL query
    @Query("select s from Student s where s.department = :dept order by s.marks desc")
    List<Student> toppers(@Param("dept") String dept);
}
