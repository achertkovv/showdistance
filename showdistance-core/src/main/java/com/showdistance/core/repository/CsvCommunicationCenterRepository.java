package com.showdistance.core.repository;

import com.showdistance.core.model.CommunicationCenter;

import java.nio.file.Path;
import java.util.Comparator;

public class CsvCommunicationCenterRepository
        extends AbstractCsvRepository<CommunicationCenter>
        implements CommunicationCenterRepository {

    public CsvCommunicationCenterRepository(Path filePath) {
        super(filePath, 10);
    }

    @Override
    protected CommunicationCenter parse(String[] parts) {
        return new CommunicationCenter(
                parts[0], parts[1], parts[2],
                parts[3], parts[4], parts[5],
                parts[6], parts[7], parts[8],
                parts[9]);
    }

    @Override
    protected String format(CommunicationCenter cc) {
        return cc.toCsvString();
    }

    @Override
    protected Comparator<CommunicationCenter> comparator() {
        return Comparator.comparing(c -> c.getName() == null ? "" : c.getName());
    }
}