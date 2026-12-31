package com.payroll.pay;
import java.math.*;
import java.time.*;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {
    private final PayslipRepository repo;
    private final EmployeeClient employees;
    private final AttendanceClient attendance;
    private final LeaveClient leaves;

    public PayrollController(PayslipRepository repo, EmployeeClient employees,
                             AttendanceClient attendance, LeaveClient leaves) {
        this.repo = repo; this.employees = employees; this.attendance = attendance; this.leaves = leaves;
    }

    @PostMapping("/run")
    public List<Payslip> run(@RequestParam String month) {
        YearMonth ym = YearMonth.parse(month);
        List<LocalDate> workDays = ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
            .filter(d -> d.getDayOfWeek().getValue() <= 5).toList();
        var present = attendance.all();
        var applied = leaves.all();
        return employees.all().stream().map(e -> {
            // A working day is paid once, whether it comes from check-in or approved leave
            int paid = (int) workDays.stream().filter(d ->
                present.stream().anyMatch(a -> a.email().equals(e.email()) && a.date().equals(d))
                || applied.stream().anyMatch(l -> l.email().equals(e.email()) && l.status().equals("APPROVED")
                    && !d.isBefore(l.startDate()) && !d.isAfter(l.endDate()))).count();
            Payslip p = repo.findByEmailAndPayMonth(e.email(), month).orElseGet(Payslip::new);
            p.email = e.email();
            p.name = e.name();
            p.payMonth = month;
            p.workingDays = workDays.size();
            p.paidDays = paid;
            p.basicSalary = e.basicSalary();
            p.netSalary = e.basicSalary().multiply(BigDecimal.valueOf(paid))
                .divide(BigDecimal.valueOf(workDays.size()), 2, RoundingMode.HALF_UP);
            return repo.save(p);
        }).toList();
    }

    @GetMapping
    public List<Payslip> all() { return repo.findAll(); }

    @GetMapping("/me")
    public List<Payslip> mine(Authentication auth) { return repo.findByEmail(auth.getName()); }
}
