package com.lab.student;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repo;
    private final CourseClient courses;
    private final KafkaTemplate<String, String> kafka;

    public StudentController(StudentRepository repo, CourseClient courses, KafkaTemplate<String, String> kafka) {
        this.repo = repo; this.courses = courses; this.kafka = kafka;
    }

    @GetMapping public List<Student> all() { return repo.findAll(); }

    @PostMapping public Student register(@RequestBody Student s) {
        s.id = null;
        Student saved = repo.save(s);
        kafka.send("student-events", saved.name);
        return saved;
    }

    @GetMapping("/{id}/course")
    @CircuitBreaker(name = "course", fallbackMethod = "noCourse")
    public Map<String, Object> course(@PathVariable Long id) {
        return courses.course(repo.findById(id).orElseThrow().courseId);
    }

    private Map<String, Object> noCourse(Long id, Throwable e) {
        return Map.of("message", "Course service is unavailable");
    }
}
