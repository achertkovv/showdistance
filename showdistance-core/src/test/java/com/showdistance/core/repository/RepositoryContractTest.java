package com.showdistance.core.repository;

import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Repository<T> — контракт для всех реализаций DistanceResultRepository")
class RepositoryContractTest {

    @TempDir
    Path tempDir;

    static Stream<Arguments> resultRepositories() {
        return Stream.of(
                Arguments.of("CSV",  ".csv",  ""),
                Arguments.of("JSON", ".json", "[]"),
                Arguments.of("XML",  ".xml",  "<ArrayList/>")
        );
    }

    @ParameterizedTest(name = "[{0}] пустой репозиторий → findAll пустой")
    @MethodSource("resultRepositories")
    void emptyRepository(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);
        assertTrue(repo.findAll().isEmpty());
    }

    @ParameterizedTest(name = "[{0}] replaceAll → findAll возвращает те же данные")
    @MethodSource("resultRepositories")
    void roundTrip(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);
        DistanceResult original = sample();

        repo.replaceAll(List.of(original));
        List<DistanceResult> restored = repo.findAll();

        assertEquals(1, restored.size());
        assertEquals(original.kilometers(), restored.get(0).kilometers(), 0.001);
        assertEquals(original.nameOne(), restored.get(0).nameOne());
        assertEquals(original.pointOne(), restored.get(0).pointOne());
    }

    @ParameterizedTest(name = "[{0}] append нового элемента → true, размер растёт")
    @MethodSource("resultRepositories")
    void appendNew(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);

        assertTrue(repo.append(sample()));
        assertEquals(1, repo.findAll().size());
    }

    @ParameterizedTest(name = "[{0}] append дубликата → false, размер не растёт")
    @MethodSource("resultRepositories")
    void appendDuplicate(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);
        DistanceResult sample = sample();

        assertTrue(repo.append(sample));
        assertFalse(repo.append(sample));
        assertEquals(1, repo.findAll().size());
    }

    @ParameterizedTest(name = "[{0}] replaceAll перезаписывает предыдущее содержимое")
    @MethodSource("resultRepositories")
    void replaceAllOverwrites(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);

        repo.replaceAll(List.of(sample("A", "B", 10.0)));
        repo.replaceAll(List.of(sample("C", "D", 20.0)));

        List<DistanceResult> restored = repo.findAll();
        assertEquals(1, restored.size());
        assertEquals("C", restored.get(0).nameOne());
        assertEquals(20.0, restored.get(0).kilometers(), 0.001);
    }

    @ParameterizedTest(name = "[{0}] несколько элементов → round-trip")
    @MethodSource("resultRepositories")
    void multipleItems(String name, String ext, String initialContent) throws IOException {
        DistanceResultRepository repo = createResultRepo(ext, initialContent);

        repo.replaceAll(List.of(
                sample("A", "B", 10.0),
                sample("C", "D", 20.0),
                sample("E", "F", 30.0)));

        assertEquals(3, repo.findAll().size());
    }

    // ---------- helpers ----------

    private DistanceResultRepository createResultRepo(String ext, String initialContent)
            throws IOException {
        Path file = tempDir.resolve("test" + ext);
        Files.writeString(file, initialContent);
        return RepositoryFactory.createResultRepository(file);
    }

    private static DistanceResult sample() {
        return sample("УС-Москва", "УС-СПб", 634.93);
    }

    private static DistanceResult sample(String a, String b, double km) {
        return DistanceResult.builder()
                .labelOne("Московская").labelTwo("Ленинградская")
                .pointOne(new GeoPoint(55.7558, 37.6173))
                .pointTwo(new GeoPoint(59.9343, 30.3351))
                .nameOne(a).nameTwo(b)
                .codeOne("MSK").codeTwo("SPB")
                .zoneCode("Зона 4").zoneKm("601_1200_km")
                .kilometers(km)
                .build();
    }
}