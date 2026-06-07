package com.example.securestoragejava.files;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Lecture/écriture de fichiers texte UTF-8 en stockage interne.
 *
 * Caractéristiques :
 * - Privé à l'application : MODE_PRIVATE.
 * - Aucune permission requise.
 * - Chemin : /data/data/<package>/files/<fileName>
 * - Encodage UTF-8 imposé pour stabilité multiplateforme.
 */
public final class InternalTextStore {

    private InternalTextStore() {}

    /**
     * Écrit un fichier texte en UTF-8 dans le stockage interne.
     *
     * @param fileName Nom du fichier (ex: "note.txt")
     * @param content  Contenu à écrire
     */
    public static void writeUtf8(Context context, String fileName, String content) throws Exception {
        try (FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Lit un fichier texte UTF-8 depuis le stockage interne.
     *
     * @param fileName Nom du fichier
     * @return Contenu du fichier
     * @throws Exception si le fichier est absent ou illisible
     */
    public static String readUtf8(Context context, String fileName) throws Exception {
        try (FileInputStream fis = context.openFileInput(fileName)) {
            byte[] bytes = fis.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    /**
     * Supprime un fichier interne.
     *
     * @return true si supprimé, false si absent ou erreur
     */
    public static boolean delete(Context context, String fileName) {
        return context.deleteFile(fileName);
    }

    /**
     * Vérifie l'existence d'un fichier interne.
     */
    public static boolean exists(Context context, String fileName) {
        java.io.File file = new java.io.File(context.getFilesDir(), fileName);
        return file.exists();
    }
}
