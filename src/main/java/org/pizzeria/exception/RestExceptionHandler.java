package org.pizzeria.exception;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.pizzeria.dto.CommonResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
@Slf4j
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
    public ResponseEntity<CommonResponse<ApiError>> genericException(Exception ex) {
        log.error("Unexpected error", ex);
        String message = "Internal server error";
        ApiError apiError = new ApiError(INTERNAL_SERVER_ERROR,LocalDateTime.now(),message);
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, message, apiError);
        return buildResponseEntity(commonResponse);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<CommonResponse<ApiError>> objectOptimisticLockingFailureException(Exception ex) {
        log.warn("Optimistic locking conflict: {}", ex.getMessage());
        String message = "Order modified by another request, please try again";
        ApiError apiError = new ApiError(CONFLICT,LocalDateTime.now(),message);
        CommonResponse<ApiError> commonResponse = new CommonResponse<>(-1, message, apiError);
        return buildResponseEntity(commonResponse);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status, @NonNull WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return badRequest(message);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            @NonNull HandlerMethodValidationException ex, @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status, @NonNull WebRequest request) {
        return badRequest("Invalid request");
    }

    private ResponseEntity<Object> badRequest(String message) {
        ApiError apiError = new ApiError(BAD_REQUEST, LocalDateTime.now(), message);
        return new ResponseEntity<>(new CommonResponse<>(-1, message, apiError), BAD_REQUEST);
    }
}
