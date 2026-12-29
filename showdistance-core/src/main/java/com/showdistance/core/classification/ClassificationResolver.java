package com.showdistance.core.classification;

import com.showdistance.core.model.CommunicationCenter;

import java.util.List;
import java.util.Optional;

/**
 * Перебирает правила в заданном порядке и возвращает результат первого
 * применимого. Если ни одно не подошло — Optional.empty() (пропускаем пару).
 * Паттерн: "Chain of Responsibility" (цепочка обязанностей)
 *  record — неизменяемый класс с одним компонентом rules.
 *  Компактный конструктор делает защитную копию (List.copyOf) —
 *  значит, снаружи нельзя будет изменить список после создания.
 */
public record ClassificationResolver(List<ClassificationRule> rules) {

    /** Компактный конструктор: вызывается при new ClassificationResolver(list). */
    public ClassificationResolver {
        // Защитная копия: список в поле нельзя будет изменить извне.
        rules = List.copyOf(rules);
    }

    /**
     * Правила идут в порядке из C#-кода:
     *   1) тот же самый центр;
     *   2) разные области;
     *   3) одна область, оба без района;
     *   4) одна область, ровно у одного район;
     *   5) одна область, разные районы;
     *   6) одна область, один район.
     */
    public static ClassificationResolver createDefault() {
        return new ClassificationResolver(List.of(
                new SameCenterRule(),
                new DifferentRegionsRule(),
                new SameRegionBothNoDistrictRule(),
                new SameRegionOneDistrictRule(),
                new SameRegionDifferentDistrictsRule(),
                new SameRegionSameDistrictRule()
        ));
    }

    /**
     * Найти результат первого применимого правила.
     * Возвращает Optional.empty(), если ни одно правило не подошло.
     */
    public Optional<ClassificationResult> resolve(CommunicationCenter first,
                                                  CommunicationCenter second) {
        for (ClassificationRule rule : rules) {
            Optional<ClassificationResult> r = rule.classify(first, second);
            if (r.isPresent()) return r;
        }
        return Optional.empty();
    }
}
