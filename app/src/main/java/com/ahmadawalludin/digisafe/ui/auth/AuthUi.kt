package com.ahmadawalludin.digisafe.ui.auth

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.auth.AuthError

/** Menerjemahkan jenis kesalahan menjadi teks di strings_auth.xml. */
@StringRes
fun AuthError.messageRes(): Int = when (this) {
    AuthError.EMAIL_EMPTY -> R.string.auth_error_email_empty
    AuthError.EMAIL_INVALID -> R.string.auth_error_email_invalid
    AuthError.PASSWORD_EMPTY -> R.string.auth_error_password_empty
    AuthError.PASSWORD_TOO_SHORT -> R.string.auth_error_password_short
    AuthError.PASSWORD_TOO_LONG -> R.string.auth_error_password_long
    AuthError.PASSWORD_WEAK -> R.string.auth_error_password_weak
    AuthError.NAME_EMPTY -> R.string.auth_error_name_empty
    AuthError.NAME_TOO_SHORT -> R.string.auth_error_name_short
    AuthError.NAME_TOO_LONG -> R.string.auth_error_name_long
    AuthError.CONFIRM_EMPTY -> R.string.auth_error_confirm_empty
    AuthError.CONFIRM_MISMATCH -> R.string.auth_error_confirm_mismatch
}

/** Menutup keyboard. */
fun Fragment.hideKeyboard() {
    val v = view ?: return
    val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    imm?.hideSoftInputFromWindow(v.windowToken, 0)
}
