package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;

import java.util.Optional;

/**
 * Правило 3 — одна область, оба без района
 * Одна область, у обоих не задан район → оба находятся в областном центре,
 * расстояние = 0.
 */
public class SameRegionBothNoDistrictRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (!sameRegion(first, second)) return Optional.empty();
        if (!isBlank(first.getDistrictName()) || !isBlank(second.getDistrictName())) {
            return Optional.empty();
        }
        return Optional.of(ClassificationResult.zero(
                first.getRegionalName(), second.getRegionalName(),
                first.getRegionalCenterCoordinate(), second.getRegionalCenterCoordinate()));
    }
}