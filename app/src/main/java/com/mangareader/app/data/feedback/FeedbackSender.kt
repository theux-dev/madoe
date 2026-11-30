package com.mangareader.app.data.feedback

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.util.Locale

/** Reúne as informações do aparelho e entrega o feedback ao navegador ou ao app de e-mail do usuário. */
object FeedbackSender {
    fun deviceInfo(context: Context): DeviceInfo {
        val info = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
        return DeviceInfo(
            appVersion = info?.versionName ?: "?",
            versionCode = info?.let { PackageInfoCompat.getLongVersionCode(it) } ?: 0L,
            androidRelease = Build.VERSION.RELEASE,
            sdk = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            locale = Locale.getDefault().toLanguageTag(),
        )
    }

    /** Abre o endereço (a nova issue) no navegador. Devolve `false` se o aparelho não tem navegador. */
    fun openUrl(context: Context, url: String): Boolean =
        start(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))

    /** Abre o app de e-mail com destinatário, assunto e texto prontos. `false` se não houver app de e-mail. */
    fun sendEmail(context: Context, subject: String, body: String): Boolean =
        start(
            context,
            Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // só apps de e-mail respondem a isso
                putExtra(Intent.EXTRA_EMAIL, arrayOf(FeedbackConfig.EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            },
        )

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
