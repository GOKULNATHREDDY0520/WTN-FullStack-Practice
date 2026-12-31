package com.lab.student;
@org.springframework.boot.autoconfigure.SpringBootApplication
@org.springframework.cloud.openfeign.EnableFeignClients
public class StudentApp {
    public static void main(String[] args) { org.springframework.boot.SpringApplication.run(StudentApp.class, args); }
}
