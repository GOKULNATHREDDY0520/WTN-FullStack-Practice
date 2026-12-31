package com.payroll.pay;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "leave-service")
public interface LeaveClient {
    record Leave(String email, LocalDate startDate, LocalDate endDate, String status) {}

    @GetMapping("/api/leaves")
    List<Leave> all();
}
