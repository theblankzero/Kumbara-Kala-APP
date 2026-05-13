package com.kumbarakala.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.data.local.entity.StoryCardEntity
import com.kumbarakala.ui.components.SkeletonCardLoader
import com.kumbarakala.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToGallery: (String?) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }

    val featuredProducts = uiState.featuredProducts.ifEmpty { uiState.allProducts.take(8) }
        .filter { it.title.contains(searchQuery, true) || it.artisanName.contains(searchQuery, true) }
    
    val trendingProducts = uiState.trendingProducts.ifEmpty { uiState.allProducts.drop(5).take(6) }
        .filter { it.title.contains(searchQuery, true) || it.artisanName.contains(searchQuery, true) }
    
    val filteredArtisans = uiState.artisans
        .filter { it.name.contains(searchQuery, true) || it.village.contains(searchQuery, true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CreamWhite, SandBeige.copy(alpha = 0.3f))))
            .verticalScroll(scrollState)
    ) {
        // ─── Top Greeting ─────────────────────────────
        TopGreetingSection(uiState, searchQuery) { searchQuery = it }

        Spacer(Modifier.height(20.dp))

        // ─── Animated Hero Banner ─────────────────────
        AnimatedHeroBanner()

        Spacer(Modifier.height(28.dp))

        // ─── Category Chips ───────────────────────────
        SectionTitle("Explore Categories", "Discover traditional craftsmanship")
        Spacer(Modifier.height(12.dp))
        CategoryChipsRow(uiState.categories) { category -> onNavigateToGallery(category) }

        Spacer(Modifier.height(32.dp))

        // ─── Featured Pottery ────────────────────────
        SectionTitle("Featured Pottery", "Handcrafted with heritage")
        Spacer(Modifier.height(12.dp))
        if (uiState.isLoading) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) { items(3) { SkeletonCardLoader(Modifier.width(260.dp)) } }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(featuredProducts) { index, product ->
                    PremiumProductCard(product, index, onNavigateToCreate)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // ─── Trending Pottery ─────────────────────────
        SectionTitle("Trending Now", "Most loved by artisans")
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(trendingProducts) { idx, product ->
                TrendingProductCard(product, idx, onNavigateToCreate)
            }
        }

        Spacer(Modifier.height(32.dp))
        
        // ─── Saved Gallery / Story Cards ──────────────
        if (uiState.recentCards.isNotEmpty()) {
            SectionTitle("Saved Gallery", "Your generated story cards")
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.recentCards) { card ->
                    SavedGalleryCard(card)
                }
            }
            Spacer(Modifier.height(32.dp))
        }

        // ─── Artisan Spotlight ────────────────────────
        SectionTitle("Artisan Spotlight", "Meet the master craftspeople")
        Spacer(Modifier.height(12.dp))
        ArtisanSpotlightRow(filteredArtisans)

        Spacer(Modifier.height(32.dp))

        // ─── Eco Living ───────────────────────────────
        SectionTitle("Eco-Friendly Living", "Why clay matters")
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val tips = listOf(
                Triple("Zero Plastic", "Replace plastic with clay", Icons.Outlined.Eco),
                Triple("Natural Cooling", "No electricity needed", Icons.Outlined.WaterDrop),
                Triple("Non-Toxic", "Chemical-free cooking", Icons.Outlined.Spa),
                Triple("Biodegradable", "Returns to earth", Icons.Outlined.FavoriteBorder)
            )
            items(tips) { (t, d, i) -> EcoTipCard(t, d, i) }
        }

        Spacer(Modifier.height(32.dp))

        // ─── Health Benefits ──────────────────────────
        SectionTitle("Health Benefits", "Ancient wisdom, modern science")
        Spacer(Modifier.height(12.dp))
        val grouped = uiState.benefits.groupBy { it.category }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(grouped.entries.toList().take(6)) { (cat, bens) ->
                HealthBenefitCard(cat, bens.map { it.benefitText })
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

// ═══════════════════════════════════════════════════
// TOP GREETING
// ═══════════════════════════════════════════════════
@Composable
private fun TopGreetingSection(uiState: HomeUiState, searchQuery: String, onSearchQueryChange: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(EarthBrown, Terracotta)))
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text("Namaste,", color = WarmAmber.copy(0.8f), fontSize = 14.sp)
                Text(
                    uiState.artisan?.name ?: "Artisan",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = CreamWhite
                )
            }
            Surface(modifier = Modifier.size(52.dp), shape = CircleShape, color = SandBeige.copy(0.3f)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        (uiState.artisan?.name?.firstOrNull() ?: 'A').toString(),
                        fontFamily = FontFamily.Serif, fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = CreamWhite
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        TextField(
            searchQuery, onSearchQueryChange,
            placeholder = { Text("Search products and artisans...", color = EarthBrown.copy(0.5f)) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = Terracotta) },
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CreamWhite,
                unfocusedContainerColor = CreamWhite.copy(0.95f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Terracotta
            ),
            singleLine = true
        )
    }
}

// ═══════════════════════════════════════════════════
// ANIMATED HERO BANNER
// ═══════════════════════════════════════════════════
@Composable
private fun AnimatedHeroBanner() {
    val banners = listOf(
        "Crafted By Tradition" to "Stories Molded In Clay",
        "Heritage In Every Pot" to "Sustaining Village Artisans",
        "Earth To Art" to "Celebrating Indian Pottery"
    )
    var idx by remember { mutableStateOf(0) }
    val transition = rememberInfiniteTransition(label = "hero")
    val alpha by transition.animateFloat(0.6f, 1f, infiniteRepeatable(
        tween(2000), RepeatMode.Reverse
    ), label = "heroAlpha")

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(4000)
            idx = (idx + 1) % banners.size
        }
    }

    Card(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(200.dp),
        RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(EarthBrown, Terracotta, ClayOrange))
            )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color.White.copy(0.05f), 140f, Offset(size.width * 0.85f, size.height * 0.2f))
                drawCircle(Color.White.copy(0.03f), 90f, Offset(size.width * 0.1f, size.height * 0.8f))
                val cx = size.width * 0.82f; val cy = size.height * 0.55f
                val p = Path().apply {
                    moveTo(cx - 30f, cy - 35f)
                    cubicTo(cx - 55f, cy, cx - 48f, cy + 42f, cx - 24f, cy + 48f)
                    lineTo(cx + 24f, cy + 48f)
                    cubicTo(cx + 48f, cy + 42f, cx + 55f, cy, cx + 30f, cy - 35f)
                    close()
                }
                drawPath(p, Color.White.copy(0.12f), style = Fill)
            }

            Column(Modifier.fillMaxSize().padding(28.dp), Arrangement.Center) {
                Text(
                    banners[idx].first,
                    fontFamily = FontFamily.Serif, fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = CreamWhite.copy(alpha)
                )
                Text(
                    banners[idx].second,
                    fontFamily = FontFamily.Serif, fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = WarmAmber
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Create story cards that celebrate heritage",
                    fontSize = 13.sp, color = CreamWhite.copy(0.8f)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// CATEGORY CHIPS
// ═══════════════════════════════════════════════════
@Composable
private fun CategoryChipsRow(categories: List<String>, onClick: (String) -> Unit) {
    val icons = mapOf(
        "Water Pots" to Icons.Filled.WaterDrop,
        "Clay Cookware" to Icons.Filled.LocalFireDepartment,
        "Terracotta Lamps" to Icons.Filled.LightMode,
        "Decorative Pots" to Icons.Filled.Palette,
        "Clay Tea Cups" to Icons.Filled.LocalCafe,
        "Fermentation Pots" to Icons.Filled.Science,
        "Indoor Garden Pots" to Icons.Filled.Yard,
        "Village Pottery" to Icons.Filled.House,
        "Ritual Clay Art" to Icons.Filled.TempleHindu,
        "Tribal Pottery" to Icons.Filled.Diversity3
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories) { cat ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CreamWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.clickable { onClick(cat) }
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icons[cat] ?: Icons.Filled.Circle, null,
                        tint = Terracotta, modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(cat, fontSize = 12.sp, color = EarthBrown, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// PREMIUM PRODUCT CARD (FIXED IMAGE STRETCHING)
// ═══════════════════════════════════════════════════
@Composable
private fun PremiumProductCard(product: ProductEntity, index: Int, onClick: () -> Unit) {
    val palettes = listOf(
        listOf(Terracotta, ClayOrange), listOf(EarthBrown, Terracotta),
        listOf(SoftTerracotta, WarmAmber), listOf(HeritageTeal, MutedSage),
        listOf(ClayOrange, ClayGold), listOf(EarthBrown, ClayOrange),
        listOf(MutedSage, HeritageTeal)
    )
    val colors = palettes[index % palettes.size]

    Card(
        Modifier
            .width(260.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp), ambientColor = EarthBrown.copy(0.3f))
            .clickable(onClick = onClick),
        RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column {
            // ─── Image Container (top section only) ───
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(colors)),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp) // inner padding to prevent edge stretching
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Canvas(Modifier.fillMaxSize()) {
                        for (i in 0..4) drawCircle(
                            Color.White.copy(0.06f), 25f + i * 12f,
                            Offset(size.width * 0.7f, size.height * 0.35f)
                        )
                        val cx = size.width / 2; val cy = size.height * 0.45f
                        val pot = Path().apply {
                            moveTo(cx - 28f, cy - 25f)
                            cubicTo(cx - 50f, cy + 5f, cx - 42f, cy + 38f, cx - 18f, cy + 44f)
                            lineTo(cx + 18f, cy + 44f)
                            cubicTo(cx + 42f, cy + 38f, cx + 50f, cy + 5f, cx + 28f, cy - 25f)
                            close()
                        }
                        drawPath(pot, Color.White.copy(0.2f), style = Fill)
                    }
                }
                
                // Overlay gradient for text readability if needed
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(0.15f)),
                            startY = 50f
                        )
                    )
                )
            }

            // ─── Content Section ──────────────────────
            Column(Modifier.padding(16.dp)) {
                Text(
                    product.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EarthBrown,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                
                // Eco-Friendly Tag
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MutedSage.copy(alpha = 0.15f)
                ) {
                    Text(
                        product.category,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp, color = MutedSage,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(Modifier.height(8.dp))

                // Health Benefits
                product.healthBenefits.split("|").take(2).forEach { b ->
                    if (b.isNotBlank()) {
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Text("•", color = Terracotta, fontSize = 12.sp)
                            Spacer(Modifier.width(4.dp))
                            Text(b.trim(), fontSize = 11.sp, color = DarkCharcoal.copy(0.7f), lineHeight = 14.sp)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = SandBeige, thickness = 0.5.dp)
                Spacer(Modifier.height(10.dp))

                // Artisan info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = Terracotta.copy(0.12f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                (product.artisanName.firstOrNull() ?: 'A').toString(),
                                fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Terracotta
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(product.artisanName.ifEmpty { "Artisan" }, fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, color = EarthBrown)
                        Text("${product.village}, ${product.state}".take(30), fontSize = 10.sp,
                            color = ClayOrange.copy(0.8f))
                    }
                    Spacer(Modifier.weight(1f))
                    if (product.price.isNotBlank()) {
                        Text(product.price, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Terracotta)
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// TRENDING PRODUCT CARD (FIXED IMAGE STRETCHING)
// ═══════════════════════════════════════════════════
@Composable
private fun TrendingProductCard(product: ProductEntity, idx: Int, onClick: () -> Unit) {
    val bg = listOf(
        listOf(Terracotta, ClayOrange), listOf(EarthBrown, SoftTerracotta),
        listOf(HeritageTeal, MutedSage), listOf(ClayOrange, ClayGold)
    )
    Card(
        Modifier.width(170.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = EarthBrown.copy(0.2f))
            .clickable(onClick = onClick),
        RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column {
            Box(
                Modifier.fillMaxWidth().height(110.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(bg[idx % bg.size])),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Canvas(Modifier.size(50.dp)) {
                        val cx = size.width / 2; val cy = size.height / 2
                        val p = Path().apply {
                            moveTo(cx - 14f, cy - 18f)
                            cubicTo(cx - 26f, cy, cx - 22f, cy + 20f, cx - 10f, cy + 23f)
                            lineTo(cx + 10f, cy + 23f)
                            cubicTo(cx + 22f, cy + 20f, cx + 26f, cy, cx + 14f, cy - 18f)
                            close()
                        }
                        drawPath(p, Color.White.copy(0.3f), style = Fill)
                    }
                }
                
                // Trending badge
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(0.9f)
                ) {
                    Row(Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.TrendingUp, null, Modifier.size(10.dp), tint = Terracotta)
                        Spacer(Modifier.width(2.dp))
                        Text("Hot", fontSize = 8.sp, color = Terracotta, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(product.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    color = EarthBrown, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(product.artisanName, fontSize = 10.sp, color = ClayOrange.copy(0.7f))
                if (product.price.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(product.price, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Terracotta)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// SAVED GALLERY CARD (NEW)
// ═══════════════════════════════════════════════════
@Composable
private fun SavedGalleryCard(card: StoryCardEntity) {
    Card(
        modifier = Modifier.width(140.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 12f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                val file = File(card.imagePath)
                if (file.exists()) {
                    AsyncImage(
                        model = file,
                        contentDescription = "Story Card",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(listOf(Terracotta, ClayOrange))
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoStories, null, tint = Color.White.copy(0.3f))
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = card.title.ifEmpty { card.category },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = EarthBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SimpleDateFormat("dd MMM yy", Locale.getDefault()).format(Date(card.generatedDate)),
                    fontSize = 11.sp,
                    color = DarkCharcoal.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// ARTISAN SPOTLIGHT (UPDATED WITH MORE INFO)
// ═══════════════════════════════════════════════════
@Composable
private fun ArtisanSpotlightRow(artisans: List<ArtisanEntity>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(artisans) { artisan ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "artisanScale")

            Card(
                Modifier
                    .width(220.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .clickable(interactionSource = interactionSource, indication = null) { },
                RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = CreamWhite)
            ) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (artisan.productImageUrl.isNotBlank()) {
                        AsyncImage(
                            model = artisan.productImageUrl,
                            contentDescription = artisan.name,
                            modifier = Modifier.size(70.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(modifier = Modifier.size(70.dp), shape = CircleShape, color = Terracotta.copy(0.12f)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    (artisan.name.firstOrNull() ?: 'A').toString(),
                                    fontFamily = FontFamily.Serif, fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold, color = Terracotta
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(artisan.name, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        color = EarthBrown, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${artisan.village}, ${artisan.state}", fontSize = 12.sp, color = ClayOrange.copy(0.8f), maxLines = 1)
                    
                    Spacer(Modifier.height(8.dp))
                    
                    Text(
                        artisan.craftsmanshipStyle.ifEmpty { "Traditional Pottery" },
                        fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        color = MutedSage, maxLines = 1
                    )
                    
                    Spacer(Modifier.height(4.dp))
                    
                    Text(
                        artisan.heritageStory.ifEmpty { "Carrying forward the ancestral art of clay molding." },
                        fontSize = 11.sp, color = DarkCharcoal.copy(0.6f),
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp, modifier = Modifier.height(30.dp)
                    )
                    
                    Spacer(Modifier.height(12.dp))
                    
                    Button(
                        onClick = { /* Contact Action */ },
                        modifier = Modifier.fillMaxWidth().height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Contact Artisan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// SHARED COMPONENTS
// ═══════════════════════════════════════════════════
@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
            fontSize = 20.sp, color = EarthBrown)
        Text(subtitle, fontSize = 13.sp, color = ClayOrange.copy(0.7f), fontStyle = FontStyle.Italic)
    }
}

@Composable
private fun EcoTipCard(title: String, description: String, icon: ImageVector) {
    Card(
        Modifier.width(160.dp).height(140.dp), RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), Arrangement.SpaceBetween) {
            Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MutedSage.copy(0.15f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, title, tint = MutedSage, modifier = Modifier.size(22.dp))
                }
            }
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EarthBrown)
                Text(description, fontSize = 11.sp, color = DarkCharcoal.copy(0.6f),
                    maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun HealthBenefitCard(category: String, benefits: List<String>) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Card(
        Modifier
            .width(230.dp)
            .animateContentSize()
            .clickable { isExpanded = !isExpanded },
        RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = CreamWhite)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(36.dp), shape = CircleShape, color = Terracotta.copy(0.12f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Favorite, null, tint = Terracotta, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(category, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, color = EarthBrown, maxLines = 1, overflow = TextOverflow.Ellipsis)
                
                Spacer(Modifier.weight(1f))
                Icon(
                    if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand",
                    tint = Terracotta.copy(0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            
            val displayBenefits = if (isExpanded) benefits else benefits.take(3)
            
            displayBenefits.forEach { b ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                    Text("•", color = Terracotta, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(b, fontSize = 12.sp, color = DarkCharcoal.copy(0.7f), lineHeight = 16.sp)
                }
            }
            
            if (!isExpanded && benefits.size > 3) {
                Text(
                    "+ ${benefits.size - 3} more",
                    fontSize = 10.sp,
                    color = Terracotta.copy(0.8f),
                    modifier = Modifier.padding(top = 4.dp, start = 14.dp)
                )
            }
        }
    }
}
