package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;

import java.util.Optional;

/**
 * Правило 4 — одна область, ровно у одного есть район
 * Одна область, у одного район задан, у другого нет.
 * Случай "first без района, second с районом":
 * первая точка — областной центр first,
 * вторая точка — районный центр second.
 * Случай "first с районом, second без района":
 * первая точка — районный центр first,
 * вторая точка — областной центр second.
 */
public class SameRegionOneDistrictRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (!sameRegion(first, second)) return Optional.empty();

        boolean firstHas = !isBlank(first.getDistrictName());
        boolean secondHas = !isBlank(second.getDistrictName());

        // Случай 1: first без района, second с районом.
        if (!firstHas && secondHas) {
            return Optional.of(ClassificationResult.of(
                    first.getRegionalName(), second.getDistrictName(),
                    first.getRegionalCenterCoordinate(), second.getDistrictCenterCoordinate()));
        }

        // Случай 2: first с районом, second без района.
        if (firstHas && !secondHas) {
            return Optional.of(ClassificationResult.of(
                    first.getDistrictName(), second.getRegionalName(),
                    first.getDistrictCenterCoordinate(), second.getRegionalCenterCoordinate()));
        }

        // Оба с районом или оба без — не наше правило.
        return Optional.empty();
    }
}
