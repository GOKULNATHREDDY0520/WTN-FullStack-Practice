package com.lab.student;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    @NotBlank(message = "Student name cannot be empty")
    private String studentName;
    private String department;
    @NotBlank @Email(message = "Email must be valid") @Column(unique = true)
    private String email;
    private int marks;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long id) { studentId = id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String v) { studentName = v; }
    public String getDepartment() { return department; }
    public void setDepartment(String v) { department = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public int getMarks() { return marks; }
    public void setMarks(int v) { marks = v; }

    // One student has one address
    @OneToOne(cascade = CascadeType.ALL)
    private Address address;

    // Many students join many courses
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private java.util.Set<Course> courses = new java.util.HashSet<>();

    public Address getAddress() { return address; }
    public void setAddress(Address v) { address = v; }
    public java.util.Set<Course> getCourses() { return courses; }
    public void setCourses(java.util.Set<Course> v) { courses = v; }
}
