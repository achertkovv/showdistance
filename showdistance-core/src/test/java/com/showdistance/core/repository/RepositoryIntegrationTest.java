package com.showdistance.core.repository;

import com.showdistance.core.distance.HaversineDistanceStrategy;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;
import com.showdistance.core.service.DistanceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Полный цикл: запись CommunicationCenter → чтение → расчёт → запись DistanceResult.
 * Формат выбирается по расширению файла — одинаковый сценарий для CSV/JSON/XML.
 */
@DisplayName("Интеграция: репозитории + DistanceService")
class RepositoryIntegrationTest {

    @TempDir
    Path tempDir;

    private final DistanceService service =
            new DistanceService(new HaversineDistanceStrategy());

    @ParameterizedTest(name = "Формат: *.{0}")
    @ValueSource(strings = {"csv", "json", "xml"})
    void fullCycle(String ext) throws IOException {
        // Подготовка: два файла центров разных областей
        Path file1 = tempDir.resolve("first." + ext);
        Path file2 = tempDir.resolve("second." + ext);
        Path out = tempDir.resolve("results." + ext);

        CommunicationCenterRepository repo1 = createRepo(file1, ext);
        CommunicationCenterRepository repo2 = createRepo(file2, ext);

        repo1.replaceAll(List.of(
                new CommunicationCenter("УС-Москва", new GeoPoint(55.7558, 37.6173),
                        "Московская", new GeoPoint(55.7558, 37.6173),
                        null, null, "MSK")));
        repo2.replaceAll(List.of(
                new CommunicationCenter("УС-СПб", new GeoPoint(59.9343, 30.3351),
                        "Ленинградская", new GeoPoint(59.9343, 30.3351),
                        null, null, "SPB")));

        // Чтение
        List<CommunicationCenter> first = repo1.findAll();
        List<CommunicationCenter> second = repo2.findAll();
        assertEquals(1, first.size());
        assertEquals(1, second.size());

        // Расчёт
        List<DistanceResult> results = service.calculateBetween(first, second);
        assertEquals(1, results.size());
        assertTrue(results.get(0).kilometers() > 500);

        // Сохранение результатов
        DistanceResultRepository outRepo = RepositoryFactory.createResultRepository(out);
        outRepo.replaceAll(results);

        // Обратное чтение
        List<DistanceResult> restored = outRepo.findAll();
        assertEquals(1, restored.size());
        assertEquals(results.get(0).kilometers(),
                restored.get(0).kilometers(), 0.001);
    }

    private CommunicationCenterRepository createRepo(Path file, String ext) throws IOException {
        // Для CSV/JSON/XML — начальное содержимое, чтобы repo.findAll() работал
        switch (ext) {
            case "csv" -> Files.writeString(file, "");
            case "json" -> Files.writeString(file, "[]");
            case "xml" -> Files.writeString(file, "<ArrayList/>");
        }
        return RepositoryFactory.createCenterRepository(file);
    }
}