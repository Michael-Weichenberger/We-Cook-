package com.example.wecook.data.model

/** Küchen, nach denen sich filtern lässt. [apiValue] ist der Wert, den Spoonacular erwartet. */
enum class Cuisine(val apiValue: String) {
    ITALIAN("italian"),
    ASIAN("asian"),
    MEXICAN("mexican"),
    MEDITERRANEAN("mediterranean"),
    INDIAN("indian"),
    GERMAN("german"),
    FRENCH("french"),
}

enum class Diet(val apiValue: String) {
    VEGETARIAN("vegetarian"),
    VEGAN("vegan"),
    GLUTEN_FREE("gluten free"),
}

/** Obergrenze in Minuten für den Filter "Schnell". */
const val QUICK_MINUTES = 30

data class SearchFilters(
    val cuisine: Cuisine? = null,
    val diet: Diet? = null,
    val quickOnly: Boolean = false,
) {
    val maxReadyMinutes: Int? get() = if (quickOnly) QUICK_MINUTES else null
    val isActive: Boolean get() = cuisine != null || diet != null || quickOnly
}
