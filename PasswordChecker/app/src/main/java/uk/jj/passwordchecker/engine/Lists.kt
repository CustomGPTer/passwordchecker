// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.engine

import android.content.Context

/** The word list (for Password Vault's checker and the passphrase generator) and the leaked-password list, read from the app's own files. */
object Lists {
    @Volatile private var analyzer: Analyzer? = null
    @Volatile var words: List<String> = emptyList(); private set

    fun analyzer(context: Context): Analyzer = analyzer ?: synchronized(this) {
        analyzer ?: build(context).also { analyzer = it }
    }

    private fun build(context: Context): Analyzer {
        val a = context.applicationContext.assets
        // Same format as Password Vault: "11111<TAB>word".
        words = a.open("eff_words.txt").bufferedReader().useLines { s -> s.mapNotNull { it.substringAfter('\t', "").takeIf(String::isNotBlank) }.toList() }
        val leaked = HashMap<String, Int>(140_000)
        a.open("leaked.txt").bufferedReader().useLines { s ->
            var rank = 0
            s.forEach { line -> val p = line.trimEnd('\r'); if (p.isNotEmpty()) { rank++; leaked.putIfAbsent(p, rank) } }
        }
        return Analyzer(words.toHashSet(), leaked).also { it.warmUp() }
    }
}
