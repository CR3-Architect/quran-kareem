# Bundled Base Database (`app/src/main/assets/db/quran_base.db`)

The included `quran_base.db` is a **valid starter schema database** (matching Room 3.0 `QuranBaseDatabase.kt` tables: `surahs`, `ayahs`, `ayahs_fts` FTS5, `mushaf_page_map`, `core_duas`) seeded with:
- Surah 1 (Al-Faatiha — 7 ayahs with unaltered `textPlain`, stripped `textSearchClean`, and semantic-tag `textTajweed`)
- Surah 112 (Al-Ikhlaas — 4 ayahs)
- Sample `MADANI_15_LINE` & `INDOPAK_15_LINE` page 1 mappings
- 3 starter `core_duas` (*Hisn al-Muslim*)

**Before publishing to Google Play:**
Replace this starter file with the full verified 114-surah / 6,236-ayah database built from verified open datasets (QUL by Tarteel / Tanzil), confirm the scripture integrity test (`TajweedTextParser.stripTags(textTajweed) == textPlain` for every single ayah), and record the SHA-256 checksum inside your CI/CD build.
