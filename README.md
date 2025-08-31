# SplitEase (Android • Kotlin • Jetpack Compose • Firebase)

A minimal **Expense Splitter** app:

- Anonymous sign-in (enter a display name)
- Create/Join groups (6-char code)
- Add expenses (equal split)
- View **suggested settlements**
- Quick **UPI intent** to pay

## Quick start

1. Open this folder in **Android Studio** (Giraffe/Koala+).
2. Create a **Firebase** project and **add Android app** with the package `com.example.splitease`.
3. Download `google-services.json` and place it under `app/`.
4. In Firebase Console, enable:
   - **Authentication → Anonymous** sign-in
   - **Cloud Firestore** (test rules for dev)
5. Sync Gradle and **Run** on a device.

> Notes
> - The template stores only user IDs in UI. You can extend it by fetching `UserProfile` names to display friendly labels.
> - Settlement algorithm is implemented client-side using a greedy min-cash-flow approach.
> - UPI payment uses an **intent** (GPay/PhonePe/etc.). Edit the VPA in `GroupScreen` before production.
