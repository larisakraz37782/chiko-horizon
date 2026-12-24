package com.pOiUyTr.aSwDeFr.data.local

import android.content.Context
import android.content.SharedPreferences

class ChikoPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "chiko_horizon_progress"
        const val KEY_BEST_SCORE = "best_score_route_"
        const val KEY_BEST_MARKS = "best_marks_route_"
        const val KEY_UNLOCKED = "unlocked_routes"
        const val KEY_SELECTED = "selected_route"
        const val KEY_TUTORIAL = "tutorial_seen"
        const val KEY_RUN_INDEX = "run_index"
    }
}
