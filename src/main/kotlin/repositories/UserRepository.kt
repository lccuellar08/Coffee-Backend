package com.lccuellar.repositories

import com.lccuellar.models.User
import com.lccuellar.models.UserEntity
import com.lccuellar.models.Users
import dbQuery
import org.jetbrains.exposed.v1.core.eq

class UserRepository {
    suspend fun create(username: String, hashedPassword: String): User = dbQuery {
        UserEntity.new {
            this.username = username
            this.password = hashedPassword
        }.toModel()
    }

    suspend fun findByID(id: Int): User? = dbQuery {
        UserEntity.findById(id)?.toModel()
    }

    suspend fun findByUsername(username: String): User? = dbQuery {
        UserEntity.find { Users.username eq username}.firstOrNull()?.toModel()
    }
}