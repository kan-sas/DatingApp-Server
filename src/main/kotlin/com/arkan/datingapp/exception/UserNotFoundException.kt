package com.arkan.datingapp.exception

class UserNotFoundException(
    private val id: Long
): RuntimeException(
    "User with ID $id not found"
)