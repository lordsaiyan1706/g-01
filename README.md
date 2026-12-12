# Search Instrument (G-01)

An Android home-screen Google Search widget designed as a small piece of hardware.
The look borrows from Teenage Engineering's industrial design: a powder-coated pill
enclosure, a recessed dot-matrix display, physical keys and an orange LED.

![Widget on black, at launcher widths 380 / 340 / 300 / 250 / 200 dp](app/src/test/snapshots/images/dev.instrument.search_WidgetSnapshotTest_allSizes_onBlack.png)

| Control | Behaviour |
|---|---|
| Display | Opens the docked search panel. It has a real `EditText` in the dot-matrix font, the keyboard opens automatically, and **Search** on the keyboard submits. |
| Submit | Sends the query to the Google app (`ACTION_WEB_SEARCH`) or to the default browser (`google.com/search?q=…`), depending on the setting in the app. If the chosen target is missing, the next one is tried. |
| Lens key | Tries, in order: the `googleapp://lens` deep link, the Google app's exported Lens activity, the standalone Lens app. If none opens, it shows a toast and opens Google Images in the browser. |
| Voice key | Tries Google voice search (`RecognizerIntent.ACTION_WEB_SEARCH`), then any voice web search, then the system speech recognizer followed by a normal search. If none exists, it shows a toast and opens the text panel. |
| G mark | Opens the Google app, or google.com if the app isn't installed. |

## How it's built

- **Framework `RemoteViews`, not Glance.** The look depends on layered drawables: insets,
  gradients, 9-patch grain, a pressed state per layer, and `duplicateParentState`. Plain XML
  layouts express all of that directly. Glance would add Compose and still compile down to
  the same RemoteViews. The app has no runtime dependencies beyond the Kotlin stdlib.
- **Responsive layouts:** `widget_full` (340dp and up) has the grille and the SEARCH/GOOGLE
  labels. `widget_medium` (250dp and up) keeps the G mark. `widget_compact` keeps the display
  and both keys. On Android 12+ the launcher switches between them as you resize, using
  `RemoteViews(Map<SizeF, RemoteViews>)`. On older versions `onAppWidgetOptionsChanged` picks
  one. All three keep the single-row pill.
- **Physical keys:** each key is split into a static `key_base_*` (the socket plus the dark
  skirt) and a `key_face_*` cap.
  - **Widget:** the pressed state is a separate layer stack. The cap sits 2dp lower, covers
    most of the skirt (so the shadow shrinks) and is darker. The two states cross-fade in
    40ms and back out in 160ms. RemoteViews can't animate transforms, so this is as close
    to real travel as a widget can get.
  - **Search panel:** the cap moves on a real `StateListAnimator`: a 45ms drop and a 140ms
    settle, with a haptic tick on key-down.
- **Touch targets:** every control is at least 48dp wide and as tall as the body, while the
  visible keys stay at the reference's proportions. Every interactive element has a content
  description, and decorative parts are hidden from TalkBack. Keyboard or switch focus shows
  an orange ring.
- **Battery:** `updatePeriodMillis=0`, with no services or alarms. The widget is redrawn
  only when the launcher asks. Lens, voice and Google app targets are resolved when you tap,
  through an invisible `ActionActivity`, so installing or removing apps takes effect
  straight away.

### Generated assets

`tools/gen_assets.py` (Pillow, fontTools) is the single source for:
- the dot-matrix font (`res/font/dot_matrix.ttf`, a classic 5×7 matrix)
- the placeholder text and magnifier, as vector dots
- the speaker grille
- the brushed-grain 9-patch, whose single stretch column turns per-row noise into
  horizontal streaks

`tools/make_preview.py` builds the pre-Android-12 widget picker image from a pair of
snapshots, one on black and one on white.

## Build and test

```bash
./gradlew assembleDebug            # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest        # logic tests + snapshot verification
./gradlew recordPaparazziDebug     # re-render snapshots after visual changes
```

Requires JDK 17+ and an Android SDK with platform 35. minSdk 26, targetSdk 35.

To add the widget, open the **Search Instrument** app and tap **Place on home screen**.
You can also long-press the home screen, choose **Widgets**, and pick **Search Instrument**.
