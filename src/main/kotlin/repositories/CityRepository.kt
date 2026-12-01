package com.lccuellar.repositories

import com.lccuellar.models.City
import com.lccuellar.models.CityEntity
import dbQuery

class CityRepository {
    suspend fun create(name: String, state: String): City = dbQuery {
        CityEntity.new {
            this.name = name
            this.state = state
        }.toModel()
    }

    suspend fun update(cityID: Int, name: String?, state: String?): City? = dbQuery {
        CityEntity.findByIdAndUpdate(cityID) {
            it.name = name ?: it.name
            it.state = state ?: it.state
        }?.toModel()
    }

    suspend fun delete(cityID: Int): Boolean = dbQuery {
        val city = CityEntity.findById(cityID) ?: return@dbQuery false
        city.delete()
        true
    }

    suspend fun findByID(id: Int): City? = dbQuery {
        CityEntity.findById(id)?.toModel()
    }

    suspend fun list(): List<City> = dbQuery {
        CityEntity.all().map{it.toModel()}
    }
}