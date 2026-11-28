package com.arkan.datingapp.database.model

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "user_entity")
data class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, unique = true)
    val phoneNumber: String,

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(nullable = false)
    val hashedPassword: String,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = true)
    var lastName: String?,

    @Column(nullable = true)
    var birthDate: LocalDate? = null,

    @Column(nullable = true)
    var gender: String? = null, // Например: "MALE", "FEMALE", "OTHER"

    @Column(nullable = true, length = 500)
    var bio: String? = null, // О себе / описание профиля

    @Column(nullable = true)
    var location: String? = null, // Город / Локация

    @ElementCollection
    @CollectionTable(name = "user_photos", joinColumns = [JoinColumn(name = "user_id")])
    @Column(name = "photo_url")
    var photos: MutableList<String> = mutableListOf(), // Ссылки на фотографии профиля из макета
)