package com.nutritrack.ai.data.seed

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.sf

/** Protein foods, fruits and vegetables. Per 100 g. */
internal object SeedProteinProduce {
    val items: List<FoodEntity> = listOf(
        // ---- Protein ----
        sf("grilled_chicken_breast", "Grilled Chicken Breast", FoodCategories.PROTEIN, 165.0, 31.0, 0.0, 3.6, fibre = 0.0, sugar = 0.0, sodium = 74.0, veg = false, aliases = "chicken breast;roast chicken breast;tawa chicken breast"),
        sf("boiled_egg", "Boiled Egg", FoodCategories.PROTEIN, 155.0, 12.6, 1.1, 10.6, fibre = 0.0, sugar = 1.1, sodium = 124.0, veg = false, aliases = "hard boiled egg;whole egg;egg;unda;mutta"),
        sf("egg_white", "Egg White", FoodCategories.PROTEIN, 52.0, 10.9, 0.7, 0.2, fibre = 0.0, sugar = 0.7, sodium = 166.0, veg = false, aliases = "egg whites;boiled egg white"),
        sf("masala_omelette", "Masala Omelette", FoodCategories.PROTEIN, 185.0, 12.0, 3.0, 13.5, fibre = 0.5, sugar = 1.5, sodium = 320.0, veg = false, aliases = "omelette;omelet;veggie omelette;egg omelette;egg omelet"),
        sf("baked_salmon", "Baked Salmon", FoodCategories.PROTEIN, 208.0, 20.4, 0.0, 13.4, fibre = 0.0, sugar = 0.0, sodium = 59.0, veg = false, aliases = "salmon;grilled salmon;salmon fillet"),
        sf("canned_tuna", "Canned Tuna (in Water)", FoodCategories.PROTEIN, 116.0, 25.5, 0.0, 0.8, fibre = 0.0, sugar = 0.0, sodium = 247.0, veg = false, aliases = "tuna;tuna fish;tuna can"),
        sf("lean_ground_beef", "Lean Ground Beef (90%)", FoodCategories.PROTEIN, 176.0, 20.0, 0.0, 10.0, fibre = 0.0, sugar = 0.0, sodium = 66.0, veg = false, aliases = "minced beef;ground beef;beef mince"),
        sf("shrimp", "Shrimp (Cooked)", FoodCategories.PROTEIN, 99.0, 24.0, 0.2, 0.3, fibre = 0.0, sugar = 0.0, sodium = 111.0, veg = false, aliases = "prawns;prawn;chemmeen;jhinga"),
        sf("firm_tofu", "Firm Tofu", FoodCategories.PROTEIN, 144.0, 15.8, 2.8, 8.7, fibre = 2.3, sugar = 0.6, sodium = 14.0, veg = true, aliases = "bean curd;tofu;soya paneer"),
        sf("tempeh", "Tempeh", FoodCategories.PROTEIN, 192.0, 20.3, 7.6, 10.8, fibre = 5.5, sugar = 3.0, sodium = 9.0, veg = true, aliases = "fermented soybean;tempe"),
        sf("whey_protein_powder", "Whey Protein Powder", FoodCategories.PROTEIN, 390.0, 78.0, 8.0, 5.0, fibre = 0.0, sugar = 5.0, sodium = 200.0, veg = true, aliases = "whey protein;protein powder;whey concentrate"),
        sf("turkey_breast", "Turkey Breast (Roasted)", FoodCategories.PROTEIN, 135.0, 29.0, 0.0, 1.2, fibre = 0.0, sugar = 0.0, sodium = 60.0, veg = false, aliases = "roast turkey;turkey"),
        sf("pork_loin", "Pork Loin (Cooked)", FoodCategories.PROTEIN, 143.0, 26.0, 0.0, 3.5, fibre = 0.0, sugar = 0.0, sodium = 57.0, veg = false, aliases = "pork chop;pork"),
        sf("black_beans_cooked", "Black Beans (Cooked)", FoodCategories.PROTEIN, 132.0, 8.9, 23.7, 0.5, fibre = 8.7, sugar = 0.3, sodium = 2.0, veg = true, aliases = "kidney beans cooked;rajma cooked;black turtle beans"),

        // ---- Fruits & Vegetables: fruits ----
        sf("apple", "Apple", FoodCategories.FRUITS_VEG, 52.0, 0.3, 13.8, 0.2, fibre = 2.4, sugar = 10.4, sodium = 1.0, veg = true, aliases = "seb;red apple;apple with skin"),
        sf("banana", "Banana", FoodCategories.FRUITS_VEG, 89.0, 1.1, 22.8, 0.3, fibre = 2.6, sugar = 12.2, sodium = 1.0, veg = true, aliases = "kela;ripe banana;robusta banana;mozham"),
        sf("mango", "Mango", FoodCategories.FRUITS_VEG, 60.0, 0.8, 15.0, 0.4, fibre = 1.6, sugar = 13.7, sodium = 1.0, veg = true, aliases = "aam;alphonso mango;mango slices"),
        sf("orange", "Orange", FoodCategories.FRUITS_VEG, 47.0, 0.9, 11.8, 0.1, fibre = 2.4, sugar = 9.4, sodium = 0.0, veg = true, aliases = "santra;mosambi;nagpur orange"),
        sf("grapes", "Grapes", FoodCategories.FRUITS_VEG, 69.0, 0.7, 18.1, 0.2, fibre = 0.9, sugar = 15.5, sodium = 2.0, veg = true, aliases = "angoor;green grapes;black grapes"),
        sf("blueberries", "Blueberries", FoodCategories.FRUITS_VEG, 57.0, 0.7, 14.5, 0.3, fibre = 2.4, sugar = 10.0, sodium = 1.0, veg = true, aliases = "blueberry;fresh blueberries"),
        sf("strawberries", "Strawberries", FoodCategories.FRUITS_VEG, 32.0, 0.7, 7.7, 0.3, fibre = 2.0, sugar = 4.9, sodium = 1.0, veg = true, aliases = "strawberry;fresh strawberries"),
        sf("watermelon", "Watermelon", FoodCategories.FRUITS_VEG, 30.0, 0.6, 7.6, 0.2, fibre = 0.4, sugar = 6.2, sodium = 1.0, veg = true, aliases = "tarbooz;kalingad;watermelon cubes"),
        sf("papaya", "Papaya", FoodCategories.FRUITS_VEG, 43.0, 0.5, 10.8, 0.3, fibre = 1.7, sugar = 7.8, sodium = 8.0, veg = true, aliases = "papita;ripe papaya"),
        sf("guava", "Guava", FoodCategories.FRUITS_VEG, 68.0, 2.6, 14.3, 1.0, fibre = 5.4, sugar = 8.9, sodium = 2.0, veg = true, aliases = "amrood;peru;perka"),
        sf("pineapple", "Pineapple", FoodCategories.FRUITS_VEG, 50.0, 0.5, 13.1, 0.1, fibre = 1.4, sugar = 9.9, sodium = 1.0, veg = true, aliases = "ananas;pineapple slices"),
        sf("pomegranate", "Pomegranate", FoodCategories.FRUITS_VEG, 83.0, 1.7, 18.7, 1.2, fibre = 4.0, sugar = 13.7, sodium = 3.0, veg = true, aliases = "anaar;anar;pomegranate seeds"),
        sf("avocado", "Avocado", FoodCategories.FRUITS_VEG, 160.0, 2.0, 8.5, 14.7, fibre = 6.7, sugar = 0.7, sodium = 7.0, veg = true, aliases = "butter fruit;avocado flesh"),
        sf("sweet_lime", "Sweet Lime (Mosambi)", FoodCategories.FRUITS_VEG, 43.0, 0.8, 9.3, 0.3, fibre = 0.5, sugar = 8.0, sodium = 2.0, veg = true, aliases = "sweet lime;mausambi;mosambi;muskmelon lime"),

        // ---- Fruits & Vegetables: vegetables ----
        sf("broccoli", "Broccoli", FoodCategories.FRUITS_VEG, 34.0, 2.8, 6.6, 0.4, fibre = 2.6, sugar = 1.7, sodium = 33.0, veg = true, aliases = "broccoli florets;steamed broccoli"),
        sf("spinach", "Spinach", FoodCategories.FRUITS_VEG, 23.0, 2.9, 3.6, 0.4, fibre = 2.2, sugar = 0.4, sodium = 79.0, veg = true, aliases = "palak;baby spinach;keerai"),
        sf("carrot", "Carrot", FoodCategories.FRUITS_VEG, 41.0, 0.9, 9.6, 0.2, fibre = 2.8, sugar = 4.7, sodium = 69.0, veg = true, aliases = "gajar;carrots"),
        sf("boiled_potato", "Potato (Boiled)", FoodCategories.FRUITS_VEG, 87.0, 1.9, 20.1, 0.1, fibre = 1.8, sugar = 0.9, sodium = 4.0, veg = true, aliases = "aloo;boiled potato;potato;urulai"),
        sf("sweet_potato", "Sweet Potato (Baked)", FoodCategories.FRUITS_VEG, 90.0, 2.0, 20.7, 0.2, fibre = 3.3, sugar = 6.5, sodium = 36.0, veg = true, aliases = "shakarkandi;sakkarai valli kilangu;baked sweet potato"),
        sf("tomato", "Tomato", FoodCategories.FRUITS_VEG, 18.0, 0.9, 3.9, 0.2, fibre = 1.2, sugar = 2.6, sodium = 5.0, veg = true, aliases = "tamatar;thakkali;tomatoes"),
        sf("cucumber", "Cucumber", FoodCategories.FRUITS_VEG, 15.0, 0.7, 3.6, 0.1, fibre = 0.5, sugar = 1.7, sodium = 2.0, veg = true, aliases = "kheera;kakdi;vellari;cucumber slices"),
        sf("onion", "Onion", FoodCategories.FRUITS_VEG, 40.0, 1.1, 9.3, 0.1, fibre = 1.7, sugar = 4.2, sodium = 4.0, veg = true, aliases = "pyaz;pyaaz;vengayam;onions"),
        sf("cauliflower", "Cauliflower", FoodCategories.FRUITS_VEG, 25.0, 1.9, 5.0, 0.3, fibre = 2.0, sugar = 1.9, sodium = 30.0, veg = true, aliases = "gobi;phool gobi;cauliflower florets"),
        sf("green_peas", "Green Peas", FoodCategories.FRUITS_VEG, 81.0, 5.4, 14.5, 0.4, fibre = 5.1, sugar = 5.7, sodium = 5.0, veg = true, aliases = "matar;peas;pattani;boiled peas"),
        sf("bell_pepper", "Bell Pepper", FoodCategories.FRUITS_VEG, 26.0, 1.0, 6.0, 0.3, fibre = 2.1, sugar = 4.2, sodium = 4.0, veg = true, aliases = "capsicum;shimla mirch;kudai milagai;green pepper"),
        sf("green_beans", "Green Beans", FoodCategories.FRUITS_VEG, 31.0, 1.8, 6.9, 0.2, fibre = 2.7, sugar = 3.3, sodium = 6.0, veg = true, aliases = "french beans;string beans;beans poriyal"),
        sf("bottle_gourd", "Bottle Gourd", FoodCategories.FRUITS_VEG, 14.0, 0.6, 3.4, 0.0, fibre = 1.2, sugar = 1.5, sodium = 2.0, veg = true, aliases = "lauki;doodhi;calabash;sorakkai"),
        sf("bitter_gourd", "Bitter Gourd", FoodCategories.FRUITS_VEG, 17.0, 1.0, 3.7, 0.2, fibre = 2.8, sugar = 1.9, sodium = 5.0, veg = true, aliases = "karela;bitter melon;pavakkai"),
        sf("cabbage", "Cabbage", FoodCategories.FRUITS_VEG, 25.0, 1.3, 5.8, 0.1, fibre = 2.5, sugar = 3.2, sodium = 18.0, veg = true, aliases = "patta gobi;muttaikose;shredded cabbage"),
        sf("beetroot", "Beetroot", FoodCategories.FRUITS_VEG, 43.0, 1.6, 9.6, 0.2, fibre = 2.8, sugar = 6.8, sodium = 78.0, veg = true, aliases = "chukandar;beets;beet"),
        sf("radish", "Radish", FoodCategories.FRUITS_VEG, 16.0, 0.7, 3.4, 0.1, fibre = 1.6, sugar = 1.9, sodium = 39.0, veg = true, aliases = "mooli;daikon;white radish;mullangi"),
        sf("okra", "Okra", FoodCategories.FRUITS_VEG, 33.0, 1.9, 7.5, 0.2, fibre = 3.2, sugar = 1.5, sodium = 7.0, veg = true, aliases = "lady finger;bhindi;vendakkai;ladyfinger"),
        sf("sweet_corn", "Sweet Corn", FoodCategories.FRUITS_VEG, 86.0, 3.2, 19.0, 1.2, fibre = 2.7, sugar = 3.2, sodium = 15.0, veg = true, aliases = "corn;makka;corn kernels;bhutta"),
    )
}
