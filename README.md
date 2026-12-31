# मंगल सारथी · Mangal Sarthi

A simple, free Android app for Indian weddings and family functions. The organiser plans every
event and duty (व्यवस्था), assigns karyakartas, and everyone gets a reminder **2 hours** (with full
details) and **1 hour** before their duty. Plans are shared on WhatsApp as a link, with no server and no accounts.

**Download:** https://github.com/utkarshkabra/mangal-sarthi/releases/latest/download/mangal-sarthi.apk

## What it does (v0.1)

- Occasion → Events → Duties, each duty with time (or repeating daily), place, items to arrange, family side and team
- Ready plans: Marwari / Maheshwari wedding (with full item lists), general wedding, griha pravesh, Satyanarayan katha
- People from contacts, typed in, or pasted as a list (two-column lists work too)
- Roles: organiser, collaborator (can edit), karyakarta (view + reminders)
- Copy a previous occasion: people, vendors, duties and assignments, with every date moved to the new day
- Vendor list with call buttons
- Reminders that survive restarts; a test reminder and setup guide for Xiaomi / Vivo / Oppo / Realme battery savers
- Quiet night: reminders that would ring between 11 PM and 5 AM come at 9 PM the evening before
- 9 PM "कल सुबह की सूचना" for organisers: one WhatsApp-ready message with tomorrow morning's duties
- "Share a day's plan": any day, morning or whole day, in time order
- "Tell the organiser": ✅ done, 🚶 on my way, 🆘 need help, straight to WhatsApp
- Hindi, English, Marathi
- Two sample plans to look around in, a wedding and a yatra (all people and numbers in them are invented)

## How sharing works

The whole plan is compressed into the link after `#`, e.g. `https://utkarshkabra.github.io/mangal-sarthi/p/#1.xxxx`.
Browsers never send the part after `#` to a server, so the plan only lives on the group's phones. When a plan arrives
again (for example after an update), it is merged: the newest edit of each event, duty and person wins.

## Building

Every push to `main` is built by GitHub Actions (`.github/workflows/build.yml`). Put `[release]` in the
commit message to publish the APK as the latest release. The signing key lives in repository secrets
`MS_KEYSTORE_B64`, `MS_KEYSTORE_PASSWORD`, `MS_KEY_ALIAS`, `MS_KEY_PASSWORD`. Without them, builds are signed
with a throwaway key.

Locally: open the folder in Android Studio, or run `gradle assembleRelease` (Gradle 8.14, JDK 17).

## Planned

Room allocation with door-sign PDFs (guest list and per-room slips), duty and menu PDFs in Hindi/English, menu scanning,
importing people by scanning a printed list.

Developed by Utkarsh Kabra.
