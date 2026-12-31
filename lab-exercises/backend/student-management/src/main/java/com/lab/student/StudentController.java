package com.lab.student;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @Operation(summary = "List students page by page; sortBy studentName or marks")
    @GetMapping
    public Page<Student> all(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "5") int size,
                             @RequestParam(defaultValue = "studentName") String sortBy) {
        return service.page(page, size, sortBy);
    }

    @Operation(summary = "Get one student")
    @GetMapping("/{id}")
    public Student one(@PathVariable Long id) { return service.get(id); }

    @Operation(summary = "Students of a department")
    @GetMapping("/department/{name}")
    public List<Student> department(@PathVariable String name) { return service.byDepartment(name); }

    @Operation(summary = "Add a student")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody Student s) { return service.create(s); }

    @Operation(summary = "Update a student")
    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student s) { return service.update(id, s); }

    @Operation(summary = "Delete a student")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
