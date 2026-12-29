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

@DisplayName("JsonCommunicationCenterRepository")
class JsonCommunicationCenterRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private JsonCommunicationCenterRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("centers.json");
        Files.writeString(file, "[]");
        repo = new JsonCommunicationCenterRepository(file);
    }

    @Test
    @DisplayName("findAll: пустой массив → пустой список")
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
        assertNull(restored.get(0).getDistrictName());
        assertNull(restored.get(0).getDistrictCenterCoordinate());
    }

    @Test
    @DisplayName("replaceAll → findAll: несколько центров с районами")
    void roundTripWithDistricts() {
        List<CommunicationCenter> originals = List.of(
                new CommunicationCenter("A", new GeoPoint(1, 2), "R", new GeoPoint(1, 2),
                        "D1", new GeoPoint(1.1, 2.1), "C1"),
                new CommunicationCenter("B", new GeoPoint(3, 4), "R", new GeoPoint(3, 4),
                        "D2", new GeoPoint(3.1, 4.1), "C2")
        );
        repo.replaceAll(originals);

        List<CommunicationCenter> restored = repo.findAll();
        assertEquals(2, restored.size());
        assertEquals("D1", restored.get(0).getDistrictName());
        assertEquals("D2", restored.get(1).getDistrictName());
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
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("findAll: несуществующий файл → DataAccessException")
    void findAllMissingFile() {
        Path missing = tempDir.resolve("nope.json");
        assertThrows(DataAccessException.class,
                () -> new JsonCommunicationCenterRepository(missing).findAll());
    }

    @Test
    @DisplayName("findAll: битый JSON → DataAccessException")
    void findAllBrokenJson() throws IOException {
        Files.writeString(file, "{ not valid json [");
        assertThrows(DataAccessException.class, repo::findAll);
    }

    @Test
    @DisplayName("replaceAll: пустой список → пустой массив")
    void replaceAllEmpty() throws IOException {
        repo.replaceAll(List.of());
        assertTrue(repo.findAll().isEmpty());
    }
}