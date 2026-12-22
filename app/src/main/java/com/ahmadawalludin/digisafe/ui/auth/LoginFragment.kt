package com.ahmadawalludin.digisafe.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.auth.AuthFeedback
import com.ahmadawalludin.digisafe.data.auth.AuthField
import com.ahmadawalludin.digisafe.data.auth.AuthFormMapper
import com.ahmadawalludin.digisafe.data.auth.AuthValidator
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.databinding.FragmentLoginBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager

    // Scope milik tampilan: dibatalkan saat layar ditutup (tidak memakai lifecycleScope agar
    // tidak menambah ketergantungan baru).
    private var viewScope: CoroutineScope? = null
    private var busy = false
    private var cooldownJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        viewScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        // Layar diputar saat proses masuk berjalan dan ternyata sudah berhasil: lanjut ke Beranda.
        // (Saat aplikasi baru dibuka, perpindahan ini dilakukan MainActivity.)
        if (savedInstanceState != null && session.isLoggedIn) {
            findNavController().navigate(R.id.action_login_to_home)
            return
        }

        binding.inputEmail.doAfterTextChanged { binding.layoutEmail.error = null }
        binding.inputPassword.doAfterTextChanged { binding.layoutPassword.error = null }

        binding.inputPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }
        binding.buttonLogin.setOnClickListener { attemptLogin() }
        binding.buttonGoRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        // Setelah registrasi berhasil di server: isi email otomatis dan beri kabar singkat
        val pendingEmail = session.consumePendingLoginEmail()
        if (pendingEmail != null) {
            binding.inputEmail.setText(pendingEmail)
            binding.inputPassword.requestFocus()
            Snackbar.make(binding.root, R.string.login_registered_info, Snackbar.LENGTH_LONG).show()
        } else if (session.hasLegacyDemoSession) {
            // Sesi demo lama tidak dianggap akun server. Hanya status masuk yang dibersihkan;
            // data belajar, kuis, dan simulasi di perangkat tetap utuh.
            session.logout()
            Snackbar.make(binding.root, R.string.login_legacy_demo_info, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun attemptLogin() {
        if (busy) return
        val email = binding.inputEmail.text?.toString().orEmpty().trim()
        val password = binding.inputPassword.text?.toString().orEmpty()

        val emailError = AuthValidator.validateEmail(email)
        val passwordError = AuthValidator.validateLoginPassword(password)

        binding.layoutEmail.error = emailError?.let { getString(it.messageRes()) }
        binding.layoutPassword.error = passwordError?.let { getString(it.messageRes()) }

        if (emailError != null) {
            binding.inputEmail.requestFocus()
            return
        }
        if (passwordError != null) {
            binding.inputPassword.requestFocus()
            return
        }

        hideKeyboard()
        setBusy(true)

        val appContext = requireContext().applicationContext
        val sessionManager = session
        viewScope?.launch {
            // NonCancellable: bila layar ditutup di tengah proses, token (DataStore) dan sesi tetap
            // tersimpan bersama-sama, tidak setengah-setengah.
            val result = withContext(NonCancellable) {
                val r = ApiProvider.get(appContext).auth.login(email, password)
                val data = r.getOrNull()
                if (data != null) {
                    sessionManager.loginFromServer(
                        name = data.user.name,
                        email = data.user.email.ifBlank { email }
                    )
                }
                r
            }
            if (_binding == null) return@launch
            when (result) {
                is ApiResult.Success -> {
                    // ZIP 12D/12E: pulihkan progres materi dan riwayat kuis akun ini dari server sebelum Beranda tampil.
                    // Maksimal menunggu 6 detik; jika lebih lama / gagal, sinkronisasi lanjut di
                    // latar belakang dan aplikasi tetap berjalan dengan progres di perangkat.
                    val api = ApiProvider.get(appContext)
                    val syncJob = api.appScope.async { api.syncAll() }
                    withTimeoutOrNull(RESTORE_WAIT_MS) { syncJob.await() }
                    if (_binding == null) return@launch
                    findNavController().navigate(R.id.action_login_to_home)
                }
                is ApiResult.Failure -> {
                    setBusy(false)
                    showFailure(AuthFormMapper.forLogin(result.error))
                }
            }
        }
    }

    private fun showFailure(feedback: AuthFeedback) {
        val fieldMessage = feedback.fieldMessages[AuthField.PASSWORD]
        val emailMessage = feedback.fieldMessages[AuthField.EMAIL]
        binding.layoutEmail.error = emailMessage
        binding.layoutPassword.error = fieldMessage
        when {
            emailMessage != null -> binding.inputEmail.requestFocus()
            fieldMessage != null -> binding.inputPassword.requestFocus()
        }
        if (fieldMessage == null && emailMessage == null) {
            Snackbar.make(binding.root, feedback.message, Snackbar.LENGTH_LONG).show()
        }
        feedback.retryAfterSeconds?.let { startCooldown(it) }
    }

    /** Menonaktifkan tombol selama masa tunggu dari server, dengan hitung mundur. */
    private fun startCooldown(seconds: Int) {
        cooldownJob?.cancel()
        setBusy(true)
        cooldownJob = viewScope?.launch {
            var left = seconds
            while (left > 0 && _binding != null) {
                binding.buttonLogin.text =
                    getString(R.string.login_button_wait, AuthFormMapper.countdownClock(left))
                delay(1000)
                left--
            }
            if (_binding != null) setBusy(false)
        }
    }

    private fun setBusy(value: Boolean) {
        busy = value
        binding.buttonLogin.isEnabled = !value
        binding.buttonGoRegister.isEnabled = !value
        binding.buttonLogin.setText(if (value) R.string.auth_button_processing else R.string.login_button)
    }

    private companion object {
        const val RESTORE_WAIT_MS = 6000L
    }

    override fun onDestroyView() {
        cooldownJob?.cancel()
        viewScope?.cancel()
        viewScope = null
        super.onDestroyView()
        _binding = null
    }
}
