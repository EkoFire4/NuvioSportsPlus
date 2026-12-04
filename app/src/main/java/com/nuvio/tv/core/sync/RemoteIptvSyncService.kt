package com.nuvio.tv.core.sync

import com.nuvio.tv.core.auth.AuthManager
import com.nuvio.tv.domain.model.AuthState
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

// Deliberately not a data class: avoid generated toString exposing credentials.
@Serializable
class RemoteIptvSource(
    val id: String,
    val name: String,
    val kind: String,
    val endpoint: String,
    val username: String? = null,
    val password: String? = null,
    val mac: String? = null,
    @SerialName("epg_url") val epgUrl: String? = null,
    val enabled: Boolean = true,
    @SerialName("sort_order") val sortOrder: Int = 0
)

@Singleton
class RemoteIptvSyncService @Inject constructor(
    private val postgrest: Postgrest,
    private val authManager: AuthManager
) {
    // Read-only foundation. No automatic import, local mutation or credential logging.
    suspend fun pull(): Result<List<RemoteIptvSource>> = withContext(Dispatchers.IO) {
        val owner = (authManager.authState.value as? AuthState.FullAccount)?.userId
            ?: return@withContext Result.failure(IllegalStateException("Sign in first"))
        fun checkOwner() {
            if ((authManager.authState.value as? AuthState.FullAccount)?.userId != owner)
                throw CancellationException("IPTV sync account changed")
        }
        suspend fun read(): List<RemoteIptvSource> {
            checkOwner()
            return postgrest.from("sportsplus_iptv_sources")
                .select { filter { eq("user_id", owner) } }
                .decodeList<RemoteIptvSource>()
        }
        try {
            val rows = try { read() } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                if (!authManager.refreshSessionIfJwtExpired(e)) throw e
                read()
            }
            checkOwner()
            Result.success(rows.sortedWith(compareBy<RemoteIptvSource> { it.sortOrder }.thenBy { it.id }))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Remote IPTV configuration unavailable"))
        }
    }
}
