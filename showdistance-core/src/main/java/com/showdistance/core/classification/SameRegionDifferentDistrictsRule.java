package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import java.util.Optional;

/**
 * Правило 5 — одна область, разные районы
 * Одна область, оба с районом, районы разные → считаем между РАЙОННЫМИ центрами.
 */
public class SameRegionDifferentDistrictsRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (!sameRegion(first, second)) return Optional.empty();
        if (isBlank(first.getDistrictName()) || isBlank(second.getDistrictName())) {
            return Optional.empty();
        }
        if (sameDistrict(first, second)) return Optional.empty();

        return Optional.of(ClassificationResult.of(
                first.getDistrictName(), second.getDistrictName(),
                first.getDistrictCenterCoordinate(), second.getDistrictCenterCoordinate()));
    }
}
