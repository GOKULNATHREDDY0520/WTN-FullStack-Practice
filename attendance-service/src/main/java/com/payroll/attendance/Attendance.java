package com.payroll.attendance;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"email", "date"}))
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String email;
    public LocalDate date;
}
