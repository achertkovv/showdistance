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

@DisplayName("CsvCommunicationCenterRepository")
class CsvCommunicationCenterRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private CsvCommunicationCenterRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("centers.csv");
        Files.writeString(file, "");
        repo = new CsvCommunicationCenterRepository(file);
    }

    // ---------- findAll ----------

    @Test
    @DisplayName("findAll: пустой файл → пустой список")
    void findAllEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("findAll: одна строка → один центр")
    void findAllSingle() throws IOException {
        CommunicationCenter cc = sample("УС-А", "CODE-A");
        Files.writeString(file, cc.toCsvString() + "\n");

        List<CommunicationCenter> result = repo.findAll();
        assertEquals(1, result.size());
        assertEquals("УС-А", result.get(0).getName());
        assertEquals("CODE-A", result.get(0).getCode());
    }

    @Test
    @DisplayName("findAll: несколько строк → сортировка по имени")
    void findAllSorted() throws IOException {
        Files.writeString(file,
                sample("УС-В", "C").toCsvString() + "\n" +
                        sample("УС-А", "A").toCsvString() + "\n" +
                        sample("УС-Б", "B").toCsvString() + "\n");

        List<CommunicationCenter> result = repo.findAll();
        assertEquals(3, result.size());
        assertEquals("УС-А", result.get(0).getName());
        assertEquals("УС-Б", result.get(1).getName());
        assertEquals("УС-В", result.get(2).getName());
    }

    @Test
    @DisplayName("findAll: пустые строки игнорируются")
    void findAllBlankLines() throws IOException {
        Files.writeString(file, "\n" + sample("A", "A").toCsvString() + "\n\n");
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("findAll: строка с неверным числом полей пропускается")
    void findAllMalformedSkipped() throws IOException {
        Files.writeString(file, "too;few;fields\n" + sample("A", "A").toCsvString() + "\n");
        List<CommunicationCenter> result = repo.findAll();
        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getName());
    }

    @Test
    @DisplayName("findAll: несуществующий файл → DataAccessException")
    void findAllMissingFile() {
        Path missing = tempDir.resolve("nope.csv");
        CsvCommunicationCenterRepository missingRepo = new CsvCommunicationCenterRepository(missing);
        assertThrows(DataAccessException.class, missingRepo::findAll);
    }

    // ---------- replaceAll ----------

    @Test
    @DisplayName("replaceAll: перезаписывает существующий файл")
    void replaceAll() throws IOException {
        Files.writeString(file, "old content\n");

        CommunicationCenter cc = sample("УС-Новый", "NEW");
        repo.replaceAll(List.of(cc));

        String content = Files.readString(file);
        assertFalse(content.contains("old content"));
        assertTrue(content.contains("УС-Новый"));
    }

    @Test
    @DisplayName("replaceAll: пустой список → пустой файл")
    void replaceAllEmpty() throws IOException {
        Files.writeString(file, "something\n");
        repo.replaceAll(List.of());
        assertEquals("", Files.readString(file));
    }

    @Test
    @DisplayName("replaceAll: несколько центров")
    void replaceAllMultiple() throws IOException {
        repo.replaceAll(List.of(
                sample("A", "A"),
                sample("B", "B"),
                sample("C", "C")));

        assertEquals(3, repo.findAll().size());
    }

    // ---------- append ----------

    @Test
    @DisplayName("append: новая строка → true, файл растёт")
    void appendNew() {
        CommunicationCenter cc = sample("УС-Новый", "NEW");
        assertTrue(repo.append(cc));
        assertEquals(1, repo.findAll().size());
        assertEquals("УС-Новый", repo.findAll().get(0).getName());
    }

    @Test
    @DisplayName("append: дубликат → false, файл не меняется")
    void appendDuplicate() {
        CommunicationCenter cc = sample("УС-А", "A");
        assertTrue(repo.append(cc));
        assertFalse(repo.append(cc));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("append: несколько разных центров")
    void appendMultiple() {
        assertTrue(repo.append(sample("A", "A")));
        assertTrue(repo.append(sample("B", "B")));
        assertTrue(repo.append(sample("C", "C")));
        assertEquals(3, repo.findAll().size());
    }

    // ---------- round-trip ----------

    @Test
    @DisplayName("round-trip: replaceAll → findAll возвращает те же данные")
    void roundTrip() {
        CommunicationCenter original = new CommunicationCenter(
                "УС-Москва",
                new GeoPoint(55.7558, 37.6173),
                "Московская",
                new GeoPoint(55.7558, 37.6173),
                "Химкинский",
                new GeoPoint(55.8970, 37.4297),
                "MSK-001");

        repo.replaceAll(List.of(original));
        List<CommunicationCenter> restored = repo.findAll();

        assertEquals(1, restored.size());
        assertEquals(original.getName(), restored.get(0).getName());
        assertEquals(original.getCoordinate(), restored.get(0).getCoordinate());
        assertEquals(original.getRegionalName(), restored.get(0).getRegionalName());
        assertEquals(original.getRegionalCenterCoordinate(), restored.get(0).getRegionalCenterCoordinate());
        assertEquals(original.getDistrictName(), restored.get(0).getDistrictName());
        assertEquals(original.getDistrictCenterCoordinate(), restored.get(0).getDistrictCenterCoordinate());
        assertEquals(original.getCode(), restored.get(0).getCode());
    }

    @Test
    @DisplayName("round-trip: null-поля переживают сериализацию")
    void roundTripNulls() {
        CommunicationCenter original = new CommunicationCenter(
                "УС-1", new GeoPoint(1.0, 2.0), "R", new GeoPoint(1.0, 2.0),
                null, null, "C");
        repo.replaceAll(List.of(original));

        CommunicationCenter restored = repo.findAll().get(0);
        assertNull(restored.getDistrictName());
        assertNull(restored.getDistrictCenterCoordinate());
    }

    private static CommunicationCenter sample(String name, String code) {
        GeoPoint p = new GeoPoint(55.0, 37.0);
        return new CommunicationCenter(name, p, "Московская", p, null, null, code);
    }
}