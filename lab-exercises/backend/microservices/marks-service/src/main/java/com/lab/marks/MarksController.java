package com.lab.marks;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marks")
public class MarksController {
    private final MarksRepository repo;
    public MarksController(MarksRepository repo) { this.repo = repo; }

    @GetMapping public List<Marks> all() { return repo.findAll(); }
    @GetMapping("/{id}") public Marks one(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Marks add(@RequestBody Marks body) { body.id = null; return repo.save(body); }
}
