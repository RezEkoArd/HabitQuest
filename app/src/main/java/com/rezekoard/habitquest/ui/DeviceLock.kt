package com.rezekoard.habitquest.ui

import android.app.Activity
import android.app.KeyguardManager
import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

/** True when the phone itself has a PIN, pattern, password, or biometric lock to ask for. */
internal fun Context.hasDeviceLock(): Boolean = getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true

/** Opens the phone's own page for its PIN and fingerprint: the first-time choice when it has no lock yet, otherwise the security settings. */
internal fun Context.openDeviceLockSettings() {
    val pages = listOfNotNull(DevicePolicyManager.ACTION_SET_NEW_PASSWORD.takeUnless { hasDeviceLock() }, Settings.ACTION_SECURITY_SETTINGS, Settings.ACTION_SETTINGS)
    for (page in pages) {
        try { return startActivity(Intent(page)) } catch (_: ActivityNotFoundException) { } // Some phones leave a page out.
    }
}

/** Returns a function that asks for the phone's own lock. The app never sees or stores the PIN or fingerprint. */
@Composable
internal fun rememberDeviceUnlock(title: String, onUnlocked: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val unlocked by rememberUpdatedState(onUnlocked)
    val legacy = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { if (it.resultCode == Activity.RESULT_OK) unlocked() }
    val cancellation = remember { CancellationSignal() }
    DisposableEffect(Unit) { onDispose { cancellation.cancel() } }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) promptForLock(context, title, cancellation) { unlocked() }
        else {
            @Suppress("DEPRECATION") // The replacement needs API 30; this one still works on the versions that reach it.
            val intent = context.getSystemService(KeyguardManager::class.java).createConfirmDeviceCredentialIntent(title, null)
            if (intent != null) legacy.launch(intent)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.R)
private fun promptForLock(context: Context, title: String, cancellation: CancellationSignal, onUnlocked: () -> Unit) {
    BiometricPrompt.Builder(context).setTitle(title).setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL).build()
        .authenticate(cancellation, context.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onUnlocked()
        })
}

/** While shown, the recent-apps preview and screenshots of the app stay blank. */
@Composable
internal fun SecureContent() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
}
