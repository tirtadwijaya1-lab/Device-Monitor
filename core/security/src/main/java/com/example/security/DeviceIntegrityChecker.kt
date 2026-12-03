package com.example.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

interface DeviceIntegrityChecker {
    fun isDeviceRooted(): Boolean
}

@Singleton
class AndroidDeviceIntegrityChecker @Inject constructor(
    @param:ApplicationContext private val context: Context
) : DeviceIntegrityChecker {
    private val rootBinaries = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/data/local/su",
        "/system/app/Superuser.apk",
        "/sbin/magisk"
    )

    private val rootPackages = listOf(
        "com.topjohnwu.magisk",
        "eu.chainfire.supersu",
        "com.koushikdutta.superuser",
        "com.thirdparty.superuser",
        "com.noshufou.android.su"
    )

    override fun isDeviceRooted(): Boolean {
        return checkTestKeys() || checkSuBinaries() || checkRootPackages()
    }

    private fun checkTestKeys(): Boolean {
        val tags = Build.TAGS
        return tags != null && tags.contains("test-keys")
    }

    private fun checkSuBinaries(): Boolean {
        return rootBinaries.any { path -> File(path).exists() }
    }

    private fun checkRootPackages(): Boolean {
        val pm = context.packageManager
        return rootPackages.any { rootPackage ->
            try {
                pm.getPackageInfo(rootPackage, 0)
                true
            } catch (_: PackageManager.NameNotFoundException) {
                false
            }
        }
    }
}
