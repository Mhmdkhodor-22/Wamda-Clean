package com.aistudio.wamdasocial.krmqvx

import android.app.Application
import android.content.Intent
import com.google.firebase.FirebaseApp

class WamdaApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        try {
            FirebaseApp.initializeApp(this)
        } catch (error: Exception) {
            android.util.Log.e("WamdaApplication", "Firebase initialization failed", error)
        }

        Thread.setDefaultUncaughtExceptionHandler { _, error ->
            try {
                val intent = Intent(this, CrashActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    putExtra(CrashActivity.EXTRA_STACK_TRACE, buildStackTrace(error))
                }
                startActivity(intent)
            } catch (handlerError: Throwable) {
                android.util.Log.e("WamdaApplication", "Could not launch crash screen", handlerError)
            }

        }
    }

    private fun buildStackTrace(error: Throwable): String {
        val trace = java.io.StringWriter()
        error.printStackTrace(java.io.PrintWriter(trace))
        return trace.toString()
    }
}
