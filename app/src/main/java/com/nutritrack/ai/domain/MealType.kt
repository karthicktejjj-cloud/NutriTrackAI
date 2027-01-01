package com.nutritrack.ai.domain

/** The four diary sections a food entry can belong to. */
enum class MealType(val title: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACKS("Snacks");

    companion object {
        fun fromKey(key: String?): MealType =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: SNACKS

        /** Simple time-of-day guess used only to preselect a meal; the user can always change it. */
        fun suggestForHour(hour: Int): MealType = when (hour) {
            in 4..10 -> BREAKFAST
            in 11..14 -> LUNCH
            in 17..20 -> DINNER
            else -> SNACKS
        }
    }
}
