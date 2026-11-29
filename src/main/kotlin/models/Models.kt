package com.lccuellar.models

import java.time.LocalDate


data class User(val userID: Int, val username: String, val password: String)
data class Guest(val guestID: Int, val displayName: String)
data class City(val cityID: Int, val name: String, val state: String)
data class CoffeeShop(val coffeeShopID: Int, val cityID: Int, val name: String, val date: LocalDate, val address: String)
data class Score(val scoreID: Int, val userID: Int, val coffeeShopID: Int, val scoreNum: Float, val scoreType: String, val notes: String?)
data class Comment(val commentID: Int, val guestID: Int, val coffeeShopID: Int, val commentText: String, val createdDate: LocalDate)