package com.kumbarakala.ui.screen.preview

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kumbarakala.ui.components.GradientButton
import com.kumbarakala.ui.theme.ClayOrange
import com.kumbarakala.ui.theme.CreamWhite
import com.kumbarakala.ui.theme.EarthBrown
import com.kumbarakala.ui.theme.SandBeige
import com.kumbarakala.ui.theme.Terracotta
import com.kumbarakala.ui.theme.WhatsAppGreen
import com.kumbarakala.util.ShareHelper
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardPreviewScreen(
    onBack: () -> Unit,
    onEdit: () -> Unit = {},
    viewModel: PreviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Zoom-in animation
    val scale by animateFloatAsState(
        targetValue = if (uiState.isLoading) 0.8f else 1f,
        animationSpec = tween(500),
        label = "previewScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(CreamWhite, SandBeige)))
    ) {
        TopAppBar(
            title = {
                Text(
                    "Story Card Preview",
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Terracotta)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Card preview
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .scale(scale)
                        .clip(RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    val imagePath = uiState.card?.imagePath
                    if (imagePath != null && File(imagePath).exists()) {
                        AsyncImage(
                            model = File(imagePath),
                            contentDescription = "Story Card",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(EarthBrown, Terracotta, ClayOrange)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Card Preview",
                                color = CreamWhite,
                                fontFamily = FontFamily.Serif,
                                fontSize = 24.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Share to WhatsApp button
                GradientButton(
                    text = "Share on WhatsApp 💬",
                    onClick = {
                        uiState.card?.imagePath?.let { path ->
                            ShareHelper.shareToWhatsApp(context, path)
                            viewModel.markShared()
                        }
                    },
                    colors = listOf(WhatsAppGreen, WhatsAppGreen.copy(alpha = 0.8f))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Share to any
                GradientButton(
                    text = "Share to Social Media",
                    onClick = {
                        uiState.card?.imagePath?.let { path ->
                            ShareHelper.shareToAny(context, path)
                            viewModel.markShared()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = {
                        uiState.card?.imagePath?.let { path ->
                            val saved = ShareHelper.saveToGallery(context, path)
                            if (saved) {
                                viewModel.markSaved()
                                Toast.makeText(context, "Saved to Gallery!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }) {
                        Icon(Icons.Filled.Download, contentDescription = "Save", tint = Terracotta, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", color = Terracotta, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Terracotta, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = Terracotta, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(onClick = {
                        uiState.card?.imagePath?.let { path ->
                            ShareHelper.shareToAny(context, path)
                        }
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = Terracotta, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", color = Terracotta, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
