package com.payroll.pay;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"email", "pay_month"}))
public class Payslip {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String email;
    public String name;
    @Column(name = "pay_month") public String payMonth;
    public int workingDays;
    public int paidDays;
    public BigDecimal basicSalary;
    public BigDecimal netSalary;
}
