# Testing — Coffee Tasting Journal ☕

Testing owner: **Ghala Mohammed (442213257)**

The app is tested in two ways:

1. **Automated unit tests** (JUnit) for every input rule in the app.
2. **Manual tests** on the Android emulator for each screen and each CRUD operation.

---

## 1. Automated unit tests

**File:** `app/src/test/java/com/example/coffeetastingjournal/ValidationTest.kt`
**Code under test:** `Validation.kt`. It holds the input rules used by the Add/Edit screen and the Sign-in screen, so the tests check the same code the app runs.

**How to run:** in Android Studio, open `ValidationTest.kt` and click the green ▶ next to `class ValidationTest`, then choose **Run 'ValidationTest'**.

**Result (Dec 3, 2026, Android Studio, JUnit 4.13.2):** ✅ **33 / 33 tests passed**

| Area | What is checked | Tests |
|---|---|---|
| Coffee name | Text is accepted; empty and spaces-only are rejected | 3 |
| Rating | 1–5 accepted (also with spaces); 0, 6, -1, 4.5, "five" and empty rejected | 8 |
| Date | Valid date and leap day accepted; Feb 29 in a non-leap year, month 13, day 32, wrong order, slashes, missing zeros, extra text and empty rejected | 10 |
| Email | Normal email (also with spaces) accepted; no `@`, no domain, no dot in domain rejected | 5 |
| Sign-in / sign-up form | Empty email, bad email, empty password, short password, passwords not matching; valid sign-in and sign-up have no error | 7 |

### Bug found by testing

The old date check accepted dates such as `2026-11-20abc` and `2026-1-5`, because `SimpleDateFormat` stops reading after a valid date and also accepts single-digit months and days. `Validation.isValidDate` now checks the exact `yyyy-MM-dd` shape first, and the tests `date_extraTextAfter_isInvalid` and `date_missingZeros_isInvalid` cover this.

---

## 2. Manual tests (emulator: Pixel Tablet, API 35)

Result key: ✅ Pass · ❌ Fail · ⬜ Not run yet

### Sign in / sign up

| # | Steps | Expected result | Result |
|---|---|---|---|
| A1 | Open the app for the first time | Sign-in screen is shown | ✅ |
| A2 | Tap "Forgot password?" with the email field empty | Message: "Enter your email above, then tap Forgot password?" | ✅ |
| A3 | Tap "Create one", enter a valid email and the same 6+ character password twice, tap Create account | "Account created. Welcome!" and the coffee list opens with the email under the title | ⬜ |
| A4 | Create account with a password of 5 characters | Message: "Password must be at least 6 characters." | ⬜ |
| A5 | Create account with two different passwords | Message: "Passwords do not match." | ⬜ |
| A6 | Create account with an email that already has an account | Message: "An account with this email already exists. Try signing in." | ⬜ |
| A7 | Sign in with a wrong password | Message: "Email or password is incorrect." | ⬜ |
| A8 | Tap Sign out, then Cancel | Dialog closes, still on the list | ⬜ |
| A9 | Tap Sign out, then Sign out | Back on the sign-in screen; Back button does not return to the list | ⬜ |
| A10 | Sign in, close the app, open it again | Opens straight to the coffee list | ⬜ |
| A11 | Turn off internet, then sign in | Message: "No internet connection. Please try again." | ⬜ |
| A12 | Add a coffee as account 1, sign out, create account 2 | Account 2 sees an empty list, not account 1's coffee | ⬜ |
| A13 | Sign back in as account 1 | Account 1's coffee is still there | ⬜ |

### Coffee CRUD

| # | Steps | Expected result | Result |
|---|---|---|---|
| C1 | Add a coffee with all fields valid | "Coffee saved", it appears in the list | ⬜ |
| C2 | Save with an empty name | "Name is required", nothing saved | ⬜ |
| C3 | Save with rating 6 | "Rating must be between 1 and 5", nothing saved | ⬜ |
| C4 | Save with date `2026-11-20abc` | "Use a valid date (yyyy-MM-dd)", nothing saved | ⬜ |
| R1 | Open a coffee from the list | Details screen shows all fields | ⬜ |
| R2 | Change a coffee in the Firebase console | The list updates without a refresh | ⬜ |
| U1 | Edit a coffee and save | "Coffee updated", list shows the new values | ⬜ |
| D1 | Delete a coffee, then Cancel | Coffee is still there | ⬜ |
| D2 | Delete a coffee, then confirm | Coffee is removed from the list | ⬜ |
| E1 | Delete every coffee | Empty-list message is shown | ⬜ |
