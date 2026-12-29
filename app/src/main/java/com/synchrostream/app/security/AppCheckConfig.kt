// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 iZzuddin Slaton with Gemini, Muse, Cloudflare, Firebase, and AI Studio
package com.synchrostream.app.security

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp

private const val TAG = "AppCheckInit"

/**
 * Installs the build-type App Check provider before any Firebase operation.
 *
 * The provider implementation lives in the matching source set so the debug
 * provider is never compiled into release builds:
 * - `src/debug`: DebugAppCheckProviderFactory (debug builds only)
 * - `src/release`: PlayIntegrityAppCheckProviderFactory
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        installAppCheckProvider(context, intent)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
