package com.arkan.datingapp.exceptionhandler

import com.arkan.datingapp.exception.UserNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class UserExceptionHandler {

    @ExceptionHandler(UserNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun onUserNotFoundException(ex: UserNotFoundException) = mapOf(
        "errorCode" to "USER_NOT_FOUND",
        "message" to ex.message
    )
}