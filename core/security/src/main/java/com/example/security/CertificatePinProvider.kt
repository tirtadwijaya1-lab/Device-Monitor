@file:Suppress("unused")
package com.example.security

import javax.inject.Inject
import javax.inject.Singleton

interface CertificatePinProvider {
    fun getHostname(): String
    fun getSha256Pin(): String
}

@Singleton
class DynamicCertificatePinProvider @Inject constructor() : CertificatePinProvider {
    private var activePin: String =
        "sha256/FgTQKWduJzm+EU9DWM6ND0SAfAZX/4FkKyqoM34Nqzw="

    override fun getHostname(): String {
        return "httpbin.org"
    }

    override fun getSha256Pin(): String {
        return activePin
    }

    fun updatePin(newPin: String) {
        if (newPin.startsWith("sha256/"))
            activePin = newPin
    }
}
