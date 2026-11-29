package com.lccuellar.repositories

import com.lccuellar.models.*
import dbQuery
import org.jetbrains.exposed.v1.core.eq
import java.time.LocalDate

data class CoffeeShopWithScores(
    val coffeeShop: CoffeeShop,
    val scores: List<Score>
)

class CoffeeShopRepository {
    suspend fun create(cityID: Int, name: String, date: LocalDate, address: String): CoffeeShop = dbQuery {
        CoffeeShopEntity.new {
            city = CityEntity[cityID]
            this.name = name
            this.date = date
            this.address = address
        }.toModel()
    }

    suspend fun update(coffeeShopID: Int, name: String?, date: LocalDate?, address: String?): CoffeeShop? = dbQuery {
        CoffeeShopEntity.findByIdAndUpdate(coffeeShopID) {
            it.name = name ?: it.name
            it.date = date ?: it.date
            it.address = address ?: it.address
        }?.toModel()
    }

    suspend fun delete(coffeeShopID: Int): Boolean {
        val coffeeShopEntity = CoffeeShopEntity.findById(coffeeShopID) ?: return false
        dbQuery {
            coffeeShopEntity.delete()
        }
        return true
    }

    suspend fun findByID(id: Int): CoffeeShop? = dbQuery {
        CoffeeShopEntity.findById(id)?.toModel()
    }

    suspend fun findByCity(cityId: Int): List<CoffeeShop> = dbQuery {
        CoffeeShopEntity.find { CoffeeShops.cityID eq cityId }.map{it.toModel()}
    }

    suspend fun findByCityWithScores(cityId: Int): List<CoffeeShopWithScores> = dbQuery {
        // Get all coffee shops for this city
        val shops = CoffeeShopEntity.find { CoffeeShops.cityID eq cityId }.toList()

        // For each shop, fetch its scores
        shops.map { shop ->
            val scoreEntities = ScoreEntity.find { Scores.coffeeShopID eq shop.id }.map{it.toModel()}
            CoffeeShopWithScores(shop.toModel(), scoreEntities)
        }
    }
}