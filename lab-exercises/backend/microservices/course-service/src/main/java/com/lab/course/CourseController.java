package com.lab.course;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository repo;
    public CourseController(CourseRepository repo) { this.repo = repo; }

    @GetMapping public List<Course> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Course one(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Course add(@RequestBody Course body) { body.id = null; return repo.save(body); }
}
