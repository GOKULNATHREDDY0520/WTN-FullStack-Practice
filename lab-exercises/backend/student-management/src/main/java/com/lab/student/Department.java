package com.lab.student;
import jakarta.persistence.*;
import java.util.*;

@Entity
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;

    // One department has many students
    @OneToMany @JoinColumn(name = "department_id")
    public List<Student> students = new ArrayList<>();
}
