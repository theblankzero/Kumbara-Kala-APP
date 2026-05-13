package com.kumbarakala.ui.screen.gallery

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.ui.theme.*

@Composable
fun GalleryScreen(
        onProductClick: (Long) -> Unit = {},
        initialCategory: String? = null,
        viewModel: GalleryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedCategory by remember { mutableStateOf(initialCategory ?: "All") }
    var searchQuery by remember { mutableStateOf("") }
    val gridState = rememberLazyStaggeredGridState()

    val categories = listOf("All") + uiState.categories
    val filtered =
            uiState.products.filter {
                val matchesCategory = selectedCategory == "All" || it.category == selectedCategory
                val matchesSearch =
                        searchQuery.isBlank() ||
                                it.title.contains(searchQuery, ignoreCase = true) ||
                                it.artisanName.contains(searchQuery, ignoreCase = true) ||
                                it.village.contains(searchQuery, ignoreCase = true) ||
                                it.healthBenefits.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true) ||
                                it.state.contains(searchQuery, ignoreCase = true)
                matchesCategory && matchesSearch
            }

    Column(
            Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(CreamWhite, SandBeige.copy(0.3f))))
    ) {
        // Header
        Column(
                Modifier.fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(EarthBrown, Terracotta)))
                        .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Spacer(Modifier.height(28.dp))
            Text(
                    "Artisan Gallery",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = CreamWhite
            )
            Text(
                    "${uiState.products.size} handcrafted products · ${uiState.categories.size} categories",
                    fontSize = 13.sp,
                    color = WarmAmber.copy(0.8f)
            )

            Spacer(Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    placeholder = {
                        Text(
                                "Search artisans, villages, products...",
                                fontSize = 13.sp,
                                color = EarthBrown.copy(0.6f)
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = EarthBrown) },
                    colors =
                            TextFieldDefaults.colors(
                                    focusedContainerColor = CreamWhite,
                                    unfocusedContainerColor = CreamWhite,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    cursorColor = Terracotta
                            ),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true
            )
        }

        Spacer(Modifier.height(16.dp))

        // Category chips
        LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val sel = cat == selectedCategory
                val bg by animateColorAsState(if (sel) Terracotta else CreamWhite, label = "chip")
                Surface(
                        modifier = Modifier.clickable { selectedCategory = cat },
                        shape = RoundedCornerShape(20.dp),
                        color = bg,
                        shadowElevation = if (sel) 6.dp else 2.dp
                ) {
                    Text(
                            cat,
                            Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            color = if (sel) Color.White else EarthBrown,
                            fontSize = 13.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (uiState.isLoading) {
            // Shimmer placeholder while loading
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Terracotta)
            }
        } else if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                            Icons.Filled.SearchOff,
                            null,
                            Modifier.size(48.dp),
                            tint = EarthBrown.copy(0.4f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("No products found", fontSize = 16.sp, color = EarthBrown.copy(0.6f))
                }
            }
        } else {
            // Staggered masonry grid with smooth scrolling
            LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    state = gridState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalItemSpacing = 14.dp,
                    modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(filtered) { idx, product ->
                    ArtisanProductCard(product, idx) { onProductClick(product.id) }
                }
            }
        }
    }
}

@Composable
private fun ArtisanProductCard(product: ProductEntity, index: Int, onClick: () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    val alpha by
            animateFloatAsState(
                    if (isVisible) 1f else 0f,
                    tween(500, (index % 6) * 80),
                    label = "fade"
            )
    val scale by
            animateFloatAsState(
                    if (isVisible) 1f else 0.92f,
                    tween(500, (index % 6) * 80, FastOutSlowInEasing),
                    label = "scale"
            )

    LaunchedEffect(Unit) { isVisible = true }

    val context = LocalContext.current

    Card(
            Modifier.fillMaxWidth()
                    .wrapContentHeight()
                    .graphicsLayer(alpha = alpha, scaleX = scale, scaleY = scale)
                    .shadow(
                            12.dp,
                            RoundedCornerShape(24.dp),
                            ambientColor = EarthBrown.copy(0.3f),
                            spotColor = EarthBrown.copy(0.1f)
                    )
                    .clickable(onClick = onClick),
            RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column {
            // Image container with proper Coil loading
            Box(
                    Modifier.fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(
                                    Brush.verticalGradient(
                                            listOf(EarthBrown.copy(0.1f), Terracotta.copy(0.2f))
                                    )
                            ),
                    contentAlignment = Alignment.Center
            ) {
                if (product.imageUrl.isNotBlank()) {
                    SubcomposeAsyncImage(
                            model =
                                    ImageRequest.Builder(context)
                                            .data(product.imageUrl)
                                            .crossfade(true)
                                            .build(),
                            contentDescription = product.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loading = {
                                Box(
                                        Modifier.fillMaxSize()
                                                .background(
                                                        Brush.verticalGradient(
                                                                listOf(
                                                                        SandBeige,
                                                                        ClayOrange.copy(0.3f)
                                                                )
                                                        )
                                                ),
                                        contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                            Modifier.size(24.dp),
                                            color = Terracotta,
                                            strokeWidth = 2.dp
                                    )
                                }
                            },
                            error = {
                                // Pottery-themed placeholder on error
                                Box(
                                        Modifier.fillMaxSize()
                                                .background(
                                                        Brush.verticalGradient(
                                                                listOf(
                                                                        EarthBrown.copy(0.15f),
                                                                        Terracotta.copy(0.25f),
                                                                        ClayOrange.copy(0.2f)
                                                                )
                                                        )
                                                ),
                                        contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                                Icons.Filled.PhotoLibrary,
                                                contentDescription = null,
                                                modifier = Modifier.size(36.dp),
                                                tint = EarthBrown.copy(0.4f)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                                product.category,
                                                fontSize = 10.sp,
                                                color = EarthBrown.copy(0.5f),
                                                fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                    )
                } else {
                    Box(
                            Modifier.fillMaxSize()
                                    .background(
                                            Brush.verticalGradient(
                                                    listOf(
                                                            EarthBrown.copy(0.15f),
                                                            Terracotta.copy(0.25f),
                                                            ClayOrange.copy(0.2f)
                                                    )
                                            )
                                    ),
                            contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                    Icons.Filled.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = EarthBrown.copy(0.4f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                    product.category,
                                    fontSize = 10.sp,
                                    color = EarthBrown.copy(0.5f),
                                    fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Box(
                        Modifier.fillMaxSize()
                                .background(
                                        Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(0.4f)),
                                                startY = 300f
                                        )
                                )
                )

                // "Crafted by Tradition" Badge
                Surface(
                        Modifier.align(Alignment.BottomStart).padding(12.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(0.6f)
                ) {
                    Text(
                            "Crafted by Tradition",
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            color = SandBeige,
                            fontFamily = FontFamily.Serif,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }

                if (product.isTrending) {
                    Surface(
                            Modifier.align(Alignment.TopEnd).padding(12.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Terracotta.copy(0.9f)
                    ) {
                        Row(
                                Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                    Icons.Filled.TrendingUp,
                                    null,
                                    Modifier.size(12.dp),
                                    tint = Color.White
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                    "Trending",
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Content Section
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                // Category
                Text(
                        product.category.uppercase(),
                        fontSize = 10.sp,
                        color = ClayOrange,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))

                // Pottery name
                Text(
                        product.title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkCharcoal,
                        lineHeight = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))

                // Health Benefits - show up to 2 in gallery card
                if (product.healthBenefits.isNotBlank()) {
                    val benefits = product.healthBenefits.split("|")
                    benefits.take(2).forEach { benefit ->
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Text(
                                    "✦",
                                    color = HeritageTeal,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                    benefit.trim(),
                                    fontSize = 11.sp,
                                    color = DarkCharcoal.copy(0.7f),
                                    lineHeight = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (benefits.size > 2) {
                        Text(
                                "+${benefits.size - 2} more benefits",
                                fontSize = 10.sp,
                                color = HeritageTeal,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Divider
                Box(Modifier.fillMaxWidth().height(1.dp).background(SandBeige))

                Spacer(Modifier.height(10.dp))

                // Artisan Info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.size(32.dp), CircleShape, color = WarmAmber.copy(0.3f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                    (product.artisanName.firstOrNull() ?: 'A').toString(),
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = EarthBrown
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                                product.artisanName,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = EarthBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                        Text(
                                "${product.village}, ${product.state}",
                                fontSize = 10.sp,
                                color = ClayOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // View Details & Price
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Visibility, null, Modifier.size(14.dp), tint = HeritageTeal)
                    Spacer(Modifier.width(4.dp))
                    Text(
                            "View Details",
                            fontSize = 11.sp,
                            color = HeritageTeal,
                            fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    if (product.price.isNotBlank()) {
                        Text(
                                product.price,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Terracotta
                        )
                    }
                }
            }
        }
    }
}
