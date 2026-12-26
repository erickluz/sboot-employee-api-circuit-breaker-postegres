package com.dmaia.software.employeeapi.config;

import com.dmaia.software.employeeapi.exeptions.AddressUnavailableException;
import com.dmaia.software.employeeapi.exeptions.ObjectNotFoundExeption;
import com.dmaia.software.employeeapi.exeptions.UnprocessableEntityExeption;
import com.dmaia.software.provider.model.ResponseErrorVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class HandlerException {

    @ExceptionHandler(ObjectNotFoundExeption.class)
    public ResponseEntity<ResponseErrorVO> notFound(ObjectNotFoundExeption ex) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", ex);
    }

    @ExceptionHandler(UnprocessableEntityExeption.class)
    public ResponseEntity<ResponseErrorVO> unprocessable(UnprocessableEntityExeption ex) {
        // Keep the public error code after Spring renamed status 422.
        return error(HttpStatus.UNPROCESSABLE_CONTENT, "UNPROCESSABLE_ENTITY", ex);
    }

    @ExceptionHandler(AddressUnavailableException.class)
    public ResponseEntity<ResponseErrorVO> unavailable(AddressUnavailableException ex) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", ex);
    }

    private ResponseEntity<ResponseErrorVO> error(HttpStatus status, String code, Exception ex) {
        return ResponseEntity.status(status).body(new ResponseErrorVO().code(code).message(ex.getMessage()));
    }
}
