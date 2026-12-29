package com.showdistance.core.repository;

import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("XmlCommunicationCenterRepository")
class XmlCommunicationCenterRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private XmlCommunicationCenterRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("centers.xml");
        Files.writeString(file, "<ArrayList/>");
        repo = new XmlCommunicationCenterRepository(file);
    }

    @Test
    @DisplayName("findAll: пустой список → пустой результат")
    void findAllEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("replaceAll → findAll: round-trip одного центра")
    void roundTripSingle() {
        CommunicationCenter original = new CommunicationCenter(
                "УС-Москва", new GeoPoint(55.7558, 37.6173),
                "Московская", new GeoPoint(55.7558, 37.6173),
                null, null, "MSK-001");

        repo.replaceAll(List.of(original));
        List<CommunicationCenter> restored = repo.findAll();

        assertEquals(1, restored.size());
        assertEquals(original.getName(), restored.get(0).getName());
        assertEquals(original.getCoordinate(), restored.get(0).getCoordinate());
        assertEquals(original.getRegionalName(), restored.get(0).getRegionalName());
        assertEquals(original.getCode(), restored.get(0).getCode());
    }

    @Test
    @DisplayName("replaceAll → findAll: несколько центров")
    void roundTripMultiple() {
        List<CommunicationCenter> originals = List.of(
                new CommunicationCenter("A", new GeoPoint(1, 2), "R", new GeoPoint(1, 2),
                        "D1", new GeoPoint(1.1, 2.1), "C1"),
                new CommunicationCenter("B", new GeoPoint(3, 4), "R", new GeoPoint(3, 4),
                        null, null, "C2")
        );
        repo.replaceAll(originals);

        List<CommunicationCenter> restored = repo.findAll();
        assertEquals(2, restored.size());
        assertEquals("D1", restored.get(0).getDistrictName());
        assertNull(restored.get(1).getDistrictName());
    }

    @Test
    @DisplayName("append: новый центр → true")
    void appendNew() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-Новый", new GeoPoint(1, 2), "R", new GeoPoint(1, 2), null, null, "NEW");
        assertTrue(repo.append(cc));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("append: дубликат → false")
    void appendDuplicate() {
        CommunicationCenter cc = new CommunicationCenter(
                "УС-1", new GeoPoint(1, 2), "R", new GeoPoint(1, 2), null, null, "C");
        assertTrue(repo.append(cc));
        assertFalse(repo.append(cc));
    }

    @Test
    @DisplayName("findAll: несуществующий файл → DataAccessException")
    void findAllMissingFile() {
        Path missing = tempDir.resolve("nope.xml");
        assertThrows(DataAccessException.class,
                () -> new XmlCommunicationCenterRepository(missing).findAll());
    }

    @Test
    @DisplayName("findAll: битый XML → DataAccessException")
    void findAllBrokenXml() throws IOException {
        Files.writeString(file, "<not-valid><unclosed>");
        assertThrows(DataAccessException.class, repo::findAll);
    }
}