package com.lab.student;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repo;
    @InjectMocks StudentService service;

    @Test void createsStudent() {
        Student s = new Student();
        s.setMarks(80);
        when(repo.save(s)).thenReturn(s);
        assertSame(s, service.create(s));
        verify(repo).save(s);
    }

    @Test void retrievesStudent() {
        Student s = new Student();
        when(repo.findById(1L)).thenReturn(Optional.of(s));
        assertSame(s, service.get(1L));
    }

    @Test void studentNotFound() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> service.get(9L));
    }

    @Test void deletesStudent() {
        Student s = new Student();
        when(repo.findById(1L)).thenReturn(Optional.of(s));
        service.delete(1L);
        verify(repo).delete(s);
    }
}
