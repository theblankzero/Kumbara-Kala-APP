package com.kumbarakala.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kumbarakala.ui.components.ClayTextField
import com.kumbarakala.ui.theme.*

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.artisan) {
        if (uiState.artisan == null) { /* still loading */ }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CreamWhite, SandBeige.copy(alpha = 0.4f))))
            .verticalScroll(rememberScrollState())
    ) {
        // Profile header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(Brush.verticalGradient(listOf(EarthBrown, Terracotta)))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(shape = CircleShape, color = SandBeige.copy(alpha = 0.3f), modifier = Modifier.size(90.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            (uiState.artisan?.name?.firstOrNull() ?: 'A').toString(),
                            fontFamily = FontFamily.Serif, fontSize = 36.sp,
                            fontWeight = FontWeight.Bold, color = CreamWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(uiState.artisan?.name ?: "Artisan", fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, fontSize = 24.sp, color = CreamWhite)
                Text(uiState.artisan?.village ?: "", fontSize = 14.sp, color = WarmAmber.copy(alpha = 0.8f))
            }
        }

        // Stats
        Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatCard("Cards Created", uiState.totalCards.toString())
            StatCard("Cards Shared", uiState.sharedCards.toString())
        }

        // Edit/Save button
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = { viewModel.toggleEdit() }) {
                Icon(
                    if (uiState.isEditing) Icons.Filled.Save else Icons.Filled.Edit,
                    contentDescription = if (uiState.isEditing) "Save" else "Edit",
                    tint = Terracotta
                )
            }
        }

        // Profile fields
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            if (uiState.isEditing) {
                ClayTextField(value = uiState.editName, onValueChange = viewModel::updateName, label = "Name")
                ClayTextField(value = uiState.editVillage, onValueChange = viewModel::updateVillage, label = "Village")
                ClayTextField(value = uiState.editPhone, onValueChange = viewModel::updatePhone, label = "Phone")
                ClayTextField(value = uiState.editBio, onValueChange = viewModel::updateBio, label = "Bio",
                    singleLine = false, maxLines = 3, imeAction = ImeAction.Default)
                ClayTextField(value = uiState.editHeritage, onValueChange = viewModel::updateHeritage,
                    label = "Heritage Story", singleLine = false, maxLines = 4, imeAction = ImeAction.Default)
            } else {
                ProfileInfoRow("Village", uiState.artisan?.village ?: "")
                ProfileInfoRow("Phone", uiState.artisan?.phone ?: "")
                ProfileInfoRow("Email", uiState.artisan?.email ?: "")
                if ((uiState.artisan?.bio ?: "").isNotEmpty()) ProfileInfoRow("Bio", uiState.artisan?.bio ?: "")
                if ((uiState.artisan?.heritageStory ?: "").isNotEmpty()) ProfileInfoRow("Heritage Story", uiState.artisan?.heritageStory ?: "")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Settings
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            colors = CardDefaults.cardColors(containerColor = CreamWhite), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Settings", fontWeight = FontWeight.Bold, color = EarthBrown, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (uiState.isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null, tint = Terracotta)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Dark Mode", color = DarkCharcoal)
                    }
                    Switch(checked = uiState.isDarkMode, onCheckedChange = { viewModel.toggleDarkMode() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Terracotta, checkedTrackColor = ClayOrange))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logout
        TextButton(onClick = { viewModel.logout(); onLogout() },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = ErrorRed)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout", color = ErrorRed, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CreamWhite),
        elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 28.sp, color = Terracotta)
            Text(label, fontSize = 12.sp, color = DarkCharcoal.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    if (value.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, fontSize = 12.sp, color = ClayOrange.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
        Text(value, fontSize = 15.sp, color = DarkCharcoal)
    }
}
