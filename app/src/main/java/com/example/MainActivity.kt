package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.promo247.data.local.ListingEntity
import com.example.promo247.ui.Promo247ViewModel
import com.example.promo247.ui.screens.EscrowCenterScreen
import com.example.promo247.ui.screens.FavoritesScreen
import com.example.promo247.ui.screens.HomeScreen
import com.example.promo247.ui.screens.ListingDetailScreen
import com.example.promo247.ui.screens.PostListingScreen
import com.example.promo247.ui.screens.ProfileScreen
import com.example.promo247.ui.screens.WalletScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateSurface

enum class Screen {
    HOME,
    FAVORITES,
    WALLET,
    ESCROW_CENTER,
    POST_LISTING,
    LISTING_DETAIL,
    PROFILE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Promo247App()
            }
        }
    }
}

@Composable
fun Promo247App() {
    val viewModel: Promo247ViewModel = viewModel()
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    val selectedListing by viewModel.selectedListing.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbarMessage()
        }
    }

    val showBottomBar = currentScreen in listOf(Screen.HOME, Screen.FAVORITES, Screen.WALLET, Screen.ESCROW_CENTER, Screen.PROFILE)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SlateSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.HOME,
                        onClick = { currentScreen = Screen.HOME },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.HOME) Icons.Default.Home else Icons.Outlined.Home,
                                contentDescription = "Discover"
                            )
                        },
                        label = { Text("Discover", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("nav_home")
                    )

                    NavigationBarItem(
                        selected = currentScreen == Screen.FAVORITES,
                        onClick = { currentScreen = Screen.FAVORITES },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.FAVORITES) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Saved"
                            )
                        },
                        label = { Text("Saved", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("nav_favorites")
                    )

                    NavigationBarItem(
                        selected = currentScreen == Screen.WALLET,
                        onClick = { currentScreen = Screen.WALLET },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.WALLET) Icons.Default.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                                contentDescription = "Wallet"
                            )
                        },
                        label = { Text("Wallet", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("nav_wallet")
                    )

                    NavigationBarItem(
                        selected = currentScreen == Screen.ESCROW_CENTER,
                        onClick = { currentScreen = Screen.ESCROW_CENTER },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.ESCROW_CENTER) Icons.Default.Security else Icons.Outlined.Security,
                                contentDescription = "Escrow Trust"
                            )
                        },
                        label = { Text("Escrow", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("nav_escrow")
                    )

                    NavigationBarItem(
                        selected = currentScreen == Screen.PROFILE,
                        onClick = { currentScreen = Screen.PROFILE },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.PROFILE) Icons.Default.Person else Icons.Outlined.Person,
                                contentDescription = "Account"
                            )
                        },
                        label = { Text("Account", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            selectedTextColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("nav_profile")
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = SlateBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.HOME -> {
                    HomeScreen(
                        viewModel = viewModel,
                        onListingClick = { listing ->
                            viewModel.selectListing(listing)
                            currentScreen = Screen.LISTING_DETAIL
                        },
                        onPostClick = { currentScreen = Screen.POST_LISTING },
                        onWalletClick = { currentScreen = Screen.WALLET },
                        onEscrowInfoClick = { currentScreen = Screen.ESCROW_CENTER },
                        onProfileClick = { currentScreen = Screen.PROFILE }
                    )
                }

                Screen.FAVORITES -> {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onListingClick = { listing ->
                            viewModel.selectListing(listing)
                            currentScreen = Screen.LISTING_DETAIL
                        }
                    )
                }

                Screen.WALLET -> {
                    WalletScreen(
                        viewModel = viewModel,
                        onBackClick = { currentScreen = Screen.HOME }
                    )
                }

                Screen.ESCROW_CENTER -> {
                    EscrowCenterScreen(
                        onBackClick = { currentScreen = Screen.HOME }
                    )
                }

                Screen.POST_LISTING -> {
                    PostListingScreen(
                        viewModel = viewModel,
                        onBackClick = { currentScreen = Screen.HOME }
                    )
                }

                Screen.PROFILE -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onBackClick = { currentScreen = Screen.HOME },
                        onNavigateToWallet = { currentScreen = Screen.WALLET }
                    )
                }

                Screen.LISTING_DETAIL -> {
                    if (selectedListing != null) {
                        ListingDetailScreen(
                            viewModel = viewModel,
                            listing = selectedListing!!,
                            onBackClick = { currentScreen = Screen.HOME }
                        )
                    } else {
                        currentScreen = Screen.HOME
                    }
                }
            }
        }
    }
}
