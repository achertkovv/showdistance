package com.showdistance.core.service;

import com.showdistance.core.classification.ClassificationResolver;
import com.showdistance.core.classification.ClassificationResult;
import com.showdistance.core.distance.DistanceStrategy;
import com.showdistance.core.exception.CalculationException;
import com.showdistance.core.exception.ShowDistanceException;
import com.showdistance.core.exception.ValidationException;
import com.showdistance.core.model.CommunicationCenter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Основной сервис: для каждой пары (first, second) определяет,
 * какие точки использовать (через ClassificationResolver), и считает
 * расстояние через DistanceStrategy
 * record с двумя компонентами:
 * - strategy — стратегия расчёта расстояния;
 * - classifier — распознаватель правил классификации.
 * Канонический конструктор DistanceService(strategy, classifier)
 * генерируется автоматически.
 */
@Slf4j
public record DistanceService(DistanceStrategy strategy,
                              ClassificationResolver classifier) {

    /**
     * Дополнительный конструктор с классификатором по умолчанию.
     * Обязан делегировать в канонический конструктор через this(...).
     */
    public DistanceService(DistanceStrategy strategy) {
        this(strategy, ClassificationResolver.createDefault());
    }

    public List<DistanceResult> calculateBetween(List<CommunicationCenter> firstList,
                                                 List<CommunicationCenter> secondList) {
        if (firstList == null) {
            throw new ValidationException("Список firstList не может быть null");
        }
        if (secondList == null) {
            throw new ValidationException("Список secondList не может быть null");
        }

        List<DistanceResult> results = new ArrayList<>();
        log.info("Начало расчёта: {} × {} центров", firstList.size(), secondList.size());

        for (CommunicationCenter first : firstList) {
            if (first == null) {
                throw new ValidationException("Первый CommunicationCenter пустой");
            }
            for (CommunicationCenter second : secondList) {
                if (second == null) {
                    throw new ValidationException("Второй CommunicationCenter пустой");
                }

                Optional<ClassificationResult> maybe = classifier().resolve(first, second);
                if (maybe.isEmpty()) {
                    log.debug("Пропущена пара: {} - {} (нет применимого правила)",
                            first.getName(), second.getName());
                    continue;
                }

                ClassificationResult cls = maybe.get();
                double km = 0.0;

                if (!cls.zero()) {
                    if (cls.pointOne() == null || cls.pointTwo() == null) {
                        log.warn("Пропущена пара: {} - {} (null-координаты)",
                                first.getName(), second.getName());
                        continue;
                    }
                    try {
                        km = strategy().calculate(cls.pointOne(), cls.pointTwo());
                    } catch (ShowDistanceException exception) {
                        throw exception;
                    } catch (RuntimeException e) {
                        throw new CalculationException(
                                "Ошибка расчёта расстояния между " + first.getName()
                                        + " и " + second.getName());
                    }
                    if (Double.isNaN(km) || Double.isInfinite(km)) {
                        throw new CalculationException(
                                "Стратегия вернула некорректное расстояние: " + km);
                    }
                }

                double ceilingKm = Math.ceil(km);

                results.add(DistanceResult.builder()
                        .labelOne(cls.labelOne())
                        .labelTwo(cls.labelTwo())
                        .pointOne(cls.pointOne())
                        .pointTwo(cls.pointTwo())
                        .nameOne(first.getName())
                        .nameTwo(second.getName())
                        .codeOne(first.getCode())
                        .codeTwo(second.getCode())
                        .zoneCode(ZoneClassifier.zoneCode(ceilingKm))
                        .zoneKm(ZoneClassifier.zoneKm(ceilingKm))
                        .kilometers(km)
                        .build());
            }
        }

        log.info("Расчёт завершён. Получено результатов: {}", results.size());
        return results;
    }
}
