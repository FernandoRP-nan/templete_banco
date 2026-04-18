package com.example.uno.core.security

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLifecycleObserver @Inject constructor(
    private val appLockManager: AppLockManager,
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        appLockManager.onAppForegrounded()
    }

    override fun onStop(owner: LifecycleOwner) {
        appLockManager.onAppBackgrounded()
    }
}
