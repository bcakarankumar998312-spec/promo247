package com.example.promo247.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.promo247.data.ai.GeminiAiService
import com.example.promo247.data.local.ListingEntity
import com.example.promo247.data.local.OrderEntity
import com.example.promo247.data.local.Promo247Database
import com.example.promo247.data.local.UserWalletEntity
import com.example.promo247.data.repository.PromoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserProfileState(
    val isLoggedIn: Boolean = true,
    val username: String = "Karan Kumar",
    val email: String = "karan.pro@promo247.com",
    val role: String = "Verified Creator & Seller",
    val bio: String = "Digital Marketing Strategist & Tech Influencer with 150K+ reach.",
    val rating: Float = 4.9f,
    val completedDeals: Int = 24,
    val isVerifiedSeller: Boolean = true,
    val isProMember: Boolean = true,
    val joinedDate: String = "January 2024"
)

class Promo247ViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PromoRepository

    private val _userProfile = MutableStateFlow(UserProfileState())
    val userProfile: StateFlow<UserProfileState> = _userProfile.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedListing = MutableStateFlow<ListingEntity?>(null)
    val selectedListing: StateFlow<ListingEntity?> = _selectedListing.asStateFlow()

    private val _aiEvaluationResult = MutableStateFlow<String?>(null)
    val aiEvaluationResult: StateFlow<String?> = _aiEvaluationResult.asStateFlow()

    private val _isGeneratingAiCopy = MutableStateFlow(false)
    val isGeneratingAiCopy: StateFlow<Boolean> = _isGeneratingAiCopy.asStateFlow()

    private val _generatedCopyResult = MutableStateFlow("")
    val generatedCopyResult: StateFlow<String> = _generatedCopyResult.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        val database = Promo247Database.getDatabase(application)
        repository = PromoRepository(database.promoDao())

        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    val savedListingIds: StateFlow<List<Int>> = repository.savedListingIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userWallet: StateFlow<UserWalletEntity?> = repository.userWallet
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val listings: StateFlow<List<ListingEntity>> = combine(
        repository.allListings,
        _selectedCategory,
        _searchQuery
    ) { all, category, query ->
        all.filter { item ->
            val matchesCategory = if (category == "ALL") true else item.category == category
            val matchesQuery = if (query.isBlank()) true else {
                item.title.contains(query, ignoreCase = true) ||
                item.description.contains(query, ignoreCase = true) ||
                item.subcategory.contains(query, ignoreCase = true) ||
                item.tags.contains(query, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectListing(listing: ListingEntity?) {
        _selectedListing.value = listing
        _aiEvaluationResult.value = null
    }

    fun toggleSaveListing(listingId: Int, isSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSavedItem(listingId, isSaved)
            showSnackbar(if (isSaved) "Removed from Saved" else "Saved to Favorites!")
        }
    }

    fun purchaseInEscrow(listing: ListingEntity) {
        viewModelScope.launch {
            repository.purchaseListingInEscrow(listing)
            showSnackbar("Success! $${listing.price} locked in Promo247 Escrow for ${listing.title}")
        }
    }

    fun evaluateDealWithAi(listing: ListingEntity) {
        viewModelScope.launch {
            _aiEvaluationResult.value = "Analyzing market value with Gemini AI..."
            val result = GeminiAiService.evaluateMarketDeal(
                title = listing.title,
                category = listing.category,
                price = listing.price,
                metrics = listing.metrics
            )
            _aiEvaluationResult.value = result
        }
    }

    fun generateAiListingCopy(title: String, category: String, price: String, keyMetrics: String) {
        viewModelScope.launch {
            _isGeneratingAiCopy.value = true
            val copy = GeminiAiService.generateListingDescription(
                title = title,
                category = category,
                price = price,
                keyMetrics = keyMetrics
            )
            _generatedCopyResult.value = copy
            _isGeneratingAiCopy.value = false
        }
    }

    fun postNewListing(
        title: String,
        category: String,
        subcategory: String,
        price: Double,
        sellerName: String,
        description: String,
        metrics: String,
        deliveryDays: Int,
        tags: String
    ) {
        viewModelScope.launch {
            val newListing = ListingEntity(
                title = title,
                category = category,
                subcategory = subcategory,
                price = price,
                sellerName = sellerName.ifBlank { _userProfile.value.username },
                sellerBadge = "Verified Seller",
                rating = 5.0f,
                reviewsCount = 1,
                description = description,
                metrics = metrics,
                isEscrowProtected = true,
                isFeatured = true,
                deliveryTimeDays = deliveryDays,
                tags = tags
            )
            repository.addListing(newListing)
            showSnackbar("Published! Your $category listing is now live with Escrow Protection.")
        }
    }

    fun loginUser(email: String, name: String) {
        _userProfile.value = _userProfile.value.copy(
            isLoggedIn = true,
            email = email.ifBlank { "user@promo247.com" },
            username = name.ifBlank { "Promo Creator" }
        )
        showSnackbar("Welcome back, ${_userProfile.value.username}!")
    }

    fun logoutUser() {
        _userProfile.value = _userProfile.value.copy(isLoggedIn = false)
        showSnackbar("Logged out successfully.")
    }

    fun updateProfile(name: String, bio: String, email: String) {
        _userProfile.value = _userProfile.value.copy(
            username = name,
            bio = bio,
            email = email
        )
        showSnackbar("Profile details updated successfully!")
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }

    private fun showSnackbar(msg: String) {
        _snackbarMessage.value = msg
    }
}
