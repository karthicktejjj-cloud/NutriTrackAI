package com.nutritrack.ai.data.seed

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.sf

/** Grains, nuts and seeds, packaged foods, fast food and simple homemade staples. Per 100 g. */
internal object SeedPantry {
    val items: List<FoodEntity> = listOf(
        // ---- Grains ----
        sf("white_rice_cooked", "White Rice (Cooked)", FoodCategories.GRAINS, 130.0, 2.7, 28.2, 0.3, fibre = 0.4, sugar = 0.1, sodium = 1.0, veg = true, aliases = "steamed rice;rice;chawal;sadam;annam;plain rice"),
        sf("brown_rice_cooked", "Brown Rice (Cooked)", FoodCategories.GRAINS, 123.0, 2.7, 25.6, 1.0, fibre = 1.6, sugar = 0.2, sodium = 4.0, veg = true, aliases = "whole grain rice;brown rice;handpounded rice"),
        sf("basmati_rice_cooked", "Basmati Rice (Cooked)", FoodCategories.GRAINS, 121.0, 3.0, 25.0, 0.4, fibre = 1.0, sugar = 0.1, sodium = 1.0, veg = true, aliases = "basmati chawal;jeera rice;basmati rice;long grain rice"),
        sf("quinoa_cooked", "Quinoa (Cooked)", FoodCategories.GRAINS, 120.0, 4.4, 21.3, 1.9, fibre = 2.8, sugar = 0.9, sodium = 7.0, veg = true, aliases = "quinoa;cooked quinoa"),
        sf("whole_wheat_pasta_cooked", "Whole Wheat Pasta (Cooked)", FoodCategories.GRAINS, 124.0, 5.3, 26.5, 0.5, fibre = 4.5, sugar = 0.8, sodium = 4.0, veg = true, aliases = "wholemeal pasta;wheat pasta;whole wheat penne"),
        sf("white_pasta_cooked", "White Pasta (Cooked)", FoodCategories.GRAINS, 158.0, 5.8, 30.9, 0.9, fibre = 1.8, sugar = 0.6, sodium = 1.0, veg = true, aliases = "pasta;penne;macaroni;spaghetti plain;fusilli"),
        sf("barley_cooked", "Pearl Barley (Cooked)", FoodCategories.GRAINS, 123.0, 2.3, 28.2, 0.4, fibre = 3.8, sugar = 0.3, sodium = 3.0, veg = true, aliases = "barley;jau;pearl barley"),
        sf("couscous_cooked", "Couscous (Cooked)", FoodCategories.GRAINS, 112.0, 3.8, 23.2, 0.2, fibre = 1.4, sugar = 0.1, sodium = 5.0, veg = true, aliases = "cous cous;couscous"),
        sf("bajra_cooked", "Bajra (Pearl Millet, Cooked)", FoodCategories.GRAINS, 120.0, 3.5, 23.0, 1.0, fibre = 2.5, sugar = 0.2, sodium = 3.0, veg = true, aliases = "millet;bajra;kambu;pearl millet;bajra rice"),
        sf("jowar_cooked", "Jowar (Sorghum, Cooked)", FoodCategories.GRAINS, 119.0, 3.4, 24.0, 0.8, fibre = 2.8, sugar = 0.2, sodium = 3.0, veg = true, aliases = "sorghum;jowar;cholam;white millet"),
        sf("ragi_cooked", "Ragi (Finger Millet, Cooked)", FoodCategories.GRAINS, 118.0, 3.0, 24.5, 0.6, fibre = 3.0, sugar = 0.2, sodium = 2.0, veg = true, aliases = "finger millet;ragi;kelvaragu;nachni;ragi mudde"),
        sf("rice_noodles_cooked", "Rice Noodles (Cooked)", FoodCategories.GRAINS, 108.0, 1.8, 24.9, 0.2, fibre = 0.9, sugar = 0.1, sodium = 4.0, veg = true, aliases = "rice vermicelli;idiyappam noodles;seviyan;rice sevai"),
        sf("whole_wheat_flour", "Whole Wheat Flour (Atta)", FoodCategories.GRAINS, 340.0, 12.0, 71.0, 2.5, fibre = 10.0, sugar = 1.0, sodium = 2.0, veg = true, aliases = "atta;wheat flour;chapati flour;gehun ka atta"),
        sf("rice_flour", "White Rice Flour", FoodCategories.GRAINS, 366.0, 6.0, 80.0, 1.4, fibre = 2.4, sugar = 0.5, sodium = 1.0, veg = true, aliases = "rice flour;chawal ka atta;arisi maavu"),
        sf("little_millet_cooked", "Little Millet (Cooked)", FoodCategories.GRAINS, 125.0, 3.5, 24.0, 1.0, fibre = 2.0, sugar = 0.2, sodium = 2.0, veg = true, aliases = "little millet;samai;saamai;samai rice"),

        // ---- Nuts & Seeds ----
        sf("almonds", "Almonds", FoodCategories.NUTS, 579.0, 21.2, 21.6, 49.9, fibre = 12.5, sugar = 4.4, sodium = 1.0, veg = true, aliases = "badam;almond;roasted almonds"),
        sf("walnuts", "Walnuts", FoodCategories.NUTS, 654.0, 15.2, 13.7, 65.2, fibre = 6.7, sugar = 2.6, sodium = 2.0, veg = true, aliases = "akhrot;walnut;walnut halves"),
        sf("cashews", "Cashews", FoodCategories.NUTS, 553.0, 18.2, 30.2, 43.8, fibre = 3.3, sugar = 5.9, sodium = 12.0, veg = true, aliases = "kaju;cashew nuts;cashew;munkiri"),
        sf("pistachios", "Pistachios", FoodCategories.NUTS, 560.0, 20.2, 27.2, 45.3, fibre = 10.6, sugar = 7.7, sodium = 1.0, veg = true, aliases = "pista;pistachio;pishta"),
        sf("roasted_peanuts", "Peanuts (Roasted)", FoodCategories.NUTS, 587.0, 24.4, 21.3, 49.7, fibre = 8.4, sugar = 4.2, sodium = 6.0, veg = true, aliases = "moongphali;groundnuts;peanut;ver kadalai;salted peanuts"),
        sf("peanut_butter", "Peanut Butter", FoodCategories.NUTS, 588.0, 25.1, 20.0, 50.4, fibre = 6.0, sugar = 9.2, sodium = 459.0, veg = true, aliases = "pb;peanut spread;crunchy peanut butter"),
        sf("chia_seeds", "Chia Seeds", FoodCategories.NUTS, 486.0, 16.5, 42.1, 30.7, fibre = 34.4, sugar = 0.0, sodium = 16.0, veg = true, aliases = "chia;chia seed;soaked chia"),
        sf("flax_seeds", "Flax Seeds", FoodCategories.NUTS, 534.0, 18.3, 28.9, 42.2, fibre = 27.3, sugar = 1.6, sodium = 30.0, veg = true, aliases = "alsi;linseed;flaxseed;alsi seeds"),
        sf("sunflower_seeds", "Sunflower Seeds", FoodCategories.NUTS, 584.0, 20.8, 20.0, 51.5, fibre = 8.6, sugar = 2.6, sodium = 9.0, veg = true, aliases = "sunflower seeds;surajmukhi seeds;sudoku"),
        sf("pumpkin_seeds", "Pumpkin Seeds", FoodCategories.NUTS, 559.0, 30.2, 10.7, 49.1, fibre = 6.0, sugar = 1.4, sodium = 7.0, veg = true, aliases = "pepitas;pumpkin seeds;kaddu seeds"),
        sf("sesame_seeds", "Sesame Seeds", FoodCategories.NUTS, 573.0, 17.7, 23.4, 49.7, fibre = 11.8, sugar = 0.3, sodium = 11.0, veg = true, aliases = "til;till;sesame;ellu;white sesame"),
        sf("fresh_coconut", "Fresh Coconut", FoodCategories.NUTS, 354.0, 3.3, 15.2, 33.5, fibre = 9.0, sugar = 6.2, sodium = 20.0, veg = true, aliases = "nariyal;coconut;kopra;thengai;coconut flesh"),
        sf("raisins", "Raisins", FoodCategories.NUTS, 299.0, 3.1, 79.2, 0.5, fibre = 3.7, sugar = 59.2, sodium = 11.0, veg = true, aliases = "kishmish;dried grapes;draskhi;kismis"),
        sf("dates", "Dates (Medjool)", FoodCategories.NUTS, 277.0, 1.8, 75.0, 0.2, fibre = 6.7, sugar = 66.5, sodium = 1.0, veg = true, aliases = "khajoor;medjool dates;khajur;date fruit"),

        // ---- Packaged ----
        sf("instant_masala_noodles", "Instant Masala Noodles", FoodCategories.PACKAGED, 440.0, 9.0, 60.0, 18.0, fibre = 2.5, sugar = 2.5, sodium = 1100.0, veg = true, aliases = "maggi;instant noodles;ramen packet;cup noodles;instant noodle"),
        sf("digestive_biscuits", "Digestive Biscuits", FoodCategories.PACKAGED, 480.0, 6.5, 64.0, 21.5, fibre = 5.0, sugar = 20.0, sodium = 380.0, veg = true, aliases = "digestive biscuit;wheat biscuit;mary gold"),
        sf("glucose_biscuits", "Glucose Biscuits", FoodCategories.PACKAGED, 440.0, 6.5, 74.0, 12.5, fibre = 1.5, sugar = 24.0, sodium = 300.0, veg = true, aliases = "glucose biscuit;parle g;biscuit;tea biscuit"),
        sf("tomato_ketchup", "Tomato Ketchup", FoodCategories.PACKAGED, 110.0, 1.5, 26.0, 0.2, fibre = 1.0, sugar = 22.0, sodium = 1100.0, veg = true, aliases = "ketchup;tomato sauce;tomato ketchup sauce"),
        sf("mayonnaise", "Mayonnaise", FoodCategories.PACKAGED, 700.0, 1.0, 1.5, 75.0, fibre = 0.0, sugar = 1.0, sodium = 600.0, veg = true, aliases = "mayo;eggless mayonnaise"),
        sf("mixed_fruit_jam", "Mixed Fruit Jam", FoodCategories.PACKAGED, 250.0, 0.4, 62.0, 0.1, fibre = 0.8, sugar = 58.0, sodium = 30.0, veg = true, aliases = "jam;fruit jam;mixed fruit preserve"),
        sf("honey", "Honey", FoodCategories.PACKAGED, 304.0, 0.3, 82.4, 0.0, fibre = 0.2, sugar = 82.1, sodium = 4.0, veg = true, aliases = "shahad;raw honey;madhu;honey spoon"),
        sf("chocolate_spread", "Chocolate Spread", FoodCategories.PACKAGED, 540.0, 5.0, 58.0, 31.0, fibre = 3.0, sugar = 55.0, sodium = 60.0, veg = true, aliases = "nutella;hazelnut spread;choco spread"),
        sf("canned_baked_beans", "Canned Baked Beans", FoodCategories.PACKAGED, 95.0, 4.8, 16.0, 1.2, fibre = 4.5, sugar = 5.0, sodium = 380.0, veg = true, aliases = "baked beans;baked beans in tomato sauce;canned beans"),
        sf("canned_chickpeas", "Canned Chickpeas (Drained)", FoodCategories.PACKAGED, 139.0, 7.0, 22.5, 2.2, fibre = 6.0, sugar = 0.5, sodium = 230.0, veg = true, aliases = "chickpeas canned;chana;kabuli chana;white chana"),
        sf("fruit_yogurt", "Fruit Yogurt (Sweetened)", FoodCategories.PACKAGED, 97.0, 3.5, 14.5, 2.2, fibre = 0.2, sugar = 13.0, sodium = 45.0, veg = true, aliases = "flavored yogurt;strawberry yogurt;yoghurt cup;mango yogurt"),

        // ---- Fast Food ----
        sf("french_fries", "French Fries", FoodCategories.FAST_FOOD, 312.0, 3.4, 41.0, 15.0, fibre = 3.8, sugar = 0.3, sodium = 210.0, veg = true, aliases = "fries;potato fries;finger chips;peri peri fries"),
        sf("chicken_burger", "Chicken Burger", FoodCategories.FAST_FOOD, 250.0, 12.5, 27.0, 10.5, fibre = 1.5, sugar = 5.5, sodium = 500.0, veg = false, aliases = "chicken burger;zinger burger;crispy chicken burger;chicken patty burger"),
        sf("hot_dog", "Hot Dog", FoodCategories.FAST_FOOD, 290.0, 10.0, 22.0, 18.0, fibre = 1.2, sugar = 5.0, sodium = 800.0, veg = false, aliases = "hotdog;hot dog with bun;sausage roll"),
        sf("fried_chicken", "Fried Chicken", FoodCategories.FAST_FOOD, 290.0, 22.0, 11.0, 17.5, fibre = 0.5, sugar = 0.5, sodium = 600.0, veg = false, aliases = "crispy fried chicken;broast;chicken fry;kfc style chicken"),
        sf("onion_rings", "Onion Rings (Fried)", FoodCategories.FAST_FOOD, 320.0, 4.0, 38.0, 17.0, fibre = 2.0, sugar = 4.0, sodium = 480.0, veg = true, aliases = "onion rings;onion ring"),
        sf("chicken_nuggets", "Chicken Nuggets", FoodCategories.FAST_FOOD, 296.0, 15.0, 15.0, 19.0, fibre = 1.0, sugar = 1.0, sodium = 560.0, veg = false, aliases = "nuggets;chicken nugget;chicken popcorn"),
        sf("veg_wrap", "Veg Wrap", FoodCategories.FAST_FOOD, 200.0, 6.0, 26.0, 8.0, fibre = 3.0, sugar = 3.0, sodium = 380.0, veg = true, aliases = "veg roll;vegetable wrap;veg frankie;veg kathi roll"),
        sf("chicken_shawarma", "Chicken Shawarma Roll", FoodCategories.FAST_FOOD, 215.0, 13.0, 21.0, 9.0, fibre = 1.5, sugar = 2.0, sodium = 460.0, veg = false, aliases = "shawarma;chicken roll;chicken shawarma;chicken kathi roll"),
        sf("veg_momos", "Veg Momos (Steamed)", FoodCategories.FAST_FOOD, 160.0, 4.5, 27.0, 4.0, fibre = 2.0, sugar = 1.5, sodium = 320.0, veg = true, aliases = "momos;veg dumplings;steamed momos;momo"),
        sf("chicken_momos", "Chicken Momos (Steamed)", FoodCategories.FAST_FOOD, 175.0, 9.0, 23.0, 5.0, fibre = 1.5, sugar = 1.0, sodium = 360.0, veg = false, aliases = "chicken dumplings;chicken momo;momo chicken"),
        sf("veg_spring_roll", "Veg Spring Roll", FoodCategories.FAST_FOOD, 220.0, 5.0, 27.0, 10.5, fibre = 2.5, sugar = 2.5, sodium = 420.0, veg = true, aliases = "spring roll;veg roll chinese;vegetable spring roll"),

        // ---- Homemade ----
        sf("homemade_veg_soup", "Homemade Vegetable Soup", FoodCategories.HOMEMADE, 45.0, 1.8, 6.5, 1.4, fibre = 1.8, sugar = 1.8, sodium = 260.0, veg = true, aliases = "veg soup;mixed vegetable soup;vegetable clear soup"),
        sf("homemade_tomato_soup", "Homemade Tomato Soup", FoodCategories.HOMEMADE, 50.0, 1.5, 7.5, 1.8, fibre = 1.2, sugar = 4.0, sodium = 300.0, veg = true, aliases = "tomato soup;cream of tomato soup;tomato shorba"),
        sf("homemade_chicken_soup", "Homemade Chicken Soup", FoodCategories.HOMEMADE, 55.0, 5.5, 3.0, 2.2, fibre = 0.5, sugar = 0.8, sodium = 320.0, veg = false, aliases = "chicken soup;clear chicken soup;chicken broth"),
        sf("homemade_lentil_soup", "Homemade Lentil Soup", FoodCategories.HOMEMADE, 80.0, 5.0, 11.0, 1.8, fibre = 3.5, sugar = 1.0, sodium = 250.0, veg = true, aliases = "dal soup;lentil soup;masoor dal soup"),
        sf("homemade_fruit_salad", "Homemade Fruit Salad", FoodCategories.HOMEMADE, 60.0, 0.8, 14.0, 0.3, fibre = 1.8, sugar = 11.0, sodium = 4.0, veg = true, aliases = "fruit chaat;mixed fruit bowl;fruit bowl"),
        sf("homemade_raita", "Homemade Cucumber Raita", FoodCategories.HOMEMADE, 60.0, 2.5, 4.5, 3.2, fibre = 0.5, sugar = 3.5, sodium = 180.0, veg = true, aliases = "raita;boondi raita;vegetable raita;kheera raita"),
        sf("homemade_sprouts_salad", "Homemade Sprouts Salad", FoodCategories.HOMEMADE, 75.0, 5.0, 11.0, 0.5, fibre = 3.0, sugar = 2.5, sodium = 120.0, veg = true, aliases = "sprout salad;moong salad;sprouts chaat"),
        sf("homemade_egg_bhurji", "Homemade Egg Bhurji", FoodCategories.HOMEMADE, 170.0, 11.0, 3.0, 12.5, fibre = 0.5, sugar = 1.5, sodium = 300.0, veg = false, aliases = "egg bhurji;scrambled eggs;anda bhurji;egg burji"),
        sf("homemade_paneer_bhurji", "Homemade Paneer Bhurji", FoodCategories.HOMEMADE, 190.0, 11.0, 6.0, 13.5, fibre = 1.0, sugar = 2.5, sodium = 320.0, veg = true, aliases = "paneer bhurji;scrambled paneer;paneer burji"),
    )
}
