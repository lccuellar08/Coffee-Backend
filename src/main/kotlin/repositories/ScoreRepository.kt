package com.lccuellar.repositories

import com.lccuellar.models.ScoreEntity
import com.lccuellar.models.Scores
import com.lccuellar.models.CoffeeShopEntity
import com.lccuellar.models.Score
import com.lccuellar.models.UserEntity
import dbQuery
import org.jetbrains.exposed.v1.core.eq

class ScoreRepository {
    suspend fun create(userID: Int, coffeeShopID: Int, scoreNum: Float, scoreType: String, notes: String?): Score = dbQuery {
        ScoreEntity.new {
            user = UserEntity[userID]
            coffeeShop = CoffeeShopEntity[coffeeShopID]
            this.scoreNum = scoreNum
            this.scoreType = scoreType
            this.notes = notes
        }.toModel()
    }

    suspend fun update(scoreID: Int, scoreNum: Float?, scoreType: String?, notes: String?): Score? = dbQuery {
        ScoreEntity.findByIdAndUpdate(scoreID) {
            it.scoreNum = scoreNum ?: it.scoreNum
            it.scoreType = scoreType ?: it.scoreType
            it.notes = notes ?: it.notes
        }?.toModel()
    }

    suspend fun delete(scoreID: Int): Boolean {
        val score = ScoreEntity.findById(scoreID) ?: return false
        dbQuery {
            score.delete()
        }
        return true
    }

    suspend fun findByCoffeeShop(coffeeShopID: Int): List<Score> = dbQuery {
        ScoreEntity.find {Scores.coffeeShopID eq coffeeShopID }.map{it.toModel()}
    }

    suspend fun findByUser(userID: Int): List<Score> = dbQuery {
        ScoreEntity.find { Scores.userID eq userID }.map{it.toModel()}
    }

    suspend fun findByID(scoreID: Int): Score? = dbQuery {
        ScoreEntity.findById(scoreID)?.toModel()
    }

    suspend fun belongsTo(scoreID: Int, coffeeShopID: Int): Boolean = dbQuery {
        ScoreEntity.findById(scoreID)?.let { it.readValues[Scores.coffeeShopID].value == coffeeShopID } == true
    }
}