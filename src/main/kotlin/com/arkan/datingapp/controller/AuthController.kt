package com.arkan.datingapp.controller

import com.arkan.datingapp.service.AuthService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
) {
    data class AuthRequest(
        @field:Email(
            message = "Invalid email format."
        )
        val email: String,
        @field:Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{9,}\$",
            message = "password must be at least 9 characters long and contain at least 1 digit, uppercase and lowercase character."
        )
        val password: String,
        val name: String,
        val lastName: String,
        val birthDate: LocalDate,
        val gender: String,
        val phoneNumber: String,
    )

    data class RefreshRequest(
        val refreshToken: String
    )

    @PostMapping("/login")
    fun login(
        @RequestBody body: AuthRequest
    ): AuthService.TokenPair{
        return authService.login(body.email, body.password, body.name)
    }

    @PostMapping("/register")
    fun register(
        @Valid @RequestBody body: AuthRequest
    ){
        authService.register(
            body.email,
            body.password,
            body.name,
            body.lastName,
            body.birthDate,
            body.gender,
            body.phoneNumber,
        )
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestBody body: RefreshRequest
    ): AuthService.TokenPair{
        return authService.refresh(body.refreshToken)
    }
}