package com.arkan.datingapp.service

import com.arkan.datingapp.database.model.RefreshToken
import com.arkan.datingapp.database.model.UserEntity
import com.arkan.datingapp.database.repository.RefreshTokenRepository
import com.arkan.datingapp.database.repository.UserRepository
import com.arkan.datingapp.security.HashEncoder
import com.arkan.datingapp.security.JwtService
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.util.Base64

@Service
class AuthService(
    private val jwtService: JwtService,
    private val userRepository: UserRepository,
    private val hashEncoder: HashEncoder,
    private val refreshTokenRepository: RefreshTokenRepository
) {
    data class TokenPair(
        val accessToken: String,
        val refreshToken: String,
    )

    @Transactional
    fun register(
        name: String,
        lastName: String?,
        birthDate: LocalDate?,
        gender: String?,
        interests: List<String>,
        pictures: List<String>,
        profilePictureUrl: String?,
        phoneNumber: String?,
        verificationId: String?
    ): TokenPair {
        val cleanPhone = phoneNumber?.trim()
        if (cleanPhone.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required")
        }
        if (verificationId.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Phone verification failed: missing verificationId")
        }

        val existingUser = userRepository.findByPhoneNumber(cleanPhone)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "User with this phone number already exists")
        }

        val savedUser = userRepository.save(
            UserEntity(
                name = name.trim(),
                lastName = lastName?.trim(),
                birthDate = birthDate,
                gender = gender,
                phoneNumber = cleanPhone,
                profilePictureUrl = profilePictureUrl,
                interests = interests.toMutableList(),
                photos = pictures.toMutableList()
            )
        )

        val newAccessToken = jwtService.generateAccessToken(savedUser.id.toString())
        val newRefreshToken = jwtService.generateRefreshToken(savedUser.id.toString())

        storeRefreshToken(savedUser.id, newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    fun login(email: String, password: String): TokenPair {
        val user = userRepository.findByEmail(email)
            ?: throw BadCredentialsException("Invalid credentials")

        val storedHash = user.hashedPassword
            ?: throw BadCredentialsException("Password login is not configured for this account")

        if (!hashEncoder.matches(password, storedHash)) {
            throw BadCredentialsException("Invalid credentials")
        }

        val newAccessToken = jwtService.generateAccessToken(user.id.toString())
        val newRefreshToken = jwtService.generateRefreshToken(user.id.toString())

        storeRefreshToken(user.id, newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    @Transactional
    fun refresh(refreshToken: String): TokenPair {
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw ResponseStatusException(HttpStatusCode.valueOf(401), "Invalid refresh token")
        }

        val userId = jwtService.getUserIdFromToken(refreshToken)
        val user = userRepository.findById(userId.toLong()).orElseThrow {
            ResponseStatusException(HttpStatusCode.valueOf(404), "Invalid refresh token")
        }
        val hashed = hashToken(refreshToken)
        refreshTokenRepository.findByUserIdAndHashedToken(user.id, hashed)
            ?: throw ResponseStatusException(
                HttpStatusCode.valueOf(401),
                "Refresh token not recognized (maybe used or expired)"
            )

        refreshTokenRepository.deleteByUserIdAndHashedToken(user.id, hashed)

        val newAccessToken = jwtService.generateAccessToken(userId)
        val newRefreshToken = jwtService.generateRefreshToken(userId)

        storeRefreshToken(user.id, newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    private fun storeRefreshToken(userId: Long, rawRefreshToken: String) {
        val hashed = hashToken(rawRefreshToken)
        val expiryMs = jwtService.refreshTokenValidityMs
        val expiresAt = Instant.now().plusMillis(expiryMs)

        refreshTokenRepository.save(
            RefreshToken(
                userId = userId,
                expiresAt = expiresAt,
                hashedToken = hashed
            )
        )
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashedBytes = digest.digest(token.toByteArray())
        return Base64.getEncoder().encodeToString(hashedBytes)
    }
}
