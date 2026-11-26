package com.yesmin.ai.android

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class InstalledApp(val label: String, val packageName: String)

@Singleton
class AppLauncher @Inject constructor(@ApplicationContext private val ctx: Context) {

    /** Lists launchable apps. Works with the <queries> LAUNCHER intent declared in the manifest. */
    fun listApps(): List<InstalledApp> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { InstalledApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.packageName != ctx.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun isInstalled(pkg: String): Boolean = ctx.packageManager.getLaunchIntentForPackage(pkg) != null

    fun find(query: String): InstalledApp? {
        val q = norm(query)
        if (q.isEmpty()) return null
        val apps = listApps()
        return apps.firstOrNull { norm(it.label) == q }
            ?: apps.firstOrNull { norm(it.label).startsWith(q) }
            ?: apps.firstOrNull { norm(it.label).contains(q) }
    }

    fun launch(pkg: String): Boolean {
        val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try { ctx.startActivity(i); true } catch (e: ActivityNotFoundException) { false }
    }

    fun openAppInfo(pkg: String) {
        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { ctx.startActivity(i) } catch (_: ActivityNotFoundException) {}
    }

    fun openSystemSettings(): Boolean = start(Intent(Settings.ACTION_SETTINGS))

    fun openCamera(): Boolean = start(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    private fun start(i: Intent): Boolean = try {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); true
    } catch (e: ActivityNotFoundException) { false }

    /** Opens an app by spoken/typed name and returns a message describing what really happened. */
    fun openByName(query: String): String {
        val q = norm(query)
        if (q == "settings" || q == "setting") {
            return if (openSystemSettings()) "Settings khol di." else "Settings nahi khul payi."
        }
        if (q == "camera") {
            return if (openCamera()) "Camera khol diya." else "Camera app nahi mila."
        }
        val app = find(query) ?: return "'$query' naam ka app nahi mila."
        return if (launch(app.packageName)) "${app.label} khol diya." else "${app.label} khul nahi paya."
    }

    private fun norm(s: String) = s.lowercase().filter { it.isLetterOrDigit() }
}
