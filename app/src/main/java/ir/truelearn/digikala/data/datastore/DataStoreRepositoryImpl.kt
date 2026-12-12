package ir.truelearn.digikala.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.truelearn.digikala.util.AES
import ir.truelearn.digikala.util.Constants
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore: DataStore<Preferences> by
    preferencesDataStore(name = Constants.DATASTORE_NAME)

class DataStoreRepositoryImpl internal constructor(
    private val store: DataStore<Preferences>,
    private val key: String,
    private val iv: String,
) : DataStoreRepository {
    constructor(context: Context) : this(context.sessionDataStore, Constants.KEY, Constants.IV)

    override suspend fun putString(key: String, value: String) = putStrings(mapOf(key to value))

    override suspend fun putStrings(values: Map<String, String?>) {
        replaceStrings(emptyMap(), values)
    }

    override suspend fun replaceStrings(
        expected: Map<String, String?>,
        values: Map<String, String?>,
    ): Boolean {
        var changed = false
        store.edit { preferences ->
            val matches = expected.all { (name, value) ->
                preferences[stringPreferencesKey(name)]?.let { AES.decryptAES(it, key, iv) } == value
            }
            if (!matches) return@edit
            for ((name, value) in values) {
                val preference = stringPreferencesKey(name)
                if (value == null) preferences.remove(preference)
                else preferences[preference] = AES.encryptAES(value, key, iv)
            }
            changed = true
        }
        return changed
    }

    override suspend fun getString(key: String): String? = getStrings(setOf(key))[key]

    override suspend fun getStrings(keys: Set<String>): Map<String, String?> = readSafely {
        val preferences = store.data.first()
        keys.associateWith { name ->
            preferences[stringPreferencesKey(name)]?.let { AES.decryptAES(it, key, iv) }
        }
    }.orEmpty()

    override suspend fun putInt(key: String, value: Int) {
        store.edit { it[intPreferencesKey(key)] = value }
    }

    override suspend fun getInt(key: String): Int? =
        readSafely { store.data.first()[intPreferencesKey(key)] }

    private suspend fun <T> readSafely(read: suspend () -> T): T? = try {
        read()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
