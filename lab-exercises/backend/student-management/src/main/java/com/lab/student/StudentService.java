package com.lab.student;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }

    public Page<Student> page(int page, int size, String sortBy) {
        return repo.findAll(PageRequest.of(page, size, Sort.by(sortBy)));
    }

    public Student get(Long id) {
        return repo.findById(id).orElseThrow(() -> new StudentNotFoundException("No student with id " + id));
    }

    public Student create(Student s) {
        checkMarks(s);
        if (repo.existsByEmail(s.getEmail())) throw new DuplicateStudentException("Email already registered");
        s.setStudentId(null);
        return repo.save(s);
    }

    public Student update(Long id, Student s) {
        get(id);
        checkMarks(s);
        s.setStudentId(id);
        return repo.save(s);
    }

    public void delete(Long id) { repo.delete(get(id)); }

    public List<Student> byDepartment(String d) { return repo.findByDepartment(d); }

    private void checkMarks(Student s) {
        if (s.getMarks() < 0 || s.getMarks() > 100)
            throw new InvalidMarksException("Marks must be between 0 and 100");
    }
}
