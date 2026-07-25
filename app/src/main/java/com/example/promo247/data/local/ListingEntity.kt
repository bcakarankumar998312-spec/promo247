package com.example.promo247.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // INFLUENCER, SOCIAL_PAGE, VIDEO, COURSE, DEV_SERVICE, MARKETPLACE
    val subcategory: String, // e.g. "YouTube Channel", "Instagram Reel", "4K Stock", "Android Dev"
    val price: Double,
    val sellerName: String,
    val sellerBadge: String, // "Top Seller", "Escrow Verified", "Verified Agency", "Rising Star"
    val rating: Float = 4.9f,
    val reviewsCount: Int = 18,
    val description: String,
    val metrics: String, // e.g. "120K Subscribers • $1.5K/mo", "5.2% Engagement Rate", "4K Raw 60FPS"
    val isEscrowProtected: Boolean = true,
    val isFeatured: Boolean = false,
    val deliveryTimeDays: Int = 3,
    val tags: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
