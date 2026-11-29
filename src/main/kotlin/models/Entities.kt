package com.lccuellar.models

import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.core.dao.id.EntityID

class UserEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<UserEntity>(Users)
    var username by Users.username
    var password by Users.password

    fun toModel() = User(id.value, username, password)
}

class GuestEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<GuestEntity>(Guests)
    var displayName by Guests.displayName

    fun toModel() = Guest(id.value, displayName)
}

class CityEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<CityEntity>(Cities)
    var name by Cities.name
    var state by Cities.state

    fun toModel() = City(id.value, name, state)
}

class CoffeeShopEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<CoffeeShopEntity>(CoffeeShops)
    var city by CityEntity referencedOn CoffeeShops.cityID
    var name by CoffeeShops.name
    var date by CoffeeShops.date
    var address by CoffeeShops.address

    fun toModel() = CoffeeShop(id.value, readValues[CoffeeShops.cityID].value, name, date, address)
}

class ScoreEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<ScoreEntity>(Scores)
    var user by UserEntity referencedOn Scores.userID
    var coffeeShop by CoffeeShopEntity referencedOn Scores.coffeeShopID
    var scoreNum by Scores.scoreNum
    var scoreType by Scores.scoreType
    var notes by Scores.notes

    fun toModel() = Score(id.value, readValues[Scores.userID].value,
        readValues[Scores.coffeeShopID].value,
        scoreNum, scoreType, notes)
}

class CommentEntity(id: EntityID<Int>): IntEntity(id) {
    companion object : IntEntityClass<CommentEntity>(Comments)
    var guest by GuestEntity referencedOn Comments.guestID
    var coffeeShop by CoffeeShopEntity referencedOn Comments.coffeeShopID
    var commentText by Comments.commentText
    var createdDate by Comments.createdDate

    fun toModel() = Comment(id.value, readValues[Comments.guestID].value,
        readValues[Comments.coffeeShopID].value,
        commentText, createdDate)
}