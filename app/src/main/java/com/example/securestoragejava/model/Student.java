package com.example.securestoragejava.model;

/**
 * Modèle simple représentant un étudiant.
 * Utilisé pour la sérialisation/désérialisation JSON (org.json).
 */
public final class Student {

    public final int id;
    public final String name;
    public final int age;

    public Student(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', age=" + age + '}';
    }
}
