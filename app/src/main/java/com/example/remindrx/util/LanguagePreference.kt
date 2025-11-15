package com.example.remindrx.util

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

object LanguagePreference {
    private const val PREFS_NAME = "RemindRxPrefs"
    private const val KEY_LANGUAGE = "language"

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, "en") ?: "en"
    }

    fun setLanguage(context: Context, language: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language).commit()
    }

    fun getLocale(context: Context): Locale {
        val lang = getLanguage(context)
        return when (lang) {
            "hi" -> Locale.Builder().setLanguage("hi").setRegion("IN").build()
            else -> Locale.ENGLISH
        }
    }
}

