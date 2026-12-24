package com.igurus.tiffin.repos

import android.content.Context
import androidx.annotation.RawRes
import com.igurus.tiffin.R
import com.igurus.tiffin.models.Kitchen
import com.igurus.tiffin.models.KitchensResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Data source contract for loading available tiffin kitchens.
 */
interface KitchenRepository {
    suspend fun getKitchens(): Result<List<Kitchen>>

    suspend fun getKitchenById(id: String): Result<Kitchen> =
        getKitchens().mapCatching { kitchens ->
            kitchens.firstOrNull { it.id == id }
                ?: throw NoSuchElementException("Kitchen not found for id: $id")
        }
}

/**
 * Loads kitchen and weekly menu data from a bundled raw JSON resource
 * and encapsulates the result in [Result].
 */
class LocalKitchenRepository(
    private val context: Context,
    private val json: Json = DefaultJson,
    @param:RawRes private val rawResId: Int = R.raw.kitchens,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : KitchenRepository {

    override suspend fun getKitchens(): Result<List<Kitchen>> = withContext(ioDispatcher) {
        try {
            val rawJson = context.resources
                .openRawResource(rawResId)
                .bufferedReader()
                .use { it.readText() }
            val response = json.decodeFromString<KitchensResponse>(rawJson)
            Result.success(response.kitchens)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        val DefaultJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}
