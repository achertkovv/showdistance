package com.showdistance.core.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.showdistance.core.model.CommunicationCenter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class XmlCommunicationCenterRepository
        extends AbstractJacksonRepository<CommunicationCenter>
        implements CommunicationCenterRepository {

    public XmlCommunicationCenterRepository(Path filePath) {
        super(filePath, new XmlMapper());
    }

    @Override
    public List<CommunicationCenter> findAll() {
        checkExists();
        try {
            List<CommunicationCenter> list = mapper.readValue(filePath.toFile(),
                    new TypeReference<List<CommunicationCenter>>() {
                    });
            return sortIfNeeded(list);
        } catch (IOException e) {
            throw new com.showdistance.core.exception.DataAccessException(
                    "Ошибка чтения XML: " + filePath, e);
        }
    }

    @Override
    protected Comparator<CommunicationCenter> comparator() {
        return Comparator.comparing(c -> c.getName() == null ? "" : c.getName());
    }
}