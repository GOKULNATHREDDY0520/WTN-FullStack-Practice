package com.payroll.pay;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "attendance-service")
public interface AttendanceClient {
    record Day(String email, LocalDate date) {}

    @GetMapping("/api/attendance")
    List<Day> all();
}
