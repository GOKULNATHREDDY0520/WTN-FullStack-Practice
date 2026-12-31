package com.payroll.attendance;
import java.time.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceRepository repo;
    public AttendanceController(AttendanceRepository repo) { this.repo = repo; }

    @GetMapping("/me")
    public List<Attendance> mine(Authentication auth) { return repo.findByEmail(auth.getName()); }

    @GetMapping
    public List<Attendance> all() { return repo.findAll(); }

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public Attendance checkIn(Authentication auth) {
        Attendance a = new Attendance();
        a.email = auth.getName();
        a.date = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        return repo.save(a);
    }
}
