package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KeyboardRepository(
    private val context: Context,
    private val userWordDao: UserWordDao,
    private val clipboardDao: ClipboardDao
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("telugu_smart_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<KeyboardPreferences> = _preferences.asStateFlow()

    private val _isAdFree = MutableStateFlow(prefs.getBoolean("is_ad_free_lifetime", false))
    val isAdFree: StateFlow<Boolean> = _isAdFree.asStateFlow()

    private val _proPassExpiryMs = MutableStateFlow(prefs.getLong("pro_pass_expiry_ms", 0L))
    val proPassExpiryMs: StateFlow<Long> = _proPassExpiryMs.asStateFlow()

    val userWords: Flow<List<UserWord>> = userWordDao.getAllUserWords()
    val clipboardSnippets: Flow<List<ClipboardSnippet>> = clipboardDao.getAllSnippets()

    private fun loadPreferences(): KeyboardPreferences {
        val themeName = prefs.getString("theme_type", KeyboardThemeType.MIDNIGHT_SLATE.name)
            ?: KeyboardThemeType.MIDNIGHT_SLATE.name
        val theme = try {
            KeyboardThemeType.valueOf(themeName)
        } catch (_: Exception) {
            KeyboardThemeType.MIDNIGHT_SLATE
        }

        val effectName = prefs.getString("active_effect", KeyboardEffectType.CYBER_CYAN.name)
            ?: KeyboardEffectType.CYBER_CYAN.name
        val effect = try {
            KeyboardEffectType.valueOf(effectName)
        } catch (_: Exception) {
            KeyboardEffectType.CYBER_CYAN
        }

        val soundName = prefs.getString("sound_profile", KeyboardSoundProfile.DEFAULT_CLICK.name)
            ?: KeyboardSoundProfile.DEFAULT_CLICK.name
        val soundProfile = try {
            KeyboardSoundProfile.valueOf(soundName)
        } catch (_: Exception) {
            KeyboardSoundProfile.DEFAULT_CLICK
        }

        val hapticName = prefs.getString("haptic_strength", HapticStrength.MEDIUM.name)
            ?: HapticStrength.MEDIUM.name
        val hapticStrength = try {
            HapticStrength.valueOf(hapticName)
        } catch (_: Exception) {
            HapticStrength.MEDIUM
        }

        val oneHandedName = prefs.getString("one_handed_mode", OneHandedMode.OFF.name)
            ?: OneHandedMode.OFF.name
        val oneHandedMode = try {
            OneHandedMode.valueOf(oneHandedName)
        } catch (_: Exception) {
            OneHandedMode.OFF
        }

        val appLangName = prefs.getString("app_language", AppLanguage.ENGLISH.name)
            ?: AppLanguage.ENGLISH.name
        val appLanguage = try {
            AppLanguage.valueOf(appLangName)
        } catch (_: Exception) {
            AppLanguage.ENGLISH
        }

        val customAccent = if (prefs.contains("custom_accent_color")) {
            prefs.getLong("custom_accent_color", 0L)
        } else {
            null
        }

        return KeyboardPreferences(
            appLanguage = appLanguage,
            themeType = theme,
            activeEffect = effect,
            keyHapticFeedback = prefs.getBoolean("key_haptic", true),
            hapticStrength = hapticStrength,
            keySoundFeedback = prefs.getBoolean("key_sound", false),
            soundProfile = soundProfile,
            keySoundVolume = prefs.getFloat("key_sound_volume", 0.85f),
            keyBorderEnabled = prefs.getBoolean("key_border", true),
            keyCornerRadiusDp = prefs.getInt("key_corner_radius", 8),
            keyboardHeightPercent = prefs.getInt("keyboard_height", 100),
            autoCapitalization = prefs.getBoolean("auto_cap", true),
            doubleSpacePeriod = prefs.getBoolean("double_space_period", true),
            autoTransliterateOnSpace = prefs.getBoolean("auto_transliterate", true),
            showNumberRow = prefs.getBoolean("show_number_row", true),
            showPopupOnKeyPress = prefs.getBoolean("show_popup", true),
            sensitiveFieldProtection = prefs.getBoolean("sensitive_field_protection", true),
            oneHandedMode = oneHandedMode,
            isFloatingKeyboard = prefs.getBoolean("is_floating_keyboard", false),
            glideTypingEnabled = prefs.getBoolean("glide_typing_enabled", true),
            nextWordPredictionEnabled = prefs.getBoolean("next_word_prediction_enabled", true),
            customPhotoPreset = prefs.getString("custom_photo_preset", null),
            customPhotoUri = prefs.getString("custom_photo_uri", null),
            customPhotoDarkness = prefs.getFloat("custom_photo_darkness", 0.50f),
            keyOpacity = prefs.getFloat("key_opacity", 0.90f),
            customAccentColor = customAccent
        )
    }

    fun updatePreferences(newPrefs: KeyboardPreferences) {
        prefs.edit().apply {
            putString("app_language", newPrefs.appLanguage.name)
            putString("theme_type", newPrefs.themeType.name)
            putString("active_effect", newPrefs.activeEffect.name)
            putBoolean("key_haptic", newPrefs.keyHapticFeedback)
            putString("haptic_strength", newPrefs.hapticStrength.name)
            putBoolean("key_sound", newPrefs.keySoundFeedback)
            putString("sound_profile", newPrefs.soundProfile.name)
            putFloat("key_sound_volume", newPrefs.keySoundVolume)
            putBoolean("key_border", newPrefs.keyBorderEnabled)
            putInt("key_corner_radius", newPrefs.keyCornerRadiusDp)
            putInt("keyboard_height", newPrefs.keyboardHeightPercent)
            putBoolean("auto_cap", newPrefs.autoCapitalization)
            putBoolean("double_space_period", newPrefs.doubleSpacePeriod)
            putBoolean("auto_transliterate", newPrefs.autoTransliterateOnSpace)
            putBoolean("show_number_row", newPrefs.showNumberRow)
            putBoolean("show_popup", newPrefs.showPopupOnKeyPress)
            putBoolean("sensitive_field_protection", newPrefs.sensitiveFieldProtection)
            putString("one_handed_mode", newPrefs.oneHandedMode.name)
            putBoolean("is_floating_keyboard", newPrefs.isFloatingKeyboard)
            putBoolean("glide_typing_enabled", newPrefs.glideTypingEnabled)
            putBoolean("next_word_prediction_enabled", newPrefs.nextWordPredictionEnabled)

            if (newPrefs.customPhotoPreset != null) {
                putString("custom_photo_preset", newPrefs.customPhotoPreset)
            } else {
                remove("custom_photo_preset")
            }

            if (newPrefs.customPhotoUri != null) {
                putString("custom_photo_uri", newPrefs.customPhotoUri)
            } else {
                remove("custom_photo_uri")
            }

            putFloat("custom_photo_darkness", newPrefs.customPhotoDarkness)
            putFloat("key_opacity", newPrefs.keyOpacity)

            if (newPrefs.customAccentColor != null) {
                putLong("custom_accent_color", newPrefs.customAccentColor)
            } else {
                remove("custom_accent_color")
            }

            apply()
        }
        _preferences.value = newPrefs
    }

    fun setAdFreePurchased(purchased: Boolean) {
        prefs.edit().putBoolean("is_ad_free_lifetime", purchased).apply()
        _isAdFree.value = purchased
    }

    fun grantTemporaryProPass(durationMs: Long = 48L * 60 * 60 * 1000) {
        val expiry = System.currentTimeMillis() + durationMs
        prefs.edit().putLong("pro_pass_expiry_ms", expiry).apply()
        _proPassExpiryMs.value = expiry
    }

    fun hasActiveProAccess(): Boolean {
        return _isAdFree.value || System.currentTimeMillis() < _proPassExpiryMs.value
    }

    suspend fun clearAllUserWords() {
        userWordDao.clearAll()
    }

    suspend fun insertOrUpdateWord(word: String, phonetic: String) {
        val existing = userWordDao.getWordsForPhonetic(phonetic.lowercase().trim())
        val found = existing.firstOrNull { it.teluguWord == word }
        if (found != null) {
            userWordDao.insertOrUpdate(
                found.copy(
                    frequency = found.frequency + 1,
                    lastUsedTimestamp = System.currentTimeMillis()
                )
            )
        } else {
            userWordDao.insertOrUpdate(
                UserWord(
                    teluguWord = word,
                    englishPhonetic = phonetic.lowercase().trim(),
                    frequency = 1,
                    lastUsedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteWord(word: UserWord) {
        userWordDao.delete(word)
    }

    suspend fun deleteWordById(id: Long) {
        userWordDao.deleteById(id)
    }

    suspend fun addClipboardText(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        // Detect OTP (4-8 digits)
        val isOtp = trimmed.matches(Regex("^[0-9]{4,8}$"))
        // Detect Phone number
        val isPhone = trimmed.matches(Regex("^(\\+91|0)?[6-9]\\d{9}$"))
        val isUrl = trimmed.startsWith("http://") || trimmed.startsWith("https://")

        val detected = when {
            isOtp -> "OTP"
            isPhone -> "PHONE"
            isUrl -> "URL"
            else -> "TEXT"
        }

        clipboardDao.insertSnippet(
            ClipboardSnippet(
                content = trimmed,
                isPinned = false,
                isOtpOrPhone = isOtp || isPhone,
                detectedType = detected,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun togglePinClipboard(snippet: ClipboardSnippet) {
        clipboardDao.updateSnippet(snippet.copy(isPinned = !snippet.isPinned))
    }

    suspend fun deleteClipboardSnippet(snippet: ClipboardSnippet) {
        clipboardDao.deleteSnippet(snippet)
    }

    suspend fun deleteClipboardById(id: Long) {
        clipboardDao.deleteById(id)
    }

    suspend fun clearUnpinnedClipboard() {
        clipboardDao.clearUnpinned()
    }
}
