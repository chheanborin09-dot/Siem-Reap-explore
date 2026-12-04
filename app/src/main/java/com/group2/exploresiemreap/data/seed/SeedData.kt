package com.group2.exploresiemreap.data.seed

import com.group2.exploresiemreap.data.model.Category
import com.group2.exploresiemreap.data.model.Place

object SeedData {
    val categories = listOf(
        Category("temples", "Temples", "ប្រាសាទ", 1),
        Category("cafes", "Cafés", "កាហ្វេ", 2),
        Category("food", "Food", "អាហារ", 3),
        Category("markets", "Markets", "ផ្សារ", 4),
        Category("museums", "Museums", "សារមន្ទីរ", 5),
        Category("nature", "Nature", "ធម្មជាតិ", 6),
        Category("nightlife", "Nightlife", "ជីវិតពេលយប់", 7),
        Category("shopping", "Shopping", "ទិញឥវ៉ាន់", 8),
        Category("spas", "Spas", "ស្ប៉ា", 9),
        Category("tours", "Tours", "ដំណើរកម្សាន្ត", 10)
    )

    val places = listOf(
        Place(
            id = "angkor-wat", name = "Angkor Wat", nameKh = "អង្គរវត្ត", category = "temples",
            subtitle = "The largest temple complex in the park",
            description = "Built in the early 12th century by King Suryavarman II, it is the largest religious monument in the world.",
            openTime = "5:00", closeTime = "17:30", distanceKm = 6.0, ticket = "Angkor Pass needed",
            bestTime = "Sunrise", tip = "Arrive before 5:30 to see sunrise over the towers.",
            tag = "Sunrise spot", latitude = 13.4125, longitude = 103.8670, popular = true
        ),
        Place(
            id = "bayon", name = "Bayon", nameKh = "បាយ័ន", category = "temples",
            subtitle = "Smiling stone faces in Angkor Thom",
            description = "Famous for its 200+ giant smiling faces carved into the towers.",
            openTime = "7:30", closeTime = "17:30", distanceKm = 9.0, ticket = "Angkor Pass needed",
            bestTime = "Morning", tip = "Soft morning light makes the faces glow.",
            latitude = 13.4412, longitude = 103.8590
        ),
        Place(
            id = "ta-prohm", name = "Ta Prohm", nameKh = "ប្រាសាទតាព្រហ្ម", category = "temples",
            subtitle = "Giant tree roots growing over the ruins",
            description = "Built in the late 12th century by King Jayavarman VII. Left much as it was found, with huge trees growing through its walls and courtyards.",
            openTime = "7:30", closeTime = "17:30", distanceKm = 10.0, ticket = "Angkor Pass needed",
            bestTime = "Early morning", tip = "Arrive at opening time. By 9:00 the tour groups fill the famous tree-root corners.",
            tag = "Local's pick", latitude = 13.4350, longitude = 103.8890, popular = true
        ),
        Place(
            id = "banteay-srei", name = "Banteay Srei", nameKh = "បន្ទាយស្រី", category = "temples",
            subtitle = "Fine carvings in pink sandstone",
            description = "A small 10th-century temple known for its detailed carvings.",
            openTime = "7:30", closeTime = "17:30", distanceKm = 37.0, ticket = "Angkor Pass needed",
            bestTime = "Morning", tip = "Combine it with a countryside ride.",
            latitude = 13.5985, longitude = 103.9630
        ),
        Place(
            id = "phnom-bakheng", name = "Phnom Bakheng", nameKh = "ភ្នំបាខែង", category = "temples",
            subtitle = "Hilltop temple with wide sunset views",
            description = "A hilltop temple from the late 9th century with views over Angkor.",
            openTime = "5:00", closeTime = "19:00", distanceKm = 7.0, ticket = "Angkor Pass needed",
            bestTime = "Sunset", tip = "Go early, the number of visitors at the top is limited.",
            tag = "Sunset spot", latitude = 13.4260, longitude = 103.8590
        ),
        Place(
            id = "old-market", name = "Old Market", nameKh = "ផ្សារចាស់", category = "markets",
            subtitle = "Souvenirs, spices and street food",
            description = "The central market in town, good for souvenirs, snacks and local produce.",
            openTime = "7:00", closeTime = "18:00", distanceKm = 1.0, ticket = "Free",
            bestTime = "Morning", tip = "Bargain politely and start at half the first price.",
            latitude = 13.3544, longitude = 103.8556, popular = true
        ),
        Place(
            id = "pub-street", name = "Pub Street", nameKh = "ផ្លូវបារ", category = "nightlife",
            subtitle = "Bars, music and late-night food",
            description = "The lively street in the center of town for dinner and drinks.",
            openTime = "17:00", closeTime = "2:00", distanceKm = 1.0, ticket = "Free",
            bestTime = "Evening", tip = "Quieter side streets nearby have cheaper food.",
            latitude = 13.3536, longitude = 103.8562
        ),
        Place(
            id = "angkor-national-museum", name = "Angkor National Museum", nameKh = "សារមន្ទីរជាតិអង្គរ", category = "museums",
            subtitle = "Khmer history and Angkor artifacts",
            description = "A museum with galleries on Khmer civilization and the Angkor period.",
            openTime = "8:30", closeTime = "18:00", distanceKm = 2.0, ticket = "Ticket needed",
            bestTime = "Midday", tip = "A good indoor stop during the hottest hours.",
            latitude = 13.3787, longitude = 103.8587
        ),
        Place(
            id = "little-red-fox", name = "Little Red Fox Espresso", nameKh = "", category = "cafes",
            subtitle = "Specialty coffee and breakfast",
            description = "A popular small café for coffee and brunch.",
            openTime = "7:00", closeTime = "17:00", distanceKm = 1.0, ticket = "Free entry",
            bestTime = "Morning", tip = "Try it before heading to the temples.",
            latitude = 13.3510, longitude = 103.8570
        ),
        Place(
            id = "khmer-kitchen", name = "Khmer Kitchen Restaurant", nameKh = "", category = "food",
            subtitle = "Classic Khmer dishes",
            description = "A casual restaurant serving traditional Khmer food such as amok.",
            openTime = "10:00", closeTime = "22:00", distanceKm = 1.0, ticket = "Free entry",
            bestTime = "Dinner", tip = "Order the fish amok.",
            latitude = 13.3530, longitude = 103.8550
        )
    )
}