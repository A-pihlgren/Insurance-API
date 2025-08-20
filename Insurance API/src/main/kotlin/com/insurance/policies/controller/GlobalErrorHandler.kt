package com.insurance.policies.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import java.time.LocalDateTime

// Global error handler for consistent error responses
@ControllerAdvice
class GlobalErrorHandler {

    data class ErrorResponse(
        val timestamp: LocalDateTime = LocalDateTime.now(),
        val status: Int,
        val error: String,
        val message: String?,
        val path: String? = null
    )

    //JSON parsing errors
    @ExceptionHandler(HttpMessageNotReadableException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException
    ): ResponseEntity<ErrorResponse> {
        val message = when {
            ex.message?.contains("java.time.LocalDate") == true -> "Invalid date format. Use YYYY-MM-DD"
            ex.message?.contains("missing") == true -> "Missing required fields"
            else -> "Invalid request format"
        }

        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Validation Failed",
            message = message
        )
        return ResponseEntity.badRequest().body(errorResponse)
    }

    //Handle validation errors from @Valid, catches errors when request body validation fails
    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidationExceptions(
        ex: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors.joinToString(",") {
            "${it.field}: ${it.defaultMessage}"
        }

        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Validation Failed",
            message = errors
        )
        return ResponseEntity.badRequest().body(errorResponse)
    }

    //business logic violations, illegalArgumentException thrown from service layer, such as invalid date progression
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgumentException(
        ex: IllegalArgumentException
    ): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Bad Request",
            message = ex.message
        )
        return ResponseEntity.badRequest().body(errorResponse)
    }

    //Handles unexpected errors, catch-all for any exception I didn't specifically handle
    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleGenericException(
        ex: Exception
    ): ResponseEntity<ErrorResponse> {
        // Check if this is a wrapped IllegalArgumentException
        var cause: Throwable? = ex.cause
        while (cause != null) {
            if (cause is IllegalArgumentException) {
                return handleIllegalArgumentException(cause)
            }
            cause = cause.cause
        }
        // Log the actual error for debugging
        println("Unexpected error: ${ex.javaClass.name}: ${ex.message}")

        val errorResponse = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            error = "Internal Server Error",
            message = "An unexpected error occurred"
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}