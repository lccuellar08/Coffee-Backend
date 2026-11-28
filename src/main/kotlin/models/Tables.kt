package com.lccuellar.models

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.javatime.date

object Users : IntIdTable() {
    val username = varchar("username", 255).uniqueIndex()
    val password = varchar("password", 255)
}

object Guests : IntIdTable() {
    val displayName = varchar("display_name", 255).uniqueIndex()
}

object Cities: IntIdTable() {
    val name = varchar("name", 255)
    val state = varchar("state", 50)
}

object CoffeeShops: IntIdTable() {
    val cityID = reference("city_id", Cities)
    val name = varchar("name", 255)
    val date = date("date")
    val address = varchar("address", 255)
}

object Scores: IntIdTable() {
    val userID = reference("user_id", Users)
    val coffeeShopID = reference("coffeeshop_id", CoffeeShops)
    val scoreNum = float("score_num")
    val scoreType = varchar("score_type", 50)
    val notes = text("notes").nullable()
}

object Comments: IntIdTable() {
    val guestID = reference("guest_id", Guests)
    val coffeeShopID = reference("coffeeshop_id", CoffeeShops)
    val commentText = text("comment_text")
    val createdDate = date("created_date")
}