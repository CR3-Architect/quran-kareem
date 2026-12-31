# Default Azan Audio (`app/src/main/assets/azan/`)

Keep the base APK lean by bundling only **1–2 short default Azan MP3s** here (additional Azans are downloaded on demand via the signed HTTPS CDN `manifest.json`):

- `azan_makkah_default.mp3` — short Makkah Azan clip (~30–60s or verified full clip)
- `azan_madinah_default.mp3` — short Madinah Azan clip

Suggested open sources (verify redistribution licenses before shipping):
- `Kiwifu/adhan-mp3`
- `abodehq/Athan-MP3`
