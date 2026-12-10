# ONLYCFC — Google Play Store Public Release Checklist

Package ID: `com.aistudio.onlycfc.kxrmpz`  
Current App Version: `versionCode = 4`, `versionName = "4.0"`

---

## 1. Host Your Public Compliance Pages (Required by Google Play)
Ready-to-host static HTML pages are included in `/docs/`:
- `docs/privacy-policy.html` — Privacy Policy & Data Safety disclosure
- `docs/account-deletion.html` — In-app & external Account Deletion instructions
- `docs/community-guidelines.html` — The Shed End Community Rules

Host `/docs/` on a public HTTPS domain (e.g., Firebase Hosting, GitHub Pages, or Cloudflare Pages at `https://onlycfc.app/...`), then enter the live URLs in **Play Console → App content → Privacy policy** and **Data safety → Account deletion URL**.

---

## 2. Register Google Play App Signing Fingerprints in Firebase Console (CRITICAL)
Google Play re-signs `.aab` uploads with your Play App Signing key. Without adding the Play App Signing fingerprints, **Google Sign-In and App Check will fail for users who download from Google Play**.

1. In **Google Play Console → Test and release → Setup → App signing**, copy:
   - **App signing key certificate SHA-1**
   - **App signing key certificate SHA-256**
2. Open **Firebase Console → Project Settings → Your apps → Android (`com.aistudio.onlycfc.kxrmpz`)**.
3. Click **Add fingerprint** and paste both the Play App Signing **SHA-1** and **SHA-256**.
4. Download the updated `google-services.json` if needed and verify the SHA-1 is listed under `oauth_client` / Android certificates.
5. In **Firebase Console → App Check**, verify Play Integrity / reCAPTCHA Enterprise matches `recaptcha_site_key` (`app/src/main/res/values/firebase_applet_config.xml`).

---

## 3. Configure Live Football Data Credentials
- Set `FOOTBALL_DATA_API_KEY` in the AI Studio **Secrets** panel (or release build `.env` environment) before exporting the signed `.aab` so live fixtures, Premier League standings, and squad data populate in production.

---

## 4. Build & Upload the Signed Android App Bundle (`.aab`)
- Export/build the signed release `.aab` via the AI Studio **Publish / Generate AAB** menu (or locally with `gradle :app:bundleRelease` using your upload keystore).
- Confirm `versionCode` is strictly higher than the previous Play Console build (`4 > 2`).
- Keep **R8 shrinking** enabled (`isMinifyEnabled = true`, `isShrinkResources = true` in `app/build.gradle.kts`).

---

## 5. Complete Play Console Store Listing & App Content Forms
- **App title**: `ONLYCFC` (<= 30 characters, no emojis/buzzwords).
- **Short description**: `Everything Chelsea. Match centre, squad hub, transfers, standings & fan community.`
- **Full description disclaimer**: Clearly state at the top/bottom: *"ONLYCFC is an independent, unofficial Chelsea FC fan platform and is not affiliated with, endorsed by, or an official product of Chelsea Football Club."*
- **Visual assets**:
  - Hi-res icon: ONLYCFC geometric monogram (`onlycfc_monogram_icon_1796571622959.jpg`)
  - Feature graphic (`1024x500`) + 4–8 screenshots using ONLYCFC original branding (no official Chelsea crest/wordmarks).
- **App access**: Select **All functionality is available without special access** (open guest browsing works immediately; Google Sign-In is optional and only gated on interactive community actions).
- **Ads**: Select **No, my app does not contain ads**.
- **Target audience / Content rating (IARC)**: Target **13+** (recommended `Teen` / `13+` due to user-generated community posts & comments, with in-app moderation, flagging, and community guidelines).
- **Data safety**:
  - Collects Name, Email address, User IDs, Photos/Avatars (optional Google Sign-In profile) and User-Generated Content (posts, comments, predictions, ratings) for **App functionality**, encrypted in transit, with in-app + web **Account deletion** supported (`More → Delete Account & Data`).
  - No data shared with third parties for advertising or sold.

---

## 6. Testing Track → Production Rollout
1. Upload `.aab` (`versionCode = 4`) to **Closed testing** (if using a new personal Play Console account, complete the mandatory **12 opted-in testers for 14 continuous days** requirement).
2. Verify guest browsing, Google Sign-In, The Shed End posting/reporting, Predict & Win, Account Deletion, and live Football-Data.org fixtures on physical test devices.
3. Click **Promote release → Production** and submit for Google Play review.
