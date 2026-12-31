package com.lab.student;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/departments")
public class DepartmentController {
    private final DepartmentRepository departments;
    private final StudentService students;
    public DepartmentController(DepartmentRepository departments, StudentService students) {
        this.departments = departments; this.students = students;
    }

    @GetMapping
    public List<Department> all() { return departments.findAll(); }

    @PostMapping
    public Department create(@RequestBody Department d) {
        d.id = null;
        return departments.save(d);
    }

    @PutMapping("/{id}/students/{studentId}")
    public Department addStudent(@PathVariable Long id, @PathVariable Long studentId) {
        Department d = departments.findById(id).orElseThrow();
        Student s = students.get(studentId);
        if (d.students.stream().noneMatch(x -> x.getStudentId().equals(studentId))) d.students.add(s);
        return departments.save(d);
    }
}
