package com.showdistance.core.distance;

import com.showdistance.core.exception.CalculationException;
import com.showdistance.core.exception.ValidationException;
import com.showdistance.core.model.GeoPoint;
import org.locationtech.spatial4j.context.SpatialContext;
import org.locationtech.spatial4j.distance.DistanceUtils;
import org.locationtech.spatial4j.distance.GeodesicSphereDistCalc;
import org.locationtech.spatial4j.shape.Point;

/**
 * Стратегия расчёта расстояния через Spatial4j.
 * SpatialContext.GEO.calcDistance() возвращает расстояние в ГРАДУСАХ.
 * Чтобы получить километры, результат умножается на DistanceUtils.DEG_TO_KM.
 * Для большей точности можно заменить Haversine на Vincenty:
 * new GeodesicSphereDistCalc.Vincenty()
 */
public class Spatial4jDistanceStrategy implements DistanceStrategy {
    private final SpatialContext ctx = SpatialContext.GEO;
    private final GeodesicSphereDistCalc calculator = new GeodesicSphereDistCalc.Vincenty();

    @Override
    public double calculate(GeoPoint from, GeoPoint to) {
        if (from == null || to == null) {
            throw new ValidationException("Точки не могут быть null");
        }
        Point p1 = ctx.getShapeFactory().pointLatLon(from.latitude(), from.longitude());
        Point p2 = ctx.getShapeFactory().pointLatLon(to.latitude(), to.longitude());

        // calcDistance() возвращает расстояние в градусах дуги.
        // Умножаем на DEG_TO_KM, чтобы получить километры.
        // Было: double distanceDegrees = ctx.calcDistance(p1, p2);
        double distanceDegrees = calculator.distance(p1, p2);
        double km = distanceDegrees * DistanceUtils.DEG_TO_KM;
        if (Double.isNaN(km) || Double.isInfinite(km)) {
            throw new CalculationException("Получено некорректное расстояние: " + km);
        }
        return km;
    }
}
