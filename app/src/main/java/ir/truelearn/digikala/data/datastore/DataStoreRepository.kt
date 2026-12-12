package ir.truelearn.digikala.data.datastore

interface DataStoreRepository {
    suspend fun putString(key: String, value: String)
    suspend fun putStrings(values: Map<String, String?>)
    suspend fun replaceStrings(expected: Map<String, String?>, values: Map<String, String?>): Boolean
    suspend fun getStrings(keys: Set<String>): Map<String, String?>
    suspend fun putInt(key: String, value: Int)
    suspend fun getString(key: String): String?
    suspend fun getInt(key: String): Int?
}