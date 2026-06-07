package com.example.securestoragejava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

/**
 * Stockage chiffré des secrets via EncryptedSharedPreferences.
 *
 * Règles de sécurité appliquées :
 * ✓ MasterKey utilise le Keystore Android (AES256_GCM).
 * ✓ Clés   chiffrées : AES256_SIV.
 * ✓ Valeurs chiffrées : AES256_GCM.
 * ✓ Token jamais loggé (afficher uniquement la longueur).
 * ✓ Exceptions remontées à l'UI sans fuite d'information sensible.
 *
 * Concept de rotation (à implémenter en prod) :
 * - Stocker également la date de création du token (KEY_TOKEN_CREATED_AT).
 * - À la lecture, comparer avec Date.now() et invalider si délai dépassé.
 * - Forcer un renouvellement via l'interface ou un rappel silencieux.
 */
public final class SecurePrefs {

    private static final String PREFS_NAME        = "secure_prefs";
    private static final String KEY_API_TOKEN     = "secure_api_token";
    // Rotation conceptuelle : date de création
    private static final String KEY_TOKEN_CREATED = "secure_token_created_at";

    private SecurePrefs() {}

    /**
     * Construit l'instance EncryptedSharedPreferences.
     * Lance Exception si le Keystore ou le contexte est invalide.
     */
    private static SharedPreferences securePrefs(Context context) throws Exception {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    /**
     * Sauvegarde le token chiffré + timestamp de création.
     * NE PAS LOGGER LE TOKEN.
     */
    public static void saveToken(Context context, String token) throws Exception {
        // SÉCURITÉ : ne jamais logger le token ici.
        securePrefs(context).edit()
                .putString(KEY_API_TOKEN, token)
                .putLong(KEY_TOKEN_CREATED, System.currentTimeMillis())
                .apply();
    }

    /**
     * Lit le token chiffré.
     * Retourne "" si absent.
     */
    public static String loadToken(Context context) throws Exception {
        return securePrefs(context).getString(KEY_API_TOKEN, "");
    }

    /**
     * Retourne le timestamp de création du token (ms depuis epoch).
     * Retourne -1 si absent.
     * Utilisé pour vérifier l'expiration (rotation conceptuelle).
     */
    public static long loadTokenCreatedAt(Context context) throws Exception {
        return securePrefs(context).getLong(KEY_TOKEN_CREATED, -1L);
    }

    /**
     * Vérifie si le token est expiré selon un délai maximal en ms.
     * Exemple : isTokenExpired(ctx, 7 * 24 * 60 * 60 * 1000L) → expiration 7 jours.
     */
    public static boolean isTokenExpired(Context context, long maxAgeMs) throws Exception {
        long created = loadTokenCreatedAt(context);
        if (created < 0) return true; // Pas de date = considéré expiré
        return (System.currentTimeMillis() - created) > maxAgeMs;
    }

    /**
     * Efface tous les secrets chiffrés (nettoyage complet).
     */
    public static void clear(Context context) throws Exception {
        securePrefs(context).edit().clear().apply();
    }
}
