package com.group2.exploresiemreap.ui.places

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group2.exploresiemreap.data.model.Place
import com.group2.exploresiemreap.data.seed.SeedData
import com.group2.exploresiemreap.ui.home.PlaceCard
import com.group2.exploresiemreap.ui.saved.SavedViewModel
import com.group2.exploresiemreap.ui.settings.AppLanguage
import com.group2.exploresiemreap.ui.settings.SettingsViewModel
import java.util.Calendar

@Composable
fun PlaceListScreen(
    modifier: Modifier = Modifier,
    savedViewModel: SavedViewModel,
    settingsViewModel: SettingsViewModel,
    onPlaceClick: (Place) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("all") }
    var openNowOnly by remember { mutableStateOf(false) }
    val isKhmer = settingsViewModel.language == AppLanguage.KHMER

    val filteredPlaces = remember(selectedCategory, openNowOnly) {
        SeedData.places.filter { place ->
            val matchesCategory = selectedCategory == "all" || place.category == selectedCategory
            val matchesOpen = !openNowOnly || isPlaceOpenNow(place.openTime, place.closeTime)
            matchesCategory && matchesOpen
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "all",
                        onClick = { selectedCategory = "all" },
                        label = { Text(if (isKhmer) "ទាំងអស់" else "All") }
                    )
                }
                items(SeedData.categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = selectedCategory == category.id,
                        onClick = { selectedCategory = category.id },
                        label = {
                            Text(
                                if (isKhmer && category.nameKh.isNotBlank()) category.nameKh
                                else category.name
                            )
                        }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isKhmer) "បានរកឃើញ ${filteredPlaces.size} កន្លែង" else "${filteredPlaces.size} places found",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FilterChip(
                    selected = openNowOnly,
                    onClick = { openNowOnly = !openNowOnly },
                    label = { Text(if (isKhmer) "បើកឥឡូវនេះ" else "Open now") },
                    leadingIcon = if (openNowOnly) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
        }

        if (filteredPlaces.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isKhmer) "មិនមានកន្លែងដែលត្រូវនឹងតម្រងរបស់អ្នកទេ" else "No places match your filter right now.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredPlaces, key = { it.id }) { place ->
                PlaceCard(
                    place = place,
                    formattedDistance = settingsViewModel.formatDistance(place.distanceKm),
                    isSaved = savedViewModel.isSaved(place.id),
                    onToggleSave = { savedViewModel.toggleSave(place.id) },
                    onClick = { onPlaceClick(place) }
                )
            }
        }
    }
}

fun isPlaceOpenNow(openTime: String, closeTime: String): Boolean {
    return try {
        val openParts = openTime.split(":").map { it.trim().toInt() }
        val closeParts = closeTime.split(":").map { it.trim().toInt() }
        val openMinutes = openParts[0] * 60 + openParts[1]
        val closeMinutes = closeParts[0] * 60 + closeParts[1]

        val now = Calendar.getInstance()
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        if (closeMinutes >= openMinutes) {
            currentMinutes in openMinutes..closeMinutes
        } else {
            currentMinutes >= openMinutes || currentMinutes <= closeMinutes
        }
    } catch (_: Exception) {
        true
    }
}
