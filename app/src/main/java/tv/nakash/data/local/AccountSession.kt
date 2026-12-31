package tv.nakash.data.local

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tv.nakash.data.profile.ProfileStore
import tv.nakash.data.profile.ProfileSync
import tv.nakash.data.repo.CatalogRepository
import tv.nakash.data.repo.EpgRepository
import tv.nakash.player.PlayerController
import tv.nakash.player.PreviewPlayer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountSession @Inject constructor(
    private val accounts: AccountStore,
    private val profiles: ProfileStore,
    private val sync: ProfileSync,
    private val catalog: CatalogRepository,
    private val epg: EpgRepository,
    private val db: NakashDb,
    private val player: PlayerController,
    private val preview: PreviewPlayer,
    private val http: okhttp3.OkHttpClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _loggingOut = MutableStateFlow(false)
    val loggingOut: StateFlow<Boolean> = _loggingOut
    val error = MutableStateFlow<String?>(null)
    private var initialSync: Job? = null

    fun signIn(account: Account) {
        accounts.save(account)
        initialSync?.cancel()
        // Login's ViewModel is discarded after authentication; the first catalog load must outlive it.
        initialSync = scope.launch {
            runCatching { catalog.syncLive() }
            runCatching { catalog.syncVod() }
            runCatching { catalog.syncSeries() }
            runCatching { epg.syncXmltv() }
        }
    }

    fun logout() {
        if (_loggingOut.value) return
        _loggingOut.value = true
        error.value = null
        // The authenticated UI and its ViewModels go away before cleanup finishes.
        scope.launch {
            try {
                player.stop()
                preview.stop()
                initialSync?.cancel()
                withContext(Dispatchers.IO) {
                    sync.clearAccount {
                        // A catalog or guide download can take minutes on a weak box: drop it instead of waiting for it.
                        // Repeated, because a running sync goes on to its next request. Profile sync already finished here.
                        val drop = scope.launch(Dispatchers.IO) { while (isActive) { http.dispatcher.cancelAll(); epg.cancelDownload(); delay(250) } }
                        try { catalog.withSyncPaused {
                            epg.withSyncPaused {
                                drop.cancel()
                                db.clearAllTables()
                                profiles.clearAll()
                                accounts.clear()
                            }
                        } } finally { drop.cancel() }
                    }
                }
            } catch (_: Exception) {
                error.value = "לא הצלחנו להתנתק. נסה שוב."
            } finally {
                _loggingOut.value = false
            }
        }
    }
}
