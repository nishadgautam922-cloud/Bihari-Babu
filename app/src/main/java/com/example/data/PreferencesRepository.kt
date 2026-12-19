package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bihari_babu_prefs")

data class UserPreferences(
    val dialect: BihariDialect = BihariDialect.BHOJPURI,
    val scriptStyle: ScriptStyle = ScriptStyle.HINGLISH,
    val autoSpeak: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DIALECT = stringPreferencesKey("dialect")
        val SCRIPT_STYLE = stringPreferencesKey("script_style")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val dialect = prefs[Keys.DIALECT]?.let { name ->
            BihariDialect.entries.firstOrNull { it.name == name }
        } ?: BihariDialect.BHOJPURI

        val script = prefs[Keys.SCRIPT_STYLE]?.let { name ->
            ScriptStyle.entries.firstOrNull { it.name == name }
        } ?: ScriptStyle.HINGLISH

        val autoSpeak = prefs[Keys.AUTO_SPEAK] ?: false
        UserPreferences(dialect = dialect, scriptStyle = script, autoSpeak = autoSpeak)
    }

    suspend fun setDialect(dialect: BihariDialect) {
        context.dataStore.edit { it[Keys.DIALECT] = dialect.name }
    }

    suspend fun setScriptStyle(scriptStyle: ScriptStyle) {
        context.dataStore.edit { it[Keys.SCRIPT_STYLE] = scriptStyle.name }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }
}
