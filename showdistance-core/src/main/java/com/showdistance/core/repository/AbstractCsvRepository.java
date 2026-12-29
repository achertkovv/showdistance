package com.showdistance.core.repository;

import com.showdistance.core.exception.DataAccessException;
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

/**
 * Общий базовый класс для CSV-хранилищ.
 * Берёт на себя всю «обвязку»: проверку существования файла,
 * чтение строк, пропуск пустых и битых, запись, обработку IOException.
 * Наследнику остаётся реализовать parse() и format().
 */
@Slf4j
public abstract class AbstractCsvRepository<T> implements Repository<T> {

    protected static final String SEP = ";";

    protected final Path filePath;
    protected final int fieldCount;

    protected AbstractCsvRepository(Path filePath, int fieldCount) {
        this.filePath = filePath;
        this.fieldCount = fieldCount;
    }

    /**
     * Разобрать одну строку CSV в элемент.
     */
    protected abstract T parse(String[] fields);

    /**
     * Преобразовать элемент в строку CSV.
     */
    protected abstract String format(T item);

    /**
     * Компаратор для сортировки результата findAll().
     * Возвращает null по умолчанию — значит «без сортировки».
     * Наследники могут переопределить, чтобы задать порядок
     * (например, для CommunicationCenter — по имени, как было в CsvFileUtils).
     */
    protected Comparator<T> comparator() {
        return null;
    }

    @Override
    public List<T> findAll() {
        if (!Files.exists(filePath)) {
            throw new DataAccessException("Файл не существует: " + filePath);
        }
        List<T> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) continue;
                String[] parts = line.split(SEP, -1);
                if (parts.length != fieldCount) {
                    log.warn("Пропущена строка {} (полей: {}, ожидалось {})",
                            i + 1, parts.length, fieldCount);
                    continue;
                }
                list.add(parse(parts));
            }
        } catch (IOException e) {
            throw new DataAccessException("Ошибка чтения файла: " + filePath, e);
        }
        Comparator<T> cmp = comparator();
        if (cmp != null) {
            list.sort(cmp);
        }
        return list;
    }

    @Override
    public void replaceAll(List<T> items) {
        try {
            List<String> lines = items.stream()
                    .map(this::format)
                    .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Ошибка записи файла: " + filePath, e);
        }
    }

    @Override
    public boolean append(T item) {
        String newLine = format(item);
        // Проверка на дубликат: сравниваем по строковому представлению.
        if (findAll().stream().map(this::format).anyMatch(l -> l.equals(newLine))) {
            return false;
        }
        try {
            Files.writeString(filePath, newLine + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            throw new DataAccessException("Ошибка добавления в файл: " + filePath, e);
        }
    }
}