package com.showdistance.core.classification;

import com.showdistance.core.model.GeoPoint;
import lombok.Builder;

/**
 * Результат классификации пары центров: какие точки использовать и какие подписи вывести в отчёт
 * record — неизменяемый носитель данных:
 *   - все поля final;
 *   - автоматически: конструктор, геттеры (labelOne(), pointOne(), zero()),
 *     equals/hashCode/toString;
 *   - нельзя наследоваться.
 */
@Builder
public record ClassificationResult(
        String labelOne,
        String labelTwo,
        GeoPoint pointOne,
        GeoPoint pointTwo,
        boolean zero
) {
    /** Ненулевой результат: расстояние считается по точкам. */
    public static ClassificationResult of(String labelOne, String labelTwo,
                                          GeoPoint pointOne, GeoPoint pointTwo) {
        return ClassificationResult.builder()
                .labelOne(labelOne).labelTwo(labelTwo)
                .pointOne(pointOne).pointTwo(pointTwo)
                .zero(false).build();
    }

    /** Нулевой результат: расстояние не считается, оно равно 0. */
    public static ClassificationResult zero(String labelOne, String labelTwo,
                                            GeoPoint pointOne, GeoPoint pointTwo) {
        return ClassificationResult.builder()
                .labelOne(labelOne).labelTwo(labelTwo)
                .pointOne(pointOne).pointTwo(pointTwo)
                .zero(true).build();
    }
}
