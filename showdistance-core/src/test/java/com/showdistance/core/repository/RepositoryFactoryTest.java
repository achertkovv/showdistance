package com.showdistance.core.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("RepositoryFactory — выбор реализации по расширению")
class RepositoryFactoryTest {

    @TempDir
    Path tempDir;

    // ---------- createCenterRepository ----------

    @Test
    @DisplayName("createCenterRepository: .csv → CsvCommunicationCenterRepository")
    void centerCsv() {
        CommunicationCenterRepository repo =
                RepositoryFactory.createCenterRepository(tempDir.resolve("data.csv"));
        assertInstanceOf(CsvCommunicationCenterRepository.class, repo);
    }

    @Test
    @DisplayName("createCenterRepository: .json → JsonCommunicationCenterRepository")
    void centerJson() {
        CommunicationCenterRepository repo =
                RepositoryFactory.createCenterRepository(tempDir.resolve("data.json"));
        assertInstanceOf(JsonCommunicationCenterRepository.class, repo);
    }

    @Test
    @DisplayName("createCenterRepository: .xml → XmlCommunicationCenterRepository")
    void centerXml() {
        CommunicationCenterRepository repo =
                RepositoryFactory.createCenterRepository(tempDir.resolve("data.xml"));
        assertInstanceOf(XmlCommunicationCenterRepository.class, repo);
    }

    @ParameterizedTest(name = "createCenterRepository: {0} → IllegalArgumentException")
    @ValueSource(strings = {"data.txt", "data", "data.yaml", "data.properties"})
    void centerUnsupportedExtension(String filename) {
        assertThrows(IllegalArgumentException.class,
                () -> RepositoryFactory.createCenterRepository(tempDir.resolve(filename)));
    }

    // ---------- createResultRepository ----------

    @Test
    @DisplayName("createResultRepository: .csv → CsvDistanceResultRepository")
    void resultCsv() {
        DistanceResultRepository repo =
                RepositoryFactory.createResultRepository(tempDir.resolve("out.csv"));
        assertInstanceOf(CsvDistanceResultRepository.class, repo);
    }

    @Test
    @DisplayName("createResultRepository: .json → JsonDistanceResultRepository")
    void resultJson() {
        DistanceResultRepository repo =
                RepositoryFactory.createResultRepository(tempDir.resolve("out.json"));
        assertInstanceOf(JsonDistanceResultRepository.class, repo);
    }

    @Test
    @DisplayName("createResultRepository: .xml → XmlDistanceResultRepository")
    void resultXml() {
        DistanceResultRepository repo =
                RepositoryFactory.createResultRepository(tempDir.resolve("out.xml"));
        assertInstanceOf(XmlDistanceResultRepository.class, repo);
    }

    @ParameterizedTest(name = "createResultRepository: {0} → IllegalArgumentException")
    @ValueSource(strings = {"out.txt", "out", "out.yaml"})
    void resultUnsupportedExtension(String filename) {
        assertThrows(IllegalArgumentException.class,
                () -> RepositoryFactory.createResultRepository(tempDir.resolve(filename)));
    }

    // ---------- регистр расширения ----------

    @Test
    @DisplayName("Расширение регистронезависимо: .JSON === .json")
    void caseInsensitiveExtension() {
        assertInstanceOf(JsonCommunicationCenterRepository.class,
                RepositoryFactory.createCenterRepository(tempDir.resolve("DATA.JSON")));
        assertInstanceOf(CsvDistanceResultRepository.class,
                RepositoryFactory.createResultRepository(tempDir.resolve("OUT.CSV")));
    }
}