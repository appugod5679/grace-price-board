package com.grace.manager.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Tiny offline store: one JSON array inside SharedPreferences.
 * No database, no network, no background services.
 */
class ItemStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val listType = object : TypeToken<MutableList<Item>>() {}.type

    fun loadItems(): MutableList<Item> {
        val json = prefs.getString(KEY_ITEMS, null)
            ?: return seedItems().also { saveItems(it) }
        return runCatching {
            gson.fromJson<MutableList<Item>>(json, listType) ?: mutableListOf()
        }.getOrElse { mutableListOf() }
    }

    fun saveItems(items: List<Item>) {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply()
    }

    fun savedNightMode(): Int =
        prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    fun saveNightMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME, mode).apply()
    }

    companion object {
        private const val PREFS_NAME = "grace_manager"
        private const val KEY_ITEMS = "price_board_items"
        private const val KEY_THEME = "night_mode"

        val UNITS = listOf("kg", "g", "pc", "ltr", "ml")

        fun seedItems(): MutableList<Item> {
            val rows = listOf(
                Triple("ഉള്ളി", "Onion", 21.0),
                Triple("തക്കാളി", "Tomato", 20.0),
                Triple("കയ്പക്ക", "Bitter Gourd", 40.0),
                Triple("കക്കിരി", "Cucumber", 25.0),
                Triple("കോവക്ക", "Ivy Gourd", 44.0),
                Triple("താലോലി", "Chayote", 60.0),
                Triple("വെണ്ട", "Okra", 50.0),
                Triple("കൊത്തവര", "Cluster Beans", 46.0),
                Triple("പയർ", "Long Beans", 40.0),
                Triple("ബീൻസ്", "Beans", 40.0),
                Triple("മുരിങ്ങ", "Drumstick", 125.0),
                Triple("ക്യാരറ്റ്", "Carrot", 40.0),
                Triple("പച്ചമുളക്", "Green Chilli", 60.0),
                Triple("ഇഞ്ചി", "Ginger", 100.0),
                Triple("വെളുത്തുള്ളി", "Garlic", 16.0),
                Triple("കോസ്", "Cabbage", 30.0),
                Triple("കാപ്സിക്കം", "Capsicum", 60.0),
                Triple("നാരങ്ങ", "Lemon", 110.0),
                Triple("കിഴങ്ങ്", "Potato", 25.0)
            )
            return rows.mapIndexed { index, row ->
                Item(
                    id = "seed-${index + 1}",
                    malayalamName = row.first,
                    englishName = row.second,
                    price = row.third,
                    unit = "kg"
                )
            }.toMutableList()
        }
    }
}
