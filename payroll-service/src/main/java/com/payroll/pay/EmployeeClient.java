package com.payroll.pay;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "employee-service")
public interface EmployeeClient {
    record Employee(String name, String email, BigDecimal basicSalary) {}

    @GetMapping("/api/employees")
    List<Employee> all();
}
