package com.kumbarakala.ui.screen.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
        productId: Long,
        onBack: () -> Unit,
        onMeetTheMaker: (Long) -> Unit,
        viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(productId) { viewModel.loadProduct(productId) }

    val scrollState = rememberScrollState()

    Column(
            modifier =
                    Modifier.fillMaxSize()
                            .background(
                                    Brush.verticalGradient(listOf(CreamWhite, SandBeige.copy(0.4f)))
                            )
    ) {
        // Top App Bar
        TopAppBar(
                title = {
                    Text(
                            "Product Details",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = CreamWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EarthBrown)
        )

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Terracotta)
            }
        } else if (uiState.product == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Product not found", color = EarthBrown.copy(0.6f), fontSize = 16.sp)
            }
        } else {
            val product = uiState.product!!
            val artisan = uiState.artisan

            Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                // Hero Image
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .height(360.dp)
                                        .clip(
                                                RoundedCornerShape(
                                                        bottomStart = 32.dp,
                                                        bottomEnd = 32.dp
                                                )
                                        )
                ) {
                    if (product.imageUrl.isNotBlank()) {
                        AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                                Modifier.fillMaxSize()
                                        .background(
                                                Brush.verticalGradient(
                                                        listOf(EarthBrown, Terracotta)
                                                )
                                        ),
                                contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                    Icons.Filled.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = CreamWhite.copy(0.5f)
                            )
                        }
                    }

                    // Gradient overlay
                    Box(
                            Modifier.fillMaxSize()
                                    .background(
                                            Brush.verticalGradient(
                                                    listOf(
                                                            Color.Transparent,
                                                            Color.Black.copy(0.5f)
                                                    ),
                                                    startY = 200f
                                            )
                                    )
                    )

                    // Category badge
                    Surface(
                            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = Terracotta.copy(0.9f)
                    ) {
                        Text(
                                product.category.uppercase(),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                        )
                    }

                    // Price overlay
                    if (product.price.isNotBlank()) {
                        Surface(
                                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Black.copy(0.7f)
                        ) {
                            Text(
                                    product.price,
                                    modifier =
                                            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = SoftGold,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                            )
                        }
                    }

                    // Trending badge
                    if (product.isTrending) {
                        Surface(
                                modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = WarmAmber.copy(0.9f)
                        ) {
                            Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                        Icons.Filled.TrendingUp,
                                        null,
                                        Modifier.size(14.dp),
                                        tint = EarthBrown
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                        "Trending",
                                        fontSize = 11.sp,
                                        color = EarthBrown,
                                        fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Product Info Card
                Card(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .shadow(
                                                8.dp,
                                                RoundedCornerShape(24.dp),
                                                ambientColor = EarthBrown.copy(0.2f)
                                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                                product.title,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = DarkCharcoal,
                                lineHeight = 30.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                    Icons.Filled.LocationOn,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = ClayOrange
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                    "${product.village}, ${product.state}",
                                    fontSize = 14.sp,
                                    color = ClayOrange,
                                    fontWeight = FontWeight.Medium
                            )
                        }

                        if (product.description.isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                    product.description,
                                    fontSize = 14.sp,
                                    color = DarkCharcoal.copy(0.7f),
                                    lineHeight = 22.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Health Benefits Section
                if (product.healthBenefits.isNotBlank()) {
                    val benefits = product.healthBenefits.split("|")
                    Card(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                            .shadow(
                                                    6.dp,
                                                    RoundedCornerShape(24.dp),
                                                    ambientColor = HeritageTeal.copy(0.2f)
                                            ),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                        Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = HeritageTeal.copy(0.12f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                                Icons.Filled.HealthAndSafety,
                                                null,
                                                Modifier.size(20.dp),
                                                tint = HeritageTeal
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                            "Health Benefits",
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = DarkCharcoal
                                    )
                                    Text(
                                            "Why choose clay pottery",
                                            fontSize = 12.sp,
                                            color = DarkCharcoal.copy(0.5f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            benefits.forEachIndexed { index, benefit ->
                                var isVisible by remember { mutableStateOf(false) }
                                LaunchedEffect(Unit) {
                                    kotlinx.coroutines.delay(index * 100L)
                                    isVisible = true
                                }
                                AnimatedVisibility(
                                        visible = isVisible,
                                        enter = fadeIn() + slideInVertically { it / 2 }
                                ) {
                                    Row(
                                            modifier =
                                                    Modifier.fillMaxWidth()
                                                            .padding(vertical = 6.dp)
                                                            .background(
                                                                    if (index % 2 == 0)
                                                                            HeritageTeal.copy(0.04f)
                                                                    else Color.Transparent,
                                                                    RoundedCornerShape(12.dp)
                                                            )
                                                            .padding(
                                                                    horizontal = 12.dp,
                                                                    vertical = 10.dp
                                                            ),
                                            verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                                Modifier.size(28.dp),
                                                shape = CircleShape,
                                                color = HeritageTeal.copy(0.15f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                        "${index + 1}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HeritageTeal
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                                benefit.trim(),
                                                fontSize = 15.sp,
                                                color = DarkCharcoal.copy(0.85f),
                                                lineHeight = 20.sp,
                                                fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Artisan Preview Card
                if (artisan != null) {
                    ArtisanPreviewCard(artisan = artisan)
                } else {
                    // Fallback artisan info from product fields
                    FallbackArtisanCard(product = product)
                }

                Spacer(Modifier.height(20.dp))

                // Meet the Maker Button
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Button(
                            onClick = { onMeetTheMaker(product.artisanId) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors =
                                    ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                    ) {
                        Box(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .background(
                                                        Brush.horizontalGradient(
                                                                listOf(Terracotta, EarthBrown)
                                                        ),
                                                        RoundedCornerShape(28.dp)
                                                ),
                                contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                        Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = CreamWhite,
                                        modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                        "Meet the Maker",
                                        color = CreamWhite,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                        Icons.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = WarmAmber,
                                        modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ArtisanPreviewCard(artisan: ArtisanEntity) {
    Card(
            modifier =
                    Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .shadow(
                                    6.dp,
                                    RoundedCornerShape(24.dp),
                                    ambientColor = EarthBrown.copy(0.15f)
                            ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Artisan avatar
                Surface(
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        color = WarmAmber.copy(0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                                (artisan.name.firstOrNull() ?: 'A').toString(),
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = EarthBrown
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                            artisan.name,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DarkCharcoal
                    )
                    Text(
                            "${artisan.village}, ${artisan.state}",
                            fontSize = 13.sp,
                            color = ClayOrange
                    )
                    Text(
                            "${artisan.yearsOfExperience} years of experience",
                            fontSize = 12.sp,
                            color = DarkCharcoal.copy(0.5f)
                    )
                }
            }

            if (artisan.craftsmanshipStyle.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = Terracotta.copy(0.08f)) {
                    Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Palette, null, Modifier.size(16.dp), tint = Terracotta)
                        Spacer(Modifier.width(8.dp))
                        Text(
                                artisan.craftsmanshipStyle,
                                fontSize = 13.sp,
                                color = Terracotta,
                                fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (artisan.heritageStory.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                        "\"${artisan.heritageStory}\"",
                        fontSize = 13.sp,
                        color = DarkCharcoal.copy(0.65f),
                        fontStyle = FontStyle.Italic,
                        lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun FallbackArtisanCard(product: ProductEntity) {
    Card(
            modifier =
                    Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .shadow(
                                    6.dp,
                                    RoundedCornerShape(24.dp),
                                    ambientColor = EarthBrown.copy(0.15f)
                            ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        color = WarmAmber.copy(0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                                (product.artisanName.firstOrNull() ?: 'A').toString(),
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = EarthBrown
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                            product.artisanName,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DarkCharcoal
                    )
                    Text(
                            "${product.village}, ${product.state}",
                            fontSize = 13.sp,
                            color = ClayOrange
                    )
                }
            }
        }
    }
}
