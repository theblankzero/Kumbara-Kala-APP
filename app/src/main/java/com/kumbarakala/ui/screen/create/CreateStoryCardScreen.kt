package com.kumbarakala.ui.screen.create

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kumbarakala.ui.components.ClayTextField
import com.kumbarakala.ui.components.GradientButton
import com.kumbarakala.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateStoryCardScreen(
    onBack: () -> Unit,
    onCardGenerated: (Long) -> Unit,
    viewModel: CreateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> viewModel.setImageUri(uri) }

    LaunchedEffect(uiState.generatedCardId) {
        uiState.generatedCardId?.let { onCardGenerated(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CreamWhite, SandBeige.copy(alpha = 0.4f))))
    ) {
        TopAppBar(
            title = {
                Text("Create Story Card", fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, color = CreamWhite)
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = EarthBrown)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Step 1: Upload Image
            SectionLabel("1", "Upload Product Image")
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth().height(180.dp)
                    .clickable { imagePicker.launch("image/*") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SandBeige.copy(alpha = 0.5f))
            ) {
                if (uiState.imageUri != null) {
                    AsyncImage(model = uiState.imageUri, contentDescription = "Product image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)))
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.AddAPhoto, "Add photo",
                                tint = ClayOrange.copy(0.5f), modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Tap to upload product image",
                                color = EarthBrown.copy(0.5f), fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Step 2: Select Category
            SectionLabel("2", "Select Product Category")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)) {
                items(uiState.categories) { category ->
                    val isSelected = category == uiState.selectedCategory
                    val bgColor by animateColorAsState(
                        if (isSelected) Terracotta else CreamWhite, label = "catColor")
                    Surface(shape = RoundedCornerShape(16.dp), color = bgColor,
                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                        modifier = Modifier.clickable { viewModel.selectCategory(category) }) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (isSelected) {
                                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(category, color = if (isSelected) Color.White else EarthBrown,
                                fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Step 3: Health Benefits (DB + AI)
            AnimatedVisibility(visible = uiState.benefits.isNotEmpty() || uiState.aiBenefits.isNotEmpty(),
                enter = fadeIn() + slideInVertically()) {
                Column {
                    SectionLabel("3", "Health Benefits")
                    Spacer(Modifier.height(12.dp))

                    // AI-Generated Benefits section
                    if (uiState.isLoadingBenefits) {
                        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(16.dp), color = Terracotta, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Generating AI health benefits...", fontSize = 12.sp, color = EarthBrown.copy(0.7f))
                        }
                    }

                    if (uiState.aiBenefits.isNotEmpty()) {
                        Card(shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = HeritageTeal.copy(0.08f)),
                            modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AutoAwesome, null, tint = HeritageTeal, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI-Generated Health Benefits", fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp, color = HeritageTeal)
                                }
                                Spacer(Modifier.height(8.dp))
                                uiState.aiBenefits.forEachIndexed { idx, benefit ->
                                    Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                                        Surface(Modifier.size(20.dp), CircleShape, color = HeritageTeal.copy(0.15f)) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("${idx + 1}", fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold, color = HeritageTeal)
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(benefit, fontSize = 12.sp, color = DarkCharcoal.copy(0.8f))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    // DB Benefits chips
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.benefits.forEach { benefit ->
                            val isSelected = uiState.selectedBenefits.contains(benefit.benefitText)
                            val chipBg by animateColorAsState(
                                if (isSelected) MutedSage.copy(0.15f) else SandBeige.copy(0.3f), label = "bc")
                            Surface(shape = RoundedCornerShape(12.dp), color = chipBg,
                                modifier = Modifier.clickable { viewModel.toggleBenefit(benefit.benefitText) }
                                    .then(if (isSelected) Modifier.border(1.dp, MutedSage, RoundedCornerShape(12.dp)) else Modifier)) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(Icons.Filled.Check, null, tint = MutedSage, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(benefit.benefitText, fontSize = 12.sp,
                                        color = if (isSelected) EarthBrown else DarkCharcoal.copy(0.7f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }

            // Step 4: Product Details
            SectionLabel("4", "Product Details")
            Spacer(Modifier.height(12.dp))
            ClayTextField(value = uiState.productTitle, onValueChange = viewModel::updateTitle,
                label = "Product Title", placeholder = "e.g., Traditional Water Pot")
            ClayTextField(value = uiState.customDescription, onValueChange = viewModel::updateDescription,
                label = "Custom Description (Optional)",
                placeholder = "Add a personal touch to your story card",
                singleLine = false, maxLines = 3, imeAction = ImeAction.Default)

            Spacer(Modifier.height(24.dp))

            // Artisan Info Preview
            Card(shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WarmAmber.copy(0.15f)),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Artisan Details", fontWeight = FontWeight.SemiBold, color = EarthBrown, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Name: ${uiState.artisanName}", fontSize = 13.sp, color = DarkCharcoal.copy(0.7f))
                    Text("Village: ${uiState.artisanVillage}", fontSize = 13.sp, color = DarkCharcoal.copy(0.7f))
                    Text("Phone: ${uiState.artisanPhone}", fontSize = 13.sp, color = DarkCharcoal.copy(0.7f))
                }
            }

            Spacer(Modifier.height(32.dp))

            // Generate Button
            if (uiState.isGenerating) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Terracotta, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Generating your story card...", color = EarthBrown, fontSize = 14.sp)
                    }
                }
            } else {
                GradientButton(text = "Generate Story Card ✨",
                    onClick = { viewModel.generateCard() },
                    enabled = uiState.selectedCategory.isNotEmpty(), animated = true)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionLabel(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = Terracotta, modifier = Modifier.size(28.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(number, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp, color = EarthBrown)
    }
}
