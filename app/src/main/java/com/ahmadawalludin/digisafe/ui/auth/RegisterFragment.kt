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
import com.ahmadawalludin.digisafe.data.auth.AuthError
import com.ahmadawalludin.digisafe.data.auth.AuthFeedback
import com.ahmadawalludin.digisafe.data.auth.AuthField
import com.ahmadawalludin.digisafe.data.auth.AuthFormMapper
import com.ahmadawalludin.digisafe.data.auth.AuthValidator
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.databinding.FragmentRegisterBinding
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager

    private var viewScope: CoroutineScope? = null
    private var busy = false
    private var cooldownJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        viewScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        binding.inputName.doAfterTextChanged { binding.layoutName.error = null }
        binding.inputEmail.doAfterTextChanged { binding.layoutEmail.error = null }
        binding.inputPassword.doAfterTextChanged {
            binding.layoutPassword.error = null
            binding.layoutConfirm.error = null
        }
        binding.inputConfirm.doAfterTextChanged { binding.layoutConfirm.error = null }

        binding.inputConfirm.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister()
                true
            } else {
                false
            }
        }
        binding.buttonRegister.setOnClickListener { attemptRegister() }
        binding.buttonGoLogin.setOnClickListener { goBackToLogin() }
    }

    private fun attemptRegister() {
        if (busy) return
        val name = binding.inputName.text?.toString().orEmpty().trim()
        val email = binding.inputEmail.text?.toString().orEmpty().trim()
        val password = binding.inputPassword.text?.toString().orEmpty()
        val confirm = binding.inputConfirm.text?.toString().orEmpty()

        val nameError = AuthValidator.validateName(name)
        val emailError = AuthValidator.validateEmail(email)
        val passwordError = AuthValidator.validateNewPassword(password)
        val confirmError = AuthValidator.validateConfirm(password, confirm)

        showError(binding.layoutName, nameError)
        showError(binding.layoutEmail, emailError)
        showError(binding.layoutPassword, passwordError)
        showError(binding.layoutConfirm, confirmError)

        when {
            nameError != null -> binding.inputName.requestFocus()
            emailError != null -> binding.inputEmail.requestFocus()
            passwordError != null -> binding.inputPassword.requestFocus()
            confirmError != null -> binding.inputConfirm.requestFocus()
            else -> submit(name, email, password)
        }
    }

    /** Mengirim pendaftaran ke server. Kata sandi hanya dikirim sekali dan tidak disimpan. */
    private fun submit(name: String, email: String, password: String) {
        hideKeyboard()
        setBusy(true)

        val appContext = requireContext().applicationContext
        val sessionManager = session
        viewScope?.launch {
            val result = withContext(NonCancellable) {
                val r = ApiProvider.get(appContext).auth.register(name, email, password)
                if (r is ApiResult.Success) sessionManager.rememberPendingLoginEmail(email)
                r
            }
            if (_binding == null) return@launch
            when (result) {
                is ApiResult.Success -> goBackToLogin() // lalu halaman Masuk terisi email otomatis
                is ApiResult.Failure -> {
                    setBusy(false)
                    showFailure(AuthFormMapper.forRegister(result.error))
                }
            }
        }
    }

    private fun showFailure(feedback: AuthFeedback) {
        val fields = feedback.fieldMessages
        binding.layoutName.error = fields[AuthField.NAME]
        binding.layoutEmail.error = fields[AuthField.EMAIL]
        binding.layoutPassword.error = fields[AuthField.PASSWORD]
        when {
            fields[AuthField.NAME] != null -> binding.inputName.requestFocus()
            fields[AuthField.EMAIL] != null -> binding.inputEmail.requestFocus()
            fields[AuthField.PASSWORD] != null -> binding.inputPassword.requestFocus()
        }
        if (fields.isEmpty()) {
            Snackbar.make(binding.root, feedback.message, Snackbar.LENGTH_LONG).show()
        }
        feedback.retryAfterSeconds?.let { startCooldown(it) }
    }

    private fun startCooldown(seconds: Int) {
        cooldownJob?.cancel()
        setBusy(true)
        cooldownJob = viewScope?.launch {
            var left = seconds
            while (left > 0 && _binding != null) {
                binding.buttonRegister.text =
                    getString(R.string.login_button_wait, AuthFormMapper.countdownClock(left))
                delay(1000)
                left--
            }
            if (_binding != null) setBusy(false)
        }
    }

    private fun setBusy(value: Boolean) {
        busy = value
        binding.buttonRegister.isEnabled = !value
        binding.buttonGoLogin.isEnabled = !value
        binding.buttonRegister.setText(if (value) R.string.auth_button_processing else R.string.register_button)
    }

    private fun showError(layout: TextInputLayout, error: AuthError?) {
        layout.error = error?.let { getString(it.messageRes()) }
    }

    private fun goBackToLogin() {
        hideKeyboard()
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        cooldownJob?.cancel()
        viewScope?.cancel()
        viewScope = null
        super.onDestroyView()
        _binding = null
    }
}
