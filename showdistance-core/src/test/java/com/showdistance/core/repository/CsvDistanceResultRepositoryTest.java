package com.showdistance.core.repository;

import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CsvDistanceResultRepository")
class CsvDistanceResultRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private CsvDistanceResultRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("results.csv");
        Files.writeString(file, "");
        repo = new CsvDistanceResultRepository(file);
    }

    @Test
    @DisplayName("findAll: пустой файл → пустой список")
    void findAllEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("round-trip: один результат со всеми полями")
    void roundTripFull() {
        DistanceResult original = DistanceResult.builder()
                .labelOne("Московская").labelTwo("Ленинградская")
                .pointOne(new GeoPoint(55.7558, 37.6173))
                .pointTwo(new GeoPoint(59.9343, 30.3351))
                .nameOne("УС-Москва").nameTwo("УС-СПб")
                .codeOne("MSK-001").codeTwo("SPB-001")
                .zoneCode("Зона 4").zoneKm("601_1200_km")
                .kilometers(634.93)
                .build();

        repo.replaceAll(List.of(original));
        List<DistanceResult> restored = repo.findAll();

        assertEquals(1, restored.size());
        DistanceResult r = restored.get(0);
        assertEquals("Московская", r.labelOne());
        assertEquals("Ленинградская", r.labelTwo());
        assertEquals(new GeoPoint(55.7558, 37.6173), r.pointOne());
        assertEquals(new GeoPoint(59.9343, 30.3351), r.pointTwo());
        assertEquals("УС-Москва", r.nameOne());
        assertEquals("УС-СПб", r.nameTwo());
        assertEquals("MSK-001", r.codeOne());
        assertEquals("SPB-001", r.codeTwo());
        assertEquals("Зона 4", r.zoneCode());
        assertEquals("601_1200_km", r.zoneKm());
        assertEquals(634.93, r.kilometers(), 0.001);
    }

    @Test
    @DisplayName("round-trip: null-поля → пустые → null")
    void roundTripNulls() {
        DistanceResult original = DistanceResult.builder()
                .kilometers(0.0)
                .build();
        repo.replaceAll(List.of(original));

        DistanceResult restored = repo.findAll().get(0);
        assertNull(restored.labelOne());
        assertNull(restored.labelTwo());
        assertNull(restored.pointOne());
        assertNull(restored.pointTwo());
        assertNull(restored.nameOne());
        assertNull(restored.codeTwo());
        assertNull(restored.zoneCode());
        assertEquals(0.0, restored.kilometers(), 0.0001);
    }

    @Test
    @DisplayName("replaceAll: несколько результатов")
    void replaceAllMultiple() {
        repo.replaceAll(List.of(
                result("A", "B", 10.0),
                result("C", "D", 20.0),
                result("E", "F", 30.0)));
        assertEquals(3, repo.findAll().size());
    }

    @Test
    @DisplayName("append: новый результат → true")
    void appendNew() {
        DistanceResult r = result("A", "B", 10.0);
        assertTrue(repo.append(r));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("append: дубликат → false")
    void appendDuplicate() {
        DistanceResult r = result("A", "B", 10.0);
        assertTrue(repo.append(r));
        assertFalse(repo.append(r));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("findAll: строка с неверным числом полей пропускается")
    void findAllMalformedSkipped() throws IOException {
        Files.writeString(file,
                "only;three;fields\n" +
                        result("A", "B", 10.0).toString() + "\n");

        List<DistanceResult> restored = repo.findAll();
        assertEquals(1, restored.size());
        assertEquals(10.0, restored.get(0).kilometers(), 0.0001);
    }

    @Test
    @DisplayName("findAll: несуществующий файл → DataAccessException")
    void findAllMissingFile() {
        Path missing = tempDir.resolve("nope.csv");
        assertThrows(DataAccessException.class,
                () -> new CsvDistanceResultRepository(missing).findAll());
    }

    private static DistanceResult result(String a, String b, double km) {
        return DistanceResult.builder()
                .labelOne(a).labelTwo(b)
                .pointOne(new GeoPoint(1, 2))
                .pointTwo(new GeoPoint(3, 4))
                .nameOne(a).nameTwo(b)
                .codeOne("C1").codeTwo("C2")
                .zoneCode("Зона 1").zoneKm("0_50_km")
                .kilometers(km)
                .build();
    }
}