package com.payroll.leave;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class LeaveRequestControllerTest {
    @Mock LeaveRequestRepository repo;
    @Mock KafkaTemplate<String, String> kafka;
    @Mock Authentication auth;
    @InjectMocks LeaveRequestController controller;

    LeaveRequest pending() {
        LeaveRequest l = new LeaveRequest();
        l.email = "emp@example.com";
        l.startDate = LocalDate.of(2027, 1, 4);
        l.endDate = LocalDate.of(2027, 1, 5);
        l.status = "PENDING";
        return l;
    }

    @Test void managerApprovesAndEventIsSent() {
        LeaveRequest l = pending();
        when(auth.getName()).thenReturn("manager@example.com");
        when(repo.findById(1L)).thenReturn(java.util.Optional.of(l));
        when(repo.save(l)).thenReturn(l);

        assertEquals("APPROVED", controller.approve(1L, auth).status);
        verify(kafka).send(eq("leave-events"), eq("emp@example.com"), anyString());
    }

    @Test void cannotApproveOwnLeave() {
        when(auth.getName()).thenReturn("emp@example.com");
        when(repo.findById(1L)).thenReturn(java.util.Optional.of(pending()));

        assertThrows(ResponseStatusException.class, () -> controller.approve(1L, auth));
        verify(repo, never()).save(any());
    }

    @Test void overlappingLeaveIsRejected() {
        when(auth.getName()).thenReturn("emp@example.com");
        when(repo.findByEmail("emp@example.com")).thenReturn(List.of(pending()));
        var request = new LeaveRequestController.Apply(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 6), "Trip");

        assertThrows(ResponseStatusException.class, () -> controller.apply(request, auth));
        verify(repo, never()).save(any());
    }
}
