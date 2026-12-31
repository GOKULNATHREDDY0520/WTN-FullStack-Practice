package com.payroll.leave;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {
    private final LeaveRequestRepository repo;
    private final org.springframework.kafka.core.KafkaTemplate<String, String> kafka;
    public LeaveRequestController(LeaveRequestRepository repo,
            org.springframework.kafka.core.KafkaTemplate<String, String> kafka) {
        this.repo = repo; this.kafka = kafka;
    }

    @GetMapping("/me")
    public List<LeaveRequest> mine(Authentication auth) { return repo.findByEmail(auth.getName()); }

    @GetMapping
    public List<LeaveRequest> all() { return repo.findAll(); }

    record Apply(@NotNull LocalDate startDate, @NotNull LocalDate endDate, @NotBlank String reason) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest apply(@Valid @RequestBody Apply body, Authentication auth) {
        if (body.endDate().isBefore(body.startDate()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date is before start date");
        boolean overlaps = repo.findByEmail(auth.getName()).stream().anyMatch(x -> !x.status.equals("REJECTED")
            && !body.startDate().isAfter(x.endDate) && !body.endDate().isBefore(x.startDate));
        if (overlaps)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have leave on these dates");
        LeaveRequest l = new LeaveRequest();
        l.email = auth.getName();
        l.startDate = body.startDate();
        l.endDate = body.endDate();
        l.reason = body.reason();
        l.status = "PENDING";
        return repo.save(l);
    }

    @PutMapping("/{id}/approve")
    public LeaveRequest approve(@PathVariable Long id, Authentication auth) { return decide(id, "APPROVED", auth); }

    @PutMapping("/{id}/reject")
    public LeaveRequest reject(@PathVariable Long id, Authentication auth) { return decide(id, "REJECTED", auth); }

    private LeaveRequest decide(Long id, String status, Authentication auth) {
        LeaveRequest l = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (l.email.equals(auth.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot decide your own leave");
        if (!l.status.equals("PENDING"))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Leave already decided");
        l.status = status;
        l.decidedBy = auth.getName();
        LeaveRequest saved = repo.save(l);
        // Key = employee email, value = message
        kafka.send("leave-events", saved.email,
            "Your leave from " + saved.startDate + " to " + saved.endDate + " is " + status);
        return saved;
    }
}
