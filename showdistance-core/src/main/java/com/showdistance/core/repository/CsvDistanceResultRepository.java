package com.showdistance.core.repository;

import com.showdistance.core.model.GeoPoint;
import com.showdistance.core.service.DistanceResult;

import java.nio.file.Path;

public class CsvDistanceResultRepository
        extends AbstractCsvRepository<DistanceResult>
        implements DistanceResultRepository {

    public CsvDistanceResultRepository(Path filePath) {
        super(filePath, 11);
    }

    @Override
    protected DistanceResult parse(String[] parts) {
        return DistanceResult.builder()
                .labelOne(emptyToNull(parts[0]))
                .labelTwo(emptyToNull(parts[1]))
                .pointOne(parsePoint(parts[2]))
                .pointTwo(parsePoint(parts[3]))
                .nameOne(emptyToNull(parts[4]))
                .nameTwo(emptyToNull(parts[5]))
                .codeOne(emptyToNull(parts[6]))
                .codeTwo(emptyToNull(parts[7]))
                .zoneCode(emptyToNull(parts[8]))
                .zoneKm(emptyToNull(parts[9]))
                .kilometers(Double.parseDouble(parts[10].trim()))
                .build();
    }

    @Override
    protected String format(DistanceResult dr) {
        return dr.toString();
    }

    private static GeoPoint parsePoint(String s) {
        if (s == null || s.isBlank()) return null;
        String[] xy = s.split(",");
        if (xy.length != 2) return null;
        try {
            return new GeoPoint(Double.parseDouble(xy[0].trim()),
                    Double.parseDouble(xy[1].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String emptyToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}