package com.group2.exploresiemreap.ui.saved

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group2.exploresiemreap.data.model.Place
import com.group2.exploresiemreap.data.seed.SeedData
import com.group2.exploresiemreap.ui.home.PlaceCard
import com.group2.exploresiemreap.ui.settings.AppLanguage
import com.group2.exploresiemreap.ui.settings.SettingsViewModel

@Composable
fun SavedScreen(
    modifier: Modifier = Modifier,
    savedViewModel: SavedViewModel,
    settingsViewModel: SettingsViewModel,
    onPlaceClick: (Place) -> Unit
) {
    val isKhmer = settingsViewModel.language == AppLanguage.KHMER
    val savedPlaces = SeedData.places.filter { savedViewModel.isSaved(it.id) }

    if (savedPlaces.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isKhmer) "មិនទាន់មានកន្លែងរក្សាទុកទេ" else "No saved places yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isKhmer) "ចុចលើរូបបេះដូងដើម្បីរក្សាទុកកន្លែងសម្រាប់មើលពេលគ្មានអ៊ីនធឺណិត។"
                else "Tap the heart icon on any temple, café, or market to save it for offline access.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (isKhmer) "បានរក្សាទុក ${savedPlaces.size} កន្លែង (អាចប្រើក្រៅបណ្តាញ)"
                    else "${savedPlaces.size} saved ${if (savedPlaces.size == 1) "place" else "places"} (available offline)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(savedPlaces, key = { it.id }) { place ->
                PlaceCard(
                    place = place,
                    formattedDistance = settingsViewModel.formatDistance(place.distanceKm),
                    isSaved = true,
                    onToggleSave = { savedViewModel.toggleSave(place.id) },
                    onClick = { onPlaceClick(place) }
                )
            }
        }
    }
}