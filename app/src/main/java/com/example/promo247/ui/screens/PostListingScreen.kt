package com.example.promo247.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.promo247.ui.Promo247ViewModel
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.SecondaryCyan
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListingScreen(
    viewModel: Promo247ViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGeneratingCopy by viewModel.isGeneratingAiCopy.collectAsState()
    val generatedCopyResult by viewModel.generatedCopyResult.collectAsState()

    var title by remember { mutableStateOf("") }
    var selectedCategoryKey by remember { mutableStateOf("INFLUENCER") }
    var subcategory by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var sellerName by remember { mutableStateOf("") }
    var metrics by remember { mutableStateOf("") }
    var deliveryDaysStr by remember { mutableStateOf("3") }
    var tags by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var dropdownExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        Pair("INFLUENCER", "🌟 Influencer Marketing"),
        Pair("SOCIAL_PAGE", "📱 Social Media Channel Trade"),
        Pair("VIDEO", "🎬 Video & Media Selling"),
        Pair("COURSE", "🎓 Course & Masterclass"),
        Pair("DEV_SERVICE", "💻 App & Website Building"),
        Pair("MARKETPLACE", "🛍️ Digital Assets & Domains")
    )

    // Update description if AI copy was generated
    if (generatedCopyResult.isNotEmpty() && description.isEmpty()) {
        description = generatedCopyResult
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post New Listing / Offer", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("post_back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateBackground)
            )
        },
        containerColor = SlateBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Listing Category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryCyan
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = categories.find { it.first == selectedCategoryKey }?.second ?: "",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryIndigo,
                                unfocusedBorderColor = SlateCardBorder
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            categories.forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedCategoryKey = key
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Listing Title (e.g. Monetized YouTube Channel or Custom App Dev)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_title"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = subcategory,
                            onValueChange = { subcategory = it },
                            label = { Text("Subcategory (e.g. Tech, 4K Raw)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_subcategory"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Price ($)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_price"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = metrics,
                        onValueChange = { metrics = it },
                        label = { Text("Key Metrics / Proofs (e.g. 150K Subs, 5.2% ER, $1K Revenue)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_metrics"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = sellerName,
                            onValueChange = { sellerName = it },
                            label = { Text("Seller / Agency Name") },
                            modifier = Modifier.weight(1.5f),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = deliveryDaysStr,
                            onValueChange = { deliveryDaysStr = it },
                            label = { Text("Delivery (Days)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Search Tags (comma separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Description Generator Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PrimaryIndigo.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini",
                            tint = PrimaryIndigo
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Need a High-Converting Description?",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.generateAiListingCopy(
                                title = title.ifBlank { "Digital Listing" },
                                category = selectedCategoryKey,
                                price = priceStr.ifBlank { "100" },
                                keyMetrics = metrics.ifBlank { "Verified metrics and proof" }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_generate_copy_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isGeneratingCopy) {
                            CircularProgressIndicator(color = PrimaryIndigo, modifier = Modifier.height(18.dp))
                        } else {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI Generate")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auto-Generate Description with Gemini AI")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description Box
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Listing Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .testTag("input_description")
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Submit Button
            Button(
                onClick = {
                    val priceVal = priceStr.toDoubleOrNull() ?: 100.0
                    val deliveryDays = deliveryDaysStr.toIntOrNull() ?: 3

                    viewModel.postNewListing(
                        title = title.ifBlank { "Featured Digital Asset / Service" },
                        category = selectedCategoryKey,
                        subcategory = subcategory.ifBlank { "General" },
                        price = priceVal,
                        sellerName = sellerName.ifBlank { "Verified Seller" },
                        description = description.ifBlank { "Full escrow protection guaranteed for this listing." },
                        metrics = metrics.ifBlank { "100% Escrow Verified" },
                        deliveryDays = deliveryDays,
                        tags = tags
                    )
                    onBackClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_listing_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(imageVector = Icons.Default.Publish, contentDescription = "Publish")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Publish Live Listing",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
