package com.showdistance.core.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.service.DistanceResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class JsonDistanceResultRepository
        extends AbstractJacksonRepository<DistanceResult>
        implements DistanceResultRepository {

    public JsonDistanceResultRepository(Path filePath) {
        super(filePath, new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT));
    }

    @Override
    public List<DistanceResult> findAll() {
        checkExists();
        try {
            return mapper.readValue(filePath.toFile(),
                    new TypeReference<List<DistanceResult>>() {
                    });
        } catch (IOException e) {
            throw new DataAccessException("Ошибка чтения JSON: " + filePath, e);
        }
    }
}