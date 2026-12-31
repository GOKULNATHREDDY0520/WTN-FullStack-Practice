package com.lab.marks;
import jakarta.persistence.*;

@Entity
public class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String studentName;
    public int score;
}
