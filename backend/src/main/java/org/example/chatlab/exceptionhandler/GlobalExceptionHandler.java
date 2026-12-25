package org.example.chatlab.exceptionhandler;


import org.example.chatlab.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //Fångar valideringsfel från exempel @NotBlank och @Size
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse>
    handleValidationException
            (MethodArgumentNotValidException exception) {

        // Samlar alla valideringsfel i en Map med fältnamn och felmeddelande.
        Map<String, String> validationError = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (firstError, secondError) -> firstError.toString()
                ));

        //Skapar en gemensam felrespons med HTTP 400
        ApiErrorResponse errorResponse = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation failed!",
                validationError
        );

        return ResponseEntity.badRequest().body(errorResponse);

    }


}
