package com.arkan.datingapp.controller

import com.arkan.datingapp.service.AuthService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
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
    data class FirebaseLoginRequest(
        @field:NotBlank(message = "Firebase token is required")
        val verificationId: String?
    )

    data class EmailLoginRequest(
        @field:Email(message = "Invalid email format.")
        val email: String,
        val password: String,
        val name: String? = null
    )

    data class RegisterRequest(
        val name: String,
        val lastName: String,
        val birthDate: LocalDate? = null,
        val gender: String? = null,
        val bio: List<String> = emptyList(),
        val pictures: List<String> = emptyList(),
        val profilePictureUrl: String? = null,
        @field:NotBlank(message = "Verification ID is required")
        val verificationId: String?
    )

    data class RefreshRequest(
        val refreshToken: String
    )

    @PostMapping("/login")
    fun loginWithFirebase(
        @Valid @RequestBody body: FirebaseLoginRequest
    ): AuthService.TokenPair {
        return authService.loginWithFirebase(body.verificationId)
    }

    @PostMapping("/login/email")
    fun loginWithEmail(
        @Valid @RequestBody body: EmailLoginRequest
    ): AuthService.TokenPair {
        return authService.login(body.email, body.password)
    }

    @PostMapping("/register")
    fun register(
        @Valid @RequestBody body: RegisterRequest
    ): AuthService.TokenPair {
        return authService.register(
            name = body.name,
            lastName = body.lastName,
            birthDate = body.birthDate,
            gender = body.gender,
            interests = body.bio,
            pictures = body.pictures,
            profilePictureUrl = body.profilePictureUrl,
            verificationId = body.verificationId
        )
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestBody body: RefreshRequest
    ): AuthService.TokenPair {
        return authService.refresh(body.refreshToken)
    }
}