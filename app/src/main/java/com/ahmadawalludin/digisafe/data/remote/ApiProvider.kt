package com.ahmadawalludin.digisafe.data.remote

import android.content.Context
import com.ahmadawalludin.digisafe.data.repository.AccountDataRepository
import com.ahmadawalludin.digisafe.data.repository.AuthRepository
import com.ahmadawalludin.digisafe.data.repository.HealthRepository
import com.ahmadawalludin.digisafe.data.sync.ProgressSyncer
import com.ahmadawalludin.digisafe.data.sync.QuizSyncer
import com.ahmadawalludin.digisafe.data.sync.SimulationSyncer
import com.ahmadawalludin.digisafe.data.sync.SyncOutcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Tempat tunggal untuk mengambil repository. Dibuat sekali per aplikasi.
 * Contoh pemakaian (dari Fragment, di dalam lifecycleScope.launch):
 *     val result = ApiProvider.get(requireContext()).health.checkApi()
 */
class ApiProvider private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val service: ApiService = ApiClient.createService(appContext)

    /**
     * Scope tingkat aplikasi untuk pekerjaan yang tidak boleh ikut batal saat layar ditutup,
     * mis. memanggil logout ke server setelah pengguna sudah pindah ke halaman Masuk.
     */
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val tokenStore: TokenStore = TokenStore(appContext)
    val health: HealthRepository = HealthRepository(service)
    val auth: AuthRepository = AuthRepository(service, tokenStore)
    val accountData: AccountDataRepository = AccountDataRepository(service, tokenStore)

    /** ZIP 12D: sinkronisasi progres materi (antrean + penggabungan dengan server). */
    val progressSync: ProgressSyncer = ProgressSyncer(appContext, accountData)

    /** ZIP 12E: sinkronisasi riwayat kuis (antrean ber-UUID + pemulihan dari server). */
    val quizSync: QuizSyncer = QuizSyncer(appContext, accountData)

    /** ZIP 12F: sinkronisasi riwayat simulasi (antrean ber-UUID + pemulihan dari server). */
    val simulationSync: SimulationSyncer = SimulationSyncer(appContext, accountData)

    /**
     * Menjalankan semua sinkronisasi (progres materi, riwayat kuis, riwayat simulasi). Hasil: UNAUTHORIZED bila
     * salah satunya ditolak token; selain itu hasil pertama yang bukan DONE; DONE bila semuanya berhasil.
     */
    suspend fun syncAll(): SyncOutcome {
        val outcomes = listOf(progressSync.sync(), quizSync.sync(), simulationSync.sync())
        return when {
            outcomes.any { it == SyncOutcome.UNAUTHORIZED } -> SyncOutcome.UNAUTHORIZED
            else -> outcomes.firstOrNull { it != SyncOutcome.DONE } ?: SyncOutcome.DONE
        }
    }

    companion object {
        @Volatile
        private var instance: ApiProvider? = null

        fun get(context: Context): ApiProvider =
            instance ?: synchronized(this) {
                instance ?: ApiProvider(context).also { instance = it }
            }
    }
}
