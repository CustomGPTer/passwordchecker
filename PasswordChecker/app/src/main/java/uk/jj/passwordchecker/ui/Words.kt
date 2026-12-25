// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import android.icu.text.CompactDecimalFormat
import uk.jj.passwordchecker.R
import uk.jj.passwordchecker.Str
import uk.jj.passwordchecker.engine.Scenarios
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.roundToLong

/**
 * The checking engine works, compares and is tested in English. Its words are put into the language being shown
 * only here, as they reach the screen, so the language can never change a result. In English nothing passes through
 * a translation: the engine's own words are shown.
 */
object Words {
    /** Anything the engine says, in the language being shown. Words it doesn't know are shown as they are. */
    fun show(s: String): String {
        if (Str.english()) return s
        exact[s]?.let { return Str.t(it) }
        SWAPPED.matchEntire(s)?.let { return Str.f(R.string.part_swapped_letters, show(it.groupValues[1])) }
        BACKWARDS.matchEntire(s)?.let { return Str.f(R.string.part_backwards, show(it.groupValues[1])) }
        DIGIT_PIN.matchEntire(s)?.let { return Str.f(R.string.part_digit_pin, it.groupValues[1]) }
        PIN_PATTERN.matchEntire(s)?.let { return Str.f(R.string.finding_pin_pattern, show(it.groupValues[1])) }
        PIN_DATE.matchEntire(s)?.let { return Str.f(R.string.finding_pin_date, show(it.groupValues[1])) }
        return s
    }

    /** [Scenarios.human] in the language being shown. */
    fun time(seconds: Double): String {
        if (Str.english()) return Scenarios.human(seconds)
        val y = seconds / Scenarios.YEAR
        return when {
            seconds < 1 -> Str.t(R.string.time_instantly)
            seconds < 60 -> counted(R.plurals.seconds, seconds)
            seconds < 3_600 -> counted(R.plurals.minutes, seconds / 60)
            seconds < 86_400 -> counted(R.plurals.hours, seconds / 3_600)
            seconds < 30.44 * 86_400 -> counted(R.plurals.days, seconds / 86_400)
            seconds < Scenarios.YEAR -> counted(R.plurals.months, seconds / (30.44 * 86_400))
            y < 1_000 -> counted(R.plurals.years, y)
            y < 1e6 -> (if (y < 1e4) (y / 100).roundToLong() * 100 else (y / 1_000).roundToLong() * 1_000).let { Str.q(R.plurals.years, it.toInt(), whole(it)) }
            y < 13.8e9 -> Str.f(R.string.years_big, big(y))
            else -> Str.t(R.string.time_longer_than_universe)
        }
    }

    /** [Scenarios.short] in the language being shown. */
    fun shortTime(seconds: Double): String = when {
        Str.english() -> Scenarios.short(seconds)
        seconds / Scenarios.YEAR >= 13.8e9 -> Str.t(R.string.time_forever)
        else -> time(seconds)
    }

    /** [Scenarios.guessWords] in the language being shown. */
    fun guesses(g: Double): String {
        if (Str.english()) return Scenarios.guessWords(g)
        val v = max(1.0, g)
        return when {
            v < 1e6 -> (if (v < 2) 1L else v.roundToLong()).let { Str.q(R.plurals.guesses, it.toInt(), whole(it)) }
            v < 1e15 -> Str.f(R.string.guesses_big, big(v))
            else -> Str.f(R.string.guesses_power, log10(v).toInt())
        }
    }

    /** How many times harder, from the power of ten between two passwords. */
    fun times(log: Double): String {
        if (Str.english()) return uk.jj.passwordchecker.ui.times(log)
        val x = Math.pow(10.0, log)
        return when {
            x < 1e6 -> counted(R.plurals.about_times, x)
            x < 1e12 -> Str.f(R.string.about_times_big, big(x))
            else -> Str.t(R.string.about_times_most)
        }
    }

    private fun whole(v: Long) = String.format(Str.locale(), "%,d", v)

    /** One decimal under 10, none from there, with the right plural: French and Portuguese count 1,5 as one, Russian uses the form for 2. */
    private fun counted(plural: Int, v: Double): String {
        val r = if (v < 10) (v * 10).roundToLong() / 10.0 else v.roundToLong().toDouble()
        if (r == r.roundToLong().toDouble()) return Str.q(plural, r.toInt(), whole(r.roundToLong()))
        val code = Str.t(R.string.language_code)
        return Str.q(plural, if (code.startsWith("fr") || code.startsWith("pt")) r.toInt() else 2, String.format(Str.locale(), "%.1f", r))
    }

    /** 2.4 million, 24 billion and so on, the way each language counts them. */
    private fun big(v: Double): String = CompactDecimalFormat.getInstance(Str.locale(), CompactDecimalFormat.CompactStyle.LONG).format(v)

    private val SWAPPED = Regex("(.+) with swapped letters")
    private val BACKWARDS = Regex("(.+) backwards")
    private val DIGIT_PIN = Regex("(\\d+)-digit PIN")
    private val PIN_PATTERN = Regex("(.+)\\. Attackers try these straight after the most common PINs\\.")
    private val PIN_DATE = Regex("(.+)\\. Birthdays and years are among the first things anyone tries\\.")

    /** The engine's fixed sentences. The English here must match the engine's word for word; WordsTest checks that. */
    internal val exact = mapOf(
        "Very weak" to R.string.w_very_weak,
        "Weak" to R.string.w_weak,
        "Fair" to R.string.w_fair,
        "Strong" to R.string.w_strong,
        "Very strong" to R.string.w_very_strong,
        "Common password" to R.string.w_common_password,
        "First name" to R.string.w_first_name,
        "Surname" to R.string.w_surname,
        "Film or TV word" to R.string.w_film_or_tv_word,
        "Dictionary word" to R.string.w_dictionary_word,
        "Keyboard pattern" to R.string.w_keyboard_pattern,
        "Repeated characters" to R.string.w_repeated_characters,
        "Sequence" to R.string.w_sequence,
        "Recent year" to R.string.w_recent_year,
        "Date" to R.string.w_date,
        "Separator" to R.string.w_separator,
        "Extra characters" to R.string.w_extra_characters,
        "Random characters" to R.string.w_random_characters,
        "Built from list words. That's fine when a generator picks them at random." to R.string.w_built_from_list_words_thats,
        "Found in lists of leaked passwords that hackers try first." to R.string.w_found_in_lists_of_leaked,
        "Use 6 digits or more. Every extra digit makes guessing 10 times slower." to R.string.w_use_6_digits_or_more,
        "Common PIN" to R.string.w_common_pin,
        "Use at least 14 characters. Length makes far more difference than symbols." to R.string.w_use_at_least_14_characters,
        "Names, dates and years connected to you are the first things people who know you will try." to R.string.w_names_dates_and_years_connected,
        "Good PIN. Keep it to yourself and don't reuse it as a card PIN." to R.string.w_good_pin_keep_it_to,
        "Good password. Use it for one account only." to R.string.w_good_password_use_it_for,
        "Use a unique, randomly generated password for each account." to R.string.w_use_a_unique_randomly_generated,
        "Capital letters don't help much." to R.string.w_capital_letters_dont_help_much,
        "Swaps like @ for a don't fool anyone. Attackers try them automatically." to R.string.w_swaps_like_for_a_dont,
        "You don't need symbols or capitals if the password is long enough." to R.string.w_you_dont_need_symbols_or,
        "Use several random words, not a well-known phrase." to R.string.w_use_several_random_words_not,
        "Add another word or two. Unusual words are better." to R.string.w_add_another_word_or_two,
        "All capitals is almost as easy to guess as all lower case." to R.string.w_all_capitals_is_almost_as,
        "Select at least one available character group." to R.string.w_select_at_least_one_available,
        "A selected character group has been completely excluded." to R.string.w_a_selected_character_group_has,
        "Allow at least two different characters." to R.string.w_allow_at_least_two_different,
        "Length must be 8–128" to R.string.w_length_must_be_8_128,
        "Select 4–12 words from the available list" to R.string.w_select_4_12_words_from,
        "PIN length must be 6–12" to R.string.w_pin_length_must_be_6,
        "Could not generate PIN; retry" to R.string.w_could_not_generate_pin_retry,
        "No valid passwords for these options" to R.string.w_no_valid_passwords_for_these,
        "Secure random sampling did not complete; retry" to R.string.w_secure_random_sampling_did_not,
        "Whitespace-only passwords are not recommended." to R.string.w_whitespace_only_passwords_are_not,
        "This resembles a commonly used password." to R.string.w_this_resembles_a_commonly_used,
        "Avoid repeated characters and patterns." to R.string.w_avoid_repeated_characters_and_patterns,
        "Avoid predictable letter, number and keyboard sequences." to R.string.w_avoid_predictable_letter_number_and,
        "Avoid birthdays, dates and short numeric passwords." to R.string.w_avoid_birthdays_dates_and_short,
        "A single dictionary word is easy to guess." to R.string.w_a_single_dictionary_word_is,
        "Human-selected words may be predictable. Let the random generator choose them." to R.string.w_human_selected_words_may_be,
        "This appears to combine predictable dictionary words." to R.string.w_this_appears_to_combine_predictable,
        "Manual assessment has limited confidence for mixed-script or uncommon characters. Prefer a unique random password." to R.string.w_manual_assessment_has_limited_confidence,
        "The same digit repeated" to R.string.w_the_same_digit_repeated,
        "Digits in order" to R.string.w_digits_in_order,
        "A repeating pattern" to R.string.w_a_repeating_pattern,
        "A shape on the keypad" to R.string.w_a_shape_on_the_keypad,
        "A mirror pattern" to R.string.w_a_mirror_pattern,
        "A year" to R.string.w_a_year,
        "A day and month" to R.string.w_a_day_and_month,
        "A date" to R.string.w_a_date,
        "A month and year" to R.string.w_a_month_and_year,
        "If someone has your phone" to R.string.w_if_someone_has_your_phone,
        "Every guess has to go through the phone itself, and the phone slows them down." to R.string.w_every_guess_has_to_go,
        "If your password leaks or a file is copied" to R.string.w_if_your_password_leaks_or,
        "A website's stolen password file or a copied file can be attacked on any computer, as fast as the hardware allows." to R.string.w_a_websites_stolen_password_file,
        "Friend or partner" to R.string.w_friend_or_partner,
        "Someone who knows you, trying your phone's lock screen by hand" to R.string.w_someone_who_knows_you_trying,
        "They know your birthday, your family's names and your pets, so they try those first. Each try is typed by hand (about 3 seconds). Android makes them wait 30 seconds after every 5 wrong tries, then after the 30th try the waits double every 10 tries, up to a day per try after 140 tries." to R.string.w_they_know_your_birthday_your,
        "Thief with your phone" to R.string.w_thief_with_your_phone,
        "A stranger who has your phone and plenty of time" to R.string.w_a_stranger_who_has_your,
        "They start with the most common PINs and passwords, then patterns and dates. The same lock-screen waits apply: 30 seconds after every 5 wrong tries, growing to a day per try. Some phones can also wipe themselves after too many wrong tries." to R.string.w_they_start_with_the_most,
        "Police forensic lab" to R.string.w_police_forensic_lab,
        "A lab with specialist phone-cracking equipment" to R.string.w_a_lab_with_specialist_phone,
        "Up-to-date phone" to R.string.w_up_to_date_phone,
        "Older or unpatched phone" to R.string.w_older_or_unpatched_phone,
        "On an up-to-date phone, the security chip enforces the lock-screen waits even for a lab, so they can only try in the same slow order. On an older or unpatched phone, a flaw can let the lab skip the waits. Then the phone's own key-stretching (about 80 milliseconds per try) limits them to roughly 12 guesses a second." to R.string.w_on_an_up_to_date,
        "Online account attack" to R.string.w_online_account_attack,
        "A hacker trying to log in to one of your accounts on a website" to R.string.w_a_hacker_trying_to_log,
        "Most websites slow down or block repeated wrong logins, so an attacker gets about 100 guesses an hour. Turning on two-step login stops this attack even if the password is guessed." to R.string.w_most_websites_slow_down_or,
        "Leaked database (well protected)" to R.string.w_leaked_database_well_protected,
        "A hacker who stole a website's password file, stored with slow hashing" to R.string.w_a_hacker_who_stole_a,
        "Good websites store passwords with deliberately slow hashing (such as bcrypt). With one powerful graphics card that allows about 10,000 guesses a second, offline, with no limits." to R.string.w_good_websites_store_passwords_with,
        "Encrypted file or backup" to R.string.w_encrypted_file_or_backup,
        "Someone with a copy of a password-protected file, ZIP or backup" to R.string.w_someone_with_a_copy_of,
        "Encrypted files and backups use key-stretching to slow guessing down. A gaming PC manages about 100,000 guesses a second against a typical protected ZIP or backup. Weaker file formats are much faster to attack." to R.string.w_encrypted_files_and_backups_use,
        "Gaming graphics card" to R.string.w_gaming_graphics_card,
        "A hacker with a high-end graphics card and a badly protected leaked password file" to R.string.w_a_hacker_with_a_high,
        "Old or careless websites store passwords with fast hashing (such as MD5 or SHA-1). One modern gaming graphics card can test about 100 billion of those a second." to R.string.w_old_or_careless_websites_store,
        "Cracking farm" to R.string.w_cracking_farm,
        "A criminal group or government agency with racks of graphics cards" to R.string.w_a_criminal_group_or_government,
        "A farm of around a thousand graphics cards against fast hashing: about 100 trillion guesses a second. This is the upper end of what is realistic today." to R.string.w_a_farm_of_around_a,
        "This is a top-10 common password." to R.string.w_this_is_a_top_10,
        "This is a top-100 common password." to R.string.w_this_is_a_top_100,
        "This is a very common password." to R.string.w_this_is_a_very_common,
        "This is similar to a commonly used password." to R.string.w_this_is_similar_to_a,
        "A word by itself is easy to guess." to R.string.w_a_word_by_itself_is,
        "Names and surnames by themselves are easy to guess." to R.string.w_names_and_surnames_by_themselves,
        "Common names and surnames are easy to guess." to R.string.w_common_names_and_surnames_are,
        "Reversed words aren't much harder to guess." to R.string.w_reversed_words_arent_much_harder,
        "Straight rows of keys are easy to guess." to R.string.w_straight_rows_of_keys_are,
        "Short keyboard patterns are easy to guess." to R.string.w_short_keyboard_patterns_are_easy,
        "Use a longer keyboard pattern with more turns." to R.string.w_use_a_longer_keyboard_pattern,
        "Repeats like \"aaa\" are easy to guess." to R.string.w_repeats_like_aaa_are_easy,
        "Repeats like \"abcabcabc\" are only slightly harder to guess than \"abc\"." to R.string.w_repeats_like_abcabcabc_are_only,
        "Avoid repeated words and characters." to R.string.w_avoid_repeated_words_and_characters,
        "Sequences like abc or 6543 are easy to guess." to R.string.w_sequences_like_abc_or_6543,
        "Avoid sequences." to R.string.w_avoid_sequences,
        "Recent years are easy to guess." to R.string.w_recent_years_are_easy_to,
        "Avoid recent years, avoid years that are associated with you." to R.string.w_avoid_recent_years_avoid_years,
        "Dates are often easy to guess." to R.string.w_dates_are_often_easy_to,
        "Avoid dates and years that are associated with you." to R.string.w_avoid_dates_and_years_that,
    )
}
