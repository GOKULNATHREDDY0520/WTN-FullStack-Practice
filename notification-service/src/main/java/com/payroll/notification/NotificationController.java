package com.payroll.notification;
import java.util.List;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repo;
    public NotificationController(NotificationRepository repo) { this.repo = repo; }

    @KafkaListener(topics = "leave-events")
    public void receive(ConsumerRecord<String, String> record) {
        Notification n = new Notification();
        n.email = record.key();
        n.message = record.value();
        repo.save(n);
    }

    @GetMapping("/me")
    public List<Notification> mine(Authentication auth) { return repo.findByEmail(auth.getName()); }
}
