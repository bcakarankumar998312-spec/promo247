package com.example.promo247.data.repository

import com.example.promo247.data.local.ListingEntity
import com.example.promo247.data.local.OrderEntity
import com.example.promo247.data.local.Promo247Dao
import com.example.promo247.data.local.SavedItemEntity
import com.example.promo247.data.local.UserWalletEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PromoRepository(private val dao: Promo247Dao) {

    val allListings: Flow<List<ListingEntity>> = dao.getAllListings()
    val savedListingIds: Flow<List<Int>> = dao.getSavedListingIds()
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()
    val userWallet: Flow<UserWalletEntity?> = dao.getUserWallet()

    fun getListingsByCategory(category: String): Flow<List<ListingEntity>> {
        return if (category == "ALL") {
            dao.getAllListings()
        } else {
            dao.getListingsByCategory(category)
        }
    }

    fun searchListings(query: String): Flow<List<ListingEntity>> {
        return dao.searchListings(query)
    }

    suspend fun getListingById(id: Int): ListingEntity? {
        return dao.getListingById(id)
    }

    suspend fun addListing(listing: ListingEntity): Long {
        return dao.insertListing(listing)
    }

    suspend fun toggleSavedItem(listingId: Int, isSaved: Boolean) {
        if (isSaved) {
            dao.removeSavedItem(listingId)
        } else {
            dao.saveItem(SavedItemEntity(listingId = listingId))
        }
    }

    suspend fun purchaseListingInEscrow(listing: ListingEntity) {
        // Create order
        val order = OrderEntity(
            listingTitle = listing.title,
            category = listing.category,
            amount = listing.price,
            sellerName = listing.sellerName,
            status = "In Escrow"
        )
        dao.insertOrder(order)

        // Update Wallet (deduct available balance, add to escrow balance)
        val currentWallet = dao.getUserWallet().first() ?: UserWalletEntity()
        val newAvailable = (currentWallet.availableBalance - listing.price).coerceAtLeast(0.0)
        val newEscrow = currentWallet.escrowBalance + listing.price
        dao.updateUserWallet(
            currentWallet.copy(
                availableBalance = newAvailable,
                escrowBalance = newEscrow
            )
        )
    }

    suspend fun seedInitialDataIfNeeded() {
        val existing = dao.getAllListings().first()
        if (existing.isEmpty()) {
            val seedListings = listOf(
                // 1. INFLUENCER
                ListingEntity(
                    title = "Tech Hardware Reviewer - Dedicated 3-Min Segment",
                    category = "INFLUENCER",
                    subcategory = "YouTube Tech",
                    price = 1200.0,
                    sellerName = "Marvin Tech Reviews",
                    sellerBadge = "Verified Agency",
                    rating = 4.9f,
                    reviewsCount = 42,
                    description = "Get your app or gadget featured to 450,000 highly engaged tech enthusiasts. Includes link in top line of description and pinned comment.",
                    metrics = "450K Subscribers • 120K Avg Views • 6.8% Engagement",
                    isEscrowProtected = true,
                    isFeatured = true,
                    deliveryTimeDays = 5,
                    tags = "youtube,tech,gadgets,sponsorship,review"
                ),
                ListingEntity(
                    title = "Fashion & Lifestyle Instagram Reel + Story Series",
                    category = "INFLUENCER",
                    subcategory = "Instagram Creator",
                    price = 450.0,
                    sellerName = "Elena Style Studio",
                    sellerBadge = "Top Seller",
                    rating = 4.8f,
                    reviewsCount = 28,
                    description = "Professional 4K aesthetic Instagram reel showcase + 3 Instagram story slides with direct swipe up link for your brand.",
                    metrics = "185K Followers • 42K Avg Story Views • 8.4% ER",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 3,
                    tags = "instagram,fashion,reels,influencer,lifestyle"
                ),

                // 2. SOCIAL_PAGE
                ListingEntity(
                    title = "Monetized Gaming & Tech YouTube Channel (AdSense Active)",
                    category = "SOCIAL_PAGE",
                    subcategory = "YouTube Channel",
                    price = 3400.0,
                    sellerName = "MediaBroker Pro",
                    sellerBadge = "Escrow Verified",
                    rating = 5.0f,
                    reviewsCount = 64,
                    description = "Fully monetized YouTube channel with zero copyright strikes. Monthly revenue between $1,200 - $1,800 via AdSense and affiliate deals. Escrow transfer guaranteed.",
                    metrics = "142K Subscribers • $1.5K Avg Revenue • 100% Original",
                    isEscrowProtected = true,
                    isFeatured = true,
                    deliveryTimeDays = 1,
                    tags = "youtube,monetized,channel,gaming,adsense"
                ),
                ListingEntity(
                    title = "Aesthetic Minimalist Travel & Quotes Instagram Page",
                    category = "SOCIAL_PAGE",
                    subcategory = "Instagram Page",
                    price = 1100.0,
                    sellerName = "DigitalAsset Vault",
                    sellerBadge = "Top Seller",
                    rating = 4.7f,
                    reviewsCount = 19,
                    description = "High engagement Instagram page in travel/lifestyle niche. Organic followers built over 2 years. Includes original Canva brand assets.",
                    metrics = "95K Followers • 12% Engagement Rate • Organic Growth",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 1,
                    tags = "instagram,account,social page,travel"
                ),

                // 3. VIDEO
                ListingEntity(
                    title = "4K Cinematic Neon City Stock Video Footages Bundle",
                    category = "VIDEO",
                    subcategory = "Stock Footage",
                    price = 89.0,
                    sellerName = "PixelCraft FX",
                    sellerBadge = "Rising Star",
                    rating = 4.9f,
                    reviewsCount = 35,
                    description = "120 RAW 4K 60FPS video clips of futuristic city nights, drone shots, neon streets, and technology closeups. Commercial royalty-free license included.",
                    metrics = "120 RAW Clips • 4K HDR • ProRes 422",
                    isEscrowProtected = true,
                    isFeatured = true,
                    deliveryTimeDays = 1,
                    tags = "video,stock footage,4k,b-roll,cinematic"
                ),
                ListingEntity(
                    title = "50 Viral Shorts & Reels After Effects Intro Hooks",
                    category = "VIDEO",
                    subcategory = "Video Templates",
                    price = 49.0,
                    sellerName = "MotionVerse",
                    sellerBadge = "Top Seller",
                    rating = 4.8f,
                    reviewsCount = 52,
                    description = "Boost viewer retention on YouTube Shorts, TikTok, and Instagram Reels with 50 editable motion graphic intro hooks.",
                    metrics = "50 AE Templates • Premiere Pro MOGRT • 1080x1920",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 1,
                    tags = "templates,reels,shorts,aftereffects,motion"
                ),

                // 4. COURSE
                ListingEntity(
                    title = "Full-Stack Android App Dev with Jetpack Compose & Clean Architecture",
                    category = "COURSE",
                    subcategory = "Mobile App Course",
                    price = 129.0,
                    sellerName = "CodeMaster Academy",
                    sellerBadge = "Verified Agency",
                    rating = 5.0f,
                    reviewsCount = 112,
                    description = "Complete 18-hour masterclass covering Kotlin, Jetpack Compose, Room Database, Coroutines, M3 Design, and Play Store Deployment.",
                    metrics = "18 Hours Video • 65 Lessons • Certificate Included",
                    isEscrowProtected = true,
                    isFeatured = true,
                    deliveryTimeDays = 1,
                    tags = "course,android,kotlin,compose,app dev"
                ),
                ListingEntity(
                    title = "Social Media Page Flipping & Monetization Bible 2026",
                    category = "COURSE",
                    subcategory = "Digital Marketing E-Book",
                    price = 69.0,
                    sellerName = "GrowthHacker Pro",
                    sellerBadge = "Top Seller",
                    rating = 4.8f,
                    reviewsCount = 87,
                    description = "Step-by-step masterclass on acquiring, growing, and safely selling social media channels and digital assets for profit.",
                    metrics = "120 Page E-Book • Video Walkthroughs • Case Studies",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 1,
                    tags = "course,ebook,influencer,monetization"
                ),

                // 5. DEV_SERVICE
                ListingEntity(
                    title = "Custom Android & iOS Mobile App Building (Native Kotlin/Swift)",
                    category = "DEV_SERVICE",
                    subcategory = "Mobile App Development",
                    price = 1850.0,
                    sellerName = "Nexus Dev Studio",
                    sellerBadge = "Verified Agency",
                    rating = 5.0f,
                    reviewsCount = 48,
                    description = "Build your dream mobile application from scratch. Includes UI/UX wireframing, native Kotlin Jetpack Compose development, REST API backend, and Play Store upload.",
                    metrics = "Full Source Code • 1 Year Tech Support • Play Store Delivery",
                    isEscrowProtected = true,
                    isFeatured = true,
                    deliveryTimeDays = 14,
                    tags = "app development,website,kotlin,swift,freelance"
                ),
                ListingEntity(
                    title = "Modern High-Converting Web SaaS & E-Commerce Website",
                    category = "DEV_SERVICE",
                    subcategory = "Web Development",
                    price = 1200.0,
                    sellerName = "WebForge Agency",
                    sellerBadge = "Top Seller",
                    rating = 4.9f,
                    reviewsCount = 31,
                    description = "Custom responsive website or SaaS landing platform built with Next.js, Stripe payments, and SEO optimization. Fast loading & mobile responsive.",
                    metrics = "Next.js 15 • Stripe Checkout • 100/100 Lighthouse Speed",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 7,
                    tags = "website,saas,nextjs,stripe,ecommerce"
                ),

                // 6. MARKETPLACE
                ListingEntity(
                    title = "Premium Brand Domain: Promo247.io (Transfers via Escrow)",
                    category = "MARKETPLACE",
                    subcategory = "Domain Name",
                    price = 2500.0,
                    sellerName = "DomainBroker AI",
                    sellerBadge = "Escrow Verified",
                    rating = 5.0f,
                    reviewsCount = 15,
                    description = "Ultra-memorable 8-letter premium domain ideal for marketing agency, deals platform, or fintech startup. Fast registrar push.",
                    metrics = ".io TLD • Clean History • Registrar Transfer",
                    isEscrowProtected = true,
                    isFeatured = false,
                    deliveryTimeDays = 1,
                    tags = "domain,digital asset,brandable,io"
                )
            )

            dao.insertListings(seedListings)

            // Seed user wallet if empty
            if (dao.getUserWallet().first() == null) {
                dao.updateUserWallet(
                    UserWalletEntity(
                        availableBalance = 2450.00,
                        escrowBalance = 650.00,
                        totalEarned = 12800.00
                    )
                )
            }

            // Seed sample orders
            if (dao.getAllOrders().first().isEmpty()) {
                dao.insertOrder(
                    OrderEntity(
                        listingTitle = "4K Cinematic Neon City Stock Video Footages",
                        category = "VIDEO",
                        amount = 89.0,
                        sellerName = "PixelCraft FX",
                        status = "Completed"
                    )
                )
                dao.insertOrder(
                    OrderEntity(
                        listingTitle = "Tech Reviewer - Dedicated 3-Min Segment",
                        category = "INFLUENCER",
                        amount = 1200.0,
                        sellerName = "Marvin Tech Reviews",
                        status = "In Escrow"
                    )
                )
            }
        }
    }
}
