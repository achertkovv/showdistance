package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import java.util.Optional;

/**
 * Правило 1 — один и тот же центр
 * Если first.equals(second) — расстояние равно 0.
 */
public class SameCenterRule extends BaseClassificationRule {
    @Override
    public Optional<ClassificationResult> classify(CommunicationCenter first,
                                                   CommunicationCenter second) {
        if (!first.equals(second)) return Optional.empty();
        return Optional.of(ClassificationResult.zero(
                labelOf(first), labelOf(second),
                pointOf(first), pointOf(second)));
    }
}