package com.nutritrack.ai.data.seed

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.sf

/** Snacks, desserts, beverages and breakfast cereals. Per 100 g (beverages per 100 ml). */
internal object SeedTreats {
    val items: List<FoodEntity> = listOf(
        // ---- Snacks ----
        sf("potato_chips", "Potato Chips", FoodCategories.SNACKS, 536.0, 6.6, 52.9, 34.0, fibre = 4.4, sugar = 0.3, sodium = 525.0, veg = true, aliases = "chips;crisps;aloo chips;wafers;potato wafers"),
        sf("tortilla_chips", "Tortilla Chips (Nachos)", FoodCategories.SNACKS, 490.0, 7.0, 63.0, 23.5, fibre = 4.0, sugar = 1.0, sodium = 420.0, veg = true, aliases = "nachos;corn chips;nacho chips"),
        sf("popcorn", "Popcorn (Air-popped)", FoodCategories.SNACKS, 387.0, 12.0, 78.0, 4.5, fibre = 15.0, sugar = 0.9, sodium = 8.0, veg = true, aliases = "popcorn;plain popcorn;salted popcorn"),
        sf("pretzels", "Pretzels", FoodCategories.SNACKS, 380.0, 10.0, 80.0, 3.0, fibre = 3.0, sugar = 2.5, sodium = 1000.0, veg = true, aliases = "pretzel;salted pretzels"),
        sf("protein_bar", "Protein Bar (Chocolate)", FoodCategories.SNACKS, 370.0, 33.0, 40.0, 9.0, fibre = 6.0, sugar = 12.0, sodium = 300.0, veg = true, aliases = "protein bar;energy bar;protein bar chocolate"),
        sf("granola_bar", "Granola Bar", FoodCategories.SNACKS, 420.0, 8.0, 62.0, 16.0, fibre = 5.0, sugar = 25.0, sodium = 280.0, veg = true, aliases = "cereal bar;muesli bar;oat bar"),
        sf("rice_cakes", "Rice Cakes", FoodCategories.SNACKS, 387.0, 8.0, 81.0, 2.8, fibre = 4.0, sugar = 0.7, sodium = 30.0, veg = true, aliases = "puffed rice cake;rice cake"),
        sf("roasted_makhana", "Roasted Makhana", FoodCategories.SNACKS, 350.0, 9.5, 76.0, 1.5, fibre = 7.0, sugar = 1.0, sodium = 250.0, veg = true, aliases = "fox nuts;makhana;lotus seeds;phool makhana"),
        sf("khakhra", "Khakhra", FoodCategories.SNACKS, 390.0, 12.0, 68.0, 7.5, fibre = 12.0, sugar = 2.0, sodium = 420.0, veg = true, aliases = "khakra;wheat khakhra;methi khakhra"),
        sf("murukku", "Murukku", FoodCategories.SNACKS, 480.0, 8.0, 60.0, 23.0, fibre = 3.0, sugar = 2.0, sodium = 450.0, veg = true, aliases = "chakli;rice murukku;murukku snack;chakali"),
        sf("banana_chips", "Banana Chips", FoodCategories.SNACKS, 520.0, 2.3, 58.0, 31.0, fibre = 5.0, sugar = 12.0, sodium = 120.0, veg = true, aliases = "kerala banana chips;plantain chips;ethakka upperi"),
        sf("namkeen_mix", "Namkeen Mix", FoodCategories.SNACKS, 510.0, 13.0, 48.0, 30.0, fibre = 5.0, sugar = 2.5, sodium = 650.0, veg = true, aliases = "namkeen;bhujia;mixture;farsan;sev"),

        // ---- Desserts ----
        sf("dark_chocolate", "Dark Chocolate (70-85%)", FoodCategories.DESSERTS, 598.0, 7.8, 45.9, 42.6, fibre = 10.9, sugar = 24.0, sodium = 20.0, veg = true, aliases = "dark chocolate;bitter chocolate;70 dark chocolate"),
        sf("milk_chocolate", "Milk Chocolate", FoodCategories.DESSERTS, 535.0, 7.6, 59.4, 29.7, fibre = 3.4, sugar = 51.5, sodium = 79.0, veg = true, aliases = "chocolate bar;chocolate;dairy milk chocolate"),
        sf("vanilla_ice_cream", "Vanilla Ice Cream", FoodCategories.DESSERTS, 207.0, 3.5, 23.6, 11.0, fibre = 0.7, sugar = 21.2, sodium = 80.0, veg = true, aliases = "ice cream;icecream;vanilla icecream"),
        sf("chocolate_ice_cream", "Chocolate Ice Cream", FoodCategories.DESSERTS, 216.0, 3.8, 28.0, 11.0, fibre = 1.2, sugar = 25.0, sodium = 70.0, veg = true, aliases = "chocolate icecream;choco ice cream"),
        sf("gulab_jamun", "Gulab Jamun", FoodCategories.DESSERTS, 330.0, 4.0, 45.0, 15.0, fibre = 0.5, sugar = 38.0, sodium = 80.0, veg = true, aliases = "gulab jamoon;jamun;gulab jamuns"),
        sf("jalebi", "Jalebi", FoodCategories.DESSERTS, 400.0, 2.5, 55.0, 19.0, fibre = 0.4, sugar = 42.0, sodium = 60.0, veg = true, aliases = "jilebi;zulbia;jangiri"),
        sf("besan_laddu", "Besan Laddu", FoodCategories.DESSERTS, 430.0, 10.0, 50.0, 21.0, fibre = 2.5, sugar = 32.0, sodium = 50.0, veg = true, aliases = "laddu;ladoo;motichoor laddu;boondi laddu"),
        sf("kheer", "Kheer (Rice Pudding)", FoodCategories.DESSERTS, 145.0, 3.8, 22.0, 4.5, fibre = 0.3, sugar = 14.0, sodium = 55.0, veg = true, aliases = "rice kheer;payasam;rice pudding;pongal sweet;payesh"),
        sf("gajar_halwa", "Gajar Ka Halwa", FoodCategories.DESSERTS, 220.0, 4.5, 28.0, 10.5, fibre = 1.8, sugar = 22.0, sodium = 70.0, veg = true, aliases = "carrot halwa;gajar halwa;gajrela"),
        sf("rasmalai", "Rasmalai", FoodCategories.DESSERTS, 195.0, 5.0, 24.0, 9.0, fibre = 0.1, sugar = 20.0, sodium = 75.0, veg = true, aliases = "ras malai;rossomalai"),
        sf("cheesecake", "Cheesecake (New York)", FoodCategories.DESSERTS, 321.0, 5.5, 25.5, 22.5, fibre = 0.4, sugar = 22.0, sodium = 296.0, veg = true, aliases = "cheese cake;new york cheesecake;baked cheesecake"),
        sf("chocolate_chip_cookie", "Chocolate Chip Cookie", FoodCategories.DESSERTS, 480.0, 5.5, 62.0, 23.0, fibre = 2.5, sugar = 36.0, sodium = 350.0, veg = true, aliases = "cookie;choco chip cookie;butter cookie;cookies"),
        sf("apple_pie", "Apple Pie", FoodCategories.DESSERTS, 237.0, 1.9, 34.0, 11.0, fibre = 1.6, sugar = 15.0, sodium = 266.0, veg = true, aliases = "apple pie slice;pie"),
        sf("glazed_doughnut", "Glazed Doughnut", FoodCategories.DESSERTS, 421.0, 5.0, 51.0, 22.0, fibre = 1.5, sugar = 22.0, sodium = 380.0, veg = true, aliases = "donut;doughnut;glazed donut;donuts"),

        // ---- Beverages (values per 100 ml) ----
        sf("black_coffee", "Black Coffee", FoodCategories.BEVERAGES, 2.0, 0.1, 0.0, 0.0, fibre = 0.0, sugar = 0.0, sodium = 2.0, veg = true, aliases = "coffee;americano;black coffee unsweetened;filter kaapi black"),
        sf("masala_chai", "Masala Chai (with Milk & Sugar)", FoodCategories.BEVERAGES, 52.0, 1.3, 7.5, 1.9, fibre = 0.0, sugar = 6.5, sodium = 18.0, veg = true, aliases = "chai;tea;indian tea;cutting chai;milk tea;tea with milk"),
        sf("filter_coffee", "Filter Coffee (with Milk & Sugar)", FoodCategories.BEVERAGES, 60.0, 1.6, 8.0, 2.4, fibre = 0.0, sugar = 6.8, sodium = 20.0, veg = true, aliases = "south indian coffee;kaapi;milk coffee;filter kaapi"),
        sf("caffe_latte", "Caffe Latte (Whole Milk)", FoodCategories.BEVERAGES, 54.0, 2.8, 4.3, 2.9, fibre = 0.0, sugar = 4.3, sodium = 40.0, veg = true, aliases = "latte;coffee latte;cafe latte"),
        sf("green_tea", "Green Tea (Unsweetened)", FoodCategories.BEVERAGES, 1.0, 0.0, 0.2, 0.0, fibre = 0.0, sugar = 0.0, sodium = 1.0, veg = true, aliases = "green tea;matcha tea;green tea unsweetened"),
        sf("orange_juice", "Orange Juice", FoodCategories.BEVERAGES, 45.0, 0.7, 10.4, 0.2, fibre = 0.2, sugar = 8.4, sodium = 1.0, veg = true, aliases = "orange juice fresh;mosambi juice;fresh orange juice;oo"),
        sf("cola", "Cola", FoodCategories.BEVERAGES, 42.0, 0.0, 10.6, 0.0, fibre = 0.0, sugar = 10.6, sodium = 4.0, veg = true, aliases = "coke;soft drink;soda;pepsi;soft drink cola"),
        sf("nimbu_pani", "Nimbu Pani (Lemonade)", FoodCategories.BEVERAGES, 30.0, 0.1, 7.6, 0.0, fibre = 0.1, sugar = 7.0, sodium = 5.0, veg = true, aliases = "lemonade;lemon water;shikanji;fresh lime water;nimbu paani"),
        sf("sweet_lassi", "Sweet Lassi", FoodCategories.BEVERAGES, 75.0, 2.5, 11.0, 2.2, fibre = 0.0, sugar = 10.0, sodium = 35.0, veg = true, aliases = "lassi;punjabi lassi;meethi lassi"),
        sf("mango_lassi", "Mango Lassi", FoodCategories.BEVERAGES, 95.0, 2.4, 16.0, 2.4, fibre = 0.3, sugar = 14.5, sodium = 32.0, veg = true, aliases = "aam lassi;mango lassi glass"),
        sf("whey_protein_shake", "Whey Protein Shake (with Milk)", FoodCategories.BEVERAGES, 68.0, 7.5, 5.5, 1.6, fibre = 0.0, sugar = 5.0, sodium = 50.0, veg = true, aliases = "protein shake;whey shake;protein shake with milk"),
        sf("coconut_water", "Coconut Water", FoodCategories.BEVERAGES, 19.0, 0.7, 3.7, 0.2, fibre = 1.1, sugar = 2.6, sodium = 105.0, veg = true, aliases = "nariyal pani;tender coconut water;elaneer"),
        sf("buttermilk", "Buttermilk (Chaas)", FoodCategories.BEVERAGES, 40.0, 2.5, 4.0, 1.2, fibre = 0.0, sugar = 3.5, sodium = 60.0, veg = true, aliases = "chaas;masala chaas;spiced buttermilk;moru;neer mor"),

        // ---- Cereals ----
        sf("rolled_oats", "Rolled Oats (Dry)", FoodCategories.CEREALS, 389.0, 16.9, 66.3, 6.9, fibre = 10.6, sugar = 0.0, sodium = 2.0, veg = true, aliases = "oats;oat flakes;raw oats;quaker oats"),
        sf("oatmeal_cooked", "Oatmeal (Cooked with Water)", FoodCategories.CEREALS, 68.0, 2.4, 12.0, 1.4, fibre = 1.7, sugar = 0.3, sodium = 4.0, veg = true, aliases = "cooked oats;porridge;oatmeal;oat porridge"),
        sf("corn_flakes", "Corn Flakes", FoodCategories.CEREALS, 357.0, 7.5, 84.0, 0.4, fibre = 3.3, sugar = 8.0, sodium = 500.0, veg = true, aliases = "cornflakes;breakfast cereal;corn flakes cereal"),
        sf("bran_flakes", "Bran Flakes", FoodCategories.CEREALS, 330.0, 9.5, 74.0, 1.5, fibre = 15.0, sugar = 18.0, sodium = 450.0, veg = true, aliases = "all bran;wheat flakes;bran cereal"),
        sf("muesli", "Muesli (Unsweetened)", FoodCategories.CEREALS, 360.0, 10.0, 66.0, 6.5, fibre = 9.0, sugar = 12.0, sodium = 40.0, veg = true, aliases = "muesli;fruit muesli;muesli cereal"),
        sf("granola", "Granola", FoodCategories.CEREALS, 430.0, 9.5, 64.0, 16.0, fibre = 7.0, sugar = 22.0, sodium = 60.0, veg = true, aliases = "granola clusters;honey granola;baked granola"),
        sf("puffed_rice", "Puffed Rice (Murmura)", FoodCategories.CEREALS, 380.0, 6.5, 85.0, 0.5, fibre = 1.5, sugar = 0.3, sodium = 5.0, veg = true, aliases = "murmura;murmure;puffed rice;pori;aralu"),
        sf("poha_dry", "Poha (Flattened Rice, Dry)", FoodCategories.CEREALS, 355.0, 6.5, 77.0, 1.2, fibre = 1.5, sugar = 0.5, sodium = 10.0, veg = true, aliases = "flattened rice flakes;aval;beaten rice;chiwda rice"),
        sf("rava_dry", "Semolina / Rava (Dry)", FoodCategories.CEREALS, 360.0, 12.0, 73.0, 1.0, fibre = 3.9, sugar = 0.8, sodium = 1.0, veg = true, aliases = "sooji;rava;semolina;cream of wheat;sooji rava"),
        sf("dalia_dry", "Dalia / Broken Wheat (Dry)", FoodCategories.CEREALS, 342.0, 12.0, 76.0, 1.5, fibre = 9.0, sugar = 0.5, sodium = 2.0, veg = true, aliases = "dalia;bulgur wheat;cracked wheat;godhuma rava;daliya"),
    )
}
