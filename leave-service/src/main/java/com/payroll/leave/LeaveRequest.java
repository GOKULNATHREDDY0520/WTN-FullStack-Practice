package com.payroll.leave;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class LeaveRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String email;
    public LocalDate startDate;
    public LocalDate endDate;
    public String reason;
    public String status;
    public String decidedBy;
}
