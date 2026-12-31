# Rapport de Projet — SilverCare

**Module :** Développement Mobile Android (ADM)  
**Établissement :** Institut Supérieur d'Informatique (ISI) — Université Tunis El Manar  
**Niveau :** 3ᵉ année Licence  
**Nom de l'application :** SilverCare  
**Package :** `tn.rnu.isi.silvercare`  

---

## 1. Introduction

Le présent rapport présente la conception et la réalisation de **SilverCare**, une application mobile Android destinée aux personnes âgées. L'objectif est de proposer une interface simple, lisible et contrastée regroupant trois fonctionnalités essentielles : la gestion des rappels de médicaments, les contacts d'urgence et un journal de santé.

## 2. Contexte et problématique

De nombreuses personnes âgées rencontrent des difficultés au quotidien pour :
- suivre leurs horaires de prise de médicaments ;
- retrouver rapidement les numéros de téléphone de leur famille ou de leur médecin en cas de besoin ;
- noter et conserver l'historique de leurs mesures de tension artérielle et de glycémie.

Les applications mobiles grand public sont souvent trop complexes (menus multiples, textes petits, trop d'options). **SilverCare** répond à ce besoin en limitant l'application à trois écrans clairs, avec de grands boutons, une police lisible et un nombre réduit d'étapes.

## 3. Solutions existantes

De nombreuses applications mobiles de suivi de santé et de rappel de médicaments existent sur le Play Store. Toutefois, elles proposent fréquemment des fonctionnalités avancées (comptes en ligne, publicités, menus denses ou graphiques complexes) qui peuvent rendre la prise en main difficile pour un public senior. SilverCare adopte une approche volontairement minimaliste, hors ligne (stockage local SQLite) et sans création de compte.

## 4. Spécification des besoins

### 4.1 Besoins fonctionnels
1. **Contacts d'urgence :** ajouter un contact (nom, numéro, type *Famille* ou *Médecin*), consulter la liste, supprimer avec confirmation et ouvrir le numéroteur téléphonique via un grand bouton **APPELER**.
2. **Rappels de médicaments :** ajouter, modifier et supprimer un médicament (nom, dose, heure) et recevoir une notification quotidienne à l'heure choisie, même lorsque l'application est fermée. La modification met à jour l'alarme et la suppression l'annule.
3. **Journal de santé :** enregistrer la tension artérielle (systolique/diastolique en `mmHg`) et/ou la glycémie (`mg/dL`) avec la date sélectionnée via un `DatePicker`, valider les valeurs vides ou invalides, et consulter l'historique du plus récent au plus ancien. Aucun avis médical ni diagnostic n'est fourni.

### 4.2 Besoins non fonctionnels
- **Ergonomie senior :** textes larges, boutons de grande taille (56 à 88 dp), fort contraste visuel et libellés en français.
- **Compatibilité :** `minSdk 24` (Android 7.0), testé et ciblé pour **Genymotion Android 8.1 (API 27)** (`targetSdk 27`).
- **Légèreté :** dépendance externe unique (`androidx.appcompat:appcompat:1.8.0`).
- **Persistance locale :** base de données SQLite embarquée (`silvercare.db`).

## 5. Conception (PlantUML)

Les diagrammes de conception sont fournis dans le dossier `conception/` et correspondent au code réellement implémenté :
- **Diagramme de cas d'utilisation (global) :** `conception/use_case_global.puml`
- **Diagrammes de séquence (1 par fonctionnalité) :**
  - `conception/seq_contacts_urgence.puml`
  - `conception/seq_medicaments.puml`
  - `conception/seq_journal_sante.puml`
- **Diagrammes d'activité (1 par fonctionnalité) :**
  - `conception/act_contacts_urgence.puml`
  - `conception/act_medicaments.puml`
  - `conception/act_journal_sante.puml`

## 6. Implémentation

### 6.1 Outils et technologies utilisés
- **Langage :** Java
- **IDE :** Android Studio (version récente avec AndroidX)
- **Système de build :** Gradle 9.6.0 / Android Gradle Plugin 9.5.3
- **Bibliothèque :** `androidx.appcompat:appcompat:1.8.0`
- **Émulateur cible :** Genymotion — Android 8.1 (API 27)
- **Stockage local :** `SQLiteOpenHelper` (base `silvercare.db`, version 3 avec tables `contacts`, `medications` et `health_entries` ; les mises à jour de schéma conservent les données existantes).
- **Notifications :** `AlarmManager` (`setExactAndAllowWhileIdle`), `PendingIntent`, `BroadcastReceiver` (`MedicationReceiver`) et `NotificationChannel` (obligatoire à partir d'Android 8.0 / API 26).

> **Remarque sur les notions hors TP :** `SQLiteOpenHelper`, `AlarmManager` et `NotificationChannel` ne figuraient pas dans les supports TP1 à TP5 fournis. Ils ont été intégrés en utilisant les API natives les plus simples d'Android, sans bibliothèque tierce.

### 6.2 Architecture du code
- `MainActivity.java` : écran d'accueil avec 3 grands boutons (`Contacts d'urgence`, `Rappels médicaments`, `Journal de santé`).
- `EmergencyContactsActivity.java` & `model/EmergencyContact.java` : gestion des contacts et ouverture du numéroteur via `Intent.ACTION_DIAL`.
- `MedicationsActivity.java`, `AddEditMedicationActivity.java`, `AlarmHelper.java`, `MedicationReceiver.java` & `model/Medication.java` : gestion CRUD des médicaments et alarmes quotidiennes.
- `HealthJournalActivity.java` & `model/HealthEntry.java` : saisie validée et affichage de l'historique des mesures.
- `db/DatabaseHelper.java` : gestion centralisée de SQLite (v3).

### 6.3 Captures d'écran (à insérer)
- *[Insérer capture : Écran d'accueil `MainActivity`]*
- *[Insérer capture : Écran `Contacts d'urgence` avec liste et bouton APPELER]*
- *[Insérer capture : Écran `Rappels médicaments`]*
- *[Insérer capture : Formulaire d'ajout/modification d'un médicament (`TimePicker`)]*
- *[Insérer capture : Notification de rappel sur Android 8.1]*
- *[Insérer capture : Écran `Journal de santé` avec `DatePicker` et historique]*

## 7. Tests

| Fonctionnalité | Compilation Gradle | Test sur Genymotion (API 27) | Résultat |
| :--- | :--- | :--- | :--- |
| Contacts d'urgence (ajout, validation, appel `ACTION_DIAL`, suppression) | Réussie | Confirmé par l'utilisateur | **Validé** |
| Rappels de médicaments (ajout, modification, suppression, notification app fermée) | Réussie | Non encore confirmé par l'utilisateur | *À tester* |
| Journal de santé (saisie tension/glycémie, `DatePicker`, validation, historique) | Réussie | Non encore confirmé par l'utilisateur | *À tester* |

## 8. Conclusion et perspectives

### 8.1 Conclusion
**SilverCare** regroupe trois fonctionnalités utiles pour les personnes âgées dans une application Java Android légère, lisible et compatible avec Android 8.1 (API 27), en s'appuyant principalement sur les notions vues dans le module ADM (Activités, layouts XML, widgets, `AlertDialog`, `Toast`, `Toolbar`, `Intent` explicites et implicites, `Serializable`, `Bundle`, `BroadcastReceiver`).

### 8.2 Perspectives
- Reprogrammation automatique des alarmes après un redémarrage du téléphone (`RECEIVE_BOOT_COMPLETED`).
- Possibilité de modifier ou supprimer une entrée dans le journal de santé.
- Export ou partage simple de l'historique du journal avec un proche ou un médecin.
