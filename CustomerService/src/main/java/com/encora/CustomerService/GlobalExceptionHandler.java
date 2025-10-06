package com.encora.CustomerService;



import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle Feign client errors (e.g. from Product service)
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> handleFeignStatusException(FeignException ex) {
        // Extract meaningful error message from FeignException
        String errorBody = ex.contentUTF8();

        // You can customize this parsing if your error response is JSON:
        // For simplicity, just return the raw message or a custom message here
        String message = "Error calling external service: " + errorBody;

        // Map Feign status to HTTP status
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(message, status);
    }

    // Handle invalid request inputs (binding errors, etc.)
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<String> handleWebInputException(ServerWebInputException ex) {
        return new ResponseEntity<>("Invalid request input: " + ex.getReason(), HttpStatus.BAD_REQUEST);
    }

    // Handle other illegal arguments (bad requests)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // Global fallback for any other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(Exception ex) {
        // Log the exception here if you want (omitted for brevity)
        return new ResponseEntity<>("Internal Server Error: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

