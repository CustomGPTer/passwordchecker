// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker

import android.app.Application
import uk.jj.passwordchecker.engine.Lists

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Str.init(this)
        // Load the word lists and the strength checker while the opening screen plays.
        Thread({ runCatching { Lists.analyzer(this) } }, "lists").apply { isDaemon = true }.start()
    }
}
