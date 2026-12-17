package com.allotech.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

class FileStorageUtilTest {

    @TempDir
    Path tempDir;

    @AfterEach
    void resetConfig() {
        AppConfig.reinitialiser();
    }

    @Test
    void copierVersStockageEtVerifieExistence() throws Exception {
        Path cfg = tempDir.resolve("test.properties");
        Path uploadsDir = tempDir.resolve("uploads_test");
        Files.writeString(cfg, "stockage.dossier=" + uploadsDir.toString().replace("\\", "/") + "\n",
                StandardCharsets.UTF_8);
        AppConfig.charger(cfg);

        Path src = tempDir.resolve("mon cv test.pdf");
        Files.writeString(src, "PDF-DATA", StandardCharsets.UTF_8);

        String stored = FileStorageUtil.copierVersStockage(src.toFile(), "cv");
        assertTrue(stored.contains("/cv/"));
        assertTrue(FileStorageUtil.existe(stored));
        assertFalse(FileStorageUtil.existe(null));
        assertEquals("Aucun", FileStorageUtil.nomFichier("", "Aucun"));
    }

    @Test
    void copierFichierInexistantLanceErreur() {
        assertThrows(IllegalArgumentException.class,
                () -> FileStorageUtil.copierVersStockage(new File("introuvable_xyz.png"), "photos"));
    }
}
