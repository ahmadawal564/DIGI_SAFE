package com.ahmadawalludin.digisafe

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.sync.SyncOutcome
import com.ahmadawalludin.digisafe.databinding.ActivityMainBinding
import com.ahmadawalludin.digisafe.ui.splash.SplashOverlay
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private var splashOverlay: SplashOverlay? = null
    private var isAuthScreen = false
    private var isImeVisible = false
    private val activityScope = MainScope()
    private var lastSyncAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        // Wajib dipanggil sebelum super.onCreate(): memasang splash screen
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Saat keyboard muncul (halaman Login/Daftar), isi halaman naik di atas keyboard
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            // Menu bawah disembunyikan saat keyboard terbuka agar ruang baca tidak sempit
            isImeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            updateBottomBar()
            insets
        }

        setupBottomNavigation()
        setupAuthGate(savedInstanceState)
        setupSplash(splashScreen, savedInstanceState)
    }

    /**
     * Splash hanya tampil saat aplikasi benar-benar dibuka (savedInstanceState == null),
     * bukan saat layar diputar atau berpindah menu.
     */
    private fun setupSplash(splashScreen: SplashScreen, savedInstanceState: Bundle?) {
        if (savedInstanceState != null) return

        // Splash sistem langsung diganti lapisan splash kita yang posisinya sama
        splashScreen.setOnExitAnimationListener { provider -> provider.remove() }
        splashOverlay = SplashOverlay(this).also { it.show() }
    }

    private fun setupBottomNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Menyamakan menu yang tersorot dengan halaman yang sedang tampil
        NavigationUI.setupWithNavController(binding.bottomNav, navController)

        // Berpindah menu dengan transisi halus dan menyimpan keadaan tiap menu
        binding.bottomNav.setOnItemSelectedListener { item ->
            navigateToTab(item.itemId)
        }

        // Menekan menu yang sedang aktif: kembali ke halaman utama menu itu
        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }

    /**
     * Halaman awal grafik navigasi adalah Login. Jika pengguna sudah masuk
     * (sesi tersimpan), langsung lompati ke Beranda. Menu bawah disembunyikan
     * di halaman Login dan Daftar.
     */
    private fun setupAuthGate(savedInstanceState: Bundle?) {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            isAuthScreen = destination.id == R.id.loginFragment ||
                destination.id == R.id.registerFragment
            updateBottomBar()
        }

        val alreadyLoggedIn = SessionManager(this).isLoggedIn
        if (savedInstanceState == null &&
            alreadyLoggedIn &&
            navController.currentDestination?.id == R.id.loginFragment
        ) {
            navController.navigate(R.id.action_login_to_home)
            verifyServerSession()
        }
    }

    /**
     * ZIP 12C: saat aplikasi dibuka dengan sesi server, token dicek ke server di latar belakang.
     * Token hilang atau ditolak server (401, mis. sudah kedaluwarsa 30 hari) -> kembali ke Masuk.
     * Tanpa koneksi, pengguna tetap boleh lanjut (data masih lokal); keputusan sah-tidaknya
     * token tetap ada di server.
     */
    private fun verifyServerSession() {
        val session = SessionManager(this)
        val auth = ApiProvider.get(this).auth
        activityScope.launch {
            val tokenMissing = !auth.hasToken()
            val rejected = !tokenMissing && auth.me().errorOrNull()?.isUnauthorized == true
            if (tokenMissing || rejected) forceLogin(session)
        }
    }

    /** Kembali ke halaman Masuk karena sesi tidak sah lagi. Data di perangkat tidak disentuh. */
    private fun forceLogin(session: SessionManager) {
        if (!session.isLoggedIn) return
        session.logout()
        navController.navigate(R.id.action_global_to_login)
        Snackbar.make(binding.root, R.string.auth_session_expired, Snackbar.LENGTH_LONG).show()
    }

    /**
     * ZIP 12D: setiap aplikasi dibuka / kembali ke depan (paling cepat tiap 60 detik), kirim perubahan
     * progres dan riwayat kuis yang tertunda, lalu gabungkan dengan data server (ZIP 12D/12E). Gagal / offline: diam-diam dicoba lagi
     * lain waktu; progres di perangkat tidak berubah. Token ditolak (401): kembali ke Masuk.
     */
    override fun onStart() {
        super.onStart()
        val session = SessionManager(this)
        val now = System.currentTimeMillis()
        if (!session.isLoggedIn || now - lastSyncAt < SYNC_MIN_INTERVAL_MS) return
        lastSyncAt = now
        val api = ApiProvider.get(this)
        activityScope.launch {
            if (api.syncAll() == SyncOutcome.UNAUTHORIZED) forceLogin(session)
        }
    }

    private companion object {
        const val SYNC_MIN_INTERVAL_MS = 60_000L
    }

    private fun updateBottomBar() {
        val visibility = if (isAuthScreen || isImeVisible) View.GONE else View.VISIBLE
        binding.bottomNav.visibility = visibility
        binding.bottomDivider.visibility = visibility
    }

    /** Dipakai halaman lain (mis. Beranda) untuk berpindah menu bawah dengan benar. */
    fun openTab(destinationId: Int) {
        binding.bottomNav.selectedItemId = destinationId
        // Menu yang tersimpan bisa memulihkan halaman dalam (mis. detail materi):
        // pastikan yang tampil adalah halaman utama menu tersebut.
        navController.popBackStack(destinationId, false)
    }

    private fun navigateToTab(destinationId: Int): Boolean {
        val options = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setRestoreState(true)
            .setPopUpTo(R.id.homeFragment, false, true)
            .setEnterAnim(R.anim.ds_fade_in)
            .setExitAnim(R.anim.ds_fade_out)
            .setPopEnterAnim(R.anim.ds_fade_in)
            .setPopExitAnim(R.anim.ds_fade_out)
            .build()
        return try {
            navController.navigate(destinationId, null, options)
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    override fun onDestroy() {
        splashOverlay?.cancel()
        activityScope.cancel()
        super.onDestroy()
    }
}
