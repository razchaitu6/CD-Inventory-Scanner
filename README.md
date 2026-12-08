CD Inventory Scanner

Android app for cataloguing CDs/DVDs using camera/gallery images, on-device OCR, editable notes, Room database, search and XLSX export.

Stack: Kotlin, Jetpack Compose, ML Kit Text Recognition, Room, Apache POI.

Build: Open in Android Studio with JDK 17 and Android SDK 35. Run ./gradlew test and ./gradlew assembleDebug.

OCR note: ML Kit Latin recognizer is intended for printed text. Handwriting extraction is best-effort and must be reviewed manually. Images and records remain on-device; no cloud upload.

Status: Initial scaffold. Device build and runtime verification are pending.
