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
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "payrollData", fallbackMethod = "unavailable")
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

    // Used when a service that payroll depends on fails
    private List<Payslip> unavailable(String month, feign.FeignException e) { throw busy(); }

    // Used while the circuit is open, so no calls are made at all
    private List<Payslip> unavailable(String month, io.github.resilience4j.circuitbreaker.CallNotPermittedException e) { throw busy(); }

    private org.springframework.web.server.ResponseStatusException busy() {
        return new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
            "Payroll data is temporarily unavailable. Please try again shortly.");
    }

    public record Report(int id, String name, int workingDays, long presentDays, long leaveDays, String attendanceRate) {}

    @GetMapping("/report")
    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "payrollData", fallbackMethod = "reportUnavailable")
    public List<Report> report(@RequestParam String month) {
        YearMonth ym = YearMonth.parse(month);
        List<LocalDate> workDays = ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
            .filter(d -> d.getDayOfWeek().getValue() <= 5).toList();
        var present = attendance.all();
        var applied = leaves.all();
        var list = employees.all();
        return java.util.stream.IntStream.range(0, list.size()).mapToObj(i -> {
            var e = list.get(i);
            long came = workDays.stream().filter(d ->
                present.stream().anyMatch(a -> a.email().equals(e.email()) && a.date().equals(d))).count();
            long onLeave = workDays.stream().filter(d ->
                applied.stream().anyMatch(l -> l.email().equals(e.email()) && l.status().equals("APPROVED")
                    && !d.isBefore(l.startDate()) && !d.isAfter(l.endDate()))).count();
            return new Report(i + 1, e.name(), workDays.size(), came, onLeave,
                Math.round(100.0 * came / workDays.size()) + "%");
        }).toList();
    }

    private List<Report> reportUnavailable(String month, feign.FeignException e) { throw busy(); }

    private List<Report> reportUnavailable(String month, io.github.resilience4j.circuitbreaker.CallNotPermittedException e) { throw busy(); }

    @GetMapping
    public List<Payslip> all() { return repo.findAll(); }

    @GetMapping("/me")
    public List<Payslip> mine(Authentication auth) { return repo.findByEmail(auth.getName()); }
}
