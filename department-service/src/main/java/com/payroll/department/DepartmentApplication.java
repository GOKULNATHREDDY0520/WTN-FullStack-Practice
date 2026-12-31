package com.payroll.department;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@io.swagger.v3.oas.annotations.OpenAPIDefinition(security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "jwt"))
@io.swagger.v3.oas.annotations.security.SecurityScheme(name = "jwt", scheme = "bearer", bearerFormat = "JWT",
    type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP)
public class DepartmentApplication {
    public static void main(String[] args) { SpringApplication.run(DepartmentApplication.class, args); }
}
