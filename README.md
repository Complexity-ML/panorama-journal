# Panorama Journal

A spatial travel journal for PICO, native Kotlin on the PICO Spatial SDK 6.3.4.

Your places float in a panel in your room. Pick one and its 360° panorama wraps around you, with the note you wrote there. "Previous" and "Next place" walk through the journal, "Back to the room" fades the panorama out.

Work in progress, tested on the PICO emulator 6.3.1.

## Built so far

- Journal panel listing places, newest first (`assets/journal.json`)
- 360° panorama sphere with fade in and out (`PanoramaSphere`)
- Note view with previous and next place, and back to the room
- Unit test for the journal parser

## Next

- Add your own panoramas from the headset gallery
- Write and edit notes in the headset
- Place pins on a small 3D globe to pick a place

## Build

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`local.properties` needs `sdk.dir` (Android SDK). It is not committed.

## Sample panoramas

The four sample panoramas in `app/src/main/assets/panoramas/` are AI-generated (Google Gemini) and do not show real places. They are already prepared for the PICO sphere mesh (transposed and shifted a quarter turn).

Built with Claude Code and the PICO CLI.

## Add your own panoramas

Put equirectangular images (2:1) in a folder, then run:

```
python3 tools/prepare_panoramas.py <folder>
```

Each image becomes `app/src/main/assets/panoramas/<name>.jpg`; add a matching entry with the same `id` in `assets/journal.json`.
