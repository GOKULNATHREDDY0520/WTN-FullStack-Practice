package com.payroll.notification;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@io.swagger.v3.oas.annotations.OpenAPIDefinition(security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "jwt"))
@io.swagger.v3.oas.annotations.security.SecurityScheme(name = "jwt", scheme = "bearer", bearerFormat = "JWT",
    type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP)
public class NotificationApplication {
    public static void main(String[] args) { SpringApplication.run(NotificationApplication.class, args); }
}
