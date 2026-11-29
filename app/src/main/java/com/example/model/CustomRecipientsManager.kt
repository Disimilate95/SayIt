package com.example.model

import android.content.Context

/**
 * Manages up to 3 custom pinned recipients stored in SharedPreferences ("sayit_custom_recipients").
 */
object CustomRecipientsManager {
    private const val PREFS_NAME = "sayit_custom_recipients"
    private const val KEY_PINNED = "pinned_recipients_list"
    const val MAX_PINNED = 3

    fun getPinnedRecipients(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PINNED, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|||").filter { it.isNotBlank() }
    }

    fun pinRecipient(context: Context, name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val current = getPinnedRecipients(context).toMutableList()
        current.remove(trimmed)
        if (current.size >= MAX_PINNED) {
            // Drop oldest to keep within 3
            current.removeAt(0)
        }
        current.add(trimmed)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PINNED, current.joinToString("|||")).apply()
        return true
    }

    fun unpinRecipient(context: Context, name: String) {
        val current = getPinnedRecipients(context).toMutableList()
        current.remove(name.trim())
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PINNED, current.joinToString("|||")).apply()
    }
}
