package com.payroll.employee;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @NotBlank public String name;
    @NotBlank @Email @Column(unique = true) public String email;
    @NotNull public Long departmentId;
    @NotBlank public String designation;
    @NotNull @Positive public java.math.BigDecimal basicSalary;
}
