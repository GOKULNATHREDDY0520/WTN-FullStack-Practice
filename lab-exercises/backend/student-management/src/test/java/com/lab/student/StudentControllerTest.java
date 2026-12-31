package com.lab.student;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean StudentService service;

    @Test void returnsStudent() throws Exception {
        Student s = new Student();
        s.setStudentName("Ravi");
        when(service.get(1L)).thenReturn(s);
        mvc.perform(get("/students/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.studentName").value("Ravi"));
    }

    @Test void returns404() throws Exception {
        when(service.get(9L)).thenThrow(new StudentNotFoundException("No student with id 9"));
        mvc.perform(get("/students/9")).andExpect(status().isNotFound());
    }

    @Test void rejectsBadEmail() throws Exception {
        mvc.perform(post("/students").contentType("application/json")
                .content("{\"studentName\":\"A\",\"email\":\"bad\"}"))
            .andExpect(status().isBadRequest());
    }
}
