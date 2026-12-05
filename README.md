# Minova Cloud

[![Build Minova Cloud](https://github.com/minova-chromium/Minova-Cloud/actions/workflows/android.yml/badge.svg)](https://github.com/minova-chromium/Minova-Cloud/actions/workflows/android.yml)

Your files, photos, and videos, together on Android and the web. A native Android app with the Minova graphite and cyan identity, private sharing, queued uploads, and opt-in photo/video backup.

**[Download the latest stable APK](https://github.com/minova-chromium/Minova-Cloud/releases/latest/download/Minova-Cloud.apk)** · **[All releases](https://github.com/minova-chromium/Minova-Cloud/releases)** · **[Website](https://cloud.project-minova.com/android)**

Android 8.0 or newer. Install over your existing Minova Cloud app to retain your account and settings. Sign in with your existing Minova username and password.

## Built-in updates — 1.3.0

The app checks the latest published stable GitHub release on opening and periodically in the background. It automatically downloads updates on Wi-Fi/unmetered networking by default and offers an in-app install prompt and optional notification. Open **More > App updates** to check, download, install, or change the network preference, even without signing in to Minova. Android still requires approval to install an APK; the app opens its installation permission setting when needed.

The updater accepts only the official release service, a matching SHA-256, the production package and version, and the same actual APK signing certificate as the installed app. A failed check keeps your current app. Install 1.3.0 or newer once over the existing app to enable built-in updates; future published releases are offered inside Minova. Your account, settings, backup receipts and files are retained. Debug builds disable production update checks.

This release also introduces the approved Cloud logo, using the original Minova M at the smaller approved size.

## Release workflow

1. Push a change to `main`. GitHub automatically compiles and checks the app, keeps a preview APK, and prepares a signed draft release for a new app version.
2. Review the APK in **Actions** or **Releases**. Drafts stay off the website.
3. Publish the draft in GitHub Releases. The website's download button immediately follows GitHub's latest stable release.

For a completely automatic publication, push a matching `vX.Y.Z` tag or run **Build Minova Cloud** with **Publish this version after checks pass** selected. The workflow uploads APKs and checksums before marking the release public, so the latest link does not point to an unfinished build.

Before a new version, increase **both** `versionCode` and `versionName` in `app/build.gradle.kts`. Published releases are retained and never overwritten by the workflow. If the current version is already published, a push still produces a preview artifact but requires a version increase before another draft can be created. Pull requests compile and run lint without access to the release signing secrets.

Every stable release includes `Minova-Cloud.apk`, a versioned APK, `SHA256SUMS.txt`, and public `release.json` metadata. The unversioned asset name is intentional: GitHub's `/releases/latest/download/Minova-Cloud.apk` URL always resolves to the current stable APK. Older builds remain in GitHub's release history.

## What stays synchronized

Files, Photos, Videos, folders, names, stars, shares, and trash use the same account and storage as the website. Open Android views refresh about every 10 seconds; the website refreshes about every 15 seconds. Downloads create explicit local copies; the app does not automatically mirror arbitrary phone folders or remove phone originals when cloud files are deleted.

## Phone backup

Backup is off by default. Open **More → Photo & video backup**, grant media access, choose Photos/Videos and network preferences, then enable it. Unmetered/Wi-Fi networking is the default. Android schedules scans at 15-minute intervals when battery/network conditions allow it; selected-media permissions restrict which items are available. Reopen the app after force-stop.

The first scan includes existing allowed media. Backups preserve original filenames under `Pictures/Phone backups/Android-<device>/Photos/YYYY-MM` or `Videos/YYYY-MM`. The Photos tab includes a **Phone backups** album. Existing legacy backups are moved by the server without overwriting files; sharing and stars follow the move. Cleanup receipts are updated only after the moved cloud bytes match the original checksum. Collisions are numbered without overwriting. SQLite receipts and SHA-256 checks avoid duplicate recovery uploads. Queued transfers resume when possible; large files use Android's foreground transfer service and remain subject to Android's background quotas. The per-file limit is 20 GB.

## Gallery, phone access and free space

Open **More > Phone access** to let Android grant access to all photos and videos, selected media, and optionally shared phone files. Minova cannot grant these permissions itself. Access alone never starts deletion or enables automatic backup.

The **+** upload button offers **Choose from phone gallery**, **Browse phone files**, and **Android file picker**. The same phone gallery and file browser are available in More. Ordinary uploads always keep phone originals.

For phone-only removal, use **More > Free up phone space** (Android 11 or newer):

1. Select up to 20 photos or videos and choose **Free up phone space > Back up first**.
2. Leave the upload queue to finish. It keeps resumable progress and reuses matching known phone-backup receipts. No background worker deletes media.
3. Choose **Review backed-up items**. Minova re-reads each phone original, compares SHA-256 with its cloud copy, checks the current account, and confirms the source still matches.
4. Choose **Remove phone copies**, then approve Android's removal request. Cancel either confirmation to keep phone originals. Cloud copies are retained in the private Phone backups library.

Missing, changed, unverified or cross-account copies block cleanup. Verification expires after one minute; cancellation invalidates an existing proof. The app accepts only local MediaStore photo/video URIs for cleanup. Older Android versions can still browse and upload; protected cleanup is unavailable there. Removing phone copies is independent of deleting files from Minova Cloud.

## Privacy and device access

Passwords are not stored. A normal sign-in creates a 90-day app credential encrypted with Android Keystore AES-GCM. The server stores only its hash. This credential survives server restarts and can be revoked from Connected devices on either client. Work requests are bound to the originating Minova user. The app has no ads or analytics. Media access supports the phone gallery and backup. Optional Android all-files access supports the shared-storage file browser; Android still protects other apps' private folders. Android's document picker remains available without broad shared-file access.

The production origin is fixed to `https://cloud.project-minova.com` with normal certificate validation and HTTPS required. The debug-only loopback origin is for isolated emulator tests and is ignored by release builds. Debug builds use a separate package so testing cannot replace a signed production installation.

## Local builds and signing

Open this folder in Android Studio or run `Build Minova Cloud.cmd`. The PowerShell build script reads the version from Gradle. Keep `local.properties` private for your SDK path. The Gradle wrapper and dependency versions are pinned.

The existing production signing key is retained under `%LOCALAPPDATA%/Minova Cloud/Android Signing`; its password is protected with Windows DPAPI. Back it up securely. GitHub builds use the same key through encrypted Actions secrets `MINOVA_KEYSTORE_BASE64` and `MINOVA_KEYSTORE_PASSWORD`. The key and password are never committed or attached to release artifacts. `signing-certificate.sha256` contains only the public certificate fingerprint for verification.

The server itself, account data, user files, Gmail credentials, and deployment configuration remain on the owner's PC. This repository contains the Android client and its build/release workflow.

## Validation

GitHub runs Android compilation, lint, signature checks, and release packaging. `CloudIntegrationTest` is an optional emulator test against an isolated Minova server fixture on port 4178 through `adb reverse`; it uses a fixed synthetic account and never targets production. It covers Keystore storage, interrupted upload recovery with matching SHA-256, backup deduplication after receipt loss, rename/trash/restore visibility, and photo orientation. Do not point that test at a live user account.

For the instrumentation suite, run `node test/fixture.mjs` in this checkout with the sibling server available, forward emulator port 4178 with adb, and supply a nonpersonal MP4 at ignored `app/src/androidTest/assets/qa-video.mp4`. Grant media permissions and all-files access only to the isolated debug test package. Never grant test permissions to, or uninstall, a production installation. See VALIDATION.md for scope and prerequisites.

The Cloud header uses the supplied two-row white/cyan wordmark. Its lettering is retained exactly; transparent padding is trimmed for display. The approved cloud/M launcher icon is retained.

## Photo browsing — 1.5.0

Tap a cloud photo to open the full-screen viewer. Swipe or use previous/next buttons, pinch or double-tap to zoom, drag a zoomed photo, and use Fit to return to the full image. Adjacent photos preload; the viewer keeps a bounded memory cache and cancels obsolete requests. Save to phone and Open with always use the selected photo. Photos uploaded from the Photos tab go into Pictures, and Videos uploads go into Videos. The phone gallery opened from More also uses those media folders.

The gallery now uses Android ViewPager2 for finger-tracked horizontal paging, with neighbouring pages visible during a drag. A draggable thumbnail filmstrip supports quick selection; tapping the photo toggles the controls. Pinch zoom keeps paging disabled while you pan the enlarged photo, and high-resolution loading preserves the zoom. Photos continue loading near the end of the current page rather than stopping at the first 100 items.

A slim toolbar, consistent outline icons and a compact thumbnail strip keep the gallery focused on the image. Controls disappear when you tap the photo and return on the next tap. Fit always displays the complete photo with its original proportions.

## Multiple selection and named phones — 1.6.0

Hold a photo or video in your cloud collection to select it, then tap other items to add or remove them. The toolbar shows the count, selects/deselects the currently loaded items, and moves the chosen cloud copies to Trash after confirmation. Shared incoming files are read-only. Cancel or Back exits selection. Failed deletions are reported separately; phone originals are kept.

After sign-in, Name this phone asks for a recognizable name. More → Device name can change it later. Backups use `Pictures/Phone backups/<name> (<stable phone ID>)/Photos|Videos/YYYY-MM`, so they are identifiable in Windows Explorer. The small ID distinguishes phones with the same name. The server moves an existing device folder with a recovery journal; existing shares/stars follow it. Backup and cleanup receipts follow the recorded move only after SHA-256 and size verification. A running transfer can defer renaming. Choosing Later retains the current backup identity until the name is saved.

The server checkout must include the authenticated `/api/backup-device` endpoint before installing this version.

## Reliable foreground updates and Empty Trash — 1.7.0

The foreground updater checks directly when the app opens or returns to the foreground (with a 30-second duplicate guard), then every two minutes while active. Failed checks retry after 30 seconds; background WorkManager checks remain available. This replaces reliance on the previous six-hour cached-check window when opening. A verified available release is announced before its download, and a persistent update banner remains visible after Later, on mobile data, or after a download failure. In-app prompts work without Android notification permission. Popups wait while a gallery, dialog or file-selection action is active; Later snoozes the same release for 24 hours, while the banner remains accessible. Manual checking is always available in More → App updates. Install 1.7.0 through that screen once if an older app does not discover it automatically.

Trash includes Empty Trash. Its count confirmation permanently removes all items from the reviewed account trash, including contents of trashed folders. Active cloud files and phone originals are kept. If another client changes Trash before confirmation reaches the server, deletion is rejected until the contents are reviewed again. Interrupted confirmed deletions have a persisted intent and finish on recovery. Android installation still requires the user's approval, and updater checksum, package, version, HTTPS-host and signing-certificate verification remain enforced.

## Whole phone albums and cloud albums — 1.8.0

Open More → Phone albums, or Phone albums in On this phone. Choose an existing Android media-folder album, review its photo/video count, then Back up whole album. This uploads the whole accessible album in resumable batches; the 20-item phone-cleanup selection limit does not apply. Wi-Fi only is selected by default. Keep backing up new items enables a separate account-bound WorkManager schedule for that album; it is independent of the existing all-media backup switch. Stop this album backup cancels its pending/periodic jobs while retaining cloud copies and phone originals. Android controls which media is accessible; selected-photo access includes only the allowed items. Vendor-only virtual gallery albums are not imported through this media-folder list.

New album backup bytes are stored below `Pictures/Phone backups/<named phone>/Albums/<album name> (<source ID>)/Photos|Videos` and remain visible in Windows Explorer. Existing verified backup copies are reused at their current location and linked to the cloud album rather than uploaded again. Receipts are scoped to the account, source album, cloud album and media generation; SHA-256 and source rechecks protect reuse. Phone album backup never requests phone deletion. If its cloud album is removed, ongoing album backup pauses; explicitly starting it again recreates the album and reuses matching existing cloud copies.

In Photos or Videos, choose Albums → Create album. Hold cloud media to select multiple items, then use Add selected items to album. You can also create an album from that selection or remove items from the current album. Rename/delete actions are available in Albums; deleting an album keeps the original files. Uploads started inside a cloud album are added to it. Cloud albums are private collections of existing file references, so one file can belong to multiple albums without additional storage. They sync between Android and the website; normal file storage and Explorer remain the source of the originals. Membership follows server moves/renames and returns when a trashed file is restored. The existing server traversal/membership bound is 20,000 media entries per album, with up to 200 albums per account.

The server checkout must include the authenticated `/api/albums` and `/api/albums/items` endpoints before installing this version.


## Photo-cover albums and verified phone cleanup — 1.9.0

Cloud albums and phone albums now use photo-cover cards. Cloud covers sync with the website: open an album photo's actions and choose Use as album cover. Empty albums show a placeholder until they contain a photo.

To free phone storage after a whole-album backup, open More → Phone albums, choose the phone album, and select Remove backed-up phone copies. On this phone also offers Remove backed-up selected copies for individual selections. Verified gallery uploads are eligible too. The cloud files and album remain available, including in Windows Explorer.

A whole-album review requires full photo/video access and a matching backup receipt for every item in the initial album snapshot. Minova hashes each current phone original and verifies its private Cloud copy, then repeats verification after your confirmation. Missing or changed copies block removal. Android separately asks for approval in groups of up to 2,000 items. Cancellation, changed account, expired verification, or reopening the screen requires another review. Newly added phone media is excluded from an existing review; no worker deletes originals or automatically advances to the next removal request. Cleanup removes verified MediaStore photos/videos, not arbitrary folder contents or vendor-only virtual albums.

The server checkout must include `/api/thumbnail`, `/api/backup-verify`, and album cover metadata before installing this version. All endpoints require the existing Minova session and account access; backup verification also requires CSRF protection.
