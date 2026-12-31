package com.payroll.department;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @NotBlank @Column(unique = true) public String name;
}
