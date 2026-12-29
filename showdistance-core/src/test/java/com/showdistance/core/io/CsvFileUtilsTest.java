package com.showdistance.core.io;

import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CsvFileUtils — чтение/запись CSV")
class CsvFileUtilsTest {

    @TempDir
    Path tempDir;

    private final CsvFileUtils csv = new CsvFileUtils();

    private static final String VALID_LINE_1 =
            "УС-А;55.7558;37.6173;Московская;55.7558;37.6173;;;;CODE-A";
    private static final String VALID_LINE_2 =
            "УС-Б;59.9343;30.3351;Ленинградская;59.9343;30.3351;;;;CODE-B";

    // ---------- readSourceData ----------

    @Test
    @DisplayName("Чтение валидного CSV")
    void readValidCsv() throws IOException {
        Path file = tempDir.resolve("in.csv");
        Files.writeString(file, VALID_LINE_1 + "\n" + VALID_LINE_2 + "\n");

        List<CommunicationCenter> result = csv.readSourceData(file);
        assertEquals(2, result.size());
        assertEquals("УС-А", result.get(0).getName());
        assertEquals("Московская", result.get(0).getRegionalName());
        assertEquals("УС-Б", result.get(1).getName());
        assertEquals("Ленинградская", result.get(1).getRegionalName());
    }

    @Test
    @DisplayName("Строки сортируются по имени")
    void sortedByName() throws IOException {
        Path file = tempDir.resolve("in.csv");
        Files.writeString(file,
                "УС-В;1;1;R;1;1;;;;C\n" +
                        "УС-А;1;1;R;1;1;;;;A\n" +
                        "УС-Б;1;1;R;1;1;;;;B\n");

        List<CommunicationCenter> result = csv.readSourceData(file);
        assertEquals("УС-А", result.get(0).getName());
        assertEquals("УС-Б", result.get(1).getName());
        assertEquals("УС-В", result.get(2).getName());
    }

    @Test
    @DisplayName("Пустые строки игнорируются")
    void blankLinesIgnored() throws IOException {
        Path file = tempDir.resolve("in.csv");
        Files.writeString(file, "\n" + VALID_LINE_1 + "\n\n" + VALID_LINE_2 + "\n");

        List<CommunicationCenter> result = csv.readSourceData(file);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Строки с неверным числом полей пропускаются")
    void malformedLinesSkipped() throws IOException {
        Path file = tempDir.resolve("in.csv");
        Files.writeString(file, "too;few;fields\n" + VALID_LINE_1 + "\n");

        List<CommunicationCenter> result = csv.readSourceData(file);
        assertEquals(1, result.size());
        assertEquals("УС-А", result.get(0).getName());
    }

    @Test
    @DisplayName("Несуществующий файл → IllegalArgumentException")
    void missingFileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> csv.readSourceData(tempDir.resolve("nope.csv")));
    }

    @Test
    @DisplayName("Пустой файл → пустой список")
    void emptyFile() throws IOException {
        Path file = tempDir.resolve("empty.csv");
        Files.writeString(file, "");
        assertTrue(csv.readSourceData(file).isEmpty());
    }

    // ---------- replaceSourceData ----------

    @Test
    @DisplayName("replaceSourceData перезаписывает файл")
    void replaceOverwrites() throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, "old content\n");

        CommunicationCenter cc = center("УС-Новый", "Московская", "NEW");
        csv.replaceSourceData(file, List.of(cc));

        String content = Files.readString(file);
        assertFalse(content.contains("old content"));
        assertTrue(content.contains("УС-Новый"));
    }

    @Test
    @DisplayName("replaceSourceData: несуществующий файл → IllegalArgumentException")
    void replaceMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> csv.replaceSourceData(tempDir.resolve("nope.csv"), List.of()));
    }

    // ---------- appendSourceData ----------

    @Test
    @DisplayName("appendSourceData добавляет новую строку")
    void appendNewLine() throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, "line1\n");

        CommunicationCenter cc = center("УС-Новый", "Московская", "NEW");
        boolean added = csv.appendSourceData(file, cc);

        assertTrue(added);
        String content = Files.readString(file);
        assertTrue(content.contains("line1"));
        assertTrue(content.contains("УС-Новый"));
    }

    @Test
    @DisplayName("appendSourceData: дубликат → false, файл не меняется")
    void appendDuplicateReturnsFalse() throws IOException {
        CommunicationCenter cc = center("УС-Новый", "Московская", "NEW");
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, cc.toCsvString() + "\n");

        boolean added = csv.appendSourceData(file, cc);
        assertFalse(added);
    }

    @Test
    @DisplayName("appendSourceData: в пустой файл")
    void appendToEmptyFile() throws IOException {
        Path file = tempDir.resolve("data.csv");
        Files.writeString(file, "");

        CommunicationCenter cc = center("УС-Новый", "Московская", "NEW");
        boolean added = csv.appendSourceData(file, cc);

        assertTrue(added);
        assertTrue(Files.readString(file).contains("УС-Новый"));
    }

    @Test
    @DisplayName("appendSourceData: несуществующий файл → IllegalArgumentException")
    void appendMissingFile() {
        CommunicationCenter cc = center("УС-Новый", "Московская", "NEW");
        assertThrows(IllegalArgumentException.class,
                () -> csv.appendSourceData(tempDir.resolve("nope.csv"), cc));
    }

    // ---------- saveData ----------

    @Test
    @DisplayName("saveData создаёт файл (isAppend=false)")
    void saveCreatesFile() throws IOException {
        Path out = tempDir.resolve("out.csv");
        DistanceResult r = result("A", "B", 100.0);

        csv.saveData(out, List.of(r), false);

        assertTrue(Files.exists(out));
        String content = Files.readString(out);
        assertTrue(content.contains("A"));
        assertTrue(content.contains("100.0"));
    }

    @Test
    @DisplayName("saveData перезаписывает существующий файл (isAppend=false)")
    void saveOverwritesExisting() throws IOException {
        Path out = tempDir.resolve("out.csv");
        Files.writeString(out, "old content\n");

        csv.saveData(out, List.of(result("A", "B", 100.0)), false);

        String content = Files.readString(out);
        assertFalse(content.contains("old content"));
        assertTrue(content.contains("A"));
    }

    @Test
    @DisplayName("saveData: isAppend=true дописывает в конец")
    void saveAppends() throws IOException {
        Path out = tempDir.resolve("out.csv");
        Files.writeString(out, "header\n");

        csv.saveData(out, List.of(result("A", "B", 100.0)), true);

        String content = Files.readString(out);
        assertTrue(content.contains("header"));
        assertTrue(content.contains("A"));
    }

    @Test
    @DisplayName("saveData с несколькими результатами")
    void saveMultipleResults() throws IOException {
        Path out = tempDir.resolve("out.csv");
        List<DistanceResult> results = List.of(
                result("A", "B", 10.0),
                result("C", "D", 20.0));

        csv.saveData(out, results, false);

        long lineCount = Files.readAllLines(out).size();
        assertEquals(2, lineCount);
    }

    // ---------- helpers ----------

    private static CommunicationCenter center(String name, String region, String code) {
        GeoPoint p = new GeoPoint(55.0, 37.0);
        return new CommunicationCenter(name, p, region, p, null, null, code);
    }

    private static DistanceResult result(String a, String b, double km) {
        return DistanceResult.builder()
                .labelOne(a).labelTwo(b)
                .nameOne(a).nameTwo(b)
                .codeOne("C1").codeTwo("C2")
                .zoneCode("Зона 3").zoneKm("101_600_km")
                .kilometers(km)
                .build();
    }
}