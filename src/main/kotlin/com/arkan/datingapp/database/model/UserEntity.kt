package com.arkan.datingapp.database.model

import jakarta.persistence.*
import org.hibernate.annotations.OnDelete
import org.hibernate.annotations.OnDeleteAction
import java.time.LocalDate

@Entity
@Table(name = "user_entity")
data class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, unique = true)
    val phoneNumber: String,

    @Column(nullable = true, unique = true)
    val email: String? = null,

    @Column(nullable = true)
    val hashedPassword: String? = null,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = true)
    var lastName: String? = null,

    @Column(nullable = true)
    var birthDate: LocalDate? = null,

    @Column(nullable = true)
    var gender: String? = null,

    @Column(nullable = true)
    var profilePictureUrl: String? = null,

    @Column(nullable = true)
    var location: String? = null,

    @ElementCollection
    @CollectionTable(name = "user_interests", joinColumns = [JoinColumn(name = "user_id")])
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Column(name = "interest")
    var interests: MutableList<String> = mutableListOf(),

    @ElementCollection
    @CollectionTable(name = "user_photos", joinColumns = [JoinColumn(name = "user_id")])
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Column(name = "photo_url")
    var photos: MutableList<String> = mutableListOf(),
)
