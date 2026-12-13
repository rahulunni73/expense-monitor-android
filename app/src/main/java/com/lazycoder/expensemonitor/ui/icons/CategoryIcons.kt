package com.lazycoder.expensemonitor.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {

    private val iconMap: Map<String, ImageVector> = mapOf(
        "house.fill" to Icons.Filled.Home,
        "fork.knife" to Icons.Filled.Restaurant,
        "car.fill" to Icons.Filled.DirectionsCar,
        "film.fill" to Icons.Filled.Movie,
        "bag.fill" to Icons.Filled.ShoppingBag,
        "heart.fill" to Icons.Filled.Favorite,
        "doc.text.fill" to Icons.Filled.Description,
        "briefcase.fill" to Icons.Filled.Work,
        "banknote.fill" to Icons.Filled.AttachMoney,
        "laptopcomputer" to Icons.Filled.Laptop,
        "chart.line.uptrend.xyaxis" to Icons.AutoMirrored.Filled.TrendingUp,
        "gift.fill" to Icons.Filled.CardGiftcard,
        "star.fill" to Icons.Filled.Star,
        "pawprint.fill" to Icons.Filled.Pets,
        "airplane" to Icons.Filled.Flight,
        "book.fill" to Icons.AutoMirrored.Filled.MenuBook,
        "cup.and.saucer.fill" to Icons.Filled.LocalCafe,
        "bolt.fill" to Icons.Filled.Bolt,
        "creditcard.fill" to Icons.Filled.CreditCard,
        "wifi" to Icons.Filled.Wifi,
        "shield.fill" to Icons.Filled.Shield,
        "person.2.fill" to Icons.Filled.Groups,
        "cart.fill" to Icons.Filled.ShoppingCart,
        "leaf.fill" to Icons.Filled.Eco,
        "iphone" to Icons.Filled.Smartphone,
        "wrench.fill" to Icons.Filled.Build,
        "building.columns.fill" to Icons.Filled.AccountBalance,
        "percent" to Icons.Filled.Percent,
        "arrow.uturn.backward" to Icons.Filled.Replay,
        "person.badge.plus" to Icons.Filled.PersonAdd,
        "person.badge.minus" to Icons.Filled.PersonRemove,
        "dollarsign.circle.fill" to Icons.Filled.Paid
    )

    private val fallback: ImageVector = Icons.AutoMirrored.Filled.Label

    fun iconFor(identifier: String): ImageVector = iconMap[identifier] ?: fallback

    val palette: List<String> = iconMap.keys.toList()
}
