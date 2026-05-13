package com.kumbarakala.ui.screen.gallery

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kumbarakala.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtisanContactScreen(
        artisanId: Long,
        onBack: () -> Unit,
        viewModel: ArtisanContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(artisanId) { viewModel.loadArtisan(artisanId) }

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
                            "Meet the Maker",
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
        } else if (uiState.artisan == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Artisan not found", color = EarthBrown.copy(0.6f), fontSize = 16.sp)
            }
        } else {
            val artisan = uiState.artisan!!

            Column(
                    modifier =
                            Modifier.fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 32.dp)
            ) {
                // Hero Banner
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .height(220.dp)
                                        .background(
                                                Brush.verticalGradient(
                                                        listOf(EarthBrown, Terracotta, ClayOrange)
                                                )
                                        ),
                        contentAlignment = Alignment.Center
                ) {
                    // Decorative circles
                    Box(Modifier.size(200.dp).clip(CircleShape).background(Color.White.copy(0.06f)))
                    Box(Modifier.size(150.dp).clip(CircleShape).background(Color.White.copy(0.05f)))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Avatar
                        Surface(
                                modifier = Modifier.size(80.dp).border(3.dp, SoftGold, CircleShape),
                                shape = CircleShape,
                                color = WarmAmber.copy(0.4f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                        (artisan.name.firstOrNull() ?: 'A').toString(),
                                        fontSize = 36.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = CreamWhite
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                                artisan.name,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = CreamWhite
                        )
                        Text(
                                "${artisan.village}, ${artisan.state}",
                                fontSize = 14.sp,
                                color = WarmAmber
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Stats Row
                Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBadge(
                            icon = Icons.Filled.CalendarToday,
                            value = "${artisan.yearsOfExperience}",
                            label = "Years Exp.",
                            color = HeritageTeal
                    )
                    StatBadge(
                            icon = Icons.Filled.Palette,
                            value = artisan.craftsmanshipStyle.split(" ").firstOrNull() ?: "Clay",
                            label = "Technique",
                            color = Terracotta
                    )
                    StatBadge(
                            icon = Icons.Filled.Photo,
                            value = "${artisan.totalCardsGenerated}",
                            label = "Cards Made",
                            color = DeepClay
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Heritage Story Card
                if (artisan.heritageStory.isNotBlank()) {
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
                                Icon(
                                        Icons.Filled.AutoStories,
                                        null,
                                        Modifier.size(22.dp),
                                        tint = EarthBrown
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                        "Heritage Story",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = EarthBrown
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                    "\"${artisan.heritageStory}\"",
                                    fontSize = 15.sp,
                                    color = DarkCharcoal.copy(0.75f),
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 24.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Bio Card
                if (artisan.bio.isNotBlank()) {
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
                                Icon(
                                        Icons.Filled.Person,
                                        null,
                                        Modifier.size(22.dp),
                                        tint = HeritageTeal
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                        "About the Artisan",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = DarkCharcoal
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                    artisan.bio,
                                    fontSize = 14.sp,
                                    color = DarkCharcoal.copy(0.7f),
                                    lineHeight = 22.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Craftsmanship Style
                if (artisan.craftsmanshipStyle.isNotBlank()) {
                    Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors =
                                    CardDefaults.cardColors(containerColor = Terracotta.copy(0.08f))
                    ) {
                        Row(
                                Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                    Icons.Filled.Palette,
                                    null,
                                    Modifier.size(24.dp),
                                    tint = Terracotta
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                        "Craftsmanship Style",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Terracotta
                                )
                                Text(
                                        artisan.craftsmanshipStyle,
                                        fontSize = 15.sp,
                                        color = EarthBrown,
                                        fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Contact Information Section
                Text(
                        "Contact Information",
                        modifier = Modifier.padding(horizontal = 24.dp),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = DarkCharcoal
                )
                Text(
                        "Get in touch with ${artisan.name}",
                        modifier = Modifier.padding(horizontal = 24.dp),
                        fontSize = 13.sp,
                        color = DarkCharcoal.copy(0.5f)
                )

                Spacer(Modifier.height(16.dp))

                // Phone Contact Card
                ContactInfoCard(
                        icon = Icons.Filled.Phone,
                        label = "Phone Number",
                        value = artisan.phone,
                        actionLabel = "Call Now",
                        iconTint = SuccessGreen,
                        onClick = {
                            val intent =
                                    Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${artisan.phone}")
                                    }
                            context.startActivity(intent)
                        }
                )

                Spacer(Modifier.height(12.dp))

                // Email Contact Card
                ContactInfoCard(
                        icon = Icons.Filled.Email,
                        label = "Email Address",
                        value = artisan.email,
                        actionLabel = "Send Email",
                        iconTint = HeritageTeal,
                        onClick = {
                            val intent =
                                    Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:${artisan.email}")
                                        putExtra(
                                                Intent.EXTRA_SUBJECT,
                                                "Inquiry about your pottery products"
                                        )
                                    }
                            context.startActivity(intent)
                        }
                )

                Spacer(Modifier.height(12.dp))

                // WhatsApp Contact Card
                ContactInfoCard(
                        icon = Icons.Filled.Chat,
                        label = "WhatsApp",
                        value = artisan.phone,
                        actionLabel = "Message on WhatsApp",
                        iconTint = WhatsAppGreen,
                        onClick = {
                            val cleanPhone = artisan.phone.replace(" ", "").replace("-", "")
                            val whatsAppNumber =
                                    if (cleanPhone.startsWith("+")) cleanPhone else "+91$cleanPhone"
                            val intent =
                                    Intent(Intent.ACTION_VIEW).apply {
                                        data =
                                                Uri.parse(
                                                        "https://wa.me/$whatsAppNumber?text=Hello! I found your pottery on Kumbara-Kala and would like to know more about your products."
                                                )
                                    }
                            context.startActivity(intent)
                        }
                )

                Spacer(Modifier.height(12.dp))

                // Location Card
                ContactInfoCard(
                        icon = Icons.Filled.LocationOn,
                        label = "Location",
                        value = "${artisan.village}, ${artisan.state}",
                        actionLabel = "View on Map",
                        iconTint = Terracotta,
                        onClick = {
                            val intent =
                                    Intent(Intent.ACTION_VIEW).apply {
                                        data =
                                                Uri.parse(
                                                        "geo:0,0?q=${Uri.encode("${artisan.village}, ${artisan.state}, India")}"
                                                )
                                    }
                            context.startActivity(intent)
                        }
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun StatBadge(icon: ImageVector, value: String, label: String, color: Color) {
    Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
                Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, Modifier.size(20.dp), tint = color)
            Spacer(Modifier.height(6.dp))
            Text(
                    value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkCharcoal,
                    maxLines = 1
            )
            Text(label, fontSize = 11.sp, color = DarkCharcoal.copy(0.5f))
        }
    }
}

@Composable
private fun ContactInfoCard(
        icon: ImageVector,
        label: String,
        value: String,
        actionLabel: String,
        iconTint: Color,
        onClick: () -> Unit
) {
    Card(
            modifier =
                    Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clickable(onClick = onClick),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = iconTint.copy(0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, Modifier.size(24.dp), tint = iconTint)
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(Modifier.weight(1f)) {
                Text(
                        label,
                        fontSize = 12.sp,
                        color = DarkCharcoal.copy(0.5f),
                        fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                        value,
                        fontSize = 15.sp,
                        color = DarkCharcoal,
                        fontWeight = FontWeight.SemiBold
                )
            }

            Surface(shape = RoundedCornerShape(12.dp), color = iconTint.copy(0.1f)) {
                Text(
                        actionLabel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        color = iconTint,
                        fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
