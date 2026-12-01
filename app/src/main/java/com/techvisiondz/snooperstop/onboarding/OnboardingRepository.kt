package com.techvisiondz.snooperstop.onboarding

import android.content.Context
import android.content.SharedPreferences

class OnboardingRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("snooperstop_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "is_onboarding_completed"
    }

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }
}
