package com.example.securestoragejava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestion des préférences non sensibles via SharedPreferences.
 *
 * Règles appliquées :
 * - MODE_PRIVATE : fichier privé à l'application.
 * - apply()  : écriture asynchrone, recommandée pour l'UI (pas de valeur retour).
 * - commit() : écriture synchrone, utile si confirmation immédiate requise.
 * - Aucune donnée sensible (token, mot de passe) stockée ici.
 */
public final class AppPrefs {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_NAME   = "pref_name";
    private static final String KEY_LANG   = "pref_lang";
    private static final String KEY_THEME  = "pref_theme";

    // Classe utilitaire : pas d'instanciation.
    private AppPrefs() {}

    /**
     * Sauvegarde nom, langue, thème.
     *
     * @param sync true  → commit() bloquant avec valeur de retour
     *             false → apply() non bloquant (recommandé pour UI)
     * @return true si OK (toujours true pour apply())
     */
    public static boolean save(Context context, String name, String lang, String theme, boolean sync) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit()
                .putString(KEY_NAME,  name)
                .putString(KEY_LANG,  lang)
                .putString(KEY_THEME, theme);

        if (sync) {
            return editor.commit();   // Synchrone, retourne succès/échec
        } else {
            editor.apply();           // Asynchrone, pas de retour
            return true;
        }
    }

    /**
     * Charge les préférences stockées.
     * Valeurs par défaut : name="", lang="fr", theme="system".
     */
    public static Triple load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String name  = prefs.getString(KEY_NAME,  "");
        String lang  = prefs.getString(KEY_LANG,  "fr");
        String theme = prefs.getString(KEY_THEME, "system");
        return new Triple(name, lang, theme);
    }

    /**
     * Efface toutes les préférences (nettoyage complet).
     */
    public static void clear(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
               .edit()
               .clear()
               .apply();
    }

    // ─────────────────────────────────────────
    // Conteneur léger sans dépendances externes
    // ─────────────────────────────────────────

    public static final class Triple {
        public final String name;
        public final String lang;
        public final String theme;

        public Triple(String name, String lang, String theme) {
            this.name  = name;
            this.lang  = lang;
            this.theme = theme;
        }
    }
}
