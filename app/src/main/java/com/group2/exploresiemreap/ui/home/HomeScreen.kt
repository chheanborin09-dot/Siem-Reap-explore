package com.group2.exploresiemreap.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.group2.exploresiemreap.data.model.Category
import com.group2.exploresiemreap.data.model.Place
import com.group2.exploresiemreap.data.seed.SeedData
import com.group2.exploresiemreap.ui.auth.AuthViewModel
import com.group2.exploresiemreap.ui.places.PlaceListScreen
import com.group2.exploresiemreap.ui.saved.SavedScreen
import com.group2.exploresiemreap.ui.saved.SavedViewModel
import com.group2.exploresiemreap.ui.settings.AppLanguage
import com.group2.exploresiemreap.ui.settings.SettingsScreen
import com.group2.exploresiemreap.ui.settings.SettingsViewModel

enum class BottomNavTab(
    val label: String,
    val labelKh: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", "ទំព័រដើម", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("Explore", "រុករក", Icons.Filled.Explore, Icons.Outlined.Explore),
    SAVED("Saved", "បានរក្សាទុក", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    SETTINGS("Settings", "ការកំណត់", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    savedViewModel: SavedViewModel,
    settingsViewModel: SettingsViewModel,
    onSignOut: () -> Unit,
    onPlaceClick: (Place) -> Unit = {},
    onSuggestPlace: () -> Unit = {},
    isAdmin: Boolean = false,
    onOpenAdmin: () -> Unit = {}
) {
    var currentTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var showProfile by remember { mutableStateOf(false) }
    val isKhmer = settingsViewModel.language == AppLanguage.KHMER

    val popularPlaces = remember {
        SeedData.places.filter { it.popular }
    }

    val filteredPlaces = remember(selectedCategory, searchQuery) {
        SeedData.places.filter { place ->
            val matchesCategory = selectedCategory == "all" || place.category == selectedCategory
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                    place.name.contains(q, ignoreCase = true) ||
                    place.nameKh.contains(q, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    if (showProfile) {
        val email = authViewModel.currentUser?.email
        AlertDialog(
            onDismissRequest = { showProfile = false },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            title = { Text(if (isKhmer) "ប្រវត្តិរូប" else "Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isKhmer) "គណនី" else "Account",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = email ?: if (isKhmer) "ភ្ញៀវ (Guest Mode)" else "Guest Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                val actionLabel = when {
                    email != null -> if (isKhmer) "ចាកចេញ" else "Sign out"
                    else -> if (isKhmer) "ចូលគណនី" else "Sign in"
                }
                TextButton(onClick = {
                    showProfile = false
                    onSignOut()
                }) { Text(actionLabel) }
            },
            dismissButton = {
                TextButton(onClick = { showProfile = false }) {
                    Text(if (isKhmer) "បិទ" else "Close")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (currentTab) {
                                BottomNavTab.HOME -> if (isKhmer) "រុករកសៀមរាប" else "Explore Siem Reap"
                                BottomNavTab.EXPLORE -> if (isKhmer) "កន្លែងទាំងអស់" else "All Places"
                                BottomNavTab.SAVED -> if (isKhmer) "កន្លែងដែលបានរក្សាទុក" else "Saved Places"
                                BottomNavTab.SETTINGS -> if (isKhmer) "ការកំណត់" else "Settings"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (currentTab == BottomNavTab.HOME) {
                            Text(
                                text = "សៀមរាប • Cambodia",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showProfile = true }) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                BottomNavTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(if (isKhmer) tab.labelKh else tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (currentTab) {
            BottomNavTab.HOME -> {
                HomeTabContent(
                    modifier = Modifier.padding(padding),
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    categories = SeedData.categories,
                    selectedCategory = selectedCategory,
                    onCategorySelect = { selectedCategory = it },
                    popularPlaces = popularPlaces,
                    places = filteredPlaces,
                    savedViewModel = savedViewModel,
                    settingsViewModel = settingsViewModel,
                    onPlaceClick = onPlaceClick
                )
            }

            BottomNavTab.EXPLORE -> {
                PlaceListScreen(
                    modifier = Modifier.padding(padding),
                    savedViewModel = savedViewModel,
                    settingsViewModel = settingsViewModel,
                    onPlaceClick = onPlaceClick
                )
            }

            BottomNavTab.SAVED -> {
                SavedScreen(
                    modifier = Modifier.padding(padding),
                    savedViewModel = savedViewModel,
                    settingsViewModel = settingsViewModel,
                    onPlaceClick = onPlaceClick
                )
            }

            BottomNavTab.SETTINGS -> {
                SettingsScreen(
                    modifier = Modifier.padding(padding),
                    settingsViewModel = settingsViewModel,
                    userEmail = authViewModel.currentUser?.email,
                    onSignOut = onSignOut,
                    onSuggestPlace = onSuggestPlace,
                    isAdmin = isAdmin,
                    onOpenAdmin = onOpenAdmin
                )
            }
        }
    }
}

@Composable
private fun HomeTabContent(
    modifier: Modifier = Modifier,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<Category>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    popularPlaces: List<Place>,
    places: List<Place>,
    savedViewModel: SavedViewModel,
    settingsViewModel: SettingsViewModel,
    onPlaceClick: (Place) -> Unit
) {
    val isKhmer = settingsViewModel.language == AppLanguage.KHMER

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(if (isKhmer) "ស្វែងរកប្រាសាទ កាហ្វេ ផ្សារ..." else "Search temples, cafés, markets...")
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (searchQuery.isBlank() && popularPlaces.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isKhmer) "ពេញនិយមសប្តាហ៍នេះ" else "Popular this week",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isKhmer) "ជម្រើសពិសេស" else "Top picks",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(popularPlaces, key = { "pop_${it.id}" }) { place ->
                            PopularPlaceCard(
                                place = place,
                                formattedDistance = settingsViewModel.formatDistance(place.distanceKm),
                                onClick = { onPlaceClick(place) }
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isKhmer) "ប្រភេទ" else "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == "all",
                            onClick = { onCategorySelect("all") },
                            label = { Text(if (isKhmer) "ទាំងអស់" else "All") }
                        )
                    }
                    items(categories, key = { it.id }) { category ->
                        FilterChip(
                            selected = selectedCategory == category.id,
                            onClick = { onCategorySelect(category.id) },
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
        }
        item {
            val selectedCatObj = categories.find { it.id == selectedCategory }
            val catTitle = when {
                selectedCategory == "all" -> if (isKhmer) "កន្លែងគួរឱ្យចាប់អារម្មណ៍" else "Discover Places"
                isKhmer && !selectedCatObj?.nameKh.isNullOrBlank() -> selectedCatObj!!.nameKh
                else -> selectedCatObj?.name ?: "Places"
            }
            Text(
                text = "$catTitle (${places.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(places, key = { it.id }) { place ->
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
@Composable
fun PopularPlaceCard(
    place: Place,
    formattedDistance: String = "${place.distanceKm} km",
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .width(230.dp)
            .height(184.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (place.tag.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = place.tag,
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (place.nameKh.isNotBlank()) {
                Text(
                    text = place.nameKh,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Text(
                text = place.subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$formattedDistance  •  ${place.bestTime}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
@Composable
fun PlaceCard(
    place: Place,
    formattedDistance: String = "${place.distanceKm} km",
    isSaved: Boolean = false,
    onToggleSave: (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (place.nameKh.isNotBlank()) {
                        Text(
                            text = place.nameKh,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (place.tag.isNotBlank()) {
                        SuggestionChip(
                            onClick = onClick,
                            label = { Text(place.tag, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    if (onToggleSave != null) {
                        IconButton(onClick = onToggleSave) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isSaved) "Unsave" else "Save",
                                tint = if (isSaved) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = place.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formattedDistance,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = "•  ${place.openTime} - ${place.closeTime}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "•  ${place.ticket}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}