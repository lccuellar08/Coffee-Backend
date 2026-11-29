package com.lccuellar.services

import com.lccuellar.repositories.UserRepository
import at.favre.lib.crypto.bcrypt.BCrypt
import com.lccuellar.models.User

fun hashPassword(password: String, cost: Int = 12): String {
    return BCrypt.withDefaults().hashToString(cost, password.toCharArray())
}

fun verifyPassword(password: String, passwordHash: String): Boolean {
    return BCrypt.verifyer().verify(password.toCharArray(), passwordHash).verified
}

class UserService(private val repository: UserRepository) {
    suspend fun createUser(username: String, password: String): User {
        val hashedPassword = hashPassword(password)
        return repository.create(username, hashedPassword)
    }

    suspend fun validateUser(username: String, password: String): User? {
        val user = repository.findByUsername(username)
        return user?.takeIf {verifyPassword(password, it.password)}
    }

    suspend fun findByID(userID: Int): User? {
        return repository.findByID(userID)
    }
}