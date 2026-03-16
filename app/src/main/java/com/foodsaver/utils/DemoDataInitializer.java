package com.foodsaver.utils;

import android.content.Context;

import com.foodsaver.BuildConfig;
import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.local.entity.UserEntity;

public final class DemoDataInitializer {
    private static final String PREF = "foodsaver_seed";
    private static final String KEY_VERSION = "seed_version";
    private static final int CURRENT_SEED_VERSION = 7;

    private DemoDataInitializer() {
    }

    private static String local(String name) {
        return "android.resource://com.foodsaver/drawable/" + name;
    }

    public static void seedIfNeeded(Context context) {
        if (!BuildConfig.DEBUG) return;

        var prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        FoodSaverDatabase db = FoodSaverDatabase.getInstance(context.getApplicationContext());
        int seedVersion = prefs.getInt(KEY_VERSION, 0);
        boolean needsSeedVersion = seedVersion < CURRENT_SEED_VERSION;
        boolean isDatabaseEmpty = db.userDao().countAll() == 0 || db.commerceDao().countAll() == 0 || db.panierDao().countAll() == 0;
        if (!needsSeedVersion && !isDatabaseEmpty) return;

        db.userDao().upsert(new UserEntity("agadir_merchant_1", "Pure Passion Merchant", "merchant1@agadir.foodsaver", "123456", "MERCHANT", true, "0611111111", "Agadir", "Manager of Pure Passion"));
            db.userDao().upsert(new UserEntity("agadir_merchant_2", "Le Jardin d'Eau Merchant", "merchant2@agadir.foodsaver", "123456", "MERCHANT", true, "0622222222", "Agadir", "Manager of Le Jardin d'Eau"));
            db.userDao().upsert(new UserEntity("agadir_merchant_3", "Daffy Merchant", "merchant3@agadir.foodsaver", "123456", "MERCHANT", true, "0633333333", "Agadir", "Manager of Restaurant Daffy"));
            db.userDao().upsert(new UserEntity("agadir_merchant_4", "O Playa Merchant", "merchant4@agadir.foodsaver", "123456", "MERCHANT", true, "0644444444", "Agadir", "Manager of O Playa"));
            db.userDao().upsert(new UserEntity("agadir_merchant_5", "La Scala Merchant", "merchant5@agadir.foodsaver", "123456", "MERCHANT", true, "0655555555", "Agadir", "Manager of La Scala"));
            db.userDao().upsert(new UserEntity("agadir_merchant_6", "Le Petit Pecheur Merchant", "merchant6@agadir.foodsaver", "123456", "MERCHANT", true, "0666666666", "Agadir", "Manager of Le Petit Pecheur"));
            db.userDao().upsert(new UserEntity("agadir_merchant_7", "Bab Agadir Merchant", "merchant7@agadir.foodsaver", "123456", "MERCHANT", true, "0677777777", "Agadir", "Manager of Bab Agadir"));
            db.userDao().upsert(new UserEntity("agadir_merchant_8", "Sodivias Merchant", "merchant8@agadir.foodsaver", "123456", "MERCHANT", true, "0688888888", "Agadir", "Manager of Sodivias Cafe"));
            db.userDao().upsert(new UserEntity("agadir_merchant_9", "McDonald's Bay Merchant", "merchant9@agadir.foodsaver", "123456", "MERCHANT", true, "0699999999", "Agadir", "Manager of McDonald's Agadir Bay"));
            db.userDao().upsert(new UserEntity("agadir_merchant_10", "KFC Agadir Merchant", "merchant10@agadir.foodsaver", "123456", "MERCHANT", true, "0600000000", "Agadir", "Manager of KFC Agadir"));
            db.userDao().upsert(new UserEntity("agadir_merchant_11", "Le Nil Bleu Merchant", "merchant11@agadir.foodsaver", "123456", "MERCHANT", true, "0610101010", "Agadir", "Manager of Le Nil Bleu"));
            db.userDao().upsert(new UserEntity("agadir_merchant_12", "La Villa Blanche Merchant", "merchant12@agadir.foodsaver", "123456", "MERCHANT", true, "0620202020", "Agadir", "Manager of La Villa Blanche"));
            db.userDao().upsert(new UserEntity("agadir_merchant_13", "Daya Burger Merchant", "merchant13@agadir.foodsaver", "123456", "MERCHANT", true, "0630303030", "Agadir", "Manager of Daya Burger"));
            db.userDao().upsert(new UserEntity("agadir_merchant_14", "KMoon Merchant", "merchant14@agadir.foodsaver", "123456", "MERCHANT", true, "0640404040", "Agadir", "Manager of KMoon"));
            db.userDao().upsert(new UserEntity("agadir_merchant_15", "Mimi La Brochette Merchant", "merchant15@agadir.foodsaver", "123456", "MERCHANT", true, "0650505050", "Agadir", "Manager of Mimi La Brochette"));

            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_1", "Pure Passion", "Seafood and Mediterranean cuisine", "agadir_merchant_1", "Marina Agadir",
                local("commerce_pure_passion"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_2", "Le Jardin d'Eau", "Fine dining and Moroccan fusion", "agadir_merchant_2", "Avenue Hassan II, Agadir",
                local("commerce_le_jardin_deau"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_3", "Restaurant Daffy", "Traditional Moroccan dishes", "agadir_merchant_3", "Talborjt, Agadir",
                local("commerce_daffy"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_4", "O Playa", "Beachfront grill and seafood", "agadir_merchant_4", "Corniche, Agadir",
                local("commerce_o_playa"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_5", "La Scala", "Italian and pizza specialties", "agadir_merchant_5", "Founty, Agadir",
                local("commerce_la_scala"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_6", "Le Petit Pecheur", "Fresh fish and local specialties", "agadir_merchant_6", "Marina, Agadir",
                local("commerce_le_petit_pecheur"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_7", "Bab Agadir", "Modern Moroccan cuisine", "agadir_merchant_7", "Hay Mohammadi, Agadir",
                local("commerce_bab_agadir"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_8", "Sodivias Cafe", "Breakfast and coffee house", "agadir_merchant_8", "Avenue Mohammed V, Agadir",
                local("commerce_sodivias"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_9", "McDonald's Agadir Bay", "Fast food and burgers", "agadir_merchant_9", "Agadir Bay",
                local("commerce_mcdonalds"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_10", "KFC Agadir", "Fried chicken and combos", "agadir_merchant_10", "Boulevard du 20 Aout, Agadir",
                local("commerce_kfc"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_11", "Le Nil Bleu", "Moroccan and Mediterranean dishes", "agadir_merchant_11", "Agadir Bay",
                local("commerce_le_nil_bleu"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_12", "La Villa Blanche", "Fine dining and seafood", "agadir_merchant_12", "Baie des Palmiers, Agadir",
                local("commerce_la_villa_blanche"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_13", "Daya Burger", "Gourmet burger house", "agadir_merchant_13", "Founty, Agadir",
                local("commerce_daya_burger"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_14", "KMoon", "Asian fusion and sushi", "agadir_merchant_14", "Marina, Agadir",
                local("commerce_kmoon"), true
            ));
            db.commerceDao().upsert(new CommerceEntity(
                "agadir_commerce_15", "Mimi La Brochette", "Grill and brochettes", "agadir_merchant_15", "Talborjt, Agadir",
                local("commerce_mimi_brochette"), true
            ));

            db.panierDao().upsert(new PanierEntity("agadir_panier_1", "Seafood Basket", 69.00, 6, "agadir_commerce_1",
                local("panier_seafood_basket")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_2", "Mediterranean Mix", 59.00, 5, "agadir_commerce_1",
                local("panier_mediterranean_mix")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_3", "Fine Dining Surprise", 89.00, 4, "agadir_commerce_2",
                local("panier_fine_dining")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_4", "Chef's Daily Box", 72.00, 4, "agadir_commerce_2",
                local("panier_chefs_daily")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_5", "Moroccan Lunch Pack", 44.00, 8, "agadir_commerce_3",
                local("panier_moroccan_lunch")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_6", "Tagine + Salads", 49.00, 6, "agadir_commerce_3",
                local("panier_tagine_salads")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_7", "Beach Grill Basket", 54.00, 7, "agadir_commerce_4",
                local("panier_beach_grill")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_8", "Seafood Duo Deal", 62.00, 5, "agadir_commerce_4",
                local("panier_seafood_duo")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_9", "Pizza Slice Box", 36.00, 9, "agadir_commerce_5",
                local("panier_pizza_slice")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_10", "Pasta + Pizza Combo", 52.00, 6, "agadir_commerce_5",
                local("panier_pasta_pizza")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_11", "Fish Market Box", 58.00, 6, "agadir_commerce_6",
                local("panier_fish_market")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_12", "Catch of the Day", 63.00, 4, "agadir_commerce_6",
                local("panier_catch_day")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_13", "Moroccan Street Box", 41.00, 8, "agadir_commerce_7",
                local("panier_moroccan_street")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_14", "Couscous Night Pack", 47.00, 7, "agadir_commerce_7",
                local("panier_couscous_night")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_15", "Breakfast Bakery Box", 28.00, 10, "agadir_commerce_8",
                local("panier_breakfast_bakery")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_16", "Coffee + Pastry Duo", 24.00, 12, "agadir_commerce_8",
                local("panier_coffee_pastry")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_17", "Burger Meal Saver", 35.00, 10, "agadir_commerce_9",
                local("panier_burger_meal")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_18", "Family Burger Box", 55.00, 6, "agadir_commerce_9",
                local("panier_family_burger")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_19", "Chicken Bucket Deal", 48.00, 7, "agadir_commerce_10",
                local("panier_chicken_bucket")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_20", "Wrap + Fries Combo", 33.00, 9, "agadir_commerce_10",
                local("panier_wrap_fries")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_21", "Blue Chef Box", 64.00, 6, "agadir_commerce_11",
                local("panier_blue_chef")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_22", "Seafood Deluxe Pack", 78.00, 4, "agadir_commerce_12",
                local("panier_seafood_deluxe")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_23", "Smash Burger Saver", 38.00, 10, "agadir_commerce_13",
                local("panier_smash_burger")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_24", "Sushi Night Box", 62.00, 7, "agadir_commerce_14",
                local("panier_sushi_night")));
            db.panierDao().upsert(new PanierEntity("agadir_panier_25", "Brochette Family Pack", 52.00, 8, "agadir_commerce_15",
                local("panier_brochette_family")));

        db.userDao().upsert(new UserEntity("agadir_client_1", "Hamza Client", "client1@agadir.foodsaver", "123456", "CLIENT", true, "0612345678", "Agadir", "FoodSaver Client"));
        db.userDao().upsert(new UserEntity("agadir_client_2", "Sara Client", "client2@agadir.foodsaver", "123456", "CLIENT", true, "0623456789", "Agadir", "FoodSaver Client"));
        db.userDao().upsert(new UserEntity("agadir_client_3", "Youssef Client", "client3@agadir.foodsaver", "123456", "CLIENT", true, "0634567890", "Agadir", "FoodSaver Client"));
        db.userDao().upsert(new UserEntity("agadir_admin_1", "FoodSaver Admin", "admin@agadir.foodsaver", "123456", "ADMIN", true, "0606060606", "Agadir", "Platform Administrator"));

        prefs.edit().putInt(KEY_VERSION, CURRENT_SEED_VERSION).apply();
    }
}
