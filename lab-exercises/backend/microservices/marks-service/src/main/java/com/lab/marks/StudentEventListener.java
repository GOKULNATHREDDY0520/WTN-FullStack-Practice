package com.lab.marks;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StudentEventListener {
    private final MarksRepository repo;
    public StudentEventListener(MarksRepository repo) { this.repo = repo; }

    @KafkaListener(topics = "student-events")
    public void receive(String studentName) {
        System.out.println("Student registered event: " + studentName);
        Marks m = new Marks();
        m.studentName = studentName;
        repo.save(m);
    }
}
