package com.yesmin.ai.android

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Opens YouTube search results via official URLs. It does not control playback. */
@Singleton
class YouTubeLauncher @Inject constructor(@ApplicationContext private val ctx: Context) {

    fun search(query: String): String {
        val q = query.trim()
        if (q.isEmpty()) return "Kya search karna hai?"
        val uri = Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(q))
        val base = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val inApp = Intent(base).setPackage("com.google.android.youtube")
        return try {
            ctx.startActivity(inApp)
            "YouTube par '$q' search khol diya. Video tum khud select karke chala sakte ho."
        } catch (e: ActivityNotFoundException) {
            try {
                ctx.startActivity(base)
                "Browser me YouTube par '$q' search khol diya."
            } catch (e2: ActivityNotFoundException) {
                "YouTube ya browser nahi mila."
            }
        }
    }

    fun openMusicApp(): String {
        val i = ctx.packageManager.getLaunchIntentForPackage("com.google.android.apps.youtube.music")
            ?: return "YouTube Music installed nahi hai."
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try { ctx.startActivity(i); "YouTube Music khol diya." } catch (e: ActivityNotFoundException) { "YouTube Music nahi khul paya." }
    }
}
