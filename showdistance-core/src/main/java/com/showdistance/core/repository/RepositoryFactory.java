package com.showdistance.core.repository;

import java.nio.file.Path;

/**
 * Фабрика репозиториев.
 * - create(Path)       → CommunicationCenterRepository
 * - createResult(Path) → DistanceResultRepository
 * Реализация выбирается по расширению файла.
 */
public final class RepositoryFactory {

    private RepositoryFactory() {
    }

    public static CommunicationCenterRepository createCenterRepository(Path filePath) {
        String name = filePath.getFileName().toString().toLowerCase();
        if (name.endsWith(".csv")) return new CsvCommunicationCenterRepository(filePath);
        if (name.endsWith(".json")) return new JsonCommunicationCenterRepository(filePath);
        if (name.endsWith(".xml")) return new XmlCommunicationCenterRepository(filePath);
        throw new IllegalArgumentException(
                "Неподдерживаемый формат для центров: " + filePath);
    }

    public static DistanceResultRepository createResultRepository(Path filePath) {
        String name = filePath.getFileName().toString().toLowerCase();
        if (name.endsWith(".csv")) return new CsvDistanceResultRepository(filePath);
        if (name.endsWith(".json")) return new JsonDistanceResultRepository(filePath);
        if (name.endsWith(".xml")) return new XmlDistanceResultRepository(filePath);
        throw new IllegalArgumentException(
                "Неподдерживаемый формат для результатов: " + filePath);
    }
}