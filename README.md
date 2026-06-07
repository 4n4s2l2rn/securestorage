# SecureStorageLabJava

> **Lab 14 — Sauvegarde des données & Sécurité Android (Java)**  
> GCDSTE — ENSA Marrakech | Android Development Lab

---

## 🎯 Objectif

Application Android de démonstration complète de la **persistance locale sécurisée** sous Android en Java. Ce lab couvre les cinq mécanismes de stockage officiels en appliquant une checklist stricte de sécurité.

---

## ✨ Fonctionnalités couvertes

| # | Mécanisme | Classe | Sécurité |
|---|-----------|--------|----------|
| 1 | `SharedPreferences` | `AppPrefs` | `MODE_PRIVATE`, `apply()` vs `commit()` |
| 2 | `EncryptedSharedPreferences` | `SecurePrefs` | AES256-GCM, MasterKey Keystore |
| 3 | Fichiers internes (texte UTF-8) | `InternalTextStore` | Privé, sans permission |
| 4 | Fichiers internes (JSON) | `StudentsJsonStore` | `org.json`, fallback liste vide |
| 5 | Cache temporaire | `CacheStore` | Purgeable, régénérable uniquement |
| 6 | Stockage externe app-specific | `ExternalAppFilesStore` | Pas de données sensibles |

---

## 🏗️ Architecture du projet

```
SecureStorageLabJava/
├── app/
│   ├── build.gradle                          # Config Gradle, dépendances
│   ├── proguard-rules.pro                    # Règles ProGuard
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           # Manifest (aucune permission réseau)
│       │   ├── java/com/example/securestoragejava/
│       │   │   ├── ui/
│       │   │   │   └── MainActivity.java     # Activité principale (UI complète)
│       │   │   ├── prefs/
│       │   │   │   ├── AppPrefs.java         # SharedPreferences (non sensible)
│       │   │   │   └── SecurePrefs.java      # EncryptedSharedPreferences (token)
│       │   │   ├── files/
│       │   │   │   ├── InternalTextStore.java # Fichiers texte UTF-8
│       │   │   │   └── StudentsJsonStore.java # Sérialisation JSON
│       │   │   ├── cache/
│       │   │   │   └── CacheStore.java       # Cache temporaire + purge
│       │   │   ├── external/
│       │   │   │   └── ExternalAppFilesStore.java  # Externe app-specific
│       │   │   └── model/
│       │   │       └── Student.java          # Modèle de données
│       │   └── res/
│       │       ├── layout/activity_main.xml  # UI principale (ScrollView)
│       │       └── values/
│       │           ├── strings.xml
│       │           ├── colors.xml
│       │           └── themes.xml
│       ├── test/                             # Tests unitaires (JVM)
│       └── androidTest/                      # Tests instrumentés (device/émulateur)
├── gradle/wrapper/
│   └── gradle-wrapper.properties
├── build.gradle                              # Config root Gradle
├── settings.gradle                           # Modules inclus
├── gradle.properties                         # Options JVM, AndroidX
├── local.properties                          # SDK path (à configurer, non versionné)
└── README.md
```

---

## 🚀 Installation & lancement

### Prérequis

- **Android Studio** Iguana (2023.2+) ou supérieur
- **JDK 17** (inclus dans Android Studio)
- **SDK Android** API 24+ (Android 7.0 Nougat)
- Connexion Internet pour télécharger les dépendances Gradle (première fois)

### Étapes

```bash
# 1. Cloner le projet
git clone https://github.com/<votre-username>/SecureStorageLabJava.git
cd SecureStorageLabJava

# 2. Configurer local.properties (non versionné)
# Éditer local.properties et définir le chemin vers votre SDK Android :
# sdk.dir=/Users/yourname/Library/Android/sdk         # macOS
# sdk.dir=/home/yourname/Android/Sdk                  # Linux
# sdk.dir=C:\Users\yourname\AppData\Local\Android\Sdk # Windows

# 3. Ouvrir dans Android Studio
# File → Open → sélectionner le dossier SecureStorageLabJava

# 4. Synchroniser Gradle
# Build → Sync Project with Gradle Files

# 5. Lancer sur émulateur ou device (API 24+)
# Run → Run 'app'
```

---

## 📋 Guide d'utilisation

### Section 1+2 : Préférences & Token

1. Saisir un **nom** dans le champ utilisateur.
2. Sélectionner une **langue** (fr/en/ar).
3. Activer le **switch thème sombre** si souhaité.
4. Saisir un **token** (champ masqué — inputType password).
5. Appuyer sur **"Sauvegarder prefs"**.
6. **Fermer et relancer** l'application.
7. Appuyer sur **"Charger prefs"** → nom/langue/thème restaurés, `tokenLength > 0`.

> ✅ Vérification : aucun token en clair dans Logcat (`adb logcat | grep SecureStorageJava`).

### Section 3 : Fichiers internes (JSON)

1. Appuyer sur **"Sauvegarder fichier JSON"** → crée `students.json` et `note.txt`.
2. Vérifier dans **Device File Explorer** : `/data/data/com.example.securestoragejava/files/`
3. Appuyer sur **"Charger fichier JSON"** → affiche 3 étudiants.

### Section 4 : Cache temporaire

1. Appuyer sur **"Écrire cache"** → crée `last_ui.txt` dans `/cache/`.
2. Vérifier dans Device File Explorer : `/data/data/com.example.securestoragejava/cache/`
3. Appuyer sur **"Purger cache"** → fichiers supprimés, compteur affiché.

### Section 5 : Stockage externe app-specific

1. Appuyer sur **"Exporter externe"**.
2. Le chemin absolu est affiché (`/sdcard/Android/data/<pkg>/files/export.txt`).
3. Vérifier via ADB : `adb shell ls /sdcard/Android/data/com.example.securestoragejava/files/`

### Nettoyage global

Appuyer sur **"Effacer tout"** → efface prefs, prefs chiffrées, fichiers, cache.

---

## 🔒 Checklist sécurité (12 points)

| # | Règle | Implémentation |
|---|-------|----------------|
| ✅ 1 | Aucun token/mdp dans Logcat | `Log.d(TAG, "tokenLength=" + len)` uniquement |
| ✅ 2 | `EncryptedSharedPreferences` pour secrets | `SecurePrefs` + `MasterKey.KeyScheme.AES256_GCM` |
| ✅ 3 | `MODE_PRIVATE` partout | `AppPrefs`, `InternalTextStore`, `StudentsJsonStore` |
| ✅ 4 | Token masqué UI | `android:inputType="textPassword"` |
| ✅ 5 | Nettoyage complet | `clearAll()` → 5 nettoyages cumulés |
| ✅ 6 | Cache = données temporaires uniquement | `CacheStore` sans secrets |
| ✅ 7 | Export externe = app-specific (pas public) | `getExternalFilesDir(null)` |
| ✅ 8 | Exceptions gérées sans fuite d'info | `sanitizeError()` → max 80 car. |
| ✅ 9 | Encodage UTF-8 imposé | `StandardCharsets.UTF_8` partout |
| ✅ 10 | Token non affiché en clair | Longueur uniquement dans l'UI |
| ✅ 11 | Device File Explorer vérifiable | Chemins affichés dans l'UI |
| ✅ 12 | Rotation/expiration conceptuelle | `isTokenExpired()`, `loadTokenCreatedAt()` |

---

## 🛠️ Technologies utilisées

| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 8 (sourceCompatibility) | Langage principal |
| Android SDK | API 24–34 | Runtime |
| AndroidX AppCompat | 1.6.1 | Compatibilité UI |
| Material Components | 1.11.0 | Thème et boutons |
| **AndroidX Security Crypto** | 1.1.0-alpha06 | `EncryptedSharedPreferences`, `MasterKey` |
| org.json | SDK inclus | Sérialisation JSON sans dépendance externe |
| Gradle | 8.4 | Build system |
| Android Gradle Plugin | 8.2.2 | Build Android |

---

## 🗂️ Fichiers générés à l'exécution

| Fichier | Chemin sur le device | Type |
|---------|----------------------|------|
| `app_prefs.xml` | `/data/data/<pkg>/shared_prefs/` | Prefs claires (XML) |
| `secure_prefs.xml` | `/data/data/<pkg>/shared_prefs/` | Prefs chiffrées (AES) |
| `students.json` | `/data/data/<pkg>/files/` | JSON interne |
| `note.txt` | `/data/data/<pkg>/files/` | Texte UTF-8 |
| `last_ui.txt` | `/data/data/<pkg>/cache/` | Cache temporaire |
| `export.txt` | `/sdcard/Android/data/<pkg>/files/` | Export externe |

---

## 🔧 Dépannage

### Sync Gradle échoue (`security-crypto` introuvable)

```
Build → Sync Project with Gradle Files
```
Vérifier que `google()` et `mavenCentral()` sont présents dans `settings.gradle`.

### Crash sur `EncryptedSharedPreferences`

- Vérifier API ≥ 24.
- Tester sur un émulateur x86_64 avec Play Services.
- L'exception est capturée et affichée de façon générique dans l'UI.

### Fichiers invisibles dans Device File Explorer

- Lancer l'app **au moins une fois** et déclencher une sauvegarde.
- Vérifier le **bon package** : `com.example.securestoragejava`.
- Chemin : `Device File Explorer → data → data → com.example.securestoragejava → files`

### `getExternalFilesDir()` retourne `null`

- L'émulateur doit avoir un **stockage externe simulé** activé.
- Dans AVD Manager → éditer l'émulateur → SD Card → ajouter 512 Mo.

---

## 📚 Concepts clés

### `apply()` vs `commit()`

```java
// apply() — asynchrone, recommandé pour l'UI
editor.apply();       // Pas de valeur de retour

// commit() — synchrone, retourne un booléen
boolean ok = editor.commit();  // Attendre la fin de l'écriture
```

### Flux de chiffrement `EncryptedSharedPreferences`

```
Token en clair
    │
    ▼
MasterKey (Android Keystore, AES256-GCM)
    │
    ▼
EncryptedSharedPreferences
 ├─ Clé chiffrée (AES256-SIV)
 └─ Valeur chiffrée (AES256-GCM)
    │
    ▼
Fichier secure_prefs.xml (sur disque, contenu chiffré)
```

### Rotation de token (concept implémenté)

```java
// À la sauvegarde : timestamp de création stocké
SecurePrefs.saveToken(ctx, token);     // stocke aussi System.currentTimeMillis()

// À la lecture : vérification d'expiration (7 jours)
boolean expired = SecurePrefs.isTokenExpired(ctx, 7 * 24 * 60 * 60 * 1000L);
if (expired) { /* Invalider, demander renouvellement */ }
```

---

## 👩‍💻 Auteure

**Yousra (Rain N.)**  
Étudiante en Génie Cybersécurité des Systèmes et Technologies (GCDSTE)  
ENSA Marrakech — 4ème année

---

## 📄 Licence

Ce projet est réalisé à des fins pédagogiques dans le cadre du Lab 14 de développement Android.  
Libre d'utilisation pour l'apprentissage et les révisions.
