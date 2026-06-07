package com.example.securestoragejava.external;

import android.content.Context;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Export de fichiers vers le stockage externe app-specific.
 *
 * Caractéristiques :
 * - Chemin : /sdcard/Android/data/<package>/files/
 * - Aucune permission READ/WRITE_EXTERNAL_STORAGE requise (API 19+).
 * - Supprimé lors de la désinstallation de l'application.
 * - Accessible via ADB / Device File Explorer (pas via Files app sans permission).
 * - NE PAS utiliser pour données sensibles : préférer le stockage interne.
 *
 * Usage recommandé : exports utilisateur, logs non sensibles, fichiers partageables
 * via FileProvider (non implémenté ici pour simplifier le lab).
 */
public final class ExternalAppFilesStore {

    private ExternalAppFilesStore() {}

    /**
     * Écrit un fichier texte UTF-8 dans l'externe app-specific.
     *
     * @param fileName Nom du fichier (ex: "export.txt")
     * @param content  Contenu texte
     * @return Chemin absolu du fichier créé, ou null si stockage indisponible
     */
    public static String write(Context context, String fileName, String content) throws Exception {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return null;

        // Créer le répertoire si nécessaire
        if (!dir.exists() && !dir.mkdirs()) {
            throw new Exception("Impossible de créer le répertoire externe : " + dir.getAbsolutePath());
        }

        File file = new File(dir, fileName);
        Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
        return file.getAbsolutePath();
    }

    /**
     * Lit un fichier texte UTF-8 depuis l'externe app-specific.
     *
     * @return Contenu, ou null si absent ou stockage indisponible
     */
    public static String read(Context context, String fileName) throws Exception {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return null;

        File file = new File(dir, fileName);
        if (!file.exists()) return null;
        return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    /**
     * Supprime un fichier du stockage externe app-specific.
     *
     * @return true si supprimé
     */
    public static boolean delete(Context context, String fileName) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return false;

        File file = new File(dir, fileName);
        return file.exists() && file.delete();
    }

    /**
     * Retourne le chemin absolu du répertoire externe app-specific.
     * null si le stockage externe est indisponible.
     */
    public static String getDirectoryPath(Context context) {
        File dir = context.getExternalFilesDir(null);
        return dir != null ? dir.getAbsolutePath() : null;
    }
}
