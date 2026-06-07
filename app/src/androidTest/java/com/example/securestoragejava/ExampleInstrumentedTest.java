package com.example.securestoragejava;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Tests instrumentés – s'exécutent sur émulateur ou device physique.
 * Tester ici : SharedPreferences, EncryptedSharedPreferences, fichiers.
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.securestoragejava", appContext.getPackageName());
    }
}
