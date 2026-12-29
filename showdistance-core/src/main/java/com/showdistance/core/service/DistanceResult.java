package com.showdistance.core.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.showdistance.core.model.GeoPoint;
import lombok.Builder;

/**
 * Результат расчёта расстояния.
 *
 * @JsonInclude(NON_NULL) — null-поля не пишутся в JSON/XML.
 * Это решает проблему XML: без аннотации null-GeoPoint
 * сериализуется как <pointOne/> и при чтении падает с NPE.
 * В JSON и CSV аннотация ничего не ломает (проверено тестами).
 * record — неизменяемый класс-носитель данных:
 * - все поля final;
 * - автоматически: конструктор, геттеры (labelOne(), nameOne(), ...),
 * equals/hashCode/toString;
 * - нельзя наследоваться.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record DistanceResult(
        String labelOne,
        String labelTwo,
        GeoPoint pointOne,
        GeoPoint pointTwo,
        String nameOne,
        String nameTwo,
        String codeOne,
        String codeTwo,
        String zoneCode,
        String zoneKm,
        double kilometers
) {

    @Override
    public String toString() {
        return String.join(";",
                nz(labelOne), nz(labelTwo),
                pointStr(pointOne), pointStr(pointTwo),
                nz(nameOne), nz(nameTwo),
                nz(codeOne), nz(codeTwo),
                nz(zoneCode), nz(zoneKm),
                String.valueOf(kilometers));
    }

    private static String pointStr(GeoPoint p) {
        return p == null ? "" : p.latitude() + "," + p.longitude();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
