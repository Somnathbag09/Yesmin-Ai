package com.yesmin.ai.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** Returns a function that asks for the microphone permission (if needed) and then runs onGranted. */
@Composable
fun rememberMicRequester(onGranted: () -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) onGranted() else Toast.makeText(ctx, "Microphone permission chahiye", Toast.LENGTH_SHORT).show()
    }
    return remember(ctx, launcher, onGranted) {
        {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) onGranted()
            else launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
