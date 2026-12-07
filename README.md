# Talevane v0.7.11

## v0.7.11 — Downloadable voices and real orchestra
- Voice Lab now opens the active Android TTS engine's official voice downloader and keeps
  downloadable Spanish/English voices visible instead of silently discarding them.
- Adds an optional 34 MB VSCO 2 CE orchestral pack with real recordings of strings, woodwinds,
  brass, keys and percussion under the CC0 license.
- The pack downloads once, is verified before extraction and works offline afterwards.
- The mood score layers real samples for calm, reflection, melancholy, mystery, tension, action
  and warmth; the existing procedural MIDI score remains available as a lightweight fallback.

## v0.7.10 — Real PDF pages and layout-aware reading
- Preserves source PDF page boundaries, so a 170-page PDF opens as 170 reader pages instead of hundreds of arbitrary text chunks.
- Sorts PDF text by its visual position and reads two-column contents pages one column at a time.
- Keeps OCR fallback pages separated as real document pages.
- Automatically follows the highlighted narration line inside long pages without leaving a clipped line at the top.

## v0.7.9 — Spanish and English narration
- Detects Spanish or English locally from each book and selects the matching Android TTS language.
- Adds a per-book language control with Automatic, Spanish and English options.
- Keeps separate voice choices for Spanish and English, including the Voice Lab filters and previews.
- Word equations imported from English DOCX files are converted into English mathematical speech.
- Spanish-only spelling/OCR corrections no longer alter English narration.

## v0.7.8 — Word compatibility on older phones
- DOCX files remain selectable when an older Android/Huawei file manager labels them as
  `application/msword`, `application/zip` or `application/octet-stream`.
- Talevane validates the internal Word package instead of trusting the file manager's label.
- DOCX can be sent to Talevane through both “Open with…” and “Share”.
- Actual legacy `.doc` files now receive a specific explanation instead of a generic format error.

## v0.7.7 — DOCX and Word equations
- Native offline `.docx` import.
- Common Word equations are converted into narration-friendly mathematical speech.

## v0.6.7 — Guided Reading
- Tapping text now resolves to the beginning of the word actually touched instead of jumping back to the previous sentence boundary.
- Android TTS timing ranges are exposed to the reader for karaoke-style live highlighting when the active engine supplies range timing.
- Reader chunks are shorter so automatic follow keeps the active text visible without changing canonical offsets.
- Reader font is fixed at a compact 17 sp; A-/A+ controls are removed in favor of narration-first controls.
- Voice Lab can launch the installed TTS engine's official voice-data installer, refresh its inventory, and identify voices that still require download data.
- Talevane continues to rank the device engine's higher-quality Spanish voices first; it does not silently download proprietary voice packages itself.

## v0.6.6 — Book Score + Tap to Narrate
- Every book now receives a deterministic local score identity derived from title + author.
- The book score varies motif, chord movement, accompaniment, register, tempo and piano variant; moods reinterpret that identity instead of sharing one track across the library.
- Reader text is position-aware: tapping a sentence starts narration from the beginning of that sentence and saves that position.
- Tap-to-narrate maps directly to canonical character offsets and does not rewrite book text.
- MIDI playback remains offline and original.

## v0.6.5.1 — Audio balance & smoother narration
- Piano output is raised substantially so it remains audible under narration without forcing the listener to concentrate on it.
- New installs start with a slightly higher piano level; the independent volume control remains available.
- TTS no longer invents full-stop punctuation from PDF blank-line/layout breaks; only source punctuation drives hard pauses.
- Installed voice selection sets the selected voice locale before applying the voice and only reports it as active when the Android TTS engine accepts it.
- High-quality network/natural voices exposed by the system TTS engine are preferred more strongly over compact/robotic variants.
- This does not turn Android TTS into a neural narrator; the provider-neutral neural narrator path remains a later opt-in feature.

Offline-first Android book reader evolving into an immersive listening experience.

## v0.6.5 — Piano Engine + Narrator Foundation
- Adaptive soundtrack is now piano-only: no pads, percussion or noise layers
- Mood controls piano harmony, register, tempo, note density, decay and dynamics
- Mystery/terror use sparse lower-register piano; tension uses tighter repeating figures; reflective/calm/warm modes use gentler arpeggios and melodies
- Eight-second mood crossfades remain in place
- Voice Lab now ranks installed voices for narration suitability instead of merely listing every TTS voice equally
- Recommended voices consider Android quality/latency metadata, language, gender tags when actually supplied, and neural/natural voice hints
- Voices explicitly tagged as the opposite sex are not selectable for the requested Masculine/Feminine filter
- Unknown voice sex is labelled as unverified instead of guessed
- Network TTS voices are no longer automatically buried below every offline voice, because some engines expose higher-quality voices through network-backed entries
- Automatic author profile now recognizes H. P. Lovecraft as masculine
- Provider-neutral neural narrator interfaces are included as a foundation for future human-sounding online narration
- v0.6.5 does not bundle an API key or send book text to any external service; device TTS remains the active narrator

## v0.6.4.2 — Natural Narration & Genre Mood
- PDF layout line breaks are normalized only for TTS playback, so the narrator no longer pauses at every visual line
- Real punctuation drives speech pauses and chunk boundaries instead of PDF line wrapping
- Paragraph breaks retain a light pause while canonical text and character positions remain untouched
- Mood Engine uses stronger horror/mystery/tension vocabulary and a weak genre prior from the book opening

## v0.6.4.1 — Long-book reader performance
- Virtualized `LazyColumn` reader for long books
- Structure/chunk preparation off the UI thread
- Fresh imports can be handed directly from memory instead of immediately re-reading the full book from Room

## Existing foundation
- Import EPUB, PDF and TXT
- Local Room library and offline reading
- Background TextToSpeech narration
- Lock-screen and notification media controls
- Chapter / section navigation
- Mood Engine based on nearby reading context
- Adaptive orchestral score with optional sample pack, MIDI fallback and independent volume
- Voice Lab with per-book narration voice choice
- Talevane icon and Material 3 dark UI

## Current narration scope (recovery branch, unreleased)
Talevane uses installed Android TextToSpeech voices that the engine reports as available offline. Unused neural narrator provider contracts have been removed. There is no application-managed neural model, generative narration API, token, credit or account requirement. The device may need an initial voice-data download through its TTS engine. Local OCR remains available for document import; it is separate from narration. Historical release notes above describe earlier versions, not the current product direction. The adaptive score, MIDI generation and orchestral pack downloader have been removed on this branch. Optional non-adaptive relaxing music now plays a user-selected audio file copied into private app storage. It starts disabled, has independent volume, loops only during narration and stops on narration interruptions. No recordings are bundled yet. Existing installed orchestral pack files are not automatically deleted.

## Canonical rule
The original book text remains canonical. TTS preparation, context systems and structure analysis may create temporary derived views, but must never rewrite or replace the stored source text.
