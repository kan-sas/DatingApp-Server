package com.arkan.datingapp.database.model

import jakarta.persistence.*
import java.lang.Math.random
import java.time.Instant

@Entity
@Table(name = "refresh_tokens")
class RefreshToken(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "expires_at", nullable = false)
    var expiresAt: Instant,

    @Column(name = "hashed_token", nullable = false)
    var hashedToken: String,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
){
    constructor() : this(
        userId = random().toLong(),
        expiresAt = Instant.now(),
        hashedToken = ""
    )
}