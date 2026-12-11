# ClubPulse assets

Pictures and documents for the report and the submission. Nothing in this folder is loaded by
the app at runtime: the app reads `/logo.png` and `/fonts/...` from `resources/`.

## Logo (current)

| File | Size | What it is |
|---|---|---|
| `logo.png` | 512x512 | The app icon: the purple/lime emblem on its own. The app loads it at startup for the window icon and `LogoMark` draws it on the login screen and in the header. |
| `clubpulse-logo.png` | 674x587 | The same emblem with the "ClubPulse" wordmark under it, for documents and slides. |

Both are copies of the files in `resources/`, which are the ones the app uses. Updated 12 Dec 2026.
Removed in the same update, because they showed the old designs: the green shield logo
(`clubpulse-logo-original.png`), the green shield wordmark (`clubpulse-logo.png`, now replaced),
the old red pulse icon (`logo.png`, now replaced) and the "Clubix" wordmark (`logo-wordmark.png`,
the project name before it became ClubPulse). All four are still in the git history.

## Source listing

`ClubPulseApp-current-version.txt` is the whole app in one file: all 64 Java files from `src/`,
in package order, each under its own banner. It replaces `OldClubPulseApp-simple-version.txt`,
which was the one-file prototype from Part 1. Rerun `sh assets/make-source-listing.sh` after
changing the code.

## Screenshots

`screenshots-clubpulse/` holds 18 PNGs at 1400x840, taken from the current build (JDK 17,
JavaFX 21, the theme and logo as they are now) with the demo data that `SeedData` loads. The
order follows a tour of the app:

| File | Screen |
|---|---|
| 01-login | Login |
| 02-dashboard | Dashboard |
| 03-activities | Activities |
| 04-weeklytimetable | Weekly timetable |
| 05-coaches | Coaches |
| 06-members | Members |
| 07-registermember | Register member |
| 08-enroll | Enroll member |
| 09-payments | Payments |
| 10-paymenthistory | Payment history |
| 11-activity-details | Activity details popup (Morning Swim) |
| 12-member-profile | Member profile (Laila Adel) |
| 13-enroll-selected | Enroll member with a member and an activity chosen |
| 14-payment-receipt | Payments after taking a membership payment |
| 15-add-slot-dialog | Add time slot dialog |
| 16-add-activity-dialog | Add activity dialog |
| 17-timetable-clash | Timetable with a clashing session marked in red |
| 18-clash-in-form | The form refusing a clashing slot |

17 and 18 show the clash feedback. The form now spots a clash while you type and disables
"Add activity", so 17 was drawn by marking Morning Swim as the clashing session.
