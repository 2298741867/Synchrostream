// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 iZzuddin Slaton with Gemini, Muse, Cloudflare, Firebase, and AI Studio
package com.synchrostream.app.security

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

private const val TAG = "AppCheckInit"

/** Release builds only: installs the Play Integrity App Check provider. */
internal fun installAppCheckProvider(context: Context, intent: Intent?) {
    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
        PlayIntegrityAppCheckProviderFactory.getInstance()
    )
    Log.d(TAG, "PlayIntegrityAppCheckProviderFactory installed.")
}
