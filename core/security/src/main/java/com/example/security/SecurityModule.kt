@file:Suppress("unused")

package com.example.security

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {
    @Binds
    @Singleton
    abstract fun bindCertificateProvider(
        impl: DynamicCertificatePinProvider
    ): CertificatePinProvider

    @Binds
    @Singleton
    abstract fun bindDeviceIntegrityChecker(
        impl: AndroidDeviceIntegrityChecker
    ): DeviceIntegrityChecker
}
