package com.example.securestoragejava.cache;

import android.content.Context;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Gestion du stockage temporaire via cacheDir.
 *
 * Règles :
 * - cacheDir (/data/data/<package>/cache/) : supprimable par Android ou l'utilisateur.
 * - Ne stocker que des données régénérables (état UI, résumés temporaires).
 * - Ne JAMAIS stocker de secrets dans le cache.
 * - purge() : nettoyage manuel explicite.
 *
 * Chemin : /data/data/<package>/cache/<fileName>
 */
public final class CacheStore {

    private CacheStore() {}

    /**
     * Écrit un fichier texte UTF-8 dans le répertoire cache.
     *
     * @param fileName Nom du fichier (ex: "last_ui.txt")
     * @param content  Contenu texte
     */
    public static void write(Context context, String fileName, String content) throws Exception {
        File file = new File(context.getCacheDir(), fileName);
        Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
    }

    /**
     * Lit un fichier texte UTF-8 depuis le cache.
     *
     * @return Contenu du fichier, ou null si absent
     */
    public static String read(Context context, String fileName) throws Exception {
        File file = new File(context.getCacheDir(), fileName);
        if (!file.exists()) return null;
        return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    /**
     * Supprime un fichier spécifique du cache.
     *
     * @return true si supprimé
     */
    public static boolean deleteFile(Context context, String fileName) {
        File file = new File(context.getCacheDir(), fileName);
        return file.exists() && file.delete();
    }

    /**
     * Purge tous les fichiers du répertoire cache.
     * Ne supprime pas les sous-répertoires.
     *
     * @return Nombre de fichiers supprimés
     */
    public static int purge(Context context) {
        File cacheDir = context.getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files == null) return 0;

        int deleted = 0;
        for (File f : files) {
            if (f.isFile() && f.delete()) {
                deleted++;
            }
        }
        return deleted;
    }

    /**
     * Retourne la taille totale du cache en octets.
     * Utile pour afficher l'occupation mémoire.
     */
    public static long getCacheSizeBytes(Context context) {
        File cacheDir = context.getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files == null) return 0L;

        long size = 0L;
        for (File f : files) {
            if (f.isFile()) size += f.length();
        }
        return size;
    }
}
