package com.example.securestoragejava.files;

import android.content.Context;

import com.example.securestoragejava.model.Student;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persistance d'une liste d'étudiants en JSON (org.json, inclus dans Android SDK).
 *
 * Format JSON :
 * [
 *   {"id": 1, "name": "Amina", "age": 20},
 *   ...
 * ]
 *
 * Comportement :
 * - Fichier absent ou corrompu → retourne une liste vide (pas d'exception propagée).
 * - Encodage UTF-8 imposé.
 * - Stockage interne privé (MODE_PRIVATE).
 */
public final class StudentsJsonStore {

    public static final String FILE_NAME = "students.json";

    private StudentsJsonStore() {}

    /**
     * Sérialise et sauvegarde la liste en JSON.
     */
    public static void save(Context context, List<Student> students) throws Exception {
        String json = toJson(students);
        try (var fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Charge et désérialise la liste depuis le fichier JSON.
     * En cas d'erreur (absent, malformé), retourne une liste vide.
     */
    public static List<Student> load(Context context) {
        try (var fis = context.openFileInput(FILE_NAME)) {
            byte[] bytes = fis.readAllBytes();
            String json = new String(bytes, StandardCharsets.UTF_8);
            return fromJson(json);
        } catch (Exception e) {
            // Fichier absent ou JSON corrompu : retour sécurisé
            return Collections.emptyList();
        }
    }

    /**
     * Supprime le fichier JSON.
     *
     * @return true si supprimé, false sinon
     */
    public static boolean delete(Context context) {
        return context.deleteFile(FILE_NAME);
    }

    // ─────────────────────────────────────────
    // Serialisation / Désérialisation
    // ─────────────────────────────────────────

    private static String toJson(List<Student> students) throws Exception {
        JSONArray arr = new JSONArray();
        for (Student s : students) {
            JSONObject obj = new JSONObject();
            obj.put("id",   s.id);
            obj.put("name", s.name);
            obj.put("age",  s.age);
            arr.put(obj);
        }
        return arr.toString();
    }

    private static List<Student> fromJson(String json) throws Exception {
        JSONArray arr = new JSONArray(json);
        List<Student> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            list.add(new Student(
                    obj.getInt("id"),
                    obj.getString("name"),
                    obj.getInt("age")
            ));
        }
        return list;
    }
}
