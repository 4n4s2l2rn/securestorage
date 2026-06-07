package com.example.securestoragejava;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires locaux (JVM) – ne nécessitent pas d'émulateur.
 * Tester ici : logique pure (sérialisation JSON, validation, etc.)
 */
public class ExampleUnitTest {

    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    /**
     * Exemple : vérifier qu'un token vide est détecté comme absent.
     */
    @Test
    public void emptyToken_isBlank() {
        String token = "";
        assertTrue("Token vide doit être considéré absent", token.isBlank());
    }
}
