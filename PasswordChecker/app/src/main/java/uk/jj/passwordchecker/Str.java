// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;

/** On-screen text, read from res/values/strings.xml in the phone's language or the one chosen in the app. */
public final class Str {
  private static final String PREFS = "settings", KEY = "app_language";
  private static volatile Context app, fixed;
  private static volatile String fixedTag = "";

  /** Languages the app has text for, in the order shown. Keep res/xml/locales_config.xml in step. */
  public static final String[] LANGUAGES = {"en", "zh-CN", "de", "es", "fr", "pt-BR", "ru", "hi"};
  /** Each language's name written in that language, matching LANGUAGES. */
  private static final String[] NAMES = {"English", "简体中文", "Deutsch", "Español", "Français", "Português (Brasil)", "Русский", "हिन्दी"};

  private Str() {}

  public static void init(Context c) { app = c; }

  public static String t(int id) { return context().getString(id); }

  public static String f(int id, Object... args) { return context().getString(id, args); }

  /** Counted text, with the right plural form for the language. */
  public static String q(int id, int n, Object... args) { return context().getResources().getQuantityString(id, n, args); }

  /** The in-app choice: "" follows the phone (and Android's App languages); a tag from LANGUAGES fixes the language. */
  public static String language() {
    String tag = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "");
    for (String l : LANGUAGES) if (l.equals(tag)) return tag;
    return "";
  }

  public static void choose(String tag) { app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).commit(); }

  /** The name shown in Settings, written in its own language. */
  public static String name(String tag) {
    for (int i = 0; i < LANGUAGES.length; i++) if (LANGUAGES[i].equals(tag)) return NAMES[i];
    return t(R.string.language_automatic);
  }

  /** For dates, capitals and thousands in what is shown. Nothing stored or compared uses this. */
  public static java.util.Locale locale() { return english() ? java.util.Locale.UK : java.util.Locale.forLanguageTag(t(R.string.language_code)); }

  public static boolean english() { return t(R.string.language_code).equals("en"); }

  /** Space between letters. Hindi letters are joined along the top, so they are never spaced out or squeezed. */
  public static float spacing(float space) { return t(R.string.language_code).equals("hi") ? 0 : space; }

  /** Call from attachBaseContext so a screen, its dialogs and its layouts all use the chosen language. */
  public static void apply(Activity a) {
    String tag = language();
    if (!tag.isEmpty()) a.applyOverrideConfiguration(only(tag));
  }

  private static Configuration only(String tag) {
    Configuration c = new Configuration();
    c.setLocales(LocaleList.forLanguageTags(tag));
    return c;
  }

  /** The app's context in the language being shown. */
  public static Context context() {
    String tag = language();
    if (tag.isEmpty()) return app;
    Context c = fixed;
    if (c == null || !tag.equals(fixedTag)) { c = app.createConfigurationContext(only(tag)); fixed = c; fixedTag = tag; }
    return c;
  }
}
