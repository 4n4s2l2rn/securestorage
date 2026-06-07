package com.example.securestoragejava.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.securestoragejava.R;
import com.example.securestoragejava.cache.CacheStore;
import com.example.securestoragejava.external.ExternalAppFilesStore;
import com.example.securestoragejava.files.InternalTextStore;
import com.example.securestoragejava.files.StudentsJsonStore;
import com.example.securestoragejava.model.Student;
import com.example.securestoragejava.prefs.AppPrefs;
import com.example.securestoragejava.prefs.SecurePrefs;

import java.util.Arrays;
import java.util.List;

/**
 * Activité principale du Lab 14 – Sauvegarde des données & sécurité Android.
 *
 * Démonstrations couvertes :
 * 1. SharedPreferences (apply vs commit, MODE_PRIVATE).
 * 2. EncryptedSharedPreferences (token chiffré, jamais loggé).
 * 3. Fichiers internes : texte UTF-8 + JSON (org.json).
 * 4. Cache temporaire (cacheDir, purge).
 * 5. Stockage externe app-specific (getExternalFilesDir).
 * 6. Nettoyage complet (clearAll).
 *
 * Règles de sécurité :
 * - Aucun token ni mot de passe dans Logcat.
 * - Token masqué dans l'UI (inputType="textPassword").
 * - Longueur uniquement affichée (pas le contenu).
 * - MODE_PRIVATE partout.
 * - Exceptions gérées sans fuite d'information.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SecureStorageJava";

    // Langues disponibles
    private final List<String> LANGS = Arrays.asList("fr", "en", "ar");

    // ─── Vues ────────────────────────────────
    private EditText etName;
    private EditText etToken;
    private Spinner  spLang;
    private Switch   swDark;
    private TextView tvResult;

    // ─────────────────────────────────────────
    // Cycle de vie
    // ─────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Liaison des vues
        etName   = findViewById(R.id.etName);
        etToken  = findViewById(R.id.etToken);
        spLang   = findViewById(R.id.spLang);
        swDark   = findViewById(R.id.swDark);
        tvResult = findViewById(R.id.tvResult);

        setupLangSpinner();
        bindButtons();

        // Chargement initial des prefs au démarrage
        loadPrefsToUi();
    }

    // ─────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────

    private void setupLangSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                LANGS
        );
        spLang.setAdapter(adapter);
    }

    private void bindButtons() {
        // Section 1+2 : Prefs
        Button btnSavePrefs = findViewById(R.id.btnSavePrefs);
        Button btnLoadPrefs = findViewById(R.id.btnLoadPrefs);
        btnSavePrefs.setOnClickListener(v -> savePrefs());
        btnLoadPrefs.setOnClickListener(v -> loadPrefsToUi());

        // Section 3 : Fichiers JSON
        Button btnSaveJson = findViewById(R.id.btnSaveJson);
        Button btnLoadJson = findViewById(R.id.btnLoadJson);
        btnSaveJson.setOnClickListener(v -> saveJsonFile());
        btnLoadJson.setOnClickListener(v -> loadJsonFile());

        // Section 4 : Cache
        Button btnWriteCache = findViewById(R.id.btnWriteCache);
        Button btnPurgeCache = findViewById(R.id.btnPurgeCache);
        btnWriteCache.setOnClickListener(v -> writeCacheEntry());
        btnPurgeCache.setOnClickListener(v -> purgeCache());

        // Section 5 : Externe
        Button btnExportExternal = findViewById(R.id.btnExportExternal);
        btnExportExternal.setOnClickListener(v -> exportToExternal());

        // Nettoyage global
        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> clearAll());
    }

    // ─────────────────────────────────────────
    // Section 1+2 : Préférences & Token
    // ─────────────────────────────────────────

    /**
     * Sauvegarde les préférences UI + le token chiffré.
     * SÉCURITÉ : token jamais loggé.
     */
    private void savePrefs() {
        String name  = etName.getText().toString().trim();
        String lang  = LANGS.get(Math.max(0, spLang.getSelectedItemPosition()));
        String theme = swDark.isChecked() ? "dark" : "light";

        // Sauvegarde des prefs non sensibles (apply = asynchrone)
        boolean ok = AppPrefs.save(this, name, lang, theme, false);

        // Sauvegarde du token chiffré (si non vide)
        String token = etToken.getText().toString();
        if (!token.isBlank()) {
            try {
                SecurePrefs.saveToken(this, token);
                // SÉCURITÉ : log uniquement la longueur, jamais le token
                Log.d(TAG, "Token chiffré sauvegardé, longueur=" + token.length());
            } catch (Exception e) {
                showResult("Erreur chiffrement token : " + sanitizeError(e));
                return;
            }
        }

        // Log non sensible uniquement
        Log.d(TAG, "Prefs sauvegardées ok=" + ok +
                   ", name=" + name + ", lang=" + lang + ", theme=" + theme);

        // Mise à jour du cache UI (données non sensibles)
        try {
            CacheStore.write(this, "last_ui.txt",
                    "name=" + name + ", lang=" + lang + ", theme=" + theme);
        } catch (Exception ignored) { /* Cache non critique */ }

        showResult(
                "✅ Sauvegarde prefs terminée.\n" +
                "━━━━━━━━━━━━━━━━━━━━━━\n" +
                "name  = " + name  + "\n" +
                "lang  = " + lang  + "\n" +
                "theme = " + theme + "\n" +
                "token : " + (token.isBlank() ? "non fourni" : "stocké chiffré (" + token.length() + " car.)")
        );
    }

    /**
     * Charge les préférences et les injecte dans l'UI.
     * SÉCURITÉ : affiche uniquement la longueur du token.
     */
    private void loadPrefsToUi() {
        AppPrefs.Triple triple = AppPrefs.load(this);

        etName.setText(triple.name);
        swDark.setChecked("dark".equals(triple.theme));
        int idx = LANGS.indexOf(triple.lang);
        spLang.setSelection(idx >= 0 ? idx : 0);

        // Longueur du token uniquement (jamais le contenu)
        int tokenLen = 0;
        boolean tokenExpired = false;
        try {
            String token = SecurePrefs.loadToken(this);
            tokenLen = token != null ? token.length() : 0;
            // Vérification rotation : expiration à 7 jours
            tokenExpired = SecurePrefs.isTokenExpired(this, 7L * 24 * 60 * 60 * 1000);
        } catch (Exception ignored) { /* Prefs chiffrées absentes */ }

        Log.d(TAG, "Prefs chargées name=" + triple.name +
                   ", lang=" + triple.lang + ", theme=" + triple.theme +
                   ", tokenLength=" + tokenLen);

        showResult(
                "📥 Chargement prefs terminé.\n" +
                "━━━━━━━━━━━━━━━━━━━━━━\n" +
                "name        = " + triple.name  + "\n" +
                "lang        = " + triple.lang  + "\n" +
                "theme       = " + triple.theme + "\n" +
                "tokenLength = " + tokenLen     + "\n" +
                "tokenExpired= " + tokenExpired
        );
    }

    // ─────────────────────────────────────────
    // Section 3 : Fichiers internes
    // ─────────────────────────────────────────

    /**
     * Sauvegarde students.json + note.txt en stockage interne.
     */
    private void saveJsonFile() {
        List<Student> students = Arrays.asList(
                new Student(1, "Amina", 20),
                new Student(2, "Omar",  21),
                new Student(3, "Sara",  19)
        );

        try {
            StudentsJsonStore.save(this, students);
            InternalTextStore.writeUtf8(this, "note.txt",
                    "Sauvegarde JSON effectuée (UTF-8). Étudiants : " + students.size());
        } catch (Exception e) {
            showResult("❌ Erreur sauvegarde JSON : " + sanitizeError(e));
            return;
        }

        Log.d(TAG, "Fichiers internes écrits : students.json, note.txt (" + students.size() + " étudiants)");
        showResult(
                "💾 Sauvegarde fichier JSON terminée.\n" +
                "━━━━━━━━━━━━━━━━━━━━━━\n" +
                "students.json → " + students.size() + " entrées\n" +
                "note.txt      → créé\n" +
                "Chemin : /data/data/" + getPackageName() + "/files/"
        );
    }

    /**
     * Charge et affiche le contenu de students.json + note.txt.
     */
    private void loadJsonFile() {
        List<Student> students = StudentsJsonStore.load(this);

        String note;
        try {
            note = InternalTextStore.readUtf8(this, "note.txt");
        } catch (Exception e) {
            note = "(note.txt absent — sauvegardez d'abord)";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("📂 Chargement fichier JSON terminé.\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("note  = ").append(note).append("\n");
        sb.append("étudiants = ").append(students.size()).append("\n");
        for (Student s : students) {
            sb.append("  • id=").append(s.id)
              .append(", name=").append(s.name)
              .append(", age=").append(s.age)
              .append("\n");
        }

        Log.d(TAG, "Fichier JSON chargé : students=" + students.size());
        showResult(sb.toString());
    }

    // ─────────────────────────────────────────
    // Section 4 : Cache
    // ─────────────────────────────────────────

    /**
     * Écrit un fichier temporaire dans le cache.
     */
    private void writeCacheEntry() {
        String content = "UI snapshot — " + new java.util.Date().toString();
        try {
            CacheStore.write(this, "last_ui.txt", content);
            long sizeBytes = CacheStore.getCacheSizeBytes(this);
            showResult(
                    "🗂️ Cache écrit.\n" +
                    "━━━━━━━━━━━━━━━━━━━━━━\n" +
                    "Fichier : last_ui.txt\n" +
                    "Contenu : " + content + "\n" +
                    "Taille cache : " + sizeBytes + " octets\n" +
                    "Chemin : /data/data/" + getPackageName() + "/cache/"
            );
            Log.d(TAG, "Cache écrit : last_ui.txt");
        } catch (Exception e) {
            showResult("❌ Erreur écriture cache : " + sanitizeError(e));
        }
    }

    /**
     * Purge tous les fichiers du cache.
     */
    private void purgeCache() {
        int deleted = CacheStore.purge(this);
        Log.d(TAG, "Cache purgé : " + deleted + " fichier(s) supprimé(s)");
        showResult(
                "🧹 Cache purgé.\n" +
                "━━━━━━━━━━━━━━━━━━━━━━\n" +
                "Fichiers supprimés : " + deleted
        );
    }

    // ─────────────────────────────────────────
    // Section 5 : Stockage externe app-specific
    // ─────────────────────────────────────────

    /**
     * Exporte un fichier vers le stockage externe app-specific.
     */
    private void exportToExternal() {
        String content = "Export généré le " + new java.util.Date().toString() +
                         "\nApplication : " + getPackageName();
        try {
            String path = ExternalAppFilesStore.write(this, "export.txt", content);
            if (path == null) {
                showResult("❌ Stockage externe indisponible (émulateur sans SD virtuelle ?)");
                return;
            }

            // Vérification en lecture
            String readBack = ExternalAppFilesStore.read(this, "export.txt");
            Log.d(TAG, "Export externe OK : " + path);

            showResult(
                    "📤 Export externe terminé.\n" +
                    "━━━━━━━━━━━━━━━━━━━━━━\n" +
                    "Chemin : " + path + "\n" +
                    "Lecture vérification : " + (content.equals(readBack) ? "✅ OK" : "❌ Écart") + "\n" +
                    "Remarque : app-specific, supprimé à la désinstallation.\n" +
                    "Aucune permission READ/WRITE_EXTERNAL_STORAGE requise."
            );
        } catch (Exception e) {
            showResult("❌ Erreur export externe : " + sanitizeError(e));
        }
    }

    // ─────────────────────────────────────────
    // Nettoyage global
    // ─────────────────────────────────────────

    /**
     * Nettoyage complet : prefs, prefs chiffrées, fichiers, cache.
     * SÉCURITÉ : aucune donnée sensible loggée.
     */
    private void clearAll() {
        // 1. Préférences non sensibles
        AppPrefs.clear(this);

        // 2. Préférences chiffrées
        try {
            SecurePrefs.clear(this);
        } catch (Exception ignored) { /* Déjà absent */ }

        // 3. Fichiers internes
        StudentsJsonStore.delete(this);
        InternalTextStore.delete(this, "note.txt");

        // 4. Cache
        int purged = CacheStore.purge(this);

        // 5. Fichier externe
        ExternalAppFilesStore.delete(this, "export.txt");

        // 6. Reset UI
        etName.setText("");
        etToken.setText("");
        swDark.setChecked(false);
        spLang.setSelection(0);

        Log.d(TAG, "Nettoyage complet terminé (aucune donnée sensible loggée). cache_purged=" + purged);

        showResult(
                "🗑️ Nettoyage complet terminé.\n" +
                "━━━━━━━━━━━━━━━━━━━━━━\n" +
                "app_prefs    : effacé\n" +
                "secure_prefs : effacé\n" +
                "students.json: supprimé\n" +
                "note.txt     : supprimé\n" +
                "export.txt   : supprimé\n" +
                "cache purgé  : " + purged + " fichier(s)"
        );
    }

    // ─────────────────────────────────────────
    // Utilitaires
    // ─────────────────────────────────────────

    /**
     * Affiche un message dans la TextView résultat.
     */
    private void showResult(String message) {
        tvResult.setText(message);
    }

    /**
     * Sanitize une exception pour l'affichage : pas de stack trace,
     * pas de chemin interne ni de détail potentiellement sensible.
     */
    private String sanitizeError(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) return e.getClass().getSimpleName();
        // Limiter la longueur pour éviter tout débordement d'information
        return msg.length() > 80 ? msg.substring(0, 80) + "…" : msg;
    }
}
