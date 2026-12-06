package org.pam_tema13_rencana_wisata_lampung.project

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.pam_tema13_rencana_wisata_lampung.project.database.initializeDatabase
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiConfiguration
import org.pam_tema13_rencana_wisata_lampung.project.platform.handleLocationPermissionResult
import org.pam_tema13_rencana_wisata_lampung.project.platform.registerPlatformActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initializeDatabase(applicationContext)
        registerPlatformActivity(this)
        GeminiConfiguration.apiKey = BuildConfig.GEMINI_API_KEY

        setContent {
            App()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        handleLocationPermissionResult(
            requestCode = requestCode,
            granted = grantResults.any { it == PackageManager.PERMISSION_GRANTED },
        )
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
