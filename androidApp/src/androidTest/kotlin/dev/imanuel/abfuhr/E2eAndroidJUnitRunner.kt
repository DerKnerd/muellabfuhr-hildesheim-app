package dev.imanuel.abfuhr

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.content.edit
import androidx.test.runner.AndroidJUnitRunner

class E2eAndroidJUnitRunner : AndroidJUnitRunner() {
    private val locationPermissions = listOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    private var originalFirstSync: Pair<Boolean, Boolean>? = null
    private val originalLocationPermissions = mutableMapOf<String, Boolean>()

    override fun onStart() {
        val context = targetContext
        val preferences = context.getSharedPreferences("muellabfuhr", Context.MODE_PRIVATE)
        originalFirstSync = preferences.contains("firstSync") to preferences.getBoolean("firstSync", false)
        preferences.edit { putBoolean("firstSync", true) }

        locationPermissions.forEach { permission ->
            val wasGranted = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
            originalLocationPermissions[permission] = wasGranted
            if (!wasGranted) {
                uiAutomation.grantRuntimePermission(context.packageName, permission)
            }
        }

        super.onStart()
    }

    override fun finish(resultCode: Int, results: Bundle) {
        val context = targetContext
        val preferences = context.getSharedPreferences("muellabfuhr", Context.MODE_PRIVATE)
        originalFirstSync?.let { (wasPresent, value) ->
            preferences.edit {
                if (wasPresent) putBoolean("firstSync", value) else remove("firstSync")
            }
        }

        originalLocationPermissions.filterValues { !it }.keys.forEach { permission ->
            uiAutomation.revokeRuntimePermission(context.packageName, permission)
        }

        super.finish(resultCode, results)
    }
}