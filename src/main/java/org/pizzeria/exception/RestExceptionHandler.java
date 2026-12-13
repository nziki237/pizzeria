package org.pizzeria.exception;

import jakarta.xml.bind.ValidationException;
import org.pizzeria.dto.CommonResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private ResponseEntity<CommonResponse<ApiError>> buildResponseEntity(CommonResponse<ApiError> commonResponse) {
        return new ResponseEntity<>(commonResponse, commonResponse.data().status());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<CommonResponse<ApiError>> orderNotFoundException(Exception ex) {
        ApiError apiError = new ApiError(NOT_FOUND,LocalDateTime.now(),ex.getMessage());
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, ex.getMessage(), apiError);
        return buildResponseEntity(commonResponse);
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ResponseEntity<CommonResponse<ApiError>> invalidOrderStateException(Exception ex) {
        ApiError apiError = new ApiError(CONFLICT,LocalDateTime.now(),ex.getMessage());
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, ex.getMessage(), apiError);
        return buildResponseEntity(commonResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse<ApiError>> GenericException(Exception ex) {
        ApiError apiError = new ApiError(INTERNAL_SERVER_ERROR,LocalDateTime.now(),ex.getMessage());
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, ex.getMessage(), apiError);
        return buildResponseEntity(commonResponse);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<CommonResponse<ApiError>> ValidationException(Exception ex) {
        ApiError apiError = new ApiError(BAD_REQUEST,LocalDateTime.now(),ex.getMessage());
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, ex.getMessage(), apiError);
        return buildResponseEntity(commonResponse);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<CommonResponse<ApiError>> ObjectOptimisticLockingFailureException(Exception ex) {
        ApiError apiError = new ApiError(CONFLICT,LocalDateTime.now(),ex.getMessage());
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, ex.getMessage(), apiError);
        return buildResponseEntity(commonResponse);
    }
}
