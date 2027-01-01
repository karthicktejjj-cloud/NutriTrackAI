package com.nutritrack.ai.data.seed

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.sf

/** Indian home-style and regional dishes, plus popular restaurant-style Indian dishes. Per 100 g. */
internal object SeedIndian {
    val items: List<FoodEntity> = listOf(
        // ---- Indian: breakfast & tiffin ----
        sf("idli", "Idli", FoodCategories.INDIAN, 130.0, 4.0, 28.0, 0.4, fibre = 1.0, sugar = 0.5, sodium = 210.0, veg = true, aliases = "idly;steamed rice cake;rice idli"),
        sf("plain_dosa", "Plain Dosa", FoodCategories.INDIAN, 168.0, 4.1, 28.0, 4.2, fibre = 1.2, sugar = 0.6, sodium = 230.0, veg = true, aliases = "dose;sada dosa;rice dosa;sada dose"),
        sf("masala_dosa", "Masala Dosa", FoodCategories.INDIAN, 190.0, 4.5, 28.0, 6.9, fibre = 2.0, sugar = 1.0, sodium = 280.0, veg = true, aliases = "masala dose;aloo dosa;potato dosa"),
        sf("rava_dosa", "Rava Dosa", FoodCategories.INDIAN, 176.0, 3.9, 27.5, 5.4, fibre = 1.3, sugar = 0.5, sodium = 250.0, veg = true, aliases = "semolina dosa;rava dose;onion rava dosa"),
        sf("ven_pongal", "Ven Pongal", FoodCategories.INDIAN, 155.0, 4.5, 22.0, 5.6, fibre = 1.6, sugar = 0.4, sodium = 280.0, veg = true, aliases = "pongal;khara pongal;rice dal pongal;ghee pongal"),
        sf("rava_upma", "Rava Upma", FoodCategories.INDIAN, 138.0, 3.6, 21.5, 4.2, fibre = 1.4, sugar = 1.0, sodium = 300.0, veg = true, aliases = "upma;uppuma;semolina upma;uppittu"),
        sf("idiyappam", "Idiyappam", FoodCategories.INDIAN, 160.0, 3.0, 36.0, 0.5, fibre = 0.8, sugar = 0.3, sodium = 120.0, veg = true, aliases = "string hoppers;rice noodles idiyappam;noolappam"),
        sf("appam", "Appam", FoodCategories.INDIAN, 135.0, 2.5, 27.0, 1.8, fibre = 0.8, sugar = 1.5, sodium = 150.0, veg = true, aliases = "palappam;kerala appam;rice appam"),
        sf("poha", "Poha", FoodCategories.INDIAN, 130.0, 2.5, 23.0, 3.2, fibre = 1.2, sugar = 1.5, sodium = 300.0, veg = true, aliases = "kanda poha;flattened rice;pohe;aval;chivda poha"),
        sf("dhokla", "Dhokla", FoodCategories.INDIAN, 160.0, 6.5, 24.0, 4.0, fibre = 2.5, sugar = 2.5, sodium = 400.0, veg = true, aliases = "khaman dhokla;besan dhokla;khaman"),

        // ---- Indian: rice & grains ----
        sf("veg_biryani", "Vegetable Biryani", FoodCategories.INDIAN, 155.0, 3.5, 24.0, 4.8, fibre = 1.6, sugar = 1.6, sodium = 320.0, veg = true, aliases = "veg biryani;veggie biryani;biriyani;biriyani veg;veg dum biryani"),
        sf("chicken_biryani", "Chicken Biryani (Home-style)", FoodCategories.INDIAN, 185.0, 9.5, 21.0, 6.8, fibre = 1.0, sugar = 1.2, sodium = 350.0, veg = false, aliases = "biriyani;murgh biryani;chicken dum biryani"),
        sf("curd_rice", "Curd Rice", FoodCategories.INDIAN, 120.0, 3.0, 19.5, 3.2, fibre = 0.6, sugar = 2.0, sodium = 240.0, veg = true, aliases = "thayir sadam;dahi bhat;yogurt rice;thayir saadam"),
        sf("lemon_rice", "Lemon Rice", FoodCategories.INDIAN, 150.0, 2.6, 24.0, 4.8, fibre = 0.9, sugar = 0.5, sodium = 280.0, veg = true, aliases = "chitranna;nimbu chawal;elumichai sadam;nimmakaya pulihora"),
        sf("sambar_rice", "Sambar Rice", FoodCategories.INDIAN, 130.0, 4.2, 21.0, 2.8, fibre = 2.4, sugar = 1.5, sodium = 300.0, veg = true, aliases = "sambar sadam;sambar saadam;rice with sambar"),
        sf("rasam", "Rasam", FoodCategories.INDIAN, 35.0, 1.5, 4.5, 1.2, fibre = 1.0, sugar = 1.0, sodium = 420.0, veg = true, aliases = "rasam soup;tomato rasam;pepper rasam;saaru;charu"),
        sf("sambar", "Sambar", FoodCategories.INDIAN, 75.0, 3.4, 9.0, 2.6, fibre = 2.8, sugar = 2.0, sodium = 350.0, veg = true, aliases = "sambhar;sambar dal;lentil vegetable stew"),
        sf("veg_pulao", "Vegetable Pulao", FoodCategories.INDIAN, 145.0, 3.0, 24.5, 3.6, fibre = 1.5, sugar = 1.0, sodium = 280.0, veg = true, aliases = "pulav;veg pulao;pilaf;tahiri;tehri"),
        sf("moong_khichdi", "Moong Dal Khichdi", FoodCategories.INDIAN, 115.0, 4.5, 18.0, 2.2, fibre = 2.5, sugar = 0.5, sodium = 260.0, veg = true, aliases = "khichdi;khichadi;dal khichdi;khichuri"),

        // ---- Indian: breads & snacks ----
        sf("chapati", "Chapati (Roti)", FoodCategories.INDIAN, 297.0, 9.6, 46.4, 7.4, fibre = 6.7, sugar = 2.0, sodium = 300.0, veg = true, aliases = "roti;phulka;wheat roti;chapathi;tawa roti"),
        sf("parotta", "Parotta (Kerala)", FoodCategories.INDIAN, 330.0, 7.0, 45.0, 13.0, fibre = 1.8, sugar = 1.5, sodium = 380.0, veg = true, aliases = "parotta;kerala parotta;malabar parotta;paratha"),
        sf("poori", "Poori", FoodCategories.INDIAN, 375.0, 7.5, 44.0, 18.5, fibre = 2.5, sugar = 1.0, sodium = 280.0, veg = true, aliases = "puri;puris;fried puri;poori masala plain"),
        sf("pani_puri", "Pani Puri", FoodCategories.INDIAN, 160.0, 3.5, 26.0, 4.8, fibre = 1.5, sugar = 2.0, sodium = 520.0, veg = true, aliases = "golgappa;puchka;pani poori;gol gappe"),
        sf("medu_vada", "Medu Vada", FoodCategories.INDIAN, 290.0, 7.0, 30.0, 15.5, fibre = 3.5, sugar = 1.0, sodium = 320.0, veg = true, aliases = "vada;medhu vadai;urad dal vada;uddina vade"),
        sf("sabudana_vada", "Sabudana Vada", FoodCategories.INDIAN, 310.0, 3.0, 42.0, 15.0, fibre = 1.5, sugar = 1.0, sodium = 300.0, veg = true, aliases = "sago vada;sabudana bonda"),
        sf("samosa", "Samosa", FoodCategories.INDIAN, 262.0, 4.5, 30.0, 13.5, fibre = 2.0, sugar = 1.5, sodium = 420.0, veg = true, aliases = "aloo samosa;vegetable samosa;samosas"),
        sf("aloo_paratha", "Aloo Paratha", FoodCategories.INDIAN, 250.0, 5.5, 32.0, 11.0, fibre = 3.0, sugar = 1.5, sodium = 340.0, veg = true, aliases = "alu paratha;potato paratha;aloo ka paratha"),
        sf("methi_thepla", "Methi Thepla", FoodCategories.INDIAN, 230.0, 6.5, 34.0, 8.0, fibre = 4.0, sugar = 2.0, sodium = 330.0, veg = true, aliases = "thepla;fenugreek flatbread;methi na thepla"),
        sf("pav_bhaji", "Pav Bhaji", FoodCategories.INDIAN, 140.0, 2.8, 16.0, 7.2, fibre = 3.0, sugar = 3.5, sodium = 380.0, veg = true, aliases = "bhaji pav;pav bhaji masala"),

        // ---- Indian: paneer, dals & curries ----
        sf("palak_paneer", "Palak Paneer (Home-style)", FoodCategories.INDIAN, 130.0, 7.0, 5.5, 9.0, fibre = 1.8, sugar = 1.8, sodium = 330.0, veg = true, aliases = "spinach paneer;palak paneer"),
        sf("kadai_paneer", "Kadai Paneer", FoodCategories.INDIAN, 180.0, 8.0, 7.0, 13.5, fibre = 2.0, sugar = 2.5, sodium = 400.0, veg = true, aliases = "karahi paneer;kadhai paneer"),
        sf("chole", "Chole (Chickpea Curry)", FoodCategories.INDIAN, 140.0, 6.5, 18.0, 4.8, fibre = 5.5, sugar = 2.5, sodium = 350.0, veg = true, aliases = "chana masala;chhole;chickpea curry;pindi chole"),
        sf("rajma_masala", "Rajma Masala", FoodCategories.INDIAN, 125.0, 6.0, 17.0, 3.6, fibre = 5.0, sugar = 2.0, sodium = 330.0, veg = true, aliases = "kidney bean curry;rajma curry;rajma chawal curry"),
        sf("dal_tadka", "Dal Tadka", FoodCategories.INDIAN, 110.0, 5.5, 13.0, 3.8, fibre = 3.5, sugar = 1.2, sodium = 340.0, veg = true, aliases = "toor dal;yellow dal;dal fry;arhar dal;dal"),
        sf("chicken_curry", "Chicken Curry (Home-style)", FoodCategories.INDIAN, 150.0, 14.0, 4.0, 8.5, fibre = 1.0, sugar = 1.5, sodium = 380.0, veg = false, aliases = "murgh curry;chicken masala;country chicken curry;koli curry"),
        sf("egg_curry", "Egg Curry", FoodCategories.INDIAN, 135.0, 8.0, 4.5, 9.0, fibre = 0.9, sugar = 1.8, sodium = 360.0, veg = false, aliases = "anda curry;egg masala;mutta curry"),
        sf("fish_curry", "Fish Curry", FoodCategories.INDIAN, 120.0, 13.0, 3.5, 5.8, fibre = 0.8, sugar = 1.2, sodium = 390.0, veg = false, aliases = "machli curry;fish masala;meen curry"),
        sf("aloo_gobi", "Aloo Gobi", FoodCategories.INDIAN, 95.0, 2.6, 11.0, 4.8, fibre = 2.8, sugar = 2.0, sodium = 300.0, veg = true, aliases = "aloo gobhi;potato cauliflower;gobi aloo"),
        sf("bhindi_masala", "Bhindi Masala", FoodCategories.INDIAN, 105.0, 2.0, 8.0, 7.0, fibre = 3.2, sugar = 2.2, sodium = 290.0, veg = true, aliases = "okra masala;bhindi fry;ladies finger curry"),
        sf("baingan_bharta", "Baingan Bharta", FoodCategories.INDIAN, 92.0, 1.8, 8.5, 6.0, fibre = 3.5, sugar = 3.5, sodium = 300.0, veg = true, aliases = "eggplant bharta;brinjal bharta;baingan ka bharta"),
        sf("mixed_veg_curry", "Mixed Vegetable Curry", FoodCategories.INDIAN, 105.0, 2.5, 11.0, 5.5, fibre = 3.0, sugar = 2.5, sodium = 310.0, veg = true, aliases = "mix veg;vegetable curry;mix veg sabzi;jalfrezi veg"),

        // ---- Restaurant-style Indian ----
        sf("butter_chicken", "Butter Chicken", FoodCategories.RESTAURANT, 195.0, 11.5, 6.0, 13.5, fibre = 0.8, sugar = 3.5, sodium = 420.0, veg = false, aliases = "murgh makhani;butter murgh;chicken makhani"),
        sf("dal_makhani", "Dal Makhani", FoodCategories.RESTAURANT, 145.0, 6.0, 13.5, 7.5, fibre = 4.0, sugar = 2.0, sodium = 380.0, veg = true, aliases = "daal makhani;black dal;maa ki dal"),
        sf("paneer_butter_masala", "Paneer Butter Masala", FoodCategories.RESTAURANT, 190.0, 7.5, 8.0, 15.0, fibre = 1.5, sugar = 4.0, sodium = 420.0, veg = true, aliases = "paneer makhani;butter paneer;paneer lababdar"),
        sf("shahi_paneer", "Shahi Paneer", FoodCategories.RESTAURANT, 185.0, 7.8, 8.5, 14.0, fibre = 1.4, sugar = 4.5, sodium = 400.0, veg = true, aliases = "shahi paneer masala;royal paneer curry"),
        sf("chicken_tikka_masala", "Chicken Tikka Masala", FoodCategories.RESTAURANT, 165.0, 13.0, 6.5, 9.5, fibre = 1.0, sugar = 3.5, sodium = 430.0, veg = false, aliases = "tikka masala;murgh tikka masala"),
        sf("tandoori_chicken", "Tandoori Chicken", FoodCategories.RESTAURANT, 165.0, 25.0, 2.5, 6.0, fibre = 0.4, sugar = 1.0, sodium = 380.0, veg = false, aliases = "tandoori murgh;tandoori chicken half;grilled tandoori chicken"),
        sf("chicken_tikka", "Chicken Tikka", FoodCategories.RESTAURANT, 180.0, 23.0, 3.0, 8.0, fibre = 0.4, sugar = 1.2, sodium = 400.0, veg = false, aliases = "murgh tikka;chicken tikka dry"),
        sf("butter_naan", "Butter Naan", FoodCategories.RESTAURANT, 310.0, 8.5, 48.0, 9.5, fibre = 2.2, sugar = 3.5, sodium = 430.0, veg = true, aliases = "naan;plain naan;garlic naan;tandoori roti naan"),
        sf("restaurant_veg_fried_rice", "Restaurant Veg Fried Rice", FoodCategories.RESTAURANT, 165.0, 3.8, 26.0, 5.0, fibre = 1.5, sugar = 1.5, sodium = 400.0, veg = true, aliases = "veg fried rice;chinese fried rice;vegetable fried rice"),
        sf("restaurant_hakka_noodles", "Restaurant Hakka Noodles", FoodCategories.RESTAURANT, 175.0, 5.0, 27.0, 5.0, fibre = 2.0, sugar = 2.0, sodium = 420.0, veg = true, aliases = "hakka noodles;chow mein;veg noodles;chinese noodles"),
        sf("chicken_65", "Chicken 65", FoodCategories.RESTAURANT, 230.0, 18.0, 12.0, 12.5, fibre = 0.8, sugar = 1.5, sodium = 480.0, veg = false, aliases = "chicken sixty five;chicken 65 fry"),
        sf("paneer_tikka", "Paneer Tikka", FoodCategories.RESTAURANT, 175.0, 10.5, 6.0, 12.0, fibre = 1.2, sugar = 2.5, sodium = 380.0, veg = true, aliases = "tandoori paneer;paneer tikka dry"),
        sf("chilli_paneer", "Chilli Paneer", FoodCategories.RESTAURANT, 190.0, 8.5, 12.0, 12.0, fibre = 1.5, sugar = 4.0, sodium = 460.0, veg = true, aliases = "chili paneer;indo chinese paneer;dry chilli paneer"),
        sf("mutton_rogan_josh", "Mutton Rogan Josh", FoodCategories.RESTAURANT, 170.0, 14.5, 3.0, 11.0, fibre = 0.8, sugar = 1.0, sodium = 390.0, veg = false, aliases = "rogan josh;lamb curry;mutton curry restaurant;gosht curry"),
    )
}
