package com.shifthealth.app.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.shifthealth.app.R
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ShortcutType
import java.io.File

sealed interface ShortcutLaunchOutcome {
    data object Launched : ShortcutLaunchOutcome
    data class PdfNotSelectedYet(val item: ShortcutItem) : ShortcutLaunchOutcome
    data class PdfMissingOrRevoked(val item: ShortcutItem) : ShortcutLaunchOutcome
    data class AppNotInstalled(val item: ShortcutItem) : ShortcutLaunchOutcome
    data class Failed(val message: String) : ShortcutLaunchOutcome
}

object ShortcutLauncher {

    private const val CHROME_PACKAGE = "com.android.chrome"
    private const val GEMINI_PACKAGE = "com.google.android.apps.bard"
    private const val GEMINI_WEB_URL = "https://gemini.google.com"

    fun openShortcut(context: Context, item: ShortcutItem): ShortcutLaunchOutcome {
        return when (item.type) {
            ShortcutType.APP -> openApp(context, item)
            ShortcutType.CHROME_URL -> openUrlInChromePreferred(context, item.targetValue)
            ShortcutType.LOCAL_PDF -> openPdf(context, item)
        }
    }

    private fun openApp(context: Context, item: ShortcutItem): ShortcutLaunchOutcome {
        val pkg = item.targetValue.trim()
        if (pkg.isBlank()) {
            return ShortcutLaunchOutcome.AppNotInstalled(item)
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return runCatching {
                context.startActivity(launchIntent)
                ShortcutLaunchOutcome.Launched
            }.getOrElse { err ->
                ShortcutLaunchOutcome.Failed(
                    err.localizedMessage ?: context.getString(R.string.shortcut_err_cannot_open_app)
                )
            }
        }
        // Smart fallback for Gemini: open gemini.google.com in Chrome
        if (pkg.equals(GEMINI_PACKAGE, ignoreCase = true)) {
            return openUrlInChromePreferred(context, GEMINI_WEB_URL)
        }
        return ShortcutLaunchOutcome.AppNotInstalled(item)
    }

    fun openUrlInChromePreferred(context: Context, rawUrl: String): ShortcutLaunchOutcome {
        val cleaned = rawUrl.trim()
        if (cleaned.isBlank()) {
            return ShortcutLaunchOutcome.Failed(context.getString(R.string.shortcut_err_empty_url))
        }
        val normalized = if (cleaned.startsWith("http://", ignoreCase = true) ||
            cleaned.startsWith("https://", ignoreCase = true)
        ) {
            cleaned
        } else {
            "https://$cleaned"
        }
        val uri = Uri.parse(normalized)

        // Prefer Google Chrome explicitly
        val chromeIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(CHROME_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(chromeIntent) }.isSuccess) {
            return ShortcutLaunchOutcome.Launched
        }

        // Fallback to default browser only if Chrome is unavailable
        val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(fallbackIntent)
            ShortcutLaunchOutcome.Launched
        }.getOrElse { err ->
            ShortcutLaunchOutcome.Failed(
                err.localizedMessage ?: context.getString(R.string.shortcut_err_no_browser)
            )
        }
    }

    private fun openPdf(context: Context, item: ShortcutItem): ShortcutLaunchOutcome {
        // 0. If PDF has never been attached yet, immediately open OpenDocument picker in 1 tap!
        if (item.targetValue.isBlank() && item.copiedInternalPath.isBlank()) {
            return ShortcutLaunchOutcome.PdfNotSelectedYet(item)
        }

        // 1. Prefer safe internal copy via FileProvider if user enabled it
        if (item.copiedInternalPath.isNotBlank()) {
            val internalFile = File(item.copiedInternalPath)
            if (internalFile.exists() && internalFile.canRead()) {
                val providerUri = runCatching {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        internalFile
                    )
                }.getOrNull()
                if (providerUri != null) {
                    return launchPdfUri(context, providerUri)
                }
            }
        }

        // 2. Otherwise open persistable document Uri cleanly without crashing
        val uriStr = item.targetValue.trim()
        if (uriStr.isBlank()) {
            return ShortcutLaunchOutcome.PdfMissingOrRevoked(item)
        }

        val uri = runCatching { Uri.parse(uriStr) }.getOrNull()
            ?: return ShortcutLaunchOutcome.PdfMissingOrRevoked(item)

        val readable = runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
        }.getOrDefault(false)

        if (!readable) {
            return ShortcutLaunchOutcome.PdfMissingOrRevoked(item)
        }

        return launchPdfUri(context, uri)
    }

    private fun launchPdfUri(context: Context, uri: Uri): ShortcutLaunchOutcome {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            ShortcutLaunchOutcome.Launched
        }.getOrElse { err ->
            ShortcutLaunchOutcome.Failed(
                err.localizedMessage ?: context.getString(R.string.shortcut_err_no_pdf_reader)
            )
        }
    }

    fun takePersistablePdfPermission(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    fun copyPdfToInternalSafeStorage(context: Context, uri: Uri, shortcutId: String): String? {
        return runCatching {
            val dir = File(context.filesDir, "pdfs")
            if (!dir.exists()) dir.mkdirs()
            val safeName = shortcutId.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".pdf"
            val dest = File(dir, safeName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            dest.absolutePath
        }.getOrNull()
    }

    fun deleteInternalPdfCopy(path: String) {
        if (path.isBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }

    fun queryInstalledLaunchableApps(context: Context): List<Pair<String, String>> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }
        return resolveList
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
                label to pkg
            }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }
    }
}
