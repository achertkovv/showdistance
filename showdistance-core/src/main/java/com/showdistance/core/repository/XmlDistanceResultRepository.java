package com.showdistance.core.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.showdistance.core.exception.DataAccessException;
import com.showdistance.core.service.DistanceResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class XmlDistanceResultRepository
        extends AbstractJacksonRepository<DistanceResult>
        implements DistanceResultRepository {

    public XmlDistanceResultRepository(Path filePath) {
        super(filePath, new XmlMapper());
    }

    @Override
    public List<DistanceResult> findAll() {
        checkExists();
        try {
            return mapper.readValue(filePath.toFile(),
                    new TypeReference<List<DistanceResult>>() {
                    });
        } catch (IOException e) {
            throw new DataAccessException("Ошибка чтения XML: " + filePath, e);
        }
    }
}