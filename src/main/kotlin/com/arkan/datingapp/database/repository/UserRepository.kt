package com.arkan.datingapp.database.repository

import com.arkan.datingapp.database.model.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository: JpaRepository<UserEntity, Long> {
    fun findByName(name: String): UserEntity?
    fun findByEmail(email: String): UserEntity?
    fun findByPhoneNumber(phoneNumber: String): UserEntity?
}
