<p align="center"><img src="screens/passwordchecker-icon.svg" width="96" height="96" alt="Password Checker icon"></p>

<h1 align="center">Password Checker</h1>

<p align="center"><b>How long would your password take to crack?.</b><br>A free Android app. No adverts, no tracking, no internet access.</p>

<p align="center"><a href="https://torusapps.com/passwordchecker/"><b>Download Password Checker APK</b></a> &nbsp;·&nbsp; <a href="https://torusapps.com/apps/">All Torus apps</a> &nbsp;·&nbsp; <a href="https://torusapps.com/passwordchecker/privacy/">Privacy policy</a></p>

<p align="center"><img src="screens/passwordchecker-1.webp" width="220" alt="Password Checker screen 1"> <img src="screens/passwordchecker-2.webp" width="220" alt="Password Checker screen 2"> <img src="screens/passwordchecker-3.webp" width="220" alt="Password Checker screen 3"></p>

## Open source

Password Checker is free and open source under the [GNU GPL version 3](LICENSE), with the additional terms in [NOTICE](NOTICE). Anyone can read the code, check what it does and build it themselves.

- **Source code:** the [`PasswordChecker/`](PasswordChecker/) folder.
- **How it is secured:** [SECURITY.md](SECURITY.md) explains what it protects against and how.
- **Every release is checked:** the [Verify release](../../actions/workflows/verify.yml) workflow builds Password Checker from this code and confirms the published APK matches it file for file (apart from its signature).
- **Forks are welcome,** but they must keep the credit "Based on Password Checker by Jonathan Jackson – torusapps.com" in their About screen, use their own name and icon, and stay under GPL-3.0.
- **Questions and ideas:** [Torus Apps community](https://github.com/CustomGPTer/torus-community/discussions).

### Build it yourself

JDK 21 and the Android SDK:

```
cd PasswordChecker
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew :app:assembleRelease
python3 ../.github/verify_apk.py PasswordChecker.apk app/build/outputs/apk/release/app-release-unsigned.apk
```

Without the signing files the build is left unsigned. The last line compares your build with an APK downloaded from torusapps.com or the Releases page.

## About Password Checker

Password Checker shows how strong a password or PIN really is and how long it would take to crack, from a friend guessing your phone PIN to a police forensic lab, a leaked database and a cracking farm. Everything happens on your phone: no internet permission, nothing saved, screenshots blocked.

### Who could crack it

- **Friend or partner:** Someone who knows your birthday and pets, trying your phone's lock screen by hand.
- **Thief with your phone:** The most common PINs and passwords first, with Android's lock-screen waits.
- **Police forensic lab:** An up-to-date phone, where the security chip keeps the waits, and an older or unpatched phone, where a lab can skip them.
- **Online attack:** About 100 guesses an hour against a website that limits logins.
- **Leaked databases:** A well-protected website's stolen password file, and a badly protected one attacked with a gaming graphics card.
- **Encrypted files and cracking farms:** A protected ZIP or backup, and racks of graphics cards testing 100 trillion guesses a second.

### How strong is it

- **Three checks:** Password Vault's own checker, the zxcvbn pattern matcher and the UK NCSC list of the 100,000 most-used passwords.
- **How an attacker sees it:** The pieces an attacker tries: common passwords, words, names, years, keyboard runs and swaps like @ for a.
- **PIN mode:** PINs are judged by the order attackers really try them in: common PINs, patterns, keypad shapes, then dates.
- **How we worked it out:** Tap any attacker to see their speed and the waits your phone adds.

### Make it better

- **Generator:** Password Vault's generator: six-word passphrases, passwords up to 64 characters, and PINs that are never obvious.
- **Compare two:** See which of two passwords lasts longer, and by how much, against every attacker.
- **Learn:** Six short lessons: how cracking works, length, passphrases, two-step login, reuse and better PINs.
- **Share a result:** A result card to share, which never shows the password.
- **Quick Settings tile:** Pull down and tap to check a password straight away.
- **Eight languages:** English, French, Spanish, German, Portuguese (Brazil), Russian, Hindi and Simplified Chinese. It follows your phone, or pick one in Settings > Language.

## Download the Password Checker APK

- **Official download:** [torusapps.com/passwordchecker](https://torusapps.com/passwordchecker/), with the app's screens, release notes and privacy X-ray.
- **From GitHub:** the APK is attached to each release on the [Releases page](https://github.com/CustomGPTer/passwordchecker/releases).
- **Needs:** Android 10 or later. **Works on:** phones, tablets, foldables.
- **Updates:** the free [Torus Apps](https://torusapps.com/torusapps/) app installs every Torus app and keeps them up to date.

## Privacy

| Adverts | Trackers | Internet access |
| :---: | :---: | :---: |
| None | None | No |

Full details: [privacy policy](https://torusapps.com/passwordchecker/privacy/) and [terms of use](https://torusapps.com/passwordchecker/terms/).

---

Password Checker is developed by Jonathan Jackson and is one of the free Android apps at [Torus Apps](https://torusapps.com/), all with no adverts and no tracking. Questions: [hello@torusapps.com](mailto:hello@torusapps.com).

If it's useful to you, you can [buy me a coffee](https://torusapps.com/coffee?from=github). Even one helps, and nothing is ever locked.
