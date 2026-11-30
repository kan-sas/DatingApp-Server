package com.arkan.datingapp.service

import com.arkan.datingapp.database.model.RefreshToken
import com.arkan.datingapp.database.model.UserEntity
import com.arkan.datingapp.database.repository.RefreshTokenRepository
import com.arkan.datingapp.database.repository.UserRepository
import com.arkan.datingapp.security.HashEncoder
import com.arkan.datingapp.security.JwtService
import com.google.firebase.auth.FirebaseAuth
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
    private val refreshTokenRepository: RefreshTokenRepository,
    private val firebaseAuth: FirebaseAuth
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
        verificationId: String?
    ): TokenPair {
        val verifiedPhone = extractVerifiedPhone(verificationId)

        if (userRepository.findByPhoneNumber(verifiedPhone) != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "User with this phone number already exists")
        }

        val savedUser = userRepository.save(
            UserEntity(
                name = name.trim(),
                lastName = lastName?.trim(),
                birthDate = birthDate,
                gender = gender,
                phoneNumber = verifiedPhone,
                profilePictureUrl = profilePictureUrl,
                interests = interests.toMutableList(),
                photos = pictures.toMutableList()
            )
        )

        return issueTokenPair(savedUser.id)
    }

    @Transactional
    fun loginWithFirebase(verificationId: String?): TokenPair {
        val verifiedPhone = extractVerifiedPhone(verificationId)

        val user = userRepository.findByPhoneNumber(verifiedPhone)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found. Please register first."
            )

        return issueTokenPair(user.id)
    }

    fun login(email: String, password: String): TokenPair {
        val user = userRepository.findByEmail(email)
            ?: throw BadCredentialsException("Invalid credentials")

        val storedHash = user.hashedPassword
            ?: throw BadCredentialsException("Password login is not configured for this account")

        if (!hashEncoder.matches(password, storedHash)) {
            throw BadCredentialsException("Invalid credentials")
        }

        return issueTokenPair(user.id)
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

        return issueTokenPair(user.id)
    }

    private fun extractVerifiedPhone(firebaseIdToken: String?): String {
        if (firebaseIdToken.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Firebase ID token")
        }

        val decodedToken = try {
            firebaseAuth.verifyIdToken(firebaseIdToken)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired Firebase token")
        }

        return decodedToken.claims["phone_number"] as? String
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number not found in Firebase token")
    }

    private fun issueTokenPair(userId: Long): TokenPair {
        val newAccessToken = jwtService.generateAccessToken(userId.toString())
        val newRefreshToken = jwtService.generateRefreshToken(userId.toString())
        storeRefreshToken(userId, newRefreshToken)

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
