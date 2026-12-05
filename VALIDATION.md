# Android 1.5.0 validation

Eight instrumentation tests passed on an isolated Android API 37 emulator using a fresh synthetic Minova server on port 4178:

- Photo EXIF rotation is respected.
- Existing encrypted credentials, interrupted upload recovery, checksum matching, automatic backup, receipt-loss deduplication, rename, trash, and restore work.
- The new phone gallery and shared-file browser load under the Android activity lifecycle.
- The cleanup worker uploads without removing originals. A valid Android deletion request can be prepared only after verification; merely preparing it does not delete anything. The cloud copy remains after removal of the test-owned phone fixture.
- Altered or missing cloud copies block cleanup.
- Changed phone originals, cancelled batches (including cancellation after verification), foreign accounts, and non-MediaStore URIs cannot authorize removal.
- A real 21 MB video backs up into Videos and verifies without removing its phone original.
- With all-files access granted to the debug app, the shared-storage browser uploads a selected file and keeps the phone original.

The original two integration tests are included in this count. Debug compilation and Android lint passed with zero errors. The scoped-storage policy warning is expected for the explicitly requested optional all-files access; existing nonfatal lint warnings remain.

Only synthetic fixtures were used. No real user credentials were entered, no production storage was used by the tests, and no Android deletion-consent dialog was accepted automatically. An entirely separate headless QA emulator was used; the user's emulator profile was left unchanged.

Reproducing the full suite requires the sibling Minova server checkout, `node test/fixture.mjs`, `adb reverse tcp:4178 tcp:4178`, debug photo/video permissions and debug-only all-files access, plus a nonpersonal MP4 copied to ignored `app/src/androidTest/assets/qa-video.mp4`. The video fixture is not included in release APKs or Git history. The test package is `com.minova.cloud.debug.test`, targeting `com.minova.cloud.debug`.

Protected cleanup requires Android 11 or newer. Android controls full/selected photo access, shared-file access, and the final media-removal request. Minova also asks for explicit confirmation after fresh SHA-256 verification. Background workers never delete phone originals; revocation, verification failures, cancellation, or missing files keep removal blocked.

## Updater validation

All twelve instrumentation tests passed on the isolated API 37 emulator: the previous eight checks plus four updater checks. These validate metadata identity and immutable version URLs; trusted HTTPS host restrictions; acceptance of the real signed 1.3.0 APK and rejection of incorrect versions, signing certificates, changed bytes and invalid archives; and the account-independent update activity and scoped FileProvider URI. No installation permission or installer approval dialog was accepted automatically. Debug checks never contact the production updater.

The updater archive test requires ignored `app/src/androidTest/assets/qa-update.apk`, copied from the signed 1.3.0 release APK. This fixture never ships in the application. The release APK keeps the existing production signing identity. Release compilation, debug test compilation and Android lint passed.

## Photo gallery and album validation — 1.4.0

Fourteen instrumentation tests passed on the isolated API 37 emulator: the previous twelve checks plus full-screen photo navigation and legacy backup migration. The gallery check covers real HTTP downloads, previous/next, rapid navigation without stale images replacing the selection, fit/zoom, an injected swipe in the test-owned app, the current-photo save callback and cleanup of network jobs on dismissal. EXIF orientation is checked for byte-array and file previews. Original images download to private temporary files with a size bound, then decode at a bounded resolution; the bitmap cache is limited to 32 MB.

The migration check verifies old cleanup targets and backup receipts against matching SHA-256 at the moved location, reuses an existing copy without a duplicate upload, and rejects a later historical copy with different bytes. Constructing a deletion request does not remove media; no Android consent request is accepted by a test. Phone originals remain until the user completes the existing explicit removal flow.

The website also passed desktop arrows/keyboard/wheel/zoom checks and mobile touch swipe/pinch checks. Server tests verify account isolation, sharing, collision preservation and recovery after an interrupted move metadata commit. Android release build, test compilation and lint pass.

The rebuilt gallery passed all fourteen instrumentation tests again with native ViewPager2 paging. The gesture test asserts SCROLL_STATE_DRAGGING before the finger lifts, verifies three coloured photo fixtures after rapid navigation, exercises pagination from two to three photos, checks tap-to-hide controls and confirms the current-photo save action. The existing backup, cleanup and updater checks remain included. The web gallery additionally passes pointer-tracking-before-release, thumbnail selection, filmstrip scrubbing, pinch zoom and immersive controls; a 104-photo fixture verifies continuing beyond the first 100 photos. Fit checks cover five aspect ratios on desktop, laptop and both phone orientations without clipping or navigation controls covering the fitted image.

## Final gallery polish — 1.5.0

All fourteen instrumentation tests passed after the final toolbar, icon and filmstrip styling changes. Debug/test compilation, Android lint and the signed release build also passed. Synthetic view renders were inspected for spacing and image visibility. The website passed the gesture, upload, album and pagination checks again, plus full-image fitting for portrait, landscape, square, panoramic and small images at four viewport sizes. Keyboard navigation remains active after an arrow becomes disabled at the gallery boundary.

## Selection and named devices — 1.6.0

Seventeen instrumentation tests passed on the isolated API 37 emulator. Three new checks exercise the first-use naming prompt, server-connected device label, long-press selection, cancellation, batch Trash confirmation, Select all/Deselect all, unselected-file preservation, partial deletion failure reporting and rejection of a foreign account snapshot. They also rename a real synthetic backup twice and verify that prior receipts and a pending cleanup batch resolve to matching cloud bytes without duplicate uploads or removal of the phone fixture. Synthetic app view renders were inspected for selection-state readability.

The server suite has eleven passing tests. Named-device coverage verifies account isolation, Windows filename validation, duplicate phone names, destination collisions, an active-upload conflict, share/star preservation and recovery after a crash between the filesystem move and metadata commit. Existing browser, Windows sync, backup and updater tests remain included. Debug/test compilation, Android lint, and the production-signed release build pass.

## Foreground update discovery and permanent Trash — 1.7.0

All 22 instrumentation tests pass on the isolated API 37 emulator. Four new updater checks cover opening/retry timing, update availability on metered networks before downloads, preservation of a verified available release after a simulated download failure, an actual popup and banner with notifications denied, Later snoozing, a newer version bypassing an old snooze, up-to-date cache removal and lock contention. A separate production-signed release test used the real GitHub HTTPS transport and installed certificate: opening the app performed a fresh release check despite a check cached just one minute earlier. This test ran only on the owned QA emulator, without an account or installer confirmation; no test-only flags or sources are included in the release build.

The native Empty Trash check exercises cancellation, confirmed permanent deletion, disabled empty-state controls, and active-cloud/phone-original preservation using synthetic fixtures. The 12-test server suite additionally checks CSRF and explicit confirmation, stale listing revisions, account isolation, nested folder deletion, junction escape rejection and recovery of persisted deletion intents. A headless browser check validates the web button, mobile bounds, cancellation, stale confirmation handling and preservation of active files. Debug/test compilation, Android lint and the production-signed release build pass.

## Phone and cloud albums — 1.8.0

Three new instrumentation checks passed against a fresh synthetic server. They backed up an album containing 22 photos and a real video, reused an already verified backup, excluded another phone folder, repeated the job without duplicates, added a newly created phone photo, paused after cloud-album deletion, explicitly recreated its references without duplicate uploads, and retained every phone original. UI checks exercise creating a cloud album from multiple selected photos, upload membership, phone-album filtering and the whole-album confirmation/queue action. The prior 22 checks are run separately on a fresh fixture to retain production-equivalent authentication rate limits.

The 13-test server suite covers private album metadata, source-idempotent phone imports, media-only membership, duplicate names, cross-account rejection, traversal rejection, rename, folder Trash/restore, and deletion of album metadata while original files remain. The headless browser album check covers mobile creation, upload into an album, adding existing media, membership removal and album deletion without file loss. Existing web gallery, upload, pagination and Empty Trash checks also pass. Debug/test compilation, Android lint and signed release build are checked before publication.

The three new album checks and prior 22 checks all passed on fresh isolated fixtures (25 total). The split keeps real authentication throttles enabled. Cloud/phone album views are rendered only from synthetic app views for layout review. No personal media or production credentials are used by validation.


## Photo-cover albums and phone-album cleanup — 1.9.0

All 29 Android instrumentation checks passed on the owned headless API 37 emulator: 22 existing checks, three album checks and four new cover/cleanup checks. Groups ran against fresh isolated synthetic servers, keeping authentication rate limits enabled. Debug/test compilation, Android lint and the production-signed release build passed.

New checks verify real local and authenticated Cloud cover thumbnails, album-cover cards, a 23-item photo/video album, phone-folder rename recovery, backup receipt requirements, private account binding, changed Cloud bytes after a cached hash, cancellation, expired proofs, replay rejection, and exclusion of media added after review. Preparing Android removal does not delete media. Completion is modeled by deleting only test-owned MediaStore rows; Cloud files remain. The actual Minova confirmation is opened and cancelled. Verified ordinary gallery uploads also receive eligible receipts. No Android deletion or installation approval is accepted by tests.

All 15 server checks pass. Cover and cleanup coverage includes cover membership/account isolation, thumbnail access and invalidation, rename/Trash/restore behavior, CSRF, bounded verification requests, historical backup-folder mapping, exact sizes/checksums, and hash-cache invalidation when bytes change even with restored modification time. The web checks pass for mobile photo-cover cards, actual 512-pixel thumbnail decoding, album creation/upload/membership/deletion, gallery swipe/zoom/paging, upload routing and Empty Trash. Synthetic view renders were inspected for layout. Production user media and credentials were not used.
