# HOMIGO CARE — Vercel & Firebase Deploy Guide (Step 4)

Follow these click-by-click steps to publish the **Public Website + Web Admin Console** (`/admin/`) live on Vercel.

---

## 1. Push Code to GitHub
1. Export or push this repository to your GitHub account.
2. Confirm the `/admin/` folder contains `package.json`, `vercel.json`, `.env.example`, and `src/`.
3. Optional: If you want direct APK downloads from the website, copy `/homigo-care.apk` into `/admin/public/homigo-care.apk` before pushing (or host the APK URL in `NEXT_PUBLIC_ANDROID_APK_URL`).

---

## 2. Import Project in Vercel
1. Go to **vercel.com** → Sign in with GitHub → Click **Add New → Project**.
2. Select your **HOMIGO CARE** GitHub repository and click **Import**.
3. Under **Configure Project → Root Directory**, click **Edit** and select **`admin`**.
4. Leave **Framework Preset** as **Next.js** (Build command: `npm run build`).
5. Open **Environment Variables** and add the keys from `/admin/.env.example`:
   - `NEXT_PUBLIC_FIREBASE_API_KEY` (from Firebase Console → Project Settings → Web App)
   - `NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN`
   - `NEXT_PUBLIC_FIREBASE_PROJECT_ID`
   - `NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET`
   - `NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID`
   - `NEXT_PUBLIC_FIREBASE_APP_ID`
   - `NEXT_PUBLIC_FIRESTORE_DATABASE_ID` = `ai-studio-android-homigoca-7bf03142-f9ce-49fe-9bbf-4edb71dbafcb`
   - `NEXT_PUBLIC_WHATSAPP_GATEWAY_URL` = `https://whatsapp-otp.bot-keep.xyz`
6. Click **Deploy**.

---

## 3. Authorize Your Vercel Domain in Firebase Console
1. Open **console.firebase.google.com** → Select your project.
2. Go to **Authentication → Settings → Authorized domains → Add domain**.
3. Paste your live Vercel URL (e.g. `homigo-care.vercel.app`) so Google Sign-In works in the Admin Panel.

---

## 4. Connect WhatsApp OTP Private Server
1. Sign in to the **Admin Console** (`/admin` or Android App → Admin Panel).
2. Open **Settings → WhatsApp OTP Private Server**.
3. Enter your private `x-api-key` and sender number (`923XXXXXXXXX`, no leading `0`), then click **Save**.
4. Test directly from the **Test Send OTP** button.
