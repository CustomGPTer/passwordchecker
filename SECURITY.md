# Password Checker security

This page explains how Password Checker checks your passwords without sending them anywhere, in plain terms, with pointers to the code so anyone can check it.

## No internet

Password Checker's manifest removes the internet permission, so a password you type can't be sent anywhere. Links to torusapps.com open in your own browser.

## What it does

- Estimates strength and crack time with zxcvbn4j (MIT licence), on the phone.
- Checks the password against a list of 100,000 commonly used passwords inside the app (`assets/leaked.txt`).
- Nothing you type is saved. The screen is hidden from screenshots and the recent-apps preview, and Android backup is switched off.

## Permissions

A quick-settings tile only. No adverts, trackers or analytics.

## Check the APK matches this code

Every release is checked automatically: the **Verify release** workflow builds Password Checker from this source and compares every file inside the published APK with its own build. The only files allowed to differ are the signature files, which only the original signing key can make, and Android's start-up speed hints in `assets/dexopt/`, which the build tools write slightly differently on each machine. You can run the same check yourself with `.github/verify_apk.py`.

## Reporting a problem

If you find a security problem, please email **hello@torusapps.com** with "Password Checker security" in the subject, rather than opening a public issue. Reports are read by the developer, and confirmed issues are fixed and credited (with your permission) on torusapps.com.
