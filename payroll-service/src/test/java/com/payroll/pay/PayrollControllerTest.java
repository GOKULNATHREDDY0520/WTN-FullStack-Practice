package com.payroll.pay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class PayrollControllerTest {
    @Mock PayslipRepository repo;
    @Mock EmployeeClient employees;
    @Mock AttendanceClient attendance;
    @Mock LeaveClient leaves;
    @InjectMocks PayrollController controller;

    @Test void salaryCountsEachPaidDayOnce() {
        LocalDate jan4 = LocalDate.of(2027, 1, 4);
        when(employees.all()).thenReturn(List.of(
            new EmployeeClient.Employee("Emp", "emp@example.com", new BigDecimal("30000"))));
        when(attendance.all()).thenReturn(List.of(new AttendanceClient.Day("emp@example.com", jan4)));
        when(leaves.all()).thenReturn(List.of(
            new LeaveClient.Leave("emp@example.com", jan4, jan4.plusDays(1), "APPROVED")));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Payslip p = controller.run("2027-01").get(0);

        assertEquals(21, p.workingDays);
        assertEquals(2, p.paidDays);
        assertEquals(new BigDecimal("2857.14"), p.netSalary);
    }
}
