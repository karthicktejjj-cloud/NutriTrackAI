package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodCategories

/**
 * Best-effort category for an online record, based only on its name/brand (the APIs do not
 * supply our category list). Records that don't clearly fit a shelf get "Other" for generic
 * USDA entries or "Packaged" for branded products.
 */
object ExternalCategoryMapper {

    private val RULES: List<Pair<String, List<String>>> = listOf(
        FoodCategories.BEVERAGES to listOf(
            "juice", "coffee", "tea", "chai", "soda", "cola", "soft drink", "drink", "water",
            "shake", "smoothie", "beverage", "lemonade", "lassi", "milkshake", "energy drink",
        ),
        FoodCategories.DAIRY to listOf(
            "milk", "cheese", "paneer", "yogurt", "yoghurt", "curd", "butter", "ghee", "cream",
            "lassi", "kefir", "dahi", "buttermilk", "chaas",
        ),
        FoodCategories.NUTS to listOf(
            "almond", "walnut", "cashew", "pistachio", "peanut", "pecan", "hazelnut", "chia",
            "flax", "sesame", "sunflower seed", "pumpkin seed", "nuts", "seeds", "raisin", "date",
            "coconut", "groundnut", "makhana",
        ),
        FoodCategories.DESSERTS to listOf(
            "ice cream", "icecream", "candy", "sweet", "halwa", "laddu", "ladoo", "jamun", "jalebi",
            "kheer", "pudding", "dessert", "pastry", "chocolate", "brownie", "cheesecake", "pie",
            "cookie", "doughnut", "donut", "cake",
        ),
        FoodCategories.BAKERY to listOf(
            "bread", "bun", "bagel", "croissant", "muffin", "rusk", "toast", "naan", "pav", "roti",
            "baguette", "roll", "tortilla", "pita",
        ),
        FoodCategories.CEREALS to listOf(
            "oat", "oatmeal", "cereal", "flakes", "muesli", "granola", "porridge", "poha", "dalia",
            "semolina", "rava", "sooji",
        ),
        // Snacks sits before Fruits & Vegetables so "potato chips" and "banana chips" are not
        // classified as raw produce.
        FoodCategories.SNACKS to listOf(
            "chip", "crisp", "popcorn", "pretzel", "namkeen", "murukku", "khakhra", "snack",
            "nachos", "tortilla chip", "protein bar", "granola bar",
        ),
        FoodCategories.FRUITS_VEG to listOf(
            "apple", "banana", "mango", "orange", "grape", "berry", "berries", "strawberry",
            "blueberry", "lemon", "lime", "pear", "peach", "plum", "cherry", "watermelon", "melon",
            "pineapple", "papaya", "guava", "pomegranate", "avocado", "tomato", "potato", "onion",
            "broccoli", "spinach", "carrot", "cabbage", "cauliflower", "cucumber", "pepper",
            "peas", "corn", "lettuce", "vegetable", "garlic", "ginger", "mushroom", "kale",
            "radish", "beet", "okra", "eggplant", "brinjal", "squash", "gourd", "fruit",
        ),
        FoodCategories.FAST_FOOD to listOf(
            "burger", "fries", "hot dog", "hotdog", "nugget", "momo", "wrap", "shawarma",
            "fried chicken", "pizza", "taco", "burrito", "sandwich",
        ),
        FoodCategories.INDIAN to listOf(
            "curry", "masala", "biryani", "biriyani", "dosa", "idli", "sambar", "rasam", "paneer",
            "samosa", "tandoori", "tikka", "chutney", "chapati", "paratha", "upma", "pongal",
            "chole", "dal", "sabzi", "bhaji", "thali", "vada", "poori", "puri", "pulao", "khichdi",
        ),
        FoodCategories.INTERNATIONAL to listOf(
            "pasta", "spaghetti", "macaroni", "lasagna", "ramen", "noodle", "sushi", "salad",
            "pad thai", "quesadilla", "falafel", "hummus", "risotto", "dumpling", "fried rice",
        ),
        FoodCategories.GRAINS to listOf(
            "rice", "quinoa", "barley", "couscous", "millet", "bajra", "jowar", "ragi", "flour",
            "atta", "lentil", "bean", "chickpea", "rajma", "soy", "tofu",
        ),
        FoodCategories.PROTEIN to listOf(
            "chicken", "beef", "pork", "lamb", "mutton", "fish", "salmon", "tuna", "shrimp",
            "prawn", "egg", "turkey", "tofu", "tempeh", "whey", "protein",
        ),
    )

    /** [branded] = true for branded/packaged records, false for generic whole foods. */
    fun map(name: String, branded: Boolean): String {
        val lower = name.lowercase()
        for ((category, keywords) in RULES) {
            if (keywords.any { lower.contains(it) }) return category
        }
        return if (branded) FoodCategories.PACKAGED else FoodCategories.OTHER
    }
}
