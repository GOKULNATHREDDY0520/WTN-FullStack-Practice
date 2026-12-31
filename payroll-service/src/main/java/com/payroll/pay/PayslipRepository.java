package com.payroll.pay;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    List<Payslip> findByEmail(String email);
    Optional<Payslip> findByEmailAndPayMonth(String email, String payMonth);
}
