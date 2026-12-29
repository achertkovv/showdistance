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

@DisplayName("XmlDistanceResultRepository")
class XmlDistanceResultRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private XmlDistanceResultRepository repo;

    @BeforeEach
    void setUp() throws IOException {
        file = tempDir.resolve("results.xml");
        Files.writeString(file, "<ArrayList/>");
        repo = new XmlDistanceResultRepository(file);
    }

    @Test
    @DisplayName("findAll: пустой список → пустой результат")
    void findAllEmpty() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    @DisplayName("round-trip: результат со всеми полями")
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
        DistanceResult restored = repo.findAll().get(0);

        assertEquals(original.labelOne(), restored.labelOne());
        assertEquals(original.pointOne(), restored.pointOne());
        assertEquals(original.pointTwo(), restored.pointTwo());
        assertEquals(original.kilometers(), restored.kilometers(), 0.001);
    }

    @Test
    @DisplayName("round-trip: null-поля")
    void roundTripNulls() {
        DistanceResult original = DistanceResult.builder().kilometers(0.0).build();
        repo.replaceAll(List.of(original));

        DistanceResult restored = repo.findAll().get(0);
        assertNull(restored.labelOne());
        assertNull(restored.pointOne());
    }

    @Test
    @DisplayName("append: новый результат → true")
    void appendNew() {
        assertTrue(repo.append(result("A", "B", 10.0)));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    @DisplayName("append: дубликат → false")
    void appendDuplicate() {
        DistanceResult r = result("A", "B", 10.0);
        assertTrue(repo.append(r));
        assertFalse(repo.append(r));
    }

    @Test
    @DisplayName("findAll: несуществующий файл → DataAccessException")
    void findAllMissingFile() {
        Path missing = tempDir.resolve("nope.xml");
        assertThrows(DataAccessException.class,
                () -> new XmlDistanceResultRepository(missing).findAll());
    }

    @Test
    @DisplayName("findAll: битый XML → DataAccessException")
    void findAllBrokenXml() throws IOException {
        Files.writeString(file, "<broken><unclosed>");
        assertThrows(DataAccessException.class, repo::findAll);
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