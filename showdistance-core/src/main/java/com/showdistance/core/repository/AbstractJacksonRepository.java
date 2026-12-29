package com.showdistance.core.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.showdistance.core.exception.DataAccessException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Общий базовый класс для JSON/XML-хранилищ.
 * Разница между JSON и XML — только в конкретном ObjectMapper
 * (ObjectMapper vs XmlMapper). Всё остальное одинаково.
 */
// AbstractJacksonRepository — findAll abstract, base реализует replaceAll и append
public abstract class AbstractJacksonRepository<T> implements Repository<T> {

    protected final Path filePath;
    protected final ObjectMapper mapper;

    protected AbstractJacksonRepository(Path filePath, ObjectMapper mapper) {
        this.filePath = filePath;
        this.mapper = mapper;
    }

    protected Comparator<T> comparator() {
        return null;
    }

    protected List<T> sortIfNeeded(List<T> list) {
        Comparator<T> cmp = comparator();
        if (cmp != null) list.sort(cmp);
        return list;
    }

    @Override
    public abstract List<T> findAll();

    @Override
    public void replaceAll(List<T> items) {
        try {
            mapper.writeValue(filePath.toFile(), items);
        } catch (IOException e) {
            throw new DataAccessException("Ошибка записи файла: " + filePath, e);
        }
    }

    @Override
    public boolean append(T item) {
        List<T> all = findAll();
        if (all.contains(item)) return false;
        all.add(item);
        replaceAll(all);
        return true;
    }

    protected void checkExists() {
        if (!Files.exists(filePath)) {
            throw new DataAccessException("Файл не существует: " + filePath);
        }
    }
}
