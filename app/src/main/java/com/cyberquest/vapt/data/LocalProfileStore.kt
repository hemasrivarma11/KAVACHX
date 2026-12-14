package com.cyberquest.vapt.data

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import java.time.LocalDate
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class LocalProfile(val name: String, val email: String?, val isGuest: Boolean, val key: String)
data class AuthOutcome(val profile: LocalProfile? = null, val error: String? = null)
data class LearningProgress(val xp: Int, val streak: Int, val completedTopics: Set<String>, val lastTopic: String?, val challengeComplete: Boolean)

object LocalProfileStore {
    private const val PREFS = "cyberquest_local"
    private const val CURRENT_EMAIL = "current_email"
    private const val GUEST = "current_guest"
    private const val ROUNDS = 120_000

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun accountKey(email: String) = Base64.encodeToString(email.trim().lowercase().toByteArray(), Base64.NO_WRAP)
    private fun key(profile: LocalProfile, suffix: String) = "${profile.key}_$suffix"

    fun current(context: Context): LocalProfile? {
        val p = prefs(context)
        if (p.getBoolean(GUEST, false)) return LocalProfile("Learner", null, true, "guest")
        val email = p.getString(CURRENT_EMAIL, null) ?: return null
        val name = p.getString("${accountKey(email)}_name", null) ?: return null
        return LocalProfile(name, email, false, accountKey(email))
    }

    fun register(context: Context, name: String, email: String, password: String): AuthOutcome {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return AuthOutcome(error = "Enter your name (at least 2 characters).")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) return AuthOutcome(error = "Enter a valid email address.")
        if (password.length < 8) return AuthOutcome(error = "Use a password with at least 8 characters.")
        val p = prefs(context)
        val id = accountKey(cleanEmail)
        if (p.contains("${id}_hash")) return AuthOutcome(error = "An offline profile already exists for this email. Sign in instead.")
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = derive(password, salt)
        p.edit()
            .putString("${id}_name", cleanName)
            .putString("${id}_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("${id}_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            .putString(CURRENT_EMAIL, cleanEmail)
            .putBoolean(GUEST, false)
            .apply()
        return AuthOutcome(LocalProfile(cleanName, cleanEmail, false, id))
    }

    fun login(context: Context, email: String, password: String): AuthOutcome {
        val cleanEmail = email.trim().lowercase()
        val p = prefs(context)
        val id = accountKey(cleanEmail)
        val saltText = p.getString("${id}_salt", null) ?: return AuthOutcome(error = "No on-device profile found for that email.")
        val savedHash = p.getString("${id}_hash", null) ?: return AuthOutcome(error = "That profile could not be read.")
        val salt = Base64.decode(saltText, Base64.NO_WRAP)
        val expected = Base64.decode(savedHash, Base64.NO_WRAP)
        if (!java.security.MessageDigest.isEqual(expected, derive(password, salt))) return AuthOutcome(error = "That password doesn't match this device's profile.")
        val name = p.getString("${id}_name", "Learner") ?: "Learner"
        p.edit().putString(CURRENT_EMAIL, cleanEmail).putBoolean(GUEST, false).apply()
        return AuthOutcome(LocalProfile(name, cleanEmail, false, id))
    }

    fun guest(context: Context): LocalProfile {
        prefs(context).edit().remove(CURRENT_EMAIL).putBoolean(GUEST, true).apply()
        return LocalProfile("Learner", null, true, "guest")
    }

    fun signOut(context: Context) = prefs(context).edit().remove(CURRENT_EMAIL).putBoolean(GUEST, false).apply()

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ROUNDS, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }

    fun progress(context: Context, profile: LocalProfile): LearningProgress {
        val p = prefs(context)
        val completed = p.getStringSet(key(profile, "completed"), emptySet()).orEmpty().toSet()
        val today = LocalDate.now().toString()
        return LearningProgress(
            xp = p.getInt(key(profile, "xp"), 0),
            streak = p.getInt(key(profile, "streak"), 0),
            completedTopics = completed,
            lastTopic = p.getString(key(profile, "last_topic"), null),
            challengeComplete = p.getString(key(profile, "daily_lesson"), null) == today
        )
    }

    fun touchSession(context: Context, profile: LocalProfile) {
        val p = prefs(context)
        val today = LocalDate.now()
        val last = p.getString(key(profile, "active_day"), null)
        if (last != today.toString()) {
            val streak = if (last == today.minusDays(1).toString()) p.getInt(key(profile, "streak"), 0) + 1 else 1
            p.edit().putInt(key(profile, "streak"), streak).putString(key(profile, "active_day"), today.toString()).apply()
        }
    }

    fun completeLesson(context: Context, profile: LocalProfile, topic: String) {
        val p = prefs(context)
        val doneKey = key(profile, "completed")
        val completed = p.getStringSet(doneKey, emptySet()).orEmpty().toMutableSet()
        val firstCompletion = completed.add(topic)
        val editor = p.edit().putStringSet(doneKey, completed.toSet())
            .putString(key(profile, "last_topic"), topic)
            .putString(key(profile, "daily_lesson"), LocalDate.now().toString())
        if (firstCompletion) editor.putInt(key(profile, "xp"), p.getInt(key(profile, "xp"), 0) + 20)
        editor.apply()
    }

    fun addXp(context: Context, profile: LocalProfile, amount: Int) {
        val p = prefs(context)
        p.edit().putInt(key(profile, "xp"), p.getInt(key(profile, "xp"), 0) + amount).apply()
    }

    fun remembered(context: Context, profile: LocalProfile): Set<String> =
        prefs(context).getStringSet(key(profile, "remembered"), emptySet()).orEmpty().toSet()

    fun markRemembered(context: Context, profile: LocalProfile, topic: String, known: Boolean) {
        val p = prefs(context)
        val setKey = key(profile, "remembered")
        val items = p.getStringSet(setKey, emptySet()).orEmpty().toMutableSet()
        if (known) items.add(topic) else items.remove(topic)
        p.edit().putStringSet(setKey, items.toSet()).apply()
    }
}
