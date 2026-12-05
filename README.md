# Tuktaki

A lightweight, offline-first Android app to manage your daily **expenses**, **earnings**, **mess meals**, **savings**, **loans**, **notes**, and **to-do list** in one place.

---

## Features

- **Home Dashboard**: Monthly overview of Earnings, Expenses, Net Balance, Total Savings, 3-Account balances (`Cash`, `Bkash (MFS)`, `Nagad (MFS)`), Loans overview, Mess summary, and quick-toggle today's meals.
- **Money (Expenses & Earnings)**:
  - Track transactions across **Cash**, **Bkash (MFS)**, and **Nagad (MFS)**.
  - Create your own custom **Expense** and **Earning** categories inline.
  - Grouped **per day** — tap any date to view, edit, or delete individual entries.
- **Mess Meal Counter**:
  - Daily **Lunch** and **Dinner** toggles plus **Extra Meals** (`+0.5` step or custom decimal input).
  - Track **Deposit** and **Cashout** entries with live **Net Balance** and **Mess Cash History**.
- **Savings**: Set **Savings Goals** with progress bars and log deposits or withdrawals.
- **Loans**: Track money you **gave** or **took**, record partial/full repayments, and view your net loan position on the Home Dashboard.
- **Notes & To-Do List**: Create/edit notes and manage a quick daily to-do checklist.
- **Glassmorphism UI & Theme Toggle**: Frosted glass cards with a persistent **Light / Dark** theme toggle.
- **CSV Export**: Export and share your records as CSV anytime.

---

## Download & Install

Download the latest signed APK from [Releases](https://github.com/khandoker-eshrak/Tukitaki/releases/tag/v1.0.0):

- [Tuktaki-v1.0.0.apk](https://github.com/khandoker-eshrak/Tukitaki/releases/download/v1.0.0/Tuktaki-v1.0.0.apk)

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Database**: Room (SQLite) + Coroutines / Flow
- **Currency**: Bangladeshi Taka (`৳`)

---

## Build Locally

```bash
./gradlew testDebugUnitTest assembleDebug
```
