package com.showdistance.core.io;

import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.model.CommunicationCenter;
import com.showdistance.core.service.DistanceResult;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class CsvFileUtils {
    private static final String SEP = ";";
    private static final int FIELDS = 10;

    public List<CommunicationCenter> readSourceData(Path filePath) {
        if (!Files.exists(filePath)) {
            throw new DataAccessException("Файл не существует: " + filePath);
        }

        List<CommunicationCenter> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) continue;

                String[] parts = line.split(SEP, -1);
                if (parts.length != FIELDS) {
                    log.warn("Пропущена строка {} (полей: {}, ожидалось {})",
                            i + 1, parts.length, FIELDS);
                    continue;
                }
                list.add(new CommunicationCenter(
                        parts[0], parts[1], parts[2],
                        parts[3], parts[4], parts[5],
                        parts[6], parts[7], parts[8],
                        parts[9]));
            }
        } catch (IOException e) {
            log.error("Не удалось прочитать файл {}", filePath, e);
            throw new DataAccessException("Ошибка чтения файла: " + filePath, e);
        }

        list.sort(Comparator.comparing(c -> c.getName() == null ? "" : c.getName()));
        log.info("Прочитано {} центров из {}", list.size(), filePath);
        return list;
    }

    public void replaceSourceData(Path filePath, List<CommunicationCenter> list) {
        if (!Files.exists(filePath)) {
            throw new DataAccessException("Файл не существует: " + filePath);
        }
        List<String> lines = list.stream()
                .map(CommunicationCenter::toCsvString)
                .collect(Collectors.toList());
        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            log.info("Записано {} центров в {}", list.size(), filePath);
        } catch (IOException e) {
            log.error("Не удалось записать файл {}", filePath, e);
            throw new DataAccessException("Ошибка записи файла: " + filePath, e);
        }
    }

    public boolean appendSourceData(Path filePath, CommunicationCenter cc) {
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("Файл не существует: " + filePath);
        }
        String newLine = cc.toCsvString();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.stream().anyMatch(l -> l.equals(newLine))) {
                log.debug("Строка уже есть в файле — пропускаем");
                return false;
            }
            String toWrite = newLine + System.lineSeparator();
            Files.writeString(filePath, toWrite, StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND);
            log.info("Добавлен центр {} в {}", cc.getName(), filePath);
            return true;
        } catch (IOException e) {
            throw new DataAccessException("Ошибка добавления в файл: " + filePath, e);
        }
    }

    public void saveData(Path filePath, List<DistanceResult> results, boolean isAppend) {
        try {
            StringBuilder sb = new StringBuilder();
            for (DistanceResult dr : results) {
                sb.append(dr.toString()).append(System.lineSeparator());
            }
            if (isAppend) {
                Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
            log.info("Сохранено {} результатов в {}", results.size(), filePath);
        } catch (IOException e) {
            log.error("Не удалось сохранить результаты в {}", filePath, e);
            throw new DataAccessException("Ошибка записи результатов в " + filePath, e);
        }
    }
}