package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;
import java.util.Optional;

/**
 * «Цепочка обязанностей» — для правил классификации (ClassificationRule → ClassificationResolver).
 * Возвращает Optional.empty(), если правило НЕ применимо к паре.
 * Возвращает Optional.of(результат), если правило ПРИМЕНИМО.
 */
public interface ClassificationRule {
    Optional<ClassificationResult> classify(CommunicationCenter first,
                                            CommunicationCenter second);
}