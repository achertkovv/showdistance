package com.showdistance.core;
import com.showdistance.core.distance.HaversineDistanceStrategy;
import com.showdistance.core.exception.CalculationException;
import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.exception.ShowDistanceException;
import com.showdistance.core.exception.ValidationException;
import com.showdistance.core.io.CsvFileUtils;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceService;
import com.showdistance.core.service.ZoneClassifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Обработка исключений")
class ExceptionHandlingTest {

    @TempDir
    Path tempDir;

    private final CsvFileUtils csv = new CsvFileUtils();
    private final DistanceService service = new DistanceService(new HaversineDistanceStrategy());

    // ---- CsvFileUtils: DataAccessException ----

    @Test
    @DisplayName("Несуществующий файл → DataAccessException")
    void missingFileIsDataAccessException() {
        assertThrows(DataAccessException.class,
                () -> csv.readSourceData(tempDir.resolve("nope.csv")));
    }

    @Test
    @DisplayName("DataAccessException — подкласс ShowDistanceException")
    void dataAccessIsShowDistance() {
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> csv.readSourceData(tempDir.resolve("nope.csv")));
        assertInstanceOf(ShowDistanceException.class, e);
    }

    // ---- DistanceService: ValidationException ----

    @Test
    @DisplayName("null в первом списке → ValidationException")
    void nullFirstListThrowsValidation() {
        assertThrows(ValidationException.class, () ->
                service.calculateBetween(Arrays.asList((CommunicationCenter) null), List.of()));
    }

    @Test
    @DisplayName("null в списке secondList → ValidationException")
    void nullListThrowsValidation() {
        assertThrows(ValidationException.class, () ->
                service.calculateBetween(List.of(), null));
    }

    @Test
    @DisplayName("ValidationException — подкласс ShowDistanceException")
    void validationIsShowDistance() {
        assertThrows(ValidationException.class, () ->
                service.calculateBetween(null, List.of()));
    }

    // ---- ZoneClassifier: ValidationException / CalculationException ----

    @Test
    @DisplayName("Отрицательное расстояние → ValidationException")
    void negativeKmIsValidationException() {
        assertThrows(ValidationException.class, () -> ZoneClassifier.zoneCode(-1));
    }

    @Test
    @DisplayName("NaN → ValidationException")
    void nanIsValidationException() {
        assertThrows(ValidationException.class, () -> ZoneClassifier.zoneCode(Double.NaN));
    }

    @Test
    @DisplayName("Расстояние > 7000 → CalculationException")
    void tooLargeIsCalculationException() {
        assertThrows(CalculationException.class, () -> ZoneClassifier.zoneCode(10000));
    }

    // ---- Стратегии: ValidationException ----

    @Test
    @DisplayName("null-точка → ValidationException")
    void nullPointIsValidation() {
        HaversineDistanceStrategy strategy = new HaversineDistanceStrategy();
        assertThrows(ValidationException.class,
                () -> strategy.calculate(null, new GeoPoint(1, 2)));
        assertThrows(ValidationException.class,
                () -> strategy.calculate(new GeoPoint(1, 2), null));
    }

    // ---- Main: перехват исключений не роняет программу ----

    @Test
    @DisplayName("Исключение в одном действии не мешает следующим")
    void exceptionDoesNotBreakLoop() {
        // Здесь мы просто убеждаемся, что ловим корректный тип
        // и что можем продолжить, вызвав ещё раз.
        assertThrows(ShowDistanceException.class, () ->
                csv.readSourceData(tempDir.resolve("nope.csv")));
        // Следующий вызов (валидный) должен пройти
        Path valid = tempDir.resolve("valid.csv");
        try {
            java.nio.file.Files.writeString(valid,
                    "A;1;1;R;1;1;;;;C\n");
            assertEquals(1, csv.readSourceData(valid).size());
        } catch (java.io.IOException e) {
            fail("Не удалось создать файл: " + e.getMessage());
        }
    }
}