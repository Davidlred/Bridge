# Hosting the API for testers (free): Render + Supabase + Upstash

This runs the same server as your laptop, on free plans:

| Piece | Service | What it holds |
|---|---|---|
| Server | Render (free web service) | The API, chat and Game Night |
| Database | Supabase (free project) | All app data |
| Files | Supabase Storage | Photos and goal images |
| Redis | Upstash (free) | Live chat and game messages between server instances |

About 45 minutes the first time. Keep every key and password out of chat and out of the repo. Paste them only into the
Render dashboard.

**Free-tier limits to know:** Render sleeps after 15 minutes without traffic, and the first request after that takes
30 to 50 seconds. A Game Night running when it falls asleep is lost. Step 6 shows how to keep it awake.

---

## 1. Supabase: database
1. Go to supabase.com, sign up, then **New project**.
   - Name: `the-bridge`.
   - Region: the one closest to your testers (for Nigeria, `West EU (London)` or `Central EU (Frankfurt)`).
   - Database password: generate one and save it in your password manager.
2. When the project is ready, click **Connect** in the top bar, then the **Direct** tile ("Connection string").
3. Set **Method** to **Session pooler**, not "Direct connection". Render can't reach Supabase's direct address. If
   there's a **Type** option, pick **URI**. Copy the line. It looks like:
   `postgresql://postgres.abcdefgh:[YOUR-PASSWORD]@aws-0-eu-west-2.pooler.supabase.com:5432/postgres`
4. Replace `[YOUR-PASSWORD]` with the password from step 1. This whole line is your **DATABASE_URL**.

You don't need to create any tables. The server creates them on its first start, and it turns on row-level security
so Supabase's public web API can't read them.

## 2. Supabase: file storage
1. In the same project: **Storage**, then **New bucket**, named `bridge-media`. Leave **Public bucket** off.
2. Open **Storage**, then **Settings** (or **S3 Connection**):
   - Copy the **Endpoint**, e.g. `https://abcdefgh.supabase.co/storage/v1/s3`. This is **S3_ENDPOINT**.
   - Copy the **Region**, e.g. `eu-west-2`. This is **S3_REGION**.
3. Under **S3 Access Keys**, click **New access key** and copy both values:
   - The Access key ID is **AWS_ACCESS_KEY_ID**.
   - The Secret access key is **AWS_SECRET_ACCESS_KEY**. It's shown once.
4. **S3_BUCKET** is `bridge-media`.

## 3. Upstash: Redis
1. Go to upstash.com, sign up, then **Create database** (Redis).
   - Name: `bridge`.
   - Region: the same area as Supabase.
   - Plan: Free.
2. On the database page, copy the **`rediss://...`** URL. It starts with `rediss` (two s's) and includes the password.
   This is your **REDIS_URL**.

## 4. The server's own keys
In PowerShell, from the `server` folder, run each line. Each prints one value:
```powershell
npm run keygen                                                                        # JWT_PRIVATE_KEY_PEM (one long line)
node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"          # JOURNAL_KEK
node -e "console.log(require('crypto').randomBytes(32).toString('base64url'))"       # MEDIA_SIGNING_SECRET
```
Save **JOURNAL_KEK** somewhere safe. If it's lost or changed, every journal becomes unreadable.

You also need:
- **REPLICATE_API_TOKEN**: the same one as in your local `server/.env`.
- **GOOGLE_CLIENT_IDS**: the same value as in your local `server/.env`.

## 5. Render: the server
1. Go to render.com and sign up with GitHub. Allow it to see the `Davidlred/Bridge` repo.
2. Click **New**, then **Blueprint**, pick the `Bridge` repo, and choose the branch `milestone-1-foundation`.
   Render reads `render.yaml` from the repo.
3. Render asks for each secret. Paste the values from steps 1 to 4.
   - For **JWT_ISSUER**, use `https://bridge-api.onrender.com`. If Render gives the service a different address,
     change JWT_ISSUER to that exact address later, under **Environment**, then **Save**.
4. Click **Apply**. The first build takes about 5 minutes.
5. Open `https://<your-service>.onrender.com/healthz`. You should see `{"ok":true,"service":"the-bridge"}`.
6. Send me the address. I'll build the APK against it.

## 6. Optional: keep it awake
Free Render services get 750 hours a month, which is enough to run one service all the time. To stop it sleeping:
1. Sign up at uptimerobot.com (free).
2. Add an **HTTP(s)** monitor on `https://<your-service>.onrender.com/healthz`, every 5 minutes.

## 7. Email: Brevo (password resets and "confirm your email")
Without this, the app says a reset link was sent but nothing arrives.
1. Sign up at brevo.com (free: 300 emails a day).
2. Top-right menu, then **Senders, domains & dedicated IPs**, then **Senders**, then **Add a sender**.
   - From name: `The Bridge`. From email: the address emails should come from (your Gmail is fine).
   - Brevo emails that address a code or link. Confirm it.
3. Top-right menu, then **SMTP & API**, then the **API keys** tab, then **Generate a new API key**. Name it `bridge`.
   Copy the key (it starts with `xkeysib-`). It's shown once.
4. In Render, open **bridge-api**, then **Environment**, then **Add environment variable**, and add two:
   - **BREVO_API_KEY**: the key from step 3.
   - **MAIL_FROM**: `The Bridge <the address from step 2>`, for example `The Bridge <you@gmail.com>`.
5. Click **Save**. Render restarts the server.
6. Test it: in the app, Log in, type your email, tap **Forgot password?**. The email can take a minute.
   Mail sent from a Gmail address through Brevo often lands in **Spam**. Tell testers to look there and tap
   **Not spam**. A domain of your own (about $10 a year) fixes this; ask before switching.

## What's already limited for testers
- **AI_DAILY_BUDGET = 300** AI calls a day across everyone: coach, plans and images. Chat moderation is never capped.
  When the budget runs out, the coach says it's unavailable until midnight UTC. Change the number in **Environment**.
- **Per person per day:** 30 coach messages, 8 images and 20 Reality Checks (unchanged).
- **COMMUNITY_OPEN_NOW = true**: testers can make alliances without the 7-day streak. Set it to `false` before launch.

## Push notifications (Android)
Without this, "Your turn", game night, mentions and DM alerts only show once the app is open.
1. Open **console.firebase.google.com** → project **the-bridge-2ea37** (the one `android/app/google-services.json`
   belongs to) → gear icon → **Project settings** → **Service accounts** → **Generate new private key**. A `.json`
   file downloads. Keep it private; never put it in the repo or in chat.
2. Render → the bridge-api service → **Environment** → **Add environment variable**: key `FCM_SERVICE_ACCOUNT_JSON`,
   value: open the `.json` file in Notepad, select all, paste. **Save changes** (Render redeploys).
3. Open `https://<your-service>.onrender.com/healthz`. It should say `"push":{"android":true,...}`.
4. On the phone, sign out and back in once so the app sends its push token again.

iPhone push needs an Apple Developer account (an APNs key: `APNS_KEY_P8`, `APNS_KEY_ID`, `APNS_TEAM_ID`,
`APNS_BUNDLE_ID`). Sideloaded AltStore builds can't receive push at all.

## Not set up yet (the app still works without them)
- **Payments** (RevenueCat): Plus can't be bought yet.
