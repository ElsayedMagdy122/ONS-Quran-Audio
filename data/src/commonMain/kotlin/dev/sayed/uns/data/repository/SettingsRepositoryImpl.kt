package dev.sayed.uns.data.repository

import dev.sayed.uns.billing.DonationPromptAction
import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SettingsRepositoryImpl(
    private val preferencesManager: PreferencesManager
) : SettingsRepository {

    companion object {
        private const val DAY_IN_MILLIS = 24L * 60L * 60L * 1000L
        private const val NEW_USER_GRACE_PERIOD_MILLIS = 3L * DAY_IN_MILLIS // 3 days grace
        private const val NEW_USER_MIN_LAUNCHES = 2                         // At least 2 launches
        private const val COOL_DOWN_NOT_NOW_MILLIS = 20L * DAY_IN_MILLIS     // 20 days if not now
        private const val COOL_DOWN_LATER_MILLIS = 4L * DAY_IN_MILLIS        // 4 days if later
    }

    override val languageFlow: Flow<String> = preferencesManager.languageFlow
    override val themeFlow: Flow<String> = preferencesManager.themeFlow
    override val isGuestFlow: Flow<Boolean> = preferencesManager.isGuestFlow
    override val lastDonationPromptTimeFlow: Flow<Long> = preferencesManager.lastDonationPromptTimeFlow
    override val hasDonatedFlow: Flow<Boolean> = preferencesManager.hasDonatedFlow

    override suspend fun setLanguage(language: String) {
        preferencesManager.setLanguage(language)
    }

    override suspend fun setTheme(theme: String) {
        preferencesManager.setTheme(theme)
    }

    override suspend fun setGuestState(isGuest: Boolean) {
        preferencesManager.setGuestState(isGuest)
    }

    override suspend fun setLastDonationPromptTime(timeMs: Long) {
        preferencesManager.setLastDonationPromptTime(timeMs)
    }

    override suspend fun recordAppLaunch(currentTimeMs: Long) {
        preferencesManager.recordAppLaunch(currentTimeMs)
    }

    override suspend fun shouldShowDonationPrompt(currentTimeMs: Long): Boolean {
        // 1. If user already donated, never prompt automatically
        val hasDonated = preferencesManager.hasDonatedFlow.first()
        if (hasDonated) return false

        val firstLaunchTime = preferencesManager.getFirstLaunchTime()
        val launchCount = preferencesManager.getAppLaunchCount()

        // 2. New user protection (Grace period: at least 3 days + at least 2 launches)
        if (firstLaunchTime == 0L || (currentTimeMs - firstLaunchTime) < NEW_USER_GRACE_PERIOD_MILLIS || launchCount < NEW_USER_MIN_LAUNCHES) {
            return false
        }

        // 3. Check next prompt schedule
        val nextPromptTime = preferencesManager.getNextDonationPromptTime()
        if (nextPromptTime == 0L) {
            val lastTime = preferencesManager.lastDonationPromptTimeFlow.first()
            if (lastTime == 0L) {
                return true
            } else {
                return (currentTimeMs - lastTime) >= COOL_DOWN_LATER_MILLIS
            }
        }

        return currentTimeMs >= nextPromptTime
    }

    override suspend fun onDonationPromptAction(action: DonationPromptAction, currentTimeMs: Long) {
        preferencesManager.setLastDonationPromptTime(currentTimeMs)
        when (action) {
            DonationPromptAction.DONATED -> {
                preferencesManager.setHasDonated(true)
                preferencesManager.setNextDonationPromptTime(Long.MAX_VALUE)
            }
            DonationPromptAction.NOT_NOW -> {
                preferencesManager.setNextDonationPromptTime(currentTimeMs + COOL_DOWN_NOT_NOW_MILLIS)
            }
            DonationPromptAction.LATER -> {
                preferencesManager.setNextDonationPromptTime(currentTimeMs + COOL_DOWN_LATER_MILLIS)
            }
            DonationPromptAction.DISMISSED -> {
                val randomDays = (2..4).random()
                preferencesManager.setNextDonationPromptTime(currentTimeMs + (randomDays * DAY_IN_MILLIS))
            }
        }
    }

    override suspend fun setHasDonated(hasDonated: Boolean) {
        preferencesManager.setHasDonated(hasDonated)
    }
}
