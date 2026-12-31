# SilverCare

**SilverCare** is a lightweight, offline Android application designed to support elderly users with simple, high-contrast screens, large text, and large rounded buttons.

> **Academic Project:** This is a school project developed for the **Mobile Application Development (ADM)** module, **3rd-year Licence (CS)** at the **Institut Supérieur d'Informatique (ISI)**, University of Tunis El Manar, **2026/2027**.
---

## Features

1. **Medication Reminders**
   - Add, edit, and delete medications (name, dose, and time).
   - Daily notifications using `AlarmManager`, `PendingIntent`, `BroadcastReceiver`, and a `NotificationChannel` (Android 8.0+ / API 26+).
   - Editing updates the alarm; deleting cancels it.
2. **Emergency Contacts**
   - Save family and doctor phone numbers in SQLite.
   - Delete contacts with a confirmation dialog (`OUI` / `NON`).
   - Large green **APPELER** button that opens the phone dialer via `Intent.ACTION_DIAL` (no `CALL_PHONE` permission required).
3. **Health Journal**
   - Record blood pressure (systolic/diastolic in `mmHg`) and/or blood sugar (`mg/dL`) with a `DatePicker`.
   - Input validation via `AlertDialog` for empty or invalid values.
   - View history sorted newest first. *No medical advice or diagnosis is provided.*

---

## Technologies

- **Language:** Java
- **UI & Design:** XML layouts, custom shape drawables (rounded buttons/cards/inputs), XML vector logo & adaptive launcher icon
- **Library:** `androidx.appcompat:appcompat:1.8.0`
- **Local Storage:** `SQLiteOpenHelper` (`silvercare.db`)
- **Build System:** Gradle 9.6.0 / Android Gradle Plugin 9.5.3
- **Compatibility:** `minSdk 24` (Android 7.0) • `targetSdk 27` (Android 8.1) • `compileSdk 37`
- **Diagrams:** PlantUML (`conception/`)

---

## How to Run

1. Open the project folder in **Android Studio**.
2. Wait for **Gradle sync** to finish. *(Android Studio will automatically generate `local.properties` for your local SDK path.)*
3. Start an Android emulator (API 24+, e.g. Android 8.1 / API 27) or connect a physical Android device.
4. Click **Run ▶**.

---

## Screenshots

|              Home Screen              |          Emergency Contacts           |         Medication Reminders          |            Health Journal             |
| :-----------------------------------: | :-----------------------------------: | :-----------------------------------: | :-----------------------------------: |
| <img width="357" height="791" alt="Screenshot 2026-12-31 104001" src="https://github.com/user-attachments/assets/6b7a7518-6887-4405-9799-0d06692243c5" />
 | <img width="356" height="795" alt="Screenshot 2026-12-31 104031" src="https://github.com/user-attachments/assets/dcd47bd3-02ed-4ce2-8ce7-943fe0a0a21b" />
 | <img width="355" height="792" alt="Screenshot 2026-12-31 104114" src="https://github.com/user-attachments/assets/46def8d6-8221-4167-96c2-cc53e51461f2" />
 | <img width="357" height="780" alt="Screenshot 2026-12-31 104222" src="https://github.com/user-attachments/assets/73dba974-5824-4afb-bfb2-4bd962340265" />
 |

---

## Project Structure

- `app/` — Android Java source code, XML layouts, drawables, resources, and `AndroidManifest.xml`
- `conception/` — 7 French PlantUML diagrams (use case, sequence, activity)
- `livrables/` — Academic report (`Rapport_SilverCare.docx`) and presentation (`Presentation_SilverCare.pptx`)
