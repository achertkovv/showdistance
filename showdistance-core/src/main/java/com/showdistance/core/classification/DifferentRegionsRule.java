package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import java.util.Optional;

/**
 * Правило 2 — разные области
 * Если области разные — считаем расстояние между ОБЛАСТНЫМИ центрами.
 */
public class DifferentRegionsRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (sameRegion(first, second)) return Optional.empty();
        return Optional.of(ClassificationResult.of(
                first.getRegionalName(), second.getRegionalName(),
                first.getRegionalCenterCoordinate(), second.getRegionalCenterCoordinate()));
    }
}
