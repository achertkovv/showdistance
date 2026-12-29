package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import java.util.Optional;

/**
 * Правило 6 — одна область, один район
 * Одна область, оба в одном районе → считаем между КООРДИНАТАМИ самих населённых пунктов.
 * Если координаты пусты — правило НЕ применимо.
 */
public class SameRegionSameDistrictRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (!sameRegion(first, second)) return Optional.empty();
        if (isBlank(first.getDistrictName()) || isBlank(second.getDistrictName())) {
            return Optional.empty();
        }
        if (!sameDistrict(first, second)) return Optional.empty();

        if (first.getCoordinate() == null || second.getCoordinate() == null) {
            return Optional.empty();
        }

        return Optional.of(ClassificationResult.of(
                first.getName(), second.getName(),
                first.getCoordinate(), second.getCoordinate()));
    }
}