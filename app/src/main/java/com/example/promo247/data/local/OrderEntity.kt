package com.example.promo247.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val listingTitle: String,
    val category: String,
    val amount: Double,
    val sellerName: String,
    val status: String, // "In Escrow", "Processing", "Completed"
    val orderDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_items")
data class SavedItemEntity(
    @PrimaryKey val listingId: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1,
    val availableBalance: Double = 2450.00,
    val escrowBalance: Double = 650.00,
    val totalEarned: Double = 12800.00
)
