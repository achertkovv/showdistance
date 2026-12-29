package com.showdistance.core.distance;

import com.showdistance.core.exception.CalculationException;
import com.showdistance.core.exception.ValidationException;
import com.showdistance.core.model.GeoPoint;

/***
 * Реализация на основе формулы коверсинуса (дает расстояние по сфере в метрах, затем переводим в километры):
 * (Если позже понадобится другая формула (например, Vincenty), достаточно добавить
 * новую реализацию DistanceStrategy, не меняя остальной код.)
 */
public class HaversineDistanceStrategy implements DistanceStrategy {
    private static final double EARTH_RADIUS_KM = 6371.0088; // средний радиус Земли

    @Override
    public double calculate(GeoPoint from, GeoPoint to) {
        if (from == null || to == null) {
            throw new ValidationException("Точки не могут быть null");
        }

        double lat1 = Math.toRadians(from.latitude());
        double lon1 = Math.toRadians(from.longitude());
        double lat2 = Math.toRadians(to.latitude());
        double lon2 = Math.toRadians(to.longitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        if (a < 0 || a > 1) {
            throw new CalculationException("Некорректное значение a=" + a);
        }

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double km = EARTH_RADIUS_KM * c;

        if (Double.isNaN(km) || Double.isInfinite(km)) {
            throw new CalculationException("Получено некорректное расстояние: " + km);
        }
        return km;
    }
}
