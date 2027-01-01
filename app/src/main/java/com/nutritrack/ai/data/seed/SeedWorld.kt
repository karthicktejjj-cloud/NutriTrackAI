package com.nutritrack.ai.data.seed

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.sf

/** International dishes, dairy and bakery items. Per 100 g. */
internal object SeedWorld {
    val items: List<FoodEntity> = listOf(
        // ---- International ----
        sf("margherita_pizza", "Margherita Pizza", FoodCategories.INTERNATIONAL, 250.0, 11.0, 30.0, 9.5, fibre = 2.0, sugar = 3.5, sodium = 520.0, veg = true, aliases = "pizza;cheese pizza;pizza margherita;veg pizza"),
        sf("pepperoni_pizza", "Pepperoni Pizza", FoodCategories.INTERNATIONAL, 285.0, 12.5, 29.0, 13.5, fibre = 2.0, sugar = 3.5, sodium = 650.0, veg = false, aliases = "pizza pepperoni;pepperoni"),
        sf("cheeseburger", "Cheeseburger", FoodCategories.INTERNATIONAL, 263.0, 13.5, 26.0, 11.9, fibre = 1.2, sugar = 5.0, sodium = 470.0, veg = false, aliases = "cheese burger;beef burger;cheese burger beef"),
        sf("veg_burger", "Veg Burger", FoodCategories.INTERNATIONAL, 230.0, 6.5, 30.0, 9.5, fibre = 3.0, sugar = 5.5, sodium = 430.0, veg = true, aliases = "veggie burger;aloo tikki burger;vegetable burger;veg cheese burger"),
        sf("spaghetti_bolognese", "Spaghetti Bolognese", FoodCategories.INTERNATIONAL, 150.0, 8.5, 17.0, 5.5, fibre = 1.8, sugar = 3.0, sodium = 300.0, veg = false, aliases = "spaghetti bolognese;pasta bolognese;spag bol;spaghetti bolognaise"),
        sf("pasta_alfredo", "Pasta Alfredo", FoodCategories.INTERNATIONAL, 170.0, 6.5, 17.5, 8.5, fibre = 1.0, sugar = 1.5, sodium = 330.0, veg = true, aliases = "fettuccine alfredo;white sauce pasta;creamy pasta;pasta in white sauce"),
        sf("mac_and_cheese", "Mac and Cheese", FoodCategories.INTERNATIONAL, 165.0, 6.8, 19.0, 6.8, fibre = 1.0, sugar = 2.0, sodium = 370.0, veg = true, aliases = "macaroni and cheese;mac n cheese;macaroni cheese"),
        sf("club_sandwich", "Club Sandwich", FoodCategories.INTERNATIONAL, 220.0, 11.5, 22.0, 10.0, fibre = 1.6, sugar = 3.0, sodium = 520.0, veg = false, aliases = "chicken club sandwich;chicken sandwich;triple decker sandwich"),
        sf("grilled_cheese_sandwich", "Grilled Cheese Sandwich", FoodCategories.INTERNATIONAL, 290.0, 12.0, 26.0, 15.0, fibre = 1.4, sugar = 3.0, sodium = 560.0, veg = true, aliases = "cheese toastie;cheese sandwich;cheese grilled sandwich"),
        sf("veg_grilled_sandwich", "Veg Grilled Sandwich", FoodCategories.INTERNATIONAL, 200.0, 6.5, 27.0, 7.5, fibre = 2.5, sugar = 3.5, sodium = 380.0, veg = true, aliases = "vegetable sandwich;bombay sandwich;veggie sandwich;veg sandwich"),
        sf("chicken_ramen", "Ramen (Chicken)", FoodCategories.INTERNATIONAL, 110.0, 6.5, 14.0, 3.2, fibre = 0.8, sugar = 1.0, sodium = 480.0, veg = false, aliases = "ramen;ramen noodles;chicken ramen;japanese noodles"),
        sf("pad_thai", "Pad Thai", FoodCategories.INTERNATIONAL, 175.0, 8.0, 22.0, 6.0, fibre = 1.8, sugar = 5.0, sodium = 420.0, veg = false, aliases = "padthai;thai noodles;flat noodles"),
        sf("california_roll", "California Roll (Sushi)", FoodCategories.INTERNATIONAL, 145.0, 5.5, 22.0, 3.5, fibre = 1.2, sugar = 4.0, sodium = 380.0, veg = false, aliases = "sushi;sushi roll;california roll;sushi rice"),
        sf("salmon_nigiri", "Salmon Nigiri", FoodCategories.INTERNATIONAL, 165.0, 9.5, 22.0, 4.0, fibre = 0.5, sugar = 3.5, sodium = 350.0, veg = false, aliases = "nigiri;sushi salmon;nigiri sushi"),
        sf("chicken_fried_rice", "Fried Rice (Chicken)", FoodCategories.INTERNATIONAL, 168.0, 7.5, 24.0, 4.5, fibre = 1.0, sugar = 1.5, sodium = 440.0, veg = false, aliases = "chicken fried rice;egg fried rice;fried rice;chinese fried rice"),
        sf("caesar_salad", "Caesar Salad", FoodCategories.INTERNATIONAL, 120.0, 6.0, 5.0, 8.5, fibre = 1.5, sugar = 2.0, sodium = 320.0, veg = false, aliases = "chicken caesar salad;caeser salad"),
        sf("greek_salad", "Greek Salad", FoodCategories.INTERNATIONAL, 90.0, 3.5, 5.5, 6.5, fibre = 1.6, sugar = 3.0, sodium = 280.0, veg = true, aliases = "feta salad;horiatiki salad"),
        sf("beef_taco", "Taco (Beef)", FoodCategories.INTERNATIONAL, 220.0, 11.0, 20.0, 10.5, fibre = 2.5, sugar = 2.0, sodium = 420.0, veg = false, aliases = "taco;tacos;chicken taco;hard shell taco"),
        sf("chicken_burrito", "Chicken Burrito", FoodCategories.INTERNATIONAL, 210.0, 11.0, 22.0, 8.5, fibre = 2.0, sugar = 1.5, sodium = 430.0, veg = false, aliases = "burrito;chicken wrap;mexican wrap"),
        sf("burrito_bowl", "Burrito Bowl", FoodCategories.INTERNATIONAL, 145.0, 8.0, 16.0, 5.5, fibre = 2.8, sugar = 2.0, sodium = 330.0, veg = false, aliases = "chipotle bowl;chicken burrito bowl;mexican rice bowl"),
        sf("quesadilla", "Quesadilla", FoodCategories.INTERNATIONAL, 260.0, 12.5, 24.0, 12.5, fibre = 1.5, sugar = 2.0, sodium = 520.0, veg = true, aliases = "cheese quesadilla;veg quesadilla"),
        sf("hummus", "Hummus", FoodCategories.INTERNATIONAL, 166.0, 7.9, 14.3, 9.6, fibre = 6.0, sugar = 0.3, sodium = 379.0, veg = true, aliases = "houmous;chickpea dip;hummus dip"),
        sf("falafel", "Falafel", FoodCategories.INTERNATIONAL, 333.0, 13.0, 32.0, 17.8, fibre = 5.0, sugar = 2.0, sodium = 294.0, veg = true, aliases = "falafel balls;fried chickpea;falafels"),

        // ---- Dairy ----
        sf("whole_milk", "Whole Milk", FoodCategories.DAIRY, 61.0, 3.2, 4.8, 3.3, fibre = 0.0, sugar = 5.1, sodium = 43.0, veg = true, aliases = "full fat milk;doodh;whole buffalo milk;milk"),
        sf("toned_milk", "2% Milk", FoodCategories.DAIRY, 50.0, 3.3, 4.8, 2.0, fibre = 0.0, sugar = 5.1, sodium = 44.0, veg = true, aliases = "semi skimmed milk;toned milk;low fat milk"),
        sf("skim_milk", "Skim Milk", FoodCategories.DAIRY, 34.0, 3.4, 5.0, 0.1, fibre = 0.0, sugar = 5.1, sodium = 42.0, veg = true, aliases = "nonfat milk;fat free milk;double toned milk"),
        sf("curd", "Curd (Dahi)", FoodCategories.DAIRY, 61.0, 3.5, 4.7, 3.3, fibre = 0.0, sugar = 4.7, sodium = 46.0, veg = true, aliases = "yogurt;plain yogurt;thayir;dahi;yoghurt;perugu"),
        sf("greek_yogurt", "Greek Yogurt (Plain, Nonfat)", FoodCategories.DAIRY, 59.0, 10.0, 3.6, 0.4, fibre = 0.0, sugar = 3.2, sodium = 36.0, veg = true, aliases = "hung curd;greek yoghurt;greek yogurt"),
        sf("cheddar_cheese", "Cheddar Cheese", FoodCategories.DAIRY, 403.0, 24.9, 1.3, 33.1, fibre = 0.0, sugar = 0.5, sodium = 621.0, veg = true, aliases = "cheese slice;cheddar;cheese"),
        sf("mozzarella", "Mozzarella Cheese", FoodCategories.DAIRY, 280.0, 27.5, 3.1, 17.1, fibre = 0.0, sugar = 1.2, sodium = 627.0, veg = true, aliases = "mozzarella;pizza cheese"),
        sf("paneer", "Cottage Cheese (Paneer)", FoodCategories.DAIRY, 265.0, 18.3, 3.6, 20.8, fibre = 0.0, sugar = 2.6, sodium = 22.0, veg = true, aliases = "paneer;indian cottage cheese;panir;chennai paneer"),
        sf("low_fat_cottage_cheese", "Low-Fat Cottage Cheese", FoodCategories.DAIRY, 72.0, 12.4, 2.7, 1.0, fibre = 0.0, sugar = 2.7, sodium = 364.0, veg = true, aliases = "cottage cheese;dahi paneer;low fat paneer"),
        sf("butter", "Butter (Salted)", FoodCategories.DAIRY, 717.0, 0.9, 0.1, 81.1, fibre = 0.0, sugar = 0.1, sodium = 643.0, veg = true, aliases = "makhan;butter;white butter;makkhan"),
        sf("ghee", "Ghee", FoodCategories.DAIRY, 900.0, 0.0, 0.0, 100.0, fibre = 0.0, sugar = 0.0, sodium = 0.0, veg = true, aliases = "clarified butter;desi ghee;nei"),
        sf("almond_milk", "Almond Milk (Unsweetened)", FoodCategories.DAIRY, 15.0, 0.6, 0.6, 1.2, fibre = 0.2, sugar = 0.3, sodium = 72.0, veg = true, aliases = "badam milk;almond drink;badam doodh"),
        sf("soy_milk", "Soy Milk (Unsweetened)", FoodCategories.DAIRY, 33.0, 3.3, 1.8, 1.8, fibre = 0.6, sugar = 0.4, sodium = 47.0, veg = true, aliases = "soya milk;soymilk;soy beverage"),

        // ---- Bakery ----
        sf("whole_wheat_bread", "Whole Wheat Bread", FoodCategories.BAKERY, 247.0, 13.0, 41.0, 3.4, fibre = 6.0, sugar = 4.3, sodium = 450.0, veg = true, aliases = "brown bread;wheat bread;wholemeal bread;atta bread"),
        sf("white_bread", "White Bread", FoodCategories.BAKERY, 265.0, 9.0, 49.0, 3.2, fibre = 2.7, sugar = 5.0, sodium = 490.0, veg = true, aliases = "bread slice;white sandwich bread;sandwich bread;bread"),
        sf("sourdough_bread", "Sourdough Bread", FoodCategories.BAKERY, 260.0, 8.8, 51.0, 1.6, fibre = 2.4, sugar = 2.6, sodium = 530.0, veg = true, aliases = "sourdough;sourdough loaf"),
        sf("multigrain_bread", "Multigrain Bread", FoodCategories.BAKERY, 250.0, 12.0, 43.0, 4.0, fibre = 6.5, sugar = 4.5, sodium = 420.0, veg = true, aliases = "seeded bread;wholegrain bread;multi grain bread"),
        sf("croissant", "Croissant", FoodCategories.BAKERY, 406.0, 8.2, 45.8, 21.0, fibre = 2.6, sugar = 8.0, sodium = 490.0, veg = true, aliases = "croissant butter;butter croissant"),
        sf("bagel", "Plain Bagel", FoodCategories.BAKERY, 257.0, 10.0, 50.5, 1.5, fibre = 2.3, sugar = 6.0, sodium = 430.0, veg = true, aliases = "bagel;bagels"),
        sf("pav_bun", "Pav (Bread Roll)", FoodCategories.BAKERY, 270.0, 8.5, 51.0, 3.5, fibre = 2.5, sugar = 5.5, sodium = 480.0, veg = true, aliases = "ladi pav;dinner roll;burger bun;bun;pav"),
        sf("chocolate_brownie", "Chocolate Brownie", FoodCategories.BAKERY, 430.0, 5.5, 55.0, 21.5, fibre = 2.5, sugar = 38.0, sodium = 260.0, veg = true, aliases = "brownie;fudge brownie;choco brownie"),
        sf("chocolate_muffin", "Chocolate Muffin", FoodCategories.BAKERY, 380.0, 6.0, 52.0, 16.5, fibre = 2.2, sugar = 30.0, sodium = 320.0, veg = true, aliases = "muffin;choco muffin"),
        sf("banana_bread", "Banana Bread", FoodCategories.BAKERY, 330.0, 4.5, 48.0, 13.5, fibre = 1.8, sugar = 26.0, sodium = 300.0, veg = true, aliases = "banana loaf;banana cake"),
        sf("rusk", "Rusk Toast", FoodCategories.BAKERY, 400.0, 10.0, 72.0, 8.0, fibre = 2.5, sugar = 16.0, sodium = 420.0, veg = true, aliases = "rusk;toast rusk;zwieback;suji rusk"),
    )
}
