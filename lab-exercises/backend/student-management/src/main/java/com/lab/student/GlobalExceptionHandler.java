package com.lab.student;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
@ResponseBody
public class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class)
    ProblemDetail notFound(RuntimeException e) { return of(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler(DuplicateStudentException.class)
    ProblemDetail duplicate(RuntimeException e) { return of(HttpStatus.CONFLICT, e.getMessage()); }

    @ExceptionHandler(InvalidMarksException.class)
    ProblemDetail marks(RuntimeException e) { return of(HttpStatus.BAD_REQUEST, e.getMessage()); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        return of(HttpStatus.BAD_REQUEST, e.getBindingResult().getFieldErrors().get(0).getDefaultMessage());
    }

    private ProblemDetail of(HttpStatus status, String message) {
        return ProblemDetail.forStatusAndDetail(status, message);
    }
}
