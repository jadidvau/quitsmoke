package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import kotlin.math.abs

object FormatUtils {
    fun formatBdt(amount: Double, showDecimals: Boolean = false): String {
        val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
        val sign = if (safe < 0) "-" else ""
        val absVal = abs(safe)
        val formatted = if (showDecimals) {
            String.format(Locale.US, "%,.2f", absVal)
        } else {
            String.format(Locale.US, "%,.0f", absVal)
        }
        return "${sign}৳$formatted"
    }

    fun formatBdtCompact(amount: Double): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1000.0 -> {
                val k = absVal / 1000.0
                if (k == k.toLong().toDouble()) "৳${k.toLong()}k"
                else String.format(Locale.US, "৳%.1fk", k)
            }
            else -> String.format(Locale.US, "৳%.0f", absVal)
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) String.format(Locale.US, "%.1f MB", mb)
        else String.format(Locale.US, "%.0f KB", kb)
    }

    fun formatDurationRemaining(millis: Long, isBengali: Boolean): String {
        if (millis <= 0L) return ""
        val totalSeconds = millis / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val mins = (totalSeconds % 3_600L) / 60L
        return when {
            days > 0 -> if (isBengali) "${days}দি ${hours}ঘ" else "${days}d ${hours}h"
            hours > 0 -> if (isBengali) "${hours}ঘ ${mins}মি" else "${hours}h ${mins}m"
            else -> if (isBengali) "${mins.coerceAtLeast(1)}মি" else "${mins.coerceAtLeast(1)}m"
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        val uri = Uri.parse(url)
        try {
            val customTabs = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabs.launchUrl(context, uri)
        } catch (_: Exception) {
            runCatching {
                val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}
